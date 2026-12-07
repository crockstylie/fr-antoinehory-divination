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
import fr.antoinehory.divination.domain.divination.tarot.InterpretTarotReadingUseCase
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.tarot.formatTarotLaunchLogResult
import fr.antoinehory.divination.ui.screens.tarot.TarotDrawPhase
import fr.antoinehory.divination.ui.screens.tarot.TarotDrawUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * ViewModel orchestrating Tarot de Marseille spread selection, deck scope (22 Major / 78 Full),
 * sequential Tap/Shake card draws with hardware entropy, automatic 5th-card Marseille Cross
 * theosophical synthesis, and persistence into Room (`launch_logs` + `divination_readings`).
 */
@HiltViewModel
class TarotDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
    private val interpretTarotReadingUseCase: InterpretTarotReadingUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase = DrawOracleSymbolUseCase(),
        interpretTarotReadingUseCase: InterpretTarotReadingUseCase = InterpretTarotReadingUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretTarotReadingUseCase = interpretTarotReadingUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
        interpretTarotReadingUseCase: InterpretTarotReadingUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretTarotReadingUseCase = interpretTarotReadingUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(TarotDrawUiState())
    val uiState: StateFlow<TarotDrawUiState> = _uiState.asStateFlow()

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 480L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.TAROT, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: TarotSpreadType) {
        _uiState.update { state ->
            if (state.phase is TarotDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun selectDeckMode(mode: TarotDeckMode) {
        _uiState.update { state ->
            if (state.phase is TarotDrawPhase.ChoosingSpread) {
                state.copy(
                    deckMode = mode,
                    availablePool = TarotCard.deckFor(mode)
                )
            } else {
                state
            }
        }
    }

    fun selectThreeLineVariant(variant: TarotThreeLineVariant) {
        _uiState.update { state ->
            if (state.phase is TarotDrawPhase.ChoosingSpread) {
                state.copy(threeLineVariant = variant)
            } else {
                state
            }
        }
    }

    fun toggleAllowReversals(allow: Boolean) {
        _uiState.update { state ->
            if (state.phase is TarotDrawPhase.ChoosingSpread) {
                state.copy(allowReversals = allow)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is TarotDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startDraw() {
        _uiState.update { state ->
            state.copy(
                phase = TarotDrawPhase.DrawingOneByOne,
                availablePool = TarotCard.deckFor(state.deckMode),
                drawnCards = emptyList(),
                drawnDeckIndices = emptySet(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun drawNextAvailableCard(trigger: EntropyTrigger = EntropyTrigger()) {
        val currentState = _uiState.value
        val nextIndex = (0 until currentState.totalDeckSize)
            .firstOrNull { it !in currentState.drawnDeckIndices }
            ?: return
        drawCard(cardIndex = nextIndex, trigger = trigger)
    }

    fun drawCard(cardIndex: Int, trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is TarotDrawPhase.DrawingOneByOne) return
        if (snapshotState.isAnimatingReveal) return
        if (cardIndex !in 0 until snapshotState.totalDeckSize) return
        if (cardIndex in snapshotState.drawnDeckIndices) return
        if (snapshotState.drawnCards.size >= snapshotState.manualDrawTargetCount) return
        if (snapshotState.availablePool.isEmpty()) return

        viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is TarotDrawPhase.DrawingOneByOne || state.isAnimatingReveal) return@launch
            if (cardIndex in state.drawnDeckIndices) return@launch

            val activeSlots = state.selectedSpread.slotsFor(state.threeLineVariant)
            val nextSlotIndex = state.drawnCards.size
            val slot = activeSlots.getOrNull(nextSlotIndex) ?: return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val drawOutcome = drawOracleSymbolUseCase(
                availableDeck = state.availablePool,
                slot = slot,
                drawOrder = nextSlotIndex,
                allowReversals = state.allowReversals,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            val updatedDrawn = state.drawnCards + drawOutcome.drawnSymbol
            val updatedIndices = state.drawnDeckIndices + cardIndex
            val isLastManualDraw = updatedDrawn.size == state.manualDrawTargetCount

            _uiState.update {
                it.copy(
                    availablePool = drawOutcome.remainingPool,
                    drawnCards = updatedDrawn,
                    drawnDeckIndices = updatedIndices,
                    isAnimatingReveal = isLastManualDraw && revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (isLastManualDraw) {
                if (revealTransitionDelayMs > 0L) {
                    delay(revealTransitionDelayMs)
                }

                val finalDrawn = if (
                    state.selectedSpread == TarotSpreadType.CROSS_FIVE &&
                    state.deckMode == TarotDeckMode.MAJOR_22
                ) {
                    updatedDrawn + interpretTarotReadingUseCase.computeCrossSynthesisCard(
                        drawnFirstFour = updatedDrawn,
                        spread = state.selectedSpread
                    )
                } else {
                    updatedDrawn
                }

                val evaluation = interpretTarotReadingUseCase(
                    spread = state.selectedSpread,
                    deckMode = state.deckMode,
                    threeLineVariant = state.threeLineVariant,
                    allowReversals = state.allowReversals,
                    drawnCards = finalDrawn
                )

                _uiState.update {
                    it.copy(
                        phase = TarotDrawPhase.ReadingComplete(
                            evaluation = evaluation,
                            selectedSlotIndex = 0
                        ),
                        drawnCards = finalDrawn,
                        isAnimatingReveal = false
                    )
                }

                launchLogRepository.insertLog(
                    gameType = GameType.TAROT,
                    result = formatTarotLaunchLogResult(
                        spreadId = state.selectedSpread.id,
                        drawn = finalDrawn.map { it.symbol to it.isReversed }
                    )
                )
                val savedId = divinationReadingRepository.saveReading(
                    reading = evaluation.reading,
                    seedHex = seedOutcome.snapshot.shortHashHex,
                    questionText = state.pendingQuestionText.trim()
                )
                _uiState.update { it.copy(activeReadingId = savedId) }
            }
        }
    }

    fun selectSlot(slotIndex: Int) {
        _uiState.update { state ->
            val currentPhase = state.phase
            if (currentPhase is TarotDrawPhase.ReadingComplete &&
                slotIndex in 0 until currentPhase.evaluation.reading.spread.symbolCount
            ) {
                state.copy(phase = currentPhase.copy(selectedSlotIndex = slotIndex))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        val spread = TarotSpreadType.fromId(entity.spreadId) ?: return
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
            .sortedBy { it.slotIndex }
        if (records.size != spread.symbolCount) return

        val inferredVariant = _uiState.value.threeLineVariant
        val activeSlots = spread.slotsFor(inferredVariant)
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

        val drawnCards = records.mapIndexedNotNull { order, record ->
            val card = TarotCard.fromId(record.symbolId) ?: return@mapIndexedNotNull null
            val slot = activeSlots.getOrNull(record.slotIndex) ?: return@mapIndexedNotNull null
            DrawnSymbol(
                symbol = card,
                slot = slot,
                isReversed = record.isReversed,
                drawOrder = order,
                entropySnapshot = syntheticSnapshot
            )
        }
        if (drawnCards.size != spread.symbolCount) return

        val inferredDeckMode = if (drawnCards.any { !it.symbol.isMajor }) {
            TarotDeckMode.FULL_78
        } else {
            TarotDeckMode.MAJOR_22
        }

        val evaluation = interpretTarotReadingUseCase(
            spread = spread,
            deckMode = inferredDeckMode,
            threeLineVariant = inferredVariant,
            allowReversals = entity.allowReversals,
            drawnCards = drawnCards
        )

        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                deckMode = inferredDeckMode,
                phase = TarotDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedSlotIndex = 0
                ),
                drawnCards = drawnCards,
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
        _uiState.update { state ->
            state.copy(
                phase = TarotDrawPhase.ChoosingSpread,
                availablePool = TarotCard.deckFor(state.deckMode),
                drawnCards = emptyList(),
                drawnDeckIndices = emptySet(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
