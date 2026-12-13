package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.charms.CastCharmsUseCase
import fr.antoinehory.divination.domain.divination.charms.CharmCastEvaluation
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.charms.InterpretCharmCastUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.charms.formatCharmLaunchLogResult
import fr.antoinehory.divination.ui.screens.charms.CharmCastingDrawPhase
import fr.antoinehory.divination.ui.screens.charms.CharmCastingDrawUiState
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
 * ViewModel orchestrating Charm Casting (4 interactive spatial mats + 3 sequential bag draws),
 * face-down orientation option (15%), Tap/Shake SHA-256 hardware entropy,
 * Room persistence (`launch_logs` + `divination_readings`), and exact spatial replay.
 */
@HiltViewModel
class CharmCastingDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
    private val castCharmsUseCase: CastCharmsUseCase,
    private val drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
    private val interpretCharmCastUseCase: InterpretCharmCastUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase = CastObjectsOnMatUseCase(),
        castCharmsUseCase: CastCharmsUseCase = CastCharmsUseCase(castObjectsOnMatUseCase),
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase = DrawOracleSymbolUseCase(),
        interpretCharmCastUseCase: InterpretCharmCastUseCase = InterpretCharmCastUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        castCharmsUseCase = castCharmsUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretCharmCastUseCase = interpretCharmCastUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
        castCharmsUseCase: CastCharmsUseCase,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
        interpretCharmCastUseCase: InterpretCharmCastUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        castCharmsUseCase = castCharmsUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretCharmCastUseCase = interpretCharmCastUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(CharmCastingDrawUiState())
    val uiState: StateFlow<CharmCastingDrawUiState> = _uiState.asStateFlow()

    private var activeCastJob: Job? = null

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 450L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.CHARM_CASTING, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: CharmSpreadType) {
        _uiState.update { state ->
            if (state.phase is CharmCastingDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun toggleAllowFaceDown(allow: Boolean) {
        _uiState.update { state ->
            if (state.phase is CharmCastingDrawPhase.ChoosingSpread) {
                state.copy(allowFaceDown = allow)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is CharmCastingDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is CharmCastingDrawPhase.ChoosingSpread) return
        activeCastJob?.cancel()

        _uiState.update {
            it.copy(
                phase = CharmCastingDrawPhase.CastingOrDrawing,
                availablePool = CharmSymbol.ALL_CHARMS,
                drawnCharms = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun handleInteractionTrigger(trigger: EntropyTrigger = EntropyTrigger()) {
        val state = _uiState.value
        if (state.phase !is CharmCastingDrawPhase.CastingOrDrawing) return
        if (state.selectedSpread.isSpatialCast) {
            castSpatial(trigger)
        } else {
            drawNextFromBag(trigger)
        }
    }

    fun castSpatial(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is CharmCastingDrawPhase.CastingOrDrawing) return
        if (!snapshotState.selectedSpread.isSpatialCast || snapshotState.isAnimatingReveal) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is CharmCastingDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val matOutcome = castCharmsUseCase.castOnMat(
                spread = state.selectedSpread,
                allowFaceDown = state.allowFaceDown,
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

            val evaluation = interpretCharmCastUseCase.evaluateMatCast(
                spread = state.selectedSpread,
                matOutcome = matOutcome,
                allowFaceDown = state.allowFaceDown
            )

            finalizeEvaluation(evaluation = evaluation, snapshot = seedOutcome.snapshot)
        }
    }

    fun drawNextFromBag(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is CharmCastingDrawPhase.CastingOrDrawing) return
        if (snapshotState.selectedSpread.isSpatialCast || snapshotState.isAnimatingReveal) return
        if (snapshotState.drawnCharms.size >= snapshotState.selectedSpread.symbolCount) return
        if (snapshotState.availablePool.isEmpty()) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is CharmCastingDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch
            val nextIndex = state.drawnCharms.size
            if (nextIndex >= state.selectedSpread.symbolCount) return@launch

            val slot = state.selectedSpread.slots.getOrNull(nextIndex) ?: return@launch
            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random

            val outcome = drawOracleSymbolUseCase(
                availableDeck = state.availablePool,
                slot = slot,
                drawOrder = nextIndex,
                allowReversals = state.allowFaceDown,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            val updatedDrawn = state.drawnCharms + outcome.drawnSymbol
            val isComplete = updatedDrawn.size == state.selectedSpread.symbolCount

            _uiState.update {
                it.copy(
                    availablePool = outcome.remainingPool,
                    drawnCharms = updatedDrawn,
                    isAnimatingReveal = isComplete && revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            if (isComplete) {
                if (revealTransitionDelayMs > 0L) {
                    delay(revealTransitionDelayMs)
                }
                val evaluation = interpretCharmCastUseCase.evaluateBagDraw(
                    spread = state.selectedSpread,
                    allowFaceDown = state.allowFaceDown,
                    drawnSymbols = updatedDrawn
                )
                finalizeEvaluation(evaluation = evaluation, snapshot = seedOutcome.snapshot)
            }
        }
    }

    private suspend fun finalizeEvaluation(
        evaluation: CharmCastEvaluation,
        snapshot: EntropySnapshot
    ) {
        val initialFocusId = evaluation.dominantCharms.firstOrNull()?.id
            ?: evaluation.reading.drawnSymbols.firstOrNull()?.symbol?.id

        _uiState.update {
            it.copy(
                phase = CharmCastingDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedCharmId = initialFocusId
                ),
                isAnimatingReveal = false,
                lastEntropySnapshot = snapshot
            )
        }

        launchLogRepository.insertLog(
            gameType = GameType.CHARM_CASTING,
            result = formatCharmLaunchLogResult(
                spread = evaluation.spread,
                charms = evaluation.reading.drawnSymbols.map { it.symbol to it.isReversed }
            )
        )
        val savedId = divinationReadingRepository.saveReading(
            reading = evaluation.reading,
            seedHex = snapshot.shortHashHex,
            questionText = _uiState.value.pendingQuestionText.trim()
        )
        _uiState.update { it.copy(activeReadingId = savedId) }
    }

    fun selectCharm(charm: CharmSymbol) {
        _uiState.update { state ->
            val current = state.phase
            if (current is CharmCastingDrawPhase.ReadingComplete) {
                state.copy(phase = current.copy(selectedCharmId = charm.id))
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeCastJob?.cancel()
        val spread = CharmSpreadType.fromId(entity.spreadId) ?: CharmSpreadType.SELF_CONCENTRIC
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
        if (records.isEmpty()) return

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

        val matType = spread.matType
        val hasSpatialCoords = matType != null && records.all { it.x != null && it.y != null }
        val evaluation = if (hasSpatialCoords) {
            val matConfig = castCharmsUseCase.configForMat(matType)
            val placed = records.mapIndexedNotNull { idx, rec ->
                val charm = CharmSymbol.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
                val x = rec.x ?: return@mapIndexedNotNull null
                val y = rec.y ?: return@mapIndexedNotNull null
                val r = hypot(x, y)
                CastObjectItem(
                    symbol = charm,
                    x = x,
                    y = y,
                    radius = r,
                    zone = castObjectsOnMatUseCase.classifyZone(r, matConfig),
                    angleDeg = rec.angleDeg ?: ((charm.order * 29 + idx * 41) % 360).toFloat(),
                    isFaceDown = rec.isReversed,
                    layerIndex = rec.layerIndex ?: idx
                )
            }
            if (placed.isEmpty()) return
            val analyzedOutcome = castObjectsOnMatUseCase.analyzePlacedItems(
                placedItems = placed,
                entropySnapshot = syntheticSnapshot,
                config = matConfig
            )
            interpretCharmCastUseCase.evaluateMatCast(
                spread = spread,
                matOutcome = analyzedOutcome,
                allowFaceDown = entity.allowReversals
            )
        } else {
            val targetSpread = if (spread.isSpatialCast) CharmSpreadType.BAG_THREE else spread
            val drawnSymbols = records.mapIndexedNotNull { idx, rec ->
                val charm = CharmSymbol.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
                val slot = targetSpread.slots.getOrNull(rec.slotIndex)
                    ?: targetSpread.slots.getOrNull(idx)
                    ?: return@mapIndexedNotNull null
                DrawnSymbol(
                    symbol = charm,
                    slot = slot,
                    isReversed = rec.isReversed,
                    drawOrder = idx,
                    entropySnapshot = syntheticSnapshot
                )
            }
            if (drawnSymbols.isEmpty()) return
            interpretCharmCastUseCase.evaluateBagDraw(
                spread = targetSpread,
                allowFaceDown = entity.allowReversals,
                drawnSymbols = drawnSymbols
            )
        }

        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                allowFaceDown = entity.allowReversals,
                phase = CharmCastingDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedCharmId = evaluation.dominantCharms.firstOrNull()?.id,
                    animateCast = false
                ),
                drawnCharms = emptyList(),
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
                phase = CharmCastingDrawPhase.ChoosingSpread,
                availablePool = CharmSymbol.ALL_CHARMS,
                drawnCharms = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
