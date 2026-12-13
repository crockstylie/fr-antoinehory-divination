package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.lithomancy.InterpretLithomancyUseCase
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyEvaluation
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.lithomancy.formatLithomancyLaunchLogResult
import fr.antoinehory.divination.ui.screens.lithomancy.LithomancyDrawPhase
import fr.antoinehory.divination.ui.screens.lithomancy.LithomancyDrawUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.hypot
import kotlin.random.Random

/**
 * ViewModel orchestrating Lithomancy spread selection (Spatial Mat Cast, 3-Stone Pouch, Daily Stone,
 * Sun vs Saturn Yes/No), 13/18 stone set selection, Tap/Shake SHA-256 hardware entropy,
 * and Room persistence (`launch_logs` + `divination_readings`).
 */
@HiltViewModel
class LithomancyDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
    private val drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
    private val interpretLithomancyUseCase: InterpretLithomancyUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase = CastObjectsOnMatUseCase(),
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase = DrawOracleSymbolUseCase(),
        interpretLithomancyUseCase: InterpretLithomancyUseCase = InterpretLithomancyUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretLithomancyUseCase = interpretLithomancyUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
        interpretLithomancyUseCase: InterpretLithomancyUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretLithomancyUseCase = interpretLithomancyUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(LithomancyDrawUiState())
    val uiState: StateFlow<LithomancyDrawUiState> = _uiState.asStateFlow()

    private var activeCastJob: Job? = null

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 450L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.LITHOMANCY, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: LithomancySpreadType) {
        _uiState.update { state ->
            if (state.phase is LithomancyDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun selectStoneSet(stoneSet: LithomancyStoneSet) {
        _uiState.update { state ->
            if (state.phase is LithomancyDrawPhase.ChoosingSpread) {
                state.copy(
                    selectedStoneSet = stoneSet,
                    availablePool = LithomancyStone.stonesForSet(stoneSet)
                )
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is LithomancyDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is LithomancyDrawPhase.ChoosingSpread) return
        activeCastJob?.cancel()

        _uiState.update {
            it.copy(
                phase = LithomancyDrawPhase.CastingOrDrawing,
                availablePool = LithomancyStone.stonesForSet(state.selectedStoneSet),
                drawnStones = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun handleInteractionTrigger(trigger: EntropyTrigger = EntropyTrigger()) {
        val state = _uiState.value
        if (state.phase !is LithomancyDrawPhase.CastingOrDrawing) return
        if (state.selectedSpread.isSpatialCast) {
            castSpatial(trigger)
        } else {
            drawNextFromBag(trigger)
        }
    }

    fun castSpatial(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is LithomancyDrawPhase.CastingOrDrawing) return
        if (!snapshotState.selectedSpread.isSpatialCast || snapshotState.isAnimatingReveal) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is LithomancyDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val objects = when (state.selectedSpread) {
                LithomancySpreadType.YES_NO -> listOf(
                    LithomancyStone.SUN_TIGER_EYE,
                    LithomancyStone.SATURN_OBSIDIAN
                )
                else -> LithomancyStone.stonesForSet(state.selectedStoneSet)
            }

            val matOutcome = castObjectsOnMatUseCase(
                objects = objects,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            _uiState.update {
                it.copy(
                    isAnimatingReveal = revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (revealTransitionDelayMs > 0L) {
                delay(revealTransitionDelayMs)
            }

            val evaluation = when (state.selectedSpread) {
                LithomancySpreadType.YES_NO -> interpretLithomancyUseCase.evaluateYesNoCast(
                    stoneSet = state.selectedStoneSet,
                    matOutcome = matOutcome
                )
                else -> interpretLithomancyUseCase.evaluateMatCast(
                    stoneSet = state.selectedStoneSet,
                    matOutcome = matOutcome
                )
            }

            finalizeEvaluation(evaluation = evaluation, snapshot = seedOutcome.snapshot)
        }
    }

    fun drawNextFromBag(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is LithomancyDrawPhase.CastingOrDrawing) return
        if (snapshotState.selectedSpread.isSpatialCast || snapshotState.isAnimatingReveal) return
        if (snapshotState.drawnStones.size >= snapshotState.selectedSpread.symbolCount) return
        if (snapshotState.availablePool.isEmpty()) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is LithomancyDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch
            val nextIndex = state.drawnStones.size
            if (nextIndex >= state.selectedSpread.symbolCount) return@launch

            val slot = state.selectedSpread.slots.getOrNull(nextIndex) ?: return@launch
            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random

            val outcome = drawOracleSymbolUseCase(
                availableDeck = state.availablePool,
                slot = slot,
                drawOrder = nextIndex,
                allowReversals = false,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            val updatedDrawn = state.drawnStones + outcome.drawnSymbol
            val isComplete = updatedDrawn.size == state.selectedSpread.symbolCount

            _uiState.update {
                it.copy(
                    availablePool = outcome.remainingPool,
                    drawnStones = updatedDrawn,
                    isAnimatingReveal = isComplete && revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (isComplete) {
                if (revealTransitionDelayMs > 0L) {
                    delay(revealTransitionDelayMs)
                }
                val evaluation = interpretLithomancyUseCase.evaluateBagOrDaily(
                    spread = state.selectedSpread,
                    stoneSet = state.selectedStoneSet,
                    drawnSymbols = updatedDrawn
                )
                finalizeEvaluation(evaluation = evaluation, snapshot = seedOutcome.snapshot)
            }
        }
    }

    private suspend fun finalizeEvaluation(
        evaluation: LithomancyEvaluation,
        snapshot: EntropySnapshot
    ) {
        val initialFocusId = evaluation.pivotStones.firstOrNull()?.id
            ?: evaluation.reading.drawnSymbols.firstOrNull()?.symbol?.id

        _uiState.update {
            it.copy(
                phase = LithomancyDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedStoneId = initialFocusId
                ),
                isAnimatingReveal = false,
                lastEntropySnapshot = snapshot
            )
        }

        launchLogRepository.insertLog(
            gameType = GameType.LITHOMANCY,
            result = formatLithomancyLaunchLogResult(
                spread = evaluation.spread,
                stoneIds = evaluation.reading.drawnSymbols.map { it.symbol.id },
                verdict = evaluation.yesNoVerdict
            )
        )
        val savedId = divinationReadingRepository.saveReading(
            reading = evaluation.reading,
            seedHex = snapshot.shortHashHex,
            questionText = _uiState.value.pendingQuestionText.trim()
        )
        _uiState.update { it.copy(activeReadingId = savedId) }
    }

    fun selectStone(stone: LithomancyStone) {
        _uiState.update { state ->
            val current = state.phase
            if (current is LithomancyDrawPhase.ReadingComplete) {
                state.copy(phase = current.copy(selectedStoneId = stone.id))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeCastJob?.cancel()
        val spread = LithomancySpreadType.fromId(entity.spreadId) ?: LithomancySpreadType.CAST_MAT
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
        if (records.isEmpty()) return

        val inferredSet = if (records.size > LithomancyStoneSet.CLASSIC_13.stoneCount) {
            LithomancyStoneSet.EXTENDED_18
        } else {
            LithomancyStoneSet.CLASSIC_13
        }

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

        val hasSpatialCoords = spread.isSpatialCast && records.all { it.x != null && it.y != null }
        val evaluation = if (hasSpatialCoords) {
            val placed = records.mapIndexedNotNull { idx, rec ->
                val stone = LithomancyStone.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
                val x = rec.x ?: return@mapIndexedNotNull null
                val y = rec.y ?: return@mapIndexedNotNull null
                val r = hypot(x, y)
                val zone = MatZone.fromName(rec.zone) ?: castObjectsOnMatUseCase.classifyZone(r)
                CastObjectItem(
                    symbol = stone,
                    x = x,
                    y = y,
                    radius = r,
                    zone = zone,
                    angleDeg = ((stone.polygonSeed * 19 + idx * 37) % 360).toFloat(),
                    layerIndex = idx
                )
            }
            if (placed.isEmpty()) return
            val analyzedOutcome = castObjectsOnMatUseCase.analyzePlacedItems(
                placedItems = placed,
                entropySnapshot = syntheticSnapshot
            )
            if (spread == LithomancySpreadType.YES_NO) {
                interpretLithomancyUseCase.evaluateYesNoCast(inferredSet, analyzedOutcome)
            } else {
                interpretLithomancyUseCase.evaluateMatCast(inferredSet, analyzedOutcome)
            }
        } else {
            val drawnSymbols = records.mapIndexedNotNull { idx, rec ->
                val stone = LithomancyStone.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
                val slot = spread.slots.getOrNull(rec.slotIndex)
                    ?: spread.slots.getOrNull(idx)
                    ?: return@mapIndexedNotNull null
                DrawnSymbol(
                    symbol = stone,
                    slot = slot,
                    isReversed = rec.isReversed,
                    drawOrder = idx,
                    entropySnapshot = syntheticSnapshot
                )
            }
            if (drawnSymbols.isEmpty()) return
            val targetSpread = if (spread.isSpatialCast) LithomancySpreadType.BAG_THREE else spread
            interpretLithomancyUseCase.evaluateBagOrDaily(
                spread = targetSpread,
                stoneSet = inferredSet,
                drawnSymbols = drawnSymbols
            )
        }

        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                selectedStoneSet = inferredSet,
                phase = LithomancyDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedStoneId = evaluation.pivotStones.firstOrNull()?.id,
                    animateCast = false
                ),
                drawnStones = emptyList(),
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
                phase = LithomancyDrawPhase.ChoosingSpread,
                availablePool = LithomancyStone.stonesForSet(state.selectedStoneSet),
                drawnStones = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
