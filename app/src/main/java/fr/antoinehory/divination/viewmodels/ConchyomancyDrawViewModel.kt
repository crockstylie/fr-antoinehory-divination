package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemRecord
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.domain.divination.conchyomancy.CastConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyEvaluation
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CowrieToken
import fr.antoinehory.divination.domain.divination.conchyomancy.InterpretConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZoneConfig
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.conchyomancy.formatConchyLaunchLogResult
import fr.antoinehory.divination.ui.screens.conchyomancy.ConchyomancyDrawPhase
import fr.antoinehory.divination.ui.screens.conchyomancy.ConchyomancyDrawUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.hypot
import kotlin.random.Random

/**
 * ViewModel orchestrating Conchyomancy (Obi 4-cowrie with optional 2nd confirmation throw,
 * 8-cowrie Cross, Merindinlogun 16-cowrie on *Ate* mat Simple or Double 256-path mode,
 * and 3-shell intuitive draw), Tap/Shake SHA-256 entropy, Room persistence, and spatial replay.
 */
@HiltViewModel
class ConchyomancyDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
    private val castConchyomancyUseCase: CastConchyomancyUseCase,
    private val drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
    private val interpretConchyomancyUseCase: InterpretConchyomancyUseCase,
    private val entropyCollector: EntropyCollector,
    private val revealTransitionDelayMs: Long,
    private val randomOverride: Random?
) : ViewModel() {

    internal constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase = CastObjectsOnMatUseCase(),
        castConchyomancyUseCase: CastConchyomancyUseCase = CastConchyomancyUseCase(castObjectsOnMatUseCase),
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase = DrawOracleSymbolUseCase(),
        interpretConchyomancyUseCase: InterpretConchyomancyUseCase = InterpretConchyomancyUseCase(),
        revealTransitionDelayMs: Long = 0L,
        random: Random? = null
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        castConchyomancyUseCase = castConchyomancyUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretConchyomancyUseCase = interpretConchyomancyUseCase,
        entropyCollector = FallbackEntropyCollector(),
        revealTransitionDelayMs = revealTransitionDelayMs,
        randomOverride = random
    )

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        castObjectsOnMatUseCase: CastObjectsOnMatUseCase,
        castConchyomancyUseCase: CastConchyomancyUseCase,
        drawOracleSymbolUseCase: DrawOracleSymbolUseCase,
        interpretConchyomancyUseCase: InterpretConchyomancyUseCase,
        entropyCollector: EntropyCollector
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        castObjectsOnMatUseCase = castObjectsOnMatUseCase,
        castConchyomancyUseCase = castConchyomancyUseCase,
        drawOracleSymbolUseCase = drawOracleSymbolUseCase,
        interpretConchyomancyUseCase = interpretConchyomancyUseCase,
        entropyCollector = entropyCollector,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        randomOverride = null
    )

    private val _uiState = MutableStateFlow(ConchyomancyDrawUiState())
    val uiState: StateFlow<ConchyomancyDrawUiState> = _uiState.asStateFlow()

    private var activeCastJob: Job? = null
    private var hasPersistedCurrentReading: Boolean = false

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 450L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.CONCHYOMANCY, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectSpread(spread: ConchyomancySpreadType) {
        _uiState.update { state ->
            if (state.phase is ConchyomancyDrawPhase.ChoosingSpread) {
                state.copy(selectedSpread = spread)
            } else {
                state
            }
        }
    }

    fun toggleDoubleOduMode(enabled: Boolean) {
        _uiState.update { state ->
            if (state.phase is ConchyomancyDrawPhase.ChoosingSpread) {
                state.copy(doubleOduMode = enabled)
            } else {
                state
            }
        }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is ConchyomancyDrawPhase.ChoosingSpread) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is ConchyomancyDrawPhase.ChoosingSpread) return
        activeCastJob?.cancel()
        hasPersistedCurrentReading = false

        _uiState.update {
            it.copy(
                phase = ConchyomancyDrawPhase.CastingOrDrawing,
                firstOduOutcome = null,
                firstOduPreview = null,
                availableShells = ShellSymbol.ALL_SHELLS,
                drawnShells = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                activeReadingId = null
            )
        }
    }

    fun handleInteractionTrigger(trigger: EntropyTrigger = EntropyTrigger()) {
        val state = _uiState.value
        when (val phase = state.phase) {
            is ConchyomancyDrawPhase.CastingOrDrawing -> {
                if (state.selectedSpread.isInstantCast) {
                    castCowries(trigger)
                } else {
                    drawNextShellFromShake(trigger)
                }
            }
            is ConchyomancyDrawPhase.ReadingComplete -> {
                if (phase.evaluation.obiNeedsConfirmation) {
                    castObiConfirmation(trigger)
                }
            }
            ConchyomancyDrawPhase.ChoosingSpread -> Unit
        }
    }

    fun castCowries(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is ConchyomancyDrawPhase.CastingOrDrawing) return
        if (!snapshotState.selectedSpread.isInstantCast || snapshotState.isAnimatingReveal) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is ConchyomancyDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random

            when (state.selectedSpread) {
                ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                    val outcome = castConchyomancyUseCase.castObiFour(
                        random = effectiveRandom,
                        entropySnapshot = seedOutcome.snapshot
                    )
                    _uiState.update {
                        it.copy(
                            isAnimatingReveal = revealTransitionDelayMs > 0L,
                            lastEntropySnapshot = seedOutcome.snapshot
                        )
                    }
                    if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

                    val evaluation = interpretConchyomancyUseCase.evaluateObi(outcome)
                    finalizeEvaluation(
                        evaluation = evaluation,
                        snapshot = seedOutcome.snapshot,
                        persistImmediately = !evaluation.obiNeedsConfirmation
                    )
                }

                ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                    val items = castConchyomancyUseCase.castCrossEight(effectiveRandom)
                    _uiState.update {
                        it.copy(
                            isAnimatingReveal = revealTransitionDelayMs > 0L,
                            lastEntropySnapshot = seedOutcome.snapshot
                        )
                    }
                    if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

                    val evaluation = interpretConchyomancyUseCase.evaluateCrossEight(
                        cowries = items,
                        entropySnapshot = seedOutcome.snapshot
                    )
                    finalizeEvaluation(
                        evaluation = evaluation,
                        snapshot = seedOutcome.snapshot,
                        persistImmediately = true
                    )
                }

                ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                    val outcome = castConchyomancyUseCase.castOduSixteenOnMat(
                        random = effectiveRandom,
                        entropySnapshot = seedOutcome.snapshot
                    )
                    val firstOutcome = state.firstOduOutcome
                    if (state.doubleOduMode && firstOutcome == null) {
                        val openCount = outcome.items.count { !it.isFaceDown }
                        _uiState.update {
                            it.copy(
                                firstOduOutcome = outcome,
                                firstOduPreview = OduSign.fromOpenCount(openCount),
                                lastEntropySnapshot = seedOutcome.snapshot
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isAnimatingReveal = revealTransitionDelayMs > 0L,
                                lastEntropySnapshot = seedOutcome.snapshot
                            )
                        }
                        if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

                        val evaluation = interpretConchyomancyUseCase.evaluateOduSixteen(
                            primaryOutcome = firstOutcome ?: outcome,
                            secondaryOutcome = if (firstOutcome != null) outcome else null
                        )
                        finalizeEvaluation(
                            evaluation = evaluation,
                            snapshot = seedOutcome.snapshot,
                            persistImmediately = true
                        )
                    }
                }

                ConchyomancySpreadType.CONCHY_SHELL_PICK -> Unit
            }
        }
    }

    fun castObiConfirmation(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        val currentPhase = snapshotState.phase as? ConchyomancyDrawPhase.ReadingComplete ?: return
        if (!currentPhase.evaluation.obiNeedsConfirmation || snapshotState.isAnimatingReveal) return
        val firstOutcome = currentPhase.evaluation.primaryMatOutcome ?: return

        activeCastJob = viewModelScope.launch {
            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val confirmOutcome = castConchyomancyUseCase.castObiFour(
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            _uiState.update {
                it.copy(
                    isAnimatingReveal = revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }
            if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

            val confirmedEvaluation = interpretConchyomancyUseCase.evaluateObi(
                firstOutcome = firstOutcome,
                confirmationOutcome = confirmOutcome
            )
            finalizeEvaluation(
                evaluation = confirmedEvaluation,
                snapshot = seedOutcome.snapshot,
                persistImmediately = true
            )
        }
    }

    fun pickSpecificShell(shell: ShellSymbol, trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is ConchyomancyDrawPhase.CastingOrDrawing) return
        if (snapshotState.selectedSpread != ConchyomancySpreadType.CONCHY_SHELL_PICK) return
        if (snapshotState.isAnimatingReveal) return
        if (snapshotState.drawnShells.size >= snapshotState.selectedSpread.symbolCount) return
        if (shell !in snapshotState.availableShells) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is ConchyomancyDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch
            val nextIndex = state.drawnShells.size
            if (nextIndex >= state.selectedSpread.symbolCount) return@launch
            if (shell !in state.availableShells) return@launch

            val slot = state.selectedSpread.slots.getOrNull(nextIndex) ?: return@launch
            val seedOutcome = entropyCollector.captureSeed(trigger)

            val drawn = DrawnSymbol(
                symbol = shell,
                slot = slot,
                isReversed = false,
                drawOrder = nextIndex,
                entropySnapshot = seedOutcome.snapshot
            )
            val updatedDrawn = state.drawnShells + drawn
            val remaining = state.availableShells.filterNot { it == shell }

            applyShellDrawUpdate(
                updatedDrawn = updatedDrawn,
                remaining = remaining,
                snapshot = seedOutcome.snapshot
            )
        }
    }

    fun drawNextShellFromShake(trigger: EntropyTrigger = EntropyTrigger()) {
        val snapshotState = _uiState.value
        if (snapshotState.phase !is ConchyomancyDrawPhase.CastingOrDrawing) return
        if (snapshotState.selectedSpread != ConchyomancySpreadType.CONCHY_SHELL_PICK) return
        if (snapshotState.isAnimatingReveal) return
        if (snapshotState.drawnShells.size >= snapshotState.selectedSpread.symbolCount) return
        if (snapshotState.availableShells.isEmpty()) return

        activeCastJob = viewModelScope.launch {
            val state = _uiState.value
            if (state.phase !is ConchyomancyDrawPhase.CastingOrDrawing || state.isAnimatingReveal) return@launch
            val nextIndex = state.drawnShells.size
            if (nextIndex >= state.selectedSpread.symbolCount) return@launch
            val slot = state.selectedSpread.slots.getOrNull(nextIndex) ?: return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val effectiveRandom = randomOverride ?: seedOutcome.random
            val outcome = drawOracleSymbolUseCase(
                availableDeck = state.availableShells,
                slot = slot,
                drawOrder = nextIndex,
                allowReversals = false,
                random = effectiveRandom,
                entropySnapshot = seedOutcome.snapshot
            )

            applyShellDrawUpdate(
                updatedDrawn = state.drawnShells + outcome.drawnSymbol,
                remaining = outcome.remainingPool,
                snapshot = seedOutcome.snapshot
            )
        }
    }

    private suspend fun applyShellDrawUpdate(
        updatedDrawn: List<DrawnSymbol<ShellSymbol>>,
        remaining: List<ShellSymbol>,
        snapshot: EntropySnapshot
    ) {
        val spread = ConchyomancySpreadType.CONCHY_SHELL_PICK
        val isComplete = updatedDrawn.size == spread.symbolCount

        _uiState.update {
            it.copy(
                availableShells = remaining,
                drawnShells = updatedDrawn,
                isAnimatingReveal = isComplete && revealTransitionDelayMs > 0L,
                lastEntropySnapshot = snapshot
            )
        }

        if (isComplete) {
            if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)
            val evaluation = interpretConchyomancyUseCase.evaluateShellPick(updatedDrawn)
            finalizeEvaluation(
                evaluation = evaluation,
                snapshot = snapshot,
                persistImmediately = true
            )
        }
    }

    private suspend fun finalizeEvaluation(
        evaluation: ConchyomancyEvaluation,
        snapshot: EntropySnapshot,
        persistImmediately: Boolean
    ) {
        val firstShellId = evaluation.reading.drawnSymbols.firstOrNull()?.symbol?.id
        _uiState.update {
            it.copy(
                phase = ConchyomancyDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedCowrieSlotIndex = 0,
                    selectedShellId = firstShellId,
                    viewingSecondaryMat = false
                ),
                isAnimatingReveal = false,
                lastEntropySnapshot = snapshot
            )
        }

        if (persistImmediately && !hasPersistedCurrentReading) {
            hasPersistedCurrentReading = true
            persistEvaluation(evaluation = evaluation, seedHex = snapshot.shortHashHex)
        }
    }

    fun commitPendingObiIfNeeded() {
        val currentPhase = _uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete ?: return
        val evaluation = currentPhase.evaluation
        if (!evaluation.obiNeedsConfirmation || hasPersistedCurrentReading) return

        hasPersistedCurrentReading = true
        val seedHex = _uiState.value.lastEntropySnapshot?.shortHashHex ?: "000000"
        viewModelScope.launch {
            withContext(NonCancellable) {
                persistEvaluation(evaluation = evaluation, seedHex = seedHex)
            }
        }
    }

    private suspend fun persistEvaluation(
        evaluation: ConchyomancyEvaluation,
        seedHex: String
    ) {
        launchLogRepository.insertLog(
            gameType = GameType.CONCHYOMANCY,
            result = formatConchyLaunchLogResult(evaluation)
        )
        val savedId = divinationReadingRepository.saveReading(
            reading = evaluation.reading,
            seedHex = seedHex,
            questionText = _uiState.value.pendingQuestionText.trim()
        )
        _uiState.update { it.copy(activeReadingId = savedId) }
    }

    fun selectCowrieSlot(slotIndex: Int) {
        _uiState.update { state ->
            val current = state.phase
            if (current is ConchyomancyDrawPhase.ReadingComplete) {
                state.copy(phase = current.copy(selectedCowrieSlotIndex = slotIndex))
            } else {
                state
            }
        }
    }

    fun selectShell(shell: ShellSymbol) {
        _uiState.update { state ->
            val current = state.phase
            if (current is ConchyomancyDrawPhase.ReadingComplete) {
                state.copy(phase = current.copy(selectedShellId = shell.id))
            } else {
                state
            }
        }
    }

    fun toggleViewingSecondaryMat(viewingSecondary: Boolean) {
        _uiState.update { state ->
            val current = state.phase
            if (current is ConchyomancyDrawPhase.ReadingComplete) {
                state.copy(
                    phase = current.copy(
                        viewingSecondaryMat = viewingSecondary,
                        selectedCowrieSlotIndex = 0
                    )
                )
            } else {
                state
            }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        commitPendingObiIfNeeded()
        activeCastJob?.cancel()

        val spread = ConchyomancySpreadType.fromId(entity.spreadId) ?: ConchyomancySpreadType.CONCHY_ODU_SIXTEEN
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

        val evaluation: ConchyomancyEvaluation = when (spread) {
            ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                val primaryOutcome = buildCowrieOutcome(
                    records = records.take(4),
                    snapshot = syntheticSnapshot,
                    config = CastConchyomancyUseCase.OBI_MAT_CONFIG
                ) ?: return
                val confirmRecords = records.drop(4).take(4)
                val confirmOutcome = if (confirmRecords.size == 4) {
                    buildCowrieOutcome(
                        records = confirmRecords,
                        snapshot = syntheticSnapshot,
                        config = CastConchyomancyUseCase.OBI_MAT_CONFIG
                    )
                } else {
                    null
                }
                interpretConchyomancyUseCase.evaluateObi(
                    firstOutcome = primaryOutcome,
                    confirmationOutcome = confirmOutcome
                )
            }

            ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                val items = records.take(8).mapIndexed { idx, rec ->
                    val token = CowrieToken.fromId(rec.symbolId)
                        ?: CowrieToken.EIGHT.getOrElse(idx) { CowrieToken.COWRIE_01 }
                    val x = rec.x ?: 0f
                    val y = rec.y ?: 0f
                    val r = hypot(x, y)
                    CastObjectItem(
                        symbol = token,
                        x = x,
                        y = y,
                        radius = r,
                        zone = castObjectsOnMatUseCase.classifyZone(r, CastConchyomancyUseCase.ATE_MAT_CONFIG),
                        angleDeg = rec.angleDeg ?: 0f,
                        isFaceDown = rec.isReversed,
                        layerIndex = rec.layerIndex ?: idx
                    )
                }
                if (items.isEmpty()) return
                interpretConchyomancyUseCase.evaluateCrossEight(
                    cowries = items,
                    entropySnapshot = syntheticSnapshot
                )
            }

            ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                val primaryOutcome = buildCowrieOutcome(
                    records = records.take(16),
                    snapshot = syntheticSnapshot,
                    config = CastConchyomancyUseCase.ATE_MAT_CONFIG
                ) ?: return
                val secondaryRecords = records.drop(16).take(16)
                val secondaryOutcome = if (secondaryRecords.size == 16) {
                    buildCowrieOutcome(
                        records = secondaryRecords,
                        snapshot = syntheticSnapshot,
                        config = CastConchyomancyUseCase.ATE_MAT_CONFIG
                    )
                } else {
                    null
                }
                interpretConchyomancyUseCase.evaluateOduSixteen(
                    primaryOutcome = primaryOutcome,
                    secondaryOutcome = secondaryOutcome
                )
            }

            ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                val shells = records.mapIndexedNotNull { idx, rec ->
                    val shell = ShellSymbol.fromId(rec.symbolId) ?: return@mapIndexedNotNull null
                    val slot = spread.slots.getOrNull(rec.slotIndex)
                        ?: spread.slots.getOrNull(idx)
                        ?: return@mapIndexedNotNull null
                    DrawnSymbol(
                        symbol = shell,
                        slot = slot,
                        isReversed = false,
                        drawOrder = idx,
                        entropySnapshot = syntheticSnapshot
                    )
                }
                if (shells.isEmpty()) return
                interpretConchyomancyUseCase.evaluateShellPick(shells)
            }
        }

        hasPersistedCurrentReading = true
        _uiState.update { state ->
            state.copy(
                selectedSpread = spread,
                doubleOduMode = evaluation.isDoubleOduMode,
                phase = ConchyomancyDrawPhase.ReadingComplete(
                    evaluation = evaluation,
                    selectedCowrieSlotIndex = 0,
                    selectedShellId = evaluation.reading.drawnSymbols.firstOrNull()?.symbol?.id,
                    viewingSecondaryMat = false,
                    animateCast = false
                ),
                firstOduOutcome = null,
                firstOduPreview = null,
                drawnShells = emptyList(),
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

    private fun buildCowrieOutcome(
        records: List<DrawnItemRecord>,
        snapshot: EntropySnapshot,
        config: MatZoneConfig
    ): CastMatOutcome<CowrieToken>? {
        val placed = records.mapIndexedNotNull { idx, rec ->
            val token = CowrieToken.fromId(rec.symbolId)
                ?: CowrieToken.ALL_SIXTEEN.getOrNull(idx)
                ?: return@mapIndexedNotNull null
            val x = rec.x ?: 0f
            val y = rec.y ?: 0f
            val r = hypot(x, y)
            CastObjectItem(
                symbol = token,
                x = x,
                y = y,
                radius = r,
                zone = castObjectsOnMatUseCase.classifyZone(r, config),
                angleDeg = rec.angleDeg ?: ((idx * 37) % 360).toFloat(),
                isFaceDown = rec.isReversed,
                layerIndex = rec.layerIndex ?: idx
            )
        }
        if (placed.isEmpty()) return null
        return castObjectsOnMatUseCase.analyzePlacedItems(
            placedItems = placed,
            entropySnapshot = snapshot,
            config = config
        )
    }

    fun resetToSpreadSelection() {
        commitPendingObiIfNeeded()
        activeCastJob?.cancel()
        hasPersistedCurrentReading = false
        _uiState.update { state ->
            state.copy(
                phase = ConchyomancyDrawPhase.ChoosingSpread,
                firstOduOutcome = null,
                firstOduPreview = null,
                availableShells = ShellSymbol.ALL_SHELLS,
                drawnShells = emptyList(),
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }
}
