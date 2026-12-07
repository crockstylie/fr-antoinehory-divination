package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.yijing.CastYiJingLineUseCase
import fr.antoinehory.divination.domain.divination.yijing.InterpretYiJingReadingUseCase
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastLineOutcome
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastSpeed
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.yijing.formatYiJingLaunchLogResult
import fr.antoinehory.divination.ui.screens.yijing.YiJingDrawPhase
import fr.antoinehory.divination.ui.screens.yijing.YiJingDrawUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * ViewModel orchestrating Yi Jing casting method selection (Three Coins vs 49 Yarrow Stalks),
 * Step-by-Step vs Lightning casting cadence, Tap/Shake line casts with SHA-256 hardware entropy,
 * classical mutant-line synthesis, and Room persistence (`launch_logs` + `divination_readings`).
 */
@HiltViewModel
class YiJingDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val castYiJingLineUseCase: CastYiJingLineUseCase,
    private val interpretYiJingReadingUseCase: InterpretYiJingReadingUseCase,
    private val entropyCollector: EntropyCollector,
    private val lightningStepDelayMs: Long,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castYiJingLineUseCase: CastYiJingLineUseCase = CastYiJingLineUseCase(),
        interpretYiJingReadingUseCase: InterpretYiJingReadingUseCase = InterpretYiJingReadingUseCase(),
        lightningStepDelayMs: Long = 0L,
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castYiJingLineUseCase = castYiJingLineUseCase,
        interpretYiJingReadingUseCase = interpretYiJingReadingUseCase,
        entropyCollector = FallbackEntropyCollector(),
        lightningStepDelayMs = lightningStepDelayMs,
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castYiJingLineUseCase: CastYiJingLineUseCase,
        interpretYiJingReadingUseCase: InterpretYiJingReadingUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castYiJingLineUseCase = castYiJingLineUseCase,
        interpretYiJingReadingUseCase = interpretYiJingReadingUseCase,
        entropyCollector = entropyCollector,
        lightningStepDelayMs = LIGHTNING_STEP_DELAY_MS,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(YiJingDrawUiState())
    val uiState: StateFlow<YiJingDrawUiState> = _uiState.asStateFlow()

    private var activeCastJob: Job? = null

    companion object {
        internal const val LIGHTNING_STEP_DELAY_MS = 320L
        internal const val REVEAL_TRANSITION_DELAY_MS = 450L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.YIJING, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectMethod(method: YiJingMethod) {
        _uiState.update { state ->
            if (state.phase is YiJingDrawPhase.ChoosingMethod) {
                state.copy(selectedMethod = method)
            } else {
                state
            }
        }
    }

    fun selectSpeed(speed: YiJingCastSpeed) {
        _uiState.update { state ->
            if (state.phase is YiJingDrawPhase.ChoosingMethod) {
                state.copy(selectedSpeed = speed)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is YiJingDrawPhase.ChoosingMethod) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is YiJingDrawPhase.ChoosingMethod) return

        activeCastJob?.cancel()
        val isLightning = snapshotState.selectedSpeed == YiJingCastSpeed.LIGHTNING

        _uiState.update {
            it.copy(
                phase = YiJingDrawPhase.CastingLines,
                castOutcomes = emptyList(),
                isAutoCasting = isLightning,
                isTransitioning = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }

        if (isLightning) {
            activeCastJob = viewModelScope.launch {
                val method = _uiState.value.selectedMethod
                val spread = YiJingSpreadType.fromMethod(method)
                val collected = mutableListOf<YiJingCastLineOutcome>()
                var latestSnapshot: EntropySnapshot? = null

                for (index in 0 until 6) {
                    if (index > 0 && lightningStepDelayMs > 0L) {
                        delay(lightningStepDelayMs)
                    }
                    val slot = spread.slots[index]
                    val seedOutcome = entropyCollector.captureSeed(trigger)
                    val effectiveRandom = randomOverride ?: seedOutcome.random
                    val outcome = castYiJingLineUseCase(
                        method = method,
                        slot = slot,
                        drawOrder = index,
                        random = effectiveRandom,
                        entropySnapshot = seedOutcome.snapshot
                    )
                    collected.add(outcome)
                    latestSnapshot = seedOutcome.snapshot

                    _uiState.update { state ->
                        state.copy(
                            castOutcomes = collected.toList(),
                            lastEntropySnapshot = latestSnapshot
                        )
                    }
                }

                if (latestSnapshot != null) {
                    finalizeReading(method = method, outcomes = collected, snapshot = latestSnapshot)
                }
            }
        }
    }

    fun castNextLine(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is YiJingDrawPhase.CastingLines) return
        if (snapshotState.isAutoCasting || snapshotState.isTransitioning) return
        if (snapshotState.castOutcomes.size >= 6) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is YiJingDrawPhase.CastingLines || state.isAutoCasting || state.isTransitioning) {
                return@launch
            }
            val nextIndex = state.castOutcomes.size
            if (nextIndex >= 6) return@launch

            val spread = YiJingSpreadType.fromMethod(state.selectedMethod)
            val slot = spread.slots[nextIndex]
            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = castYiJingLineUseCase(
                method = state.selectedMethod,
                slot = slot,
                drawOrder = nextIndex,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            val updated = state.castOutcomes + outcome
            val isComplete = updated.size == 6

            _uiState.update {
                it.copy(
                    castOutcomes = updated,
                    isTransitioning = isComplete && revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (isComplete) {
                finalizeReading(
                    method = state.selectedMethod,
                    outcomes = updated,
                    snapshot = seedOutcome.snapshot
                )
            }
        }
    }

    private suspend fun finalizeReading(
        method: YiJingMethod,
        outcomes: List<YiJingCastLineOutcome>,
        snapshot: EntropySnapshot
    ) {
        if (revealTransitionDelayMs > 0L) {
            _uiState.update { it.copy(isTransitioning = true) }
            delay(revealTransitionDelayMs)
        }

        val drawnLines = outcomes.map { it.drawnLine }
        val evaluation = interpretYiJingReadingUseCase(
            method = method,
            drawnLines = drawnLines
        )

        _uiState.update {
            it.copy(
                phase = YiJingDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedLineNumber = evaluation.focusLineNumbers.firstOrNull()
                ),
                isAutoCasting = false,
                isTransitioning = false,
                lastEntropySnapshot = snapshot
            )
        }

        launchLogRepository.insertLog(
            gameType = GameType.YIJING,
            result = formatYiJingLaunchLogResult(
                method = method,
                initialHexagram = evaluation.initialHexagram,
                mutatedHexagram = evaluation.mutatedHexagram,
                lines = evaluation.lines
            )
        )
        val savedId = divinationReadingRepository.saveReading(
            reading = evaluation.reading,
            seedHex = snapshot.shortHashHex,
            questionText = _uiState.value.pendingQuestionText.trim()
        )
        _uiState.update { it.copy(activeReadingId = savedId) }
    }

    fun selectLine(lineNumber: Int) {
        _uiState.update { state ->
            val current = state.phase
            if (current is YiJingDrawPhase.ReadingComplete && lineNumber in 1..6) {
                val toggled = if (current.selectedLineNumber == lineNumber) null else lineNumber
                state.copy(phase = current.copy(selectedLineNumber = toggled))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeCastJob?.cancel()
        val spread = YiJingSpreadType.fromId(entity.spreadId) ?: YiJingSpreadType.THREE_COINS
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
        if (records.size != 6) return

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

        val drawnLines = records.mapIndexedNotNull { order, record ->
            val symbol = YiJingLineSymbol.fromId(record.symbolId) ?: return@mapIndexedNotNull null
            val slot = spread.slots.getOrNull(record.slotIndex) ?: return@mapIndexedNotNull null
            DrawnSymbol(
                symbol = symbol,
                slot = slot,
                isReversed = symbol.value.isMutant,
                drawOrder = order,
                entropySnapshot = syntheticSnapshot
            )
        }
        if (drawnLines.size != 6) return

        val evaluation = interpretYiJingReadingUseCase(
            method = spread.method,
            drawnLines = drawnLines
        )

        _uiState.update { state ->
            state.copy(
                selectedMethod = spread.method,
                phase = YiJingDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedLineNumber = evaluation.focusLineNumbers.firstOrNull()
                ),
                castOutcomes = emptyList(),
                isAutoCasting = false,
                isTransitioning = false,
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

    fun resetToMethodSelection() {
        activeCastJob?.cancel()
        _uiState.update { state ->
            state.copy(
                phase = YiJingDrawPhase.ChoosingMethod,
                castOutcomes = emptyList(),
                isAutoCasting = false,
                isTransitioning = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
