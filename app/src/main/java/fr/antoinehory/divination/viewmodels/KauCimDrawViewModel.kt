package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.kaucim.DrawKauCimStickUseCase
import fr.antoinehory.divination.domain.divination.kaucim.InterpretKauCimUseCase
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLot
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.kaucim.ThrowJiaobeiUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.kaucim.formatKauCimLaunchLogResult
import fr.antoinehory.divination.ui.screens.kaucim.KauCimDrawPhase
import fr.antoinehory.divination.ui.screens.kaucim.KauCimDrawUiState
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
 * ViewModel orchestrating Kau Cim (Qiu Qian bamboo cylinder + Jiaobei moon block confirmation),
 * Tap/Shake SHA-256 entropy, Room persistence, and exact replay.
 */
@HiltViewModel
class KauCimDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val drawKauCimStickUseCase: DrawKauCimStickUseCase,
    private val throwJiaobeiUseCase: ThrowJiaobeiUseCase,
    private val interpretKauCimUseCase: InterpretKauCimUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawKauCimStickUseCase: DrawKauCimStickUseCase = DrawKauCimStickUseCase(),
        throwJiaobeiUseCase: ThrowJiaobeiUseCase = ThrowJiaobeiUseCase(),
        interpretKauCimUseCase: InterpretKauCimUseCase = InterpretKauCimUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawKauCimStickUseCase = drawKauCimStickUseCase,
        throwJiaobeiUseCase = throwJiaobeiUseCase,
        interpretKauCimUseCase = interpretKauCimUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawKauCimStickUseCase: DrawKauCimStickUseCase,
        throwJiaobeiUseCase: ThrowJiaobeiUseCase,
        interpretKauCimUseCase: InterpretKauCimUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawKauCimStickUseCase = drawKauCimStickUseCase,
        throwJiaobeiUseCase = throwJiaobeiUseCase,
        interpretKauCimUseCase = interpretKauCimUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(KauCimDrawUiState())
    val uiState: StateFlow<KauCimDrawUiState> = _uiState.asStateFlow()

    private var activeActionJob: Job? = null

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 380L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.KAU_CIM, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: KauCimSpreadType) {
        _uiState.update { state ->
            if (state.phase is KauCimDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun selectTopic(topic: KauCimTopic) {
        _uiState.update { state ->
            if (state.phase is KauCimDrawPhase.ChoosingSpread) {
                state.copy(selectedTopic = topic)
            } else {
                state
            }
        }
    }

    fun toggleRequireThreeShengJiao(enabled: Boolean) {
        _uiState.update { state ->
            if (state.phase is KauCimDrawPhase.ChoosingSpread) {
                state.copy(requireThreeShengJiao = enabled)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is KauCimDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is KauCimDrawPhase.ChoosingSpread) return
        activeActionJob?.cancel()
        _uiState.update {
            it.copy(
                phase = KauCimDrawPhase.ShakingTube,
                excludedLotNumbers = emptySet(),
                lastRejectedLot = null,
                candidateLot = null,
                candidateEntropySnapshot = null,
                jiaobeiHistory = emptyList(),
                lastJiaobeiOutcome = null,
                consecutiveShengCount = 0,
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun shakeQiantong(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is KauCimDrawPhase.ShakingTube || snapshotState.isAnimatingReveal) return

        activeActionJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is KauCimDrawPhase.ShakingTube || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val drawOutcome = drawKauCimStickUseCase(
                excludedLotNumbers = state.excludedLotNumbers,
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

            if (state.selectedSpread.requiresJiaobeiConfirmation) {
                _uiState.update {
                    it.copy(
                        candidateLot = drawOutcome.lot,
                        candidateEntropySnapshot = seedOutcome.snapshot,
                        lastRejectedLot = null,
                        lastJiaobeiOutcome = null,
                        consecutiveShengCount = 0,
                        phase = KauCimDrawPhase.JiaobeiConfirmation,
                        isAnimatingReveal = false,
                        lastEntropySnapshot = seedOutcome.snapshot
                    )
                }
            } else {
                completeAndPersistReading(
                    spread = state.selectedSpread,
                    lot = drawOutcome.lot,
                    topic = state.selectedTopic,
                    jiaobeiThrows = emptyList(),
                    rejectedLotsCount = 0,
                    requireThreeShengJiao = state.requireThreeShengJiao,
                    entropySnapshot = seedOutcome.snapshot
                )
            }
        }
    }

    fun throwJiaobei(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.candidateLot == null) return
        if (snapshotState.phase !is KauCimDrawPhase.JiaobeiConfirmation || snapshotState.isAnimatingReveal) return

        activeActionJob = viewModelScope.launch {
            val state = _uiState.value
            val currentCandidate = state.candidateLot ?: return@launch
            if (state.phase !is KauCimDrawPhase.JiaobeiConfirmation || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = throwJiaobeiUseCase(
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

            val updatedHistory = state.jiaobeiHistory + outcome.result
            when (outcome.result) {
                JiaobeiResult.SHENG_JIAO -> {
                    val newStreak = state.consecutiveShengCount + 1
                    val needed = if (state.requireThreeShengJiao) 3 else 1
                    if (newStreak >= needed) {
                        completeAndPersistReading(
                            spread = state.selectedSpread,
                            lot = currentCandidate,
                            topic = state.selectedTopic,
                            jiaobeiThrows = updatedHistory,
                            rejectedLotsCount = state.excludedLotNumbers.size,
                            requireThreeShengJiao = state.requireThreeShengJiao,
                            entropySnapshot = seedOutcome.snapshot
                        )
                    } else {
                        _uiState.update {
                            it.copy(
                                jiaobeiHistory = updatedHistory,
                                lastJiaobeiOutcome = outcome,
                                consecutiveShengCount = newStreak,
                                isAnimatingReveal = false,
                                lastEntropySnapshot = seedOutcome.snapshot
                            )
                        }
                    }
                }
                JiaobeiResult.XIAO_JIAO -> {
                    _uiState.update {
                        it.copy(
                            jiaobeiHistory = updatedHistory,
                            lastJiaobeiOutcome = outcome,
                            consecutiveShengCount = 0,
                            isAnimatingReveal = false,
                            lastEntropySnapshot = seedOutcome.snapshot
                        )
                    }
                }
                JiaobeiResult.YIN_JIAO -> {
                    _uiState.update {
                        it.copy(
                            excludedLotNumbers = it.excludedLotNumbers + currentCandidate.number,
                            lastRejectedLot = currentCandidate,
                            candidateLot = null,
                            candidateEntropySnapshot = null,
                            jiaobeiHistory = updatedHistory,
                            lastJiaobeiOutcome = outcome,
                            consecutiveShengCount = 0,
                            phase = KauCimDrawPhase.ShakingTube,
                            isAnimatingReveal = false,
                            lastEntropySnapshot = seedOutcome.snapshot
                        )
                    }
                }
            }
        }
    }

    fun validateDirectly() {
        val state = _uiState.value
        if (state.phase !is KauCimDrawPhase.JiaobeiConfirmation || state.isAnimatingReveal) return
        val candidate = state.candidateLot ?: return
        val snapshot = state.lastEntropySnapshot ?: state.candidateEntropySnapshot ?: return

        activeActionJob?.cancel()
        viewModelScope.launch {
            completeAndPersistReading(
                spread = state.selectedSpread,
                lot = candidate,
                topic = state.selectedTopic,
                jiaobeiThrows = state.jiaobeiHistory,
                rejectedLotsCount = state.excludedLotNumbers.size,
                requireThreeShengJiao = state.requireThreeShengJiao,
                entropySnapshot = snapshot
            )
        }
    }

    fun returnToTube() {
        val state = _uiState.value
        if (state.phase !is KauCimDrawPhase.JiaobeiConfirmation || state.isAnimatingReveal) return
        activeActionJob?.cancel()
        _uiState.update {
            it.copy(
                candidateLot = null,
                candidateEntropySnapshot = null,
                lastJiaobeiOutcome = null,
                consecutiveShengCount = 0,
                phase = KauCimDrawPhase.ShakingTube,
                isAnimatingReveal = false
            )
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeActionJob?.cancel()
        val spread = KauCimSpreadType.fromId(entity.spreadId) ?: KauCimSpreadType.TEMPLE_RITUAL
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
        val firstRecord = records.firstOrNull() ?: return
        val lot = KauCimLots.fromId(firstRecord.symbolId) ?: return
        val meta = InterpretKauCimUseCase.decodeZoneMeta(firstRecord.zone)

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

        val evaluation = interpretKauCimUseCase(
            spread = spread,
            lot = lot,
            topic = meta.topic,
            jiaobeiThrows = meta.jiaobeiThrows,
            rejectedLotsCount = meta.rejectedLotsCount,
            requireThreeShengJiao = entity.allowReversals,
            entropySnapshot = syntheticSnapshot
        )

        _uiState.update {
            it.copy(
                selectedSpread = spread,
                selectedTopic = meta.topic,
                requireThreeShengJiao = entity.allowReversals,
                candidateLot = lot,
                jiaobeiHistory = meta.jiaobeiThrows,
                phase = KauCimDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    animateReveal = false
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
        activeActionJob?.cancel()
        _uiState.update {
            it.copy(
                excludedLotNumbers = emptySet(),
                lastRejectedLot = null,
                candidateLot = null,
                candidateEntropySnapshot = null,
                jiaobeiHistory = emptyList(),
                lastJiaobeiOutcome = null,
                consecutiveShengCount = 0,
                phase = KauCimDrawPhase.ChoosingSpread,
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }

    private suspend fun completeAndPersistReading(
        spread: KauCimSpreadType,
        lot: KauCimLot,
        topic: KauCimTopic,
        jiaobeiThrows: List<JiaobeiResult>,
        rejectedLotsCount: Int,
        requireThreeShengJiao: Boolean,
        entropySnapshot: EntropySnapshot
    ) {
        val evaluation = interpretKauCimUseCase(
            spread = spread,
            lot = lot,
            topic = topic,
            jiaobeiThrows = jiaobeiThrows,
            rejectedLotsCount = rejectedLotsCount,
            requireThreeShengJiao = requireThreeShengJiao,
            entropySnapshot = entropySnapshot
        )

        _uiState.update {
            it.copy(
                candidateLot = lot,
                jiaobeiHistory = jiaobeiThrows,
                phase = KauCimDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    animateReveal = true
                ),
                isAnimatingReveal = false,
                lastEntropySnapshot = entropySnapshot
            )
        }

        launchLogRepository.insertLog(
            gameType = GameType.KAU_CIM,
            result = formatKauCimLaunchLogResult(evaluation)
        )
        val savedId = divinationReadingRepository.saveReading(
            reading = evaluation.reading,
            seedHex = entropySnapshot.shortHashHex,
            questionText = _uiState.value.pendingQuestionText.trim()
        )
        _uiState.update { it.copy(activeReadingId = savedId) }
    }
}
