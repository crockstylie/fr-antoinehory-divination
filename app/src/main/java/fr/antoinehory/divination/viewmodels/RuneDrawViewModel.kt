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
import fr.antoinehory.divination.domain.divination.runes.InterpretRuneReadingUseCase
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.runes.formatRuneLaunchLogResult
import fr.antoinehory.divination.ui.screens.runes.RuneDrawPhase
import fr.antoinehory.divination.ui.screens.runes.RuneDrawUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

/**
 * ViewModel orchestrating Elder Futhark spread selection, sequential rune draws with hardware
 * entropy capture, synthesis evaluation, and persistence into Room (`launch_logs` + `divination_readings`).
 */
@HiltViewModel
class RuneDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
    private val interpretRuneReadingUseCase: InterpretRuneReadingUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase = DrawOracleSymbolUseCase(),
        interpretRuneReadingUseCase: InterpretRuneReadingUseCase = InterpretRuneReadingUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretRuneReadingUseCase = interpretRuneReadingUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
        interpretRuneReadingUseCase: InterpretRuneReadingUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretRuneReadingUseCase = interpretRuneReadingUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(RuneDrawUiState())
    val uiState: StateFlow<RuneDrawUiState> = _uiState.asStateFlow()

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 480L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            launchLogRepository.getRecentLogsByGameType(GameType.RUNES, MAX_RECENT_ITEMS)
                .collect { logs ->
                    _uiState.update { it.copy(recentLogs = logs) }
                }
        }
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.RUNES, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: RuneSpreadType) {
        _uiState.update { state ->
            if (state.phase is RuneDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun toggleAllowReversals(allow: Boolean) {
        _uiState.update { state ->
            if (state.phase is RuneDrawPhase.ChoosingSpread) {
                state.copy(allowReversals = allow)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is RuneDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startDraw() {
        _uiState.update { state ->
            state.copy(
                phase = RuneDrawPhase.DrawingOneByOne,
                availablePool = Rune.entries,
                drawnRunes = emptyList(),
                drawnStoneIndices = emptySet(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun drawNextAvailableStone(trigger: EntropyTrigger = EntropyTrigger()) {
        val currentState = _uiState.value
        val nextIndex = (0 until Rune.entries.size).firstOrNull { it !in currentState.drawnStoneIndices }
            ?: return
        drawStone(stoneIndex = nextIndex, trigger = trigger)
    }

    fun drawStone(stoneIndex: Int, trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is RuneDrawPhase.DrawingOneByOne) return
        if (snapshotState.isAnimatingReveal) return
        if (stoneIndex !in 0 until Rune.entries.size) return
        if (stoneIndex in snapshotState.drawnStoneIndices) return
        if (snapshotState.drawnRunes.size >= snapshotState.selectedSpread.symbolCount) return
        if (snapshotState.availablePool.isEmpty()) return

        viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is RuneDrawPhase.DrawingOneByOne || state.isAnimatingReveal) return@launch
            if (stoneIndex in state.drawnStoneIndices) return@launch

            val nextSlotIndex = state.drawnRunes.size
            val slot = state.selectedSpread.slots.getOrNull(nextSlotIndex) ?: return@launch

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

            val updatedDrawn = state.drawnRunes + drawOutcome.drawnSymbol
            val updatedStoneIndices = state.drawnStoneIndices + stoneIndex
            val isLastDraw = updatedDrawn.size == state.selectedSpread.symbolCount

            _uiState.update {
                it.copy(
                    availablePool = drawOutcome.remainingPool,
                    drawnRunes = updatedDrawn,
                    drawnStoneIndices = updatedStoneIndices,
                    isAnimatingReveal = isLastDraw && revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (isLastDraw) {
                if (revealTransitionDelayMs > 0L) {
                    delay(revealTransitionDelayMs)
                }

                val reading = interpretRuneReadingUseCase(
                    spread = state.selectedSpread,
                    allowReversals = state.allowReversals,
                    drawnRunes = updatedDrawn
                )

                _uiState.update {
                    it.copy(
                        phase = RuneDrawPhase.ReadingComplete(
                            reading = reading,
                            selectedSlotIndex = 0
                        ),
                        isAnimatingReveal = false
                    )
                }

                launchLogRepository.insertLog(
                    gameType = GameType.RUNES,
                    result = formatRuneLaunchLogResult(
                        spreadId = state.selectedSpread.id,
                        drawn = updatedDrawn.map { it.symbol to it.isReversed }
                    )
                )
                val savedId = divinationReadingRepository.saveReading(
                    reading = reading,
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
            if (currentPhase is RuneDrawPhase.ReadingComplete &&
                slotIndex in 0 until currentPhase.reading.spread.symbolCount
            ) {
                state.copy(phase = currentPhase.copy(selectedSlotIndex = slotIndex))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        val spread = RuneSpreadType.fromId(entity.spreadId) ?: return
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
            .sortedBy { it.slotIndex }
        if (records.size != spread.symbolCount) return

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

        val drawnSymbols = records.mapIndexedNotNull { order, record ->
            val rune = Rune.fromId(record.symbolId) ?: return@mapIndexedNotNull null
            val slot = spread.slots.getOrNull(record.slotIndex) ?: return@mapIndexedNotNull null
            DrawnSymbol(
                symbol = rune,
                slot = slot,
                isReversed = record.isReversed,
                drawOrder = order,
                entropySnapshot = syntheticSnapshot
            )
        }
        if (drawnSymbols.size != spread.symbolCount) return

        val reading = interpretRuneReadingUseCase(
            spread = spread,
            allowReversals = entity.allowReversals,
            drawnRunes = drawnSymbols
        )

        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                allowReversals = entity.allowReversals,
                phase = RuneDrawPhase.ReadingComplete(reading = reading, selectedSlotIndex = 0),
                drawnRunes = drawnSymbols,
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
                phase = RuneDrawPhase.ChoosingSpread,
                availablePool = Rune.entries,
                drawnRunes = emptyList(),
                drawnStoneIndices = emptySet(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
