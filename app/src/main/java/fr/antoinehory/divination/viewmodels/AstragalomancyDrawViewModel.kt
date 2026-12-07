package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalCastOutcome
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.CastAstragalToken
import fr.antoinehory.divination.domain.divination.astragalomancy.CastAstragalsUseCase
import fr.antoinehory.divination.domain.divination.astragalomancy.InterpretAstragalomancyUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.astragalomancy.formatAstragalLaunchLogResult
import fr.antoinehory.divination.ui.screens.astragalomancy.AstragalomancyDrawPhase
import fr.antoinehory.divination.ui.screens.astragalomancy.AstragalomancyDrawUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ViewModel orchestrating Astragalomancy (Oracle of Boura 4 bones, Asia Minor Pillars 5 bones,
 * and Greek Acrostic 24 letters), Tap/Shake SHA-256 entropy, Room persistence, and spatial replay.
 */
@HiltViewModel
class AstragalomancyDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val castAstragalsUseCase: CastAstragalsUseCase,
    private val interpretAstragalomancyUseCase: InterpretAstragalomancyUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castAstragalsUseCase: CastAstragalsUseCase = CastAstragalsUseCase(),
        interpretAstragalomancyUseCase: InterpretAstragalomancyUseCase = InterpretAstragalomancyUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castAstragalsUseCase = castAstragalsUseCase,
        interpretAstragalomancyUseCase = interpretAstragalomancyUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castAstragalsUseCase: CastAstragalsUseCase,
        interpretAstragalomancyUseCase: InterpretAstragalomancyUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castAstragalsUseCase = castAstragalsUseCase,
        interpretAstragalomancyUseCase = interpretAstragalomancyUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(AstragalomancyDrawUiState())
    val uiState: StateFlow<AstragalomancyDrawUiState> = _uiState.asStateFlow()

    private var activeCastJob: Job? = null

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 380L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.ASTRAGALOMANCY, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: AstragalSpreadType) {
        _uiState.update { state ->
            if (state.phase is AstragalomancyDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun toggleRealisticPhysics(enabled: Boolean) {
        _uiState.update { state ->
            if (state.phase is AstragalomancyDrawPhase.ChoosingSpread) {
                state.copy(realisticPhysics = enabled)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is AstragalomancyDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is AstragalomancyDrawPhase.ChoosingSpread) return
        activeCastJob?.cancel()
        _uiState.update {
            it.copy(
                phase = AstragalomancyDrawPhase.Casting,
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun castAstragals(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is AstragalomancyDrawPhase.Casting || snapshotState.isAnimatingReveal) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is AstragalomancyDrawPhase.Casting || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = castAstragalsUseCase(
                spread = state.selectedSpread,
                realisticPhysics = state.realisticPhysics,
                entropySnapshot = seedOutcome.snapshot,
                randomOverride = effectiveRandom
            )

            _uiState.update {
                it.copy(
                    isAnimatingReveal = revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }
            if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

            val evaluation = interpretAstragalomancyUseCase(outcome)

            _uiState.update {
                it.copy(
                    phase = AstragalomancyDrawPhase.ReadingComplete(
                        evaluation = evaluation,
                        selectedBoneSlotIndex = 0,
                        animateCast = true
                    ),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.ASTRAGALOMANCY,
                result = formatAstragalLaunchLogResult(evaluation)
            )
            val savedId = divinationReadingRepository.saveReading(
                reading = evaluation.reading,
                seedHex = seedOutcome.snapshot.shortHashHex,
                questionText = state.pendingQuestionText.trim()
            )
            _uiState.update { it.copy(activeReadingId = savedId) }
        }
    }

    fun selectBoneSlot(slotIndex: Int) {
        _uiState.update { state ->
            val current = state.phase
            if (current is AstragalomancyDrawPhase.ReadingComplete) {
                state.copy(phase = current.copy(selectedBoneSlotIndex = slotIndex))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeCastJob?.cancel()
        val spread = AstragalSpreadType.fromId(entity.spreadId) ?: AstragalSpreadType.BOURA_4
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
        if (records.size < spread.symbolCount) return

        val syntheticSnapshot = EntropySnapshot(
            fullHashHex = entity.seedHex,
            shortHashHex = entity.seedHex,
            seed = 0L,
            hasGyroscope = false,
            hasAccelerometer = false,
            triggeredByShake = false,
            gyroSummary = null,
            accelSummary = null,
            timingSummary = "-",
            touchX = 0f,
            touchY = 0f,
            pressDurationMs = 0L,
            saltHex = entity.seedHex,
            rollCounter = 1
        )

        val total = spread.symbolCount
        val tokens = records.take(total).mapIndexedNotNull { idx, rec ->
            val face = AstragalFace.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
            val fallbackAngle = (idx.toDouble() / total.toDouble()) * 2.0 * PI
            val x = rec.x ?: (cos(fallbackAngle) * 0.45).toFloat()
            val y = rec.y ?: (sin(fallbackAngle) * 0.45).toFloat()
            CastAstragalToken(
                slotIndex = idx,
                face = face,
                x = x,
                y = y,
                angleDeg = rec.angleDeg ?: ((idx * 29) % 45 - 22).toFloat()
            )
        }
        if (tokens.size < total) return

        val outcome = AstragalCastOutcome(
            spread = spread,
            realisticPhysics = entity.allowReversals,
            tokens = tokens,
            entropySnapshot = syntheticSnapshot
        )
        val evaluation = interpretAstragalomancyUseCase(outcome)

        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                realisticPhysics = entity.allowReversals,
                phase = AstragalomancyDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedBoneSlotIndex = 0,
                    animateCast = false
                ),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = entity.questionText,
                activeReadingId = entity.id
            )
        }
    }

    fun loadReadingById(readingId: Long) {
        if (readingId <= 0L || _uiState.value.activeReadingId == readingId) return
        viewModelScope.launch {
            divinationReadingRepository.getReadingById(readingId)?.let(::openRecentReading)
        }
    }

    fun resetToSpreadSelection() {
        activeCastJob?.cancel()
        _uiState.update { state ->
            state.copy(
                phase = AstragalomancyDrawPhase.ChoosingSpread,
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
