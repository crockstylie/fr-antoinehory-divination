package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astrology.AstroDiceOutcome
import fr.antoinehory.divination.domain.divination.astrology.AstroProfileInput
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.InterpretAstrologyChartUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.astrology.AstroReadingCodec
import fr.antoinehory.divination.ui.divination.astrology.formatAstroLaunchLogResult
import fr.antoinehory.divination.ui.divination.astrology.toAstroProfileInput
import fr.antoinehory.divination.ui.screens.astrology.AstrologyDrawPhase
import fr.antoinehory.divination.ui.screens.astrology.AstrologyDrawUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneOffset
import javax.inject.Inject

/**
 * ViewModel orchestrating Astrology (Lot D5):
 * - Birth profile management (`UserProfileRepository`) & offline city autocomplete (`OfflineCityRepository`)
 * - Offline tropical charts (Natal, Transits, Synastry) & SHA-256 Astro-Dice
 * - Room persistence (`launch_logs` & `divination_readings`) + exact replay.
 */
@HiltViewModel
class AstrologyDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val userProfileRepository: UserProfileRepository,
    private val offlineCityRepository: OfflineCityRepository,
    private val interpretAstrologyChartUseCase: InterpretAstrologyChartUseCase,
    private val entropyCollector: EntropyCollector,
    private val dispatchers: AppDispatchers,
    private val revealTransitionDelayMs: Long,
    private val nowProvider: () -> Long
) : ViewModel() {

    @Inject
    constructor(
        launchLogRepository: LaunchLogRepository,
        divinationReadingRepository: DivinationReadingRepository,
        userProfileRepository: UserProfileRepository,
        offlineCityRepository: OfflineCityRepository,
        interpretAstrologyChartUseCase: InterpretAstrologyChartUseCase,
        entropyCollector: EntropyCollector,
        dispatchers: AppDispatchers
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        userProfileRepository = userProfileRepository,
        offlineCityRepository = offlineCityRepository,
        interpretAstrologyChartUseCase = interpretAstrologyChartUseCase,
        entropyCollector = entropyCollector,
        dispatchers = dispatchers,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        nowProvider = { System.currentTimeMillis() }
    )

    private val _uiState = MutableStateFlow(AstrologyDrawUiState())
    val uiState: StateFlow<AstrologyDrawUiState> = _uiState.asStateFlow()

    private var activeActionJob: Job? = null
    private var citySearchJob: Job? = null

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 340L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            userProfileRepository.getAllProfiles().collect { profiles ->
                _uiState.update { state ->
                    val primaryId = state.selectedPrimaryProfileId
                        ?.takeIf { id -> profiles.any { it.id == id } }
                        ?: profiles.firstOrNull { it.isPrimary }?.id
                        ?: profiles.firstOrNull()?.id
                    val secondaryId = state.selectedSecondaryProfileId
                        ?.takeIf { id -> profiles.any { it.id == id } }
                        ?: profiles.firstOrNull { it.id != primaryId }?.id
                        ?: primaryId
                    state.copy(
                        profiles = profiles,
                        selectedPrimaryProfileId = primaryId,
                        selectedSecondaryProfileId = secondaryId
                    )
                }
            }
        }

        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.ASTROLOGY, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectMode(mode: AstrologyMode) {
        _uiState.update { state ->
            if (state.phase is AstrologyDrawPhase.ChoosingMode) {
                state.copy(selectedMode = mode)
            } else {
                state
            }
        }
    }

    fun selectPrimaryProfile(profileId: Long) {
        _uiState.update { it.copy(selectedPrimaryProfileId = profileId) }
    }

    fun selectSecondaryProfile(profileId: Long) {
        _uiState.update { it.copy(selectedSecondaryProfileId = profileId) }
    }

    fun selectHouseSystem(system: HouseSystem) {
        _uiState.update { it.copy(houseSystem = system) }
    }

    fun toggleMinorAspects(enabled: Boolean) {
        _uiState.update { it.copy(includeMinorAspects = enabled) }
    }

    fun toggleSecondaryPoints(enabled: Boolean) {
        _uiState.update { it.copy(includeSecondaryPoints = enabled) }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is AstrologyDrawPhase.ChoosingMode) {
                state.copy(pendingQuestionText = question)
            } else {
                state
            }
        }
    }

    fun searchCities(query: String) {
        citySearchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(citySearchResults = emptyList()) }
            return
        }
        citySearchJob = viewModelScope.launch {
            val results = withContext(dispatchers.io) {
                offlineCityRepository.searchCities(query)
            }
            _uiState.update { it.copy(citySearchResults = results) }
        }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            val savedId = withContext(dispatchers.io) {
                userProfileRepository.saveProfile(profile)
            }
            _uiState.update { state ->
                if (state.selectedPrimaryProfileId == null || profile.isPrimary) {
                    state.copy(selectedPrimaryProfileId = savedId)
                } else {
                    state
                }
            }
        }
    }

    fun deleteProfile(id: Long) {
        viewModelScope.launch {
            withContext(dispatchers.io) {
                userProfileRepository.deleteProfile(id)
            }
        }
    }

    fun setPrimaryProfile(id: Long) {
        viewModelScope.launch {
            withContext(dispatchers.io) {
                userProfileRepository.setPrimaryProfile(id)
            }
            _uiState.update { it.copy(selectedPrimaryProfileId = id) }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is AstrologyDrawPhase.ChoosingMode) return

        if (state.selectedMode == AstrologyMode.ASTRO_DICE) {
            activeActionJob?.cancel()
            _uiState.update {
                it.copy(
                    phase = AstrologyDrawPhase.RollingAstroDice,
                    isAnimatingReveal = false,
                    lastEntropySnapshot = null,
                    activeReadingId = null
                )
            }
            return
        }

        val primary = state.selectedPrimaryProfile ?: return
        val secondary = if (state.selectedMode == AstrologyMode.SYNASTRY) {
            state.selectedSecondaryProfile
        } else {
            null
        }

        activeActionJob?.cancel()
        activeActionJob = viewModelScope.launch {
            val refMillis = nowProvider()
            val primaryInput = primary.toAstroProfileInput()
            val secondaryInput = secondary?.toAstroProfileInput()

            val result = withContext(dispatchers.default) {
                interpretAstrologyChartUseCase.calculateChart(
                    mode = state.selectedMode,
                    primaryProfile = primaryInput,
                    secondaryProfile = secondaryInput,
                    houseSystem = state.houseSystem,
                    includeMinorAspects = state.includeMinorAspects,
                    includeSecondaryPoints = state.includeSecondaryPoints,
                    referenceEpochMillis = refMillis
                )
            }

            val syntheticSnapshot = emptyOfflineSnapshot()
            val persistable = AstroReadingCodec.buildPersistableReading(
                result = result,
                primary = primaryInput,
                secondary = secondaryInput,
                houseSystem = state.houseSystem,
                includeMinorAspects = state.includeMinorAspects,
                includeSecondaryPoints = state.includeSecondaryPoints,
                referenceEpochMillis = refMillis,
                entropySnapshot = syntheticSnapshot
            )

            _uiState.update {
                it.copy(
                    phase = AstrologyDrawPhase.ChartComplete(result = result, animateReveal = true),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = null,
                    activeReadingId = null
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.ASTROLOGY,
                result = formatAstroLaunchLogResult(result)
            )
            val savedId = divinationReadingRepository.saveReading(
                reading = persistable,
                seedHex = "OFFLINE",
                questionText = state.pendingQuestionText.trim()
            )
            _uiState.update { it.copy(activeReadingId = savedId) }
        }
    }

    fun rollAstroDice(trigger: EntropyTrigger = EntropyTrigger()) {
        val state = _uiState.value
        if (state.phase !is AstrologyDrawPhase.RollingAstroDice || state.isAnimatingReveal) return

        activeActionJob = viewModelScope.launch {
            val current = _uiState.value
            if (current.phase !is AstrologyDrawPhase.RollingAstroDice || current.isAnimatingReveal) return@launch

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val refMillis = nowProvider()
            val primaryInput = current.selectedPrimaryProfile?.toAstroProfileInput()
                ?: fallbackMomentProfileInput(refMillis)

            _uiState.update {
                it.copy(
                    isAnimatingReveal = revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }
            if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

            val result = withContext(dispatchers.default) {
                interpretAstrologyChartUseCase.calculateChart(
                    mode = AstrologyMode.ASTRO_DICE,
                    primaryProfile = primaryInput,
                    secondaryProfile = null,
                    houseSystem = current.houseSystem,
                    includeMinorAspects = current.includeMinorAspects,
                    includeSecondaryPoints = current.includeSecondaryPoints,
                    referenceEpochMillis = refMillis,
                    seedOutcome = seedOutcome
                )
            }

            val persistable = AstroReadingCodec.buildPersistableReading(
                result = result,
                primary = primaryInput,
                secondary = null,
                houseSystem = current.houseSystem,
                includeMinorAspects = current.includeMinorAspects,
                includeSecondaryPoints = current.includeSecondaryPoints,
                referenceEpochMillis = refMillis,
                entropySnapshot = seedOutcome.snapshot
            )

            _uiState.update {
                it.copy(
                    phase = AstrologyDrawPhase.ChartComplete(result = result, animateReveal = true),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.ASTROLOGY,
                result = formatAstroLaunchLogResult(result)
            )
            val savedId = divinationReadingRepository.saveReading(
                reading = persistable,
                seedHex = seedOutcome.snapshot.shortHashHex,
                questionText = current.pendingQuestionText.trim()
            )
            _uiState.update { it.copy(activeReadingId = savedId) }
        }
    }

    fun openRecentReading(entity: DivinationReadingEntity) {
        activeActionJob?.cancel()
        val mode = AstrologyMode.fromId(entity.spreadId) ?: AstrologyMode.NATAL_CHART
        val firstRecord = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).firstOrNull() ?: return
        val payload = AstroReadingCodec.decodeZoneMeta(firstRecord.zone) ?: return

        activeActionJob = viewModelScope.launch {
            val calculated = withContext(dispatchers.default) {
                interpretAstrologyChartUseCase.calculateChart(
                    mode = mode,
                    primaryProfile = payload.primaryProfile,
                    secondaryProfile = payload.secondaryProfile,
                    houseSystem = payload.houseSystem,
                    includeMinorAspects = payload.includeMinorAspects,
                    includeSecondaryPoints = payload.includeSecondaryPoints,
                    referenceEpochMillis = payload.referenceEpochMillis
                )
            }

            val finalResult = if (mode == AstrologyMode.ASTRO_DICE &&
                payload.dicePlanet != null &&
                payload.diceSign != null &&
                payload.diceHouse != null
            ) {
                calculated.copy(
                    astroDiceOutcome = AstroDiceOutcome(
                        planet = payload.dicePlanet,
                        sign = payload.diceSign,
                        houseNumber = payload.diceHouse,
                        seedHex = entity.seedHex
                    ),
                    seedHex = entity.seedHex
                )
            } else {
                calculated
            }

            _uiState.update {
                it.copy(
                    selectedMode = mode,
                    houseSystem = payload.houseSystem,
                    includeMinorAspects = payload.includeMinorAspects,
                    includeSecondaryPoints = payload.includeSecondaryPoints,
                    phase = AstrologyDrawPhase.ChartComplete(result = finalResult, animateReveal = false),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = null,
                    pendingQuestionText = entity.questionText,
                    activeReadingId = entity.id
                )
            }
        }
    }

    fun loadReadingById(readingId: Long) {
        if (readingId <= 0L || _uiState.value.activeReadingId == readingId) return
        viewModelScope.launch {
            divinationReadingRepository.getReadingById(readingId)?.let(::openRecentReading)
        }
    }

    fun resetToModeSelection() {
        activeActionJob?.cancel()
        _uiState.update {
            it.copy(
                phase = AstrologyDrawPhase.ChoosingMode,
                isAnimatingReveal = false,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }

    private fun fallbackMomentProfileInput(epochMillis: Long): AstroProfileInput {
        val utc = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC)
        return AstroProfileInput(
            displayName = "Oraknium",
            year = utc.year,
            month = utc.monthValue,
            day = utc.dayOfMonth,
            hour = utc.hour,
            minute = utc.minute,
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "UTC",
            cityName = "Greenwich / UTC"
        )
    }

    private fun emptyOfflineSnapshot(): EntropySnapshot = EntropySnapshot(
        fullHashHex = "OFFLINE",
        shortHashHex = "OFFLINE",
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
        saltHex = "00000000",
        rollCounter = 0
    )
}
