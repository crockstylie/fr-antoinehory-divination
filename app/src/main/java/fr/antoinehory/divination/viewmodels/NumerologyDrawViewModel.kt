package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.InterpretNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyProfileInput
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.divination.numerology.PythagoreanTable
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.divination.numerology.buildPersistableNumerologyReading
import fr.antoinehory.divination.ui.divination.numerology.parseIsoDateParts
import fr.antoinehory.divination.ui.divination.numerology.toNumerologyProfileInput
import fr.antoinehory.divination.ui.screens.numerology.NumerologyDrawPhase
import fr.antoinehory.divination.ui.screens.numerology.NumerologyDrawUiState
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
 * ViewModel orchestrating Pythagorean Numerology (Lot D6):
 * - 4 consultation modes: Full Profile, Personal Weather, Two-Profile Compatibility, and Word Vibration
 * - Shared local Birth Profile integration (`UserProfileRepository`) & editable identity inputs
 * - Optional SHA-256 Guide Number draw via Tap/Shake entropy
 * - Room persistence (`launch_logs` & `divination_readings`) + deterministic replay.
 */
@HiltViewModel
class NumerologyDrawViewModel internal constructor(
    private val launchLogRepository: LaunchLogRepository,
    private val divinationReadingRepository: DivinationReadingRepository,
    private val userProfileRepository: UserProfileRepository,
    private val offlineCityRepository: OfflineCityRepository,
    private val interpretNumerologyProfileUseCase: InterpretNumerologyProfileUseCase,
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
        interpretNumerologyProfileUseCase: InterpretNumerologyProfileUseCase,
        entropyCollector: EntropyCollector,
        dispatchers: AppDispatchers
    ) : this(
        launchLogRepository = launchLogRepository,
        divinationReadingRepository = divinationReadingRepository,
        userProfileRepository = userProfileRepository,
        offlineCityRepository = offlineCityRepository,
        interpretNumerologyProfileUseCase = interpretNumerologyProfileUseCase,
        entropyCollector = entropyCollector,
        dispatchers = dispatchers,
        revealTransitionDelayMs = REVEAL_TRANSITION_DELAY_MS,
        nowProvider = { System.currentTimeMillis() }
    )

    private val _uiState = MutableStateFlow(NumerologyDrawUiState())
    val uiState: StateFlow<NumerologyDrawUiState> = _uiState.asStateFlow()

    private var activeActionJob: Job? = null
    private var citySearchJob: Job? = null
    private var hasHydratedPrimary = false
    private var hasHydratedSecondary = false

    companion object {
        internal const val REVEAL_TRANSITION_DELAY_MS = 340L
        private const val MAX_RECENT_ITEMS = 8
    }

    init {
        viewModelScope.launch {
            userProfileRepository.getAllProfiles().collect { profiles ->
                _uiState.update { state ->
                    val primary = state.selectedPrimaryProfileId
                        ?.let { id -> profiles.firstOrNull { it.id == id } }
                        ?: profiles.firstOrNull { it.isPrimary }
                        ?: profiles.firstOrNull()
                    val secondary = state.selectedSecondaryProfileId
                        ?.let { id -> profiles.firstOrNull { it.id == id } }
                        ?: profiles.firstOrNull { it.id != primary?.id }
                        ?: primary

                    var nextState = state.copy(
                        profiles = profiles,
                        selectedPrimaryProfileId = primary?.id,
                        selectedSecondaryProfileId = secondary?.id
                    )

                    if (!hasHydratedPrimary && primary != null &&
                        state.firstNamesA.isBlank() && state.birthLastNameA.isBlank()
                    ) {
                        hasHydratedPrimary = true
                        nextState = applyProfileToA(nextState, primary)
                    }
                    if (!hasHydratedSecondary && secondary != null && secondary.id != primary?.id &&
                        state.firstNamesB.isBlank() && state.birthLastNameB.isBlank()
                    ) {
                        hasHydratedSecondary = true
                        nextState = applyProfileToB(nextState, secondary)
                    }
                    nextState
                }
            }
        }

        viewModelScope.launch {
            divinationReadingRepository.getRecentReadings(DivinationSystem.NUMEROLOGY, MAX_RECENT_ITEMS)
                .collect { readings ->
                    _uiState.update { it.copy(recentReadings = readings) }
                }
        }
    }

    fun selectMode(mode: NumerologyMode) {
        _uiState.update { state ->
            if (state.phase is NumerologyDrawPhase.ChoosingMode) {
                state.copy(selectedMode = mode, validationErrorRes = null)
            } else {
                state
            }
        }
    }

    fun updateFirstNamesA(value: String) {
        hasHydratedPrimary = true
        _uiState.update { it.copy(firstNamesA = value, validationErrorRes = null) }
    }

    fun updateUsualNameA(value: String) {
        hasHydratedPrimary = true
        _uiState.update { it.copy(usualNameA = value, validationErrorRes = null) }
    }

    fun updateBirthLastNameA(value: String) {
        hasHydratedPrimary = true
        _uiState.update { it.copy(birthLastNameA = value, validationErrorRes = null) }
    }

    fun updateBirthDateIsoA(value: String) {
        hasHydratedPrimary = true
        _uiState.update { it.copy(birthDateIsoA = value, validationErrorRes = null) }
    }

    fun updateFirstNamesB(value: String) {
        hasHydratedSecondary = true
        _uiState.update { it.copy(firstNamesB = value, validationErrorRes = null) }
    }

    fun updateUsualNameB(value: String) {
        hasHydratedSecondary = true
        _uiState.update { it.copy(usualNameB = value, validationErrorRes = null) }
    }

    fun updateBirthLastNameB(value: String) {
        hasHydratedSecondary = true
        _uiState.update { it.copy(birthLastNameB = value, validationErrorRes = null) }
    }

    fun updateBirthDateIsoB(value: String) {
        hasHydratedSecondary = true
        _uiState.update { it.copy(birthDateIsoB = value, validationErrorRes = null) }
    }

    fun loadProfileA(profile: UserProfileEntity) {
        hasHydratedPrimary = true
        _uiState.update { state ->
            applyProfileToA(state, profile).copy(
                selectedPrimaryProfileId = profile.id,
                validationErrorRes = null
            )
        }
    }

    fun loadProfileB(profile: UserProfileEntity) {
        hasHydratedSecondary = true
        _uiState.update { state ->
            applyProfileToB(state, profile).copy(
                selectedSecondaryProfileId = profile.id,
                validationErrorRes = null
            )
        }
    }

    fun updateWordInput(value: String) {
        _uiState.update { it.copy(wordInput = value, validationErrorRes = null) }
    }

    fun toggleGuideNumber(enabled: Boolean) {
        _uiState.update { it.copy(useGuideNumber = enabled) }
    }

    fun toggleYAsVowel(enabled: Boolean) {
        _uiState.update { it.copy(yAsVowel = enabled) }
    }

    fun toggleReduceMastersInCycles(enabled: Boolean) {
        _uiState.update { it.copy(reduceMastersInCycles = enabled) }
    }

    fun updatePendingQuestion(question: String) {
        _uiState.update { state ->
            if (state.phase is NumerologyDrawPhase.ChoosingMode) {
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
            val savedProfile = profile.copy(id = savedId)
            _uiState.update { state ->
                if (state.selectedPrimaryProfileId == null || profile.isPrimary) {
                    hasHydratedPrimary = true
                    applyProfileToA(state, savedProfile).copy(
                        selectedPrimaryProfileId = savedId,
                        validationErrorRes = null
                    )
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
            _uiState.update { state ->
                val target = state.profiles.firstOrNull { it.id == id }
                val updated = if (target != null) applyProfileToA(state, target) else state
                updated.copy(selectedPrimaryProfileId = id, validationErrorRes = null)
            }
        }
    }

    fun startConsultation() {
        val state = _uiState.value
        if (state.phase !is NumerologyDrawPhase.ChoosingMode) return

        when (state.selectedMode) {
            NumerologyMode.WORD_VIBRATION -> {
                if (PythagoreanTable.normalizeLetters(state.wordInput).isEmpty()) {
                    _uiState.update { it.copy(validationErrorRes = R.string.num_validation_error_word) }
                    return
                }
                if (state.useGuideNumber) {
                    activeActionJob?.cancel()
                    _uiState.update {
                        it.copy(
                            validationErrorRes = null,
                            phase = NumerologyDrawPhase.DrawingGuideNumber,
                            isAnimatingReveal = false,
                            lastEntropySnapshot = null,
                            activeReadingId = null
                        )
                    }
                    return
                }
                computeAndPersist(
                    mode = NumerologyMode.WORD_VIBRATION,
                    primaryInput = null,
                    secondaryInput = null,
                    wordInput = state.wordInput.trim(),
                    guideNumber = null,
                    yAsVowel = state.yAsVowel,
                    reduceMastersInCycles = state.reduceMastersInCycles,
                    entropySnapshot = null
                )
            }

            NumerologyMode.FULL_PROFILE,
            NumerologyMode.PERSONAL_WEATHER -> {
                val primaryInput = buildProfileInput(
                    firstNames = state.firstNamesA,
                    usualName = state.usualNameA,
                    birthLastName = state.birthLastNameA,
                    birthDateIso = state.birthDateIsoA
                )
                if (primaryInput == null) {
                    _uiState.update { it.copy(validationErrorRes = R.string.num_validation_error_identity) }
                    return
                }
                computeAndPersist(
                    mode = state.selectedMode,
                    primaryInput = primaryInput,
                    secondaryInput = null,
                    wordInput = "",
                    guideNumber = null,
                    yAsVowel = state.yAsVowel,
                    reduceMastersInCycles = state.reduceMastersInCycles,
                    entropySnapshot = null
                )
            }

            NumerologyMode.COMPATIBILITY -> {
                val primaryInput = buildProfileInput(
                    firstNames = state.firstNamesA,
                    usualName = state.usualNameA,
                    birthLastName = state.birthLastNameA,
                    birthDateIso = state.birthDateIsoA
                )
                val secondaryInput = buildProfileInput(
                    firstNames = state.firstNamesB,
                    usualName = state.usualNameB,
                    birthLastName = state.birthLastNameB,
                    birthDateIso = state.birthDateIsoB
                )
                if (primaryInput == null || secondaryInput == null) {
                    _uiState.update { it.copy(validationErrorRes = R.string.num_validation_error_identity) }
                    return
                }
                computeAndPersist(
                    mode = NumerologyMode.COMPATIBILITY,
                    primaryInput = primaryInput,
                    secondaryInput = secondaryInput,
                    wordInput = "",
                    guideNumber = null,
                    yAsVowel = state.yAsVowel,
                    reduceMastersInCycles = state.reduceMastersInCycles,
                    entropySnapshot = null
                )
            }
        }
    }

    fun drawGuideNumber(trigger: EntropyTrigger = EntropyTrigger()) {
        val state = _uiState.value
        if (state.phase !is NumerologyDrawPhase.DrawingGuideNumber || state.isAnimatingReveal) return

        activeActionJob = viewModelScope.launch {
            val current = _uiState.value
            if (current.phase !is NumerologyDrawPhase.DrawingGuideNumber || current.isAnimatingReveal) {
                return@launch
            }

            val seedOutcome = entropyCollector.captureSeed(trigger)
            val allNumbers = NumerologyNumber.entries
            val pickedIndex = seedOutcome.random.nextInt(allNumbers.size)
            val guideNumber = allNumbers[pickedIndex]

            _uiState.update {
                it.copy(
                    isAnimatingReveal = revealTransitionDelayMs > 0L,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }
            if (revealTransitionDelayMs > 0L) delay(revealTransitionDelayMs)

            val refDate = Instant.ofEpochMilli(nowProvider()).atOffset(ZoneOffset.UTC).toLocalDate()
            val result = withContext(dispatchers.default) {
                interpretNumerologyProfileUseCase(
                    mode = NumerologyMode.WORD_VIBRATION,
                    wordInput = current.wordInput.trim(),
                    guideNumber = guideNumber,
                    referenceYear = refDate.year,
                    referenceMonth = refDate.monthValue,
                    referenceDay = refDate.dayOfMonth,
                    yAsVowel = current.yAsVowel,
                    reduceMastersInCycles = current.reduceMastersInCycles
                )
            }

            val persistable = buildPersistableNumerologyReading(
                result = result,
                entropySnapshot = seedOutcome.snapshot
            )

            _uiState.update {
                it.copy(
                    phase = NumerologyDrawPhase.ResultComplete(result = result, animateReveal = true),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = seedOutcome.snapshot
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.NUMEROLOGY,
                result = NumerologyReadingCodec.formatLaunchLogResult(result)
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
        val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
        val payload = NumerologyReadingCodec.decodeRecords(records) ?: return

        activeActionJob = viewModelScope.launch {
            val result = withContext(dispatchers.default) {
                interpretNumerologyProfileUseCase(
                    mode = payload.mode,
                    primaryInput = payload.primaryInput,
                    secondaryInput = payload.secondaryInput,
                    wordInput = payload.wordInput,
                    guideNumber = payload.guideNumber,
                    referenceYear = payload.referenceYear,
                    referenceMonth = payload.referenceMonth,
                    referenceDay = payload.referenceDay,
                    yAsVowel = payload.yAsVowel,
                    reduceMastersInCycles = payload.reduceMastersInCycles
                )
            }

            _uiState.update { state ->
                var nextState = state.copy(
                    selectedMode = payload.mode,
                    yAsVowel = payload.yAsVowel,
                    reduceMastersInCycles = payload.reduceMastersInCycles,
                    wordInput = payload.wordInput.ifBlank { state.wordInput },
                    useGuideNumber = payload.guideNumber != null,
                    validationErrorRes = null,
                    phase = NumerologyDrawPhase.ResultComplete(result = result, animateReveal = false),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = null,
                    pendingQuestionText = entity.questionText,
                    activeReadingId = entity.id
                )
                payload.primaryInput?.let { p ->
                    nextState = nextState.copy(
                        firstNamesA = p.firstNames,
                        usualNameA = p.usualFirstName,
                        birthLastNameA = p.birthLastName,
                        birthDateIsoA = formatIsoDate(p.birthYear, p.birthMonth, p.birthDay)
                    )
                }
                payload.secondaryInput?.let { s ->
                    nextState = nextState.copy(
                        firstNamesB = s.firstNames,
                        usualNameB = s.usualFirstName,
                        birthLastNameB = s.birthLastName,
                        birthDateIsoB = formatIsoDate(s.birthYear, s.birthMonth, s.birthDay)
                    )
                }
                nextState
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
                phase = NumerologyDrawPhase.ChoosingMode,
                isAnimatingReveal = false,
                validationErrorRes = null,
                lastEntropySnapshot = null,
                pendingQuestionText = "",
                activeReadingId = null
            )
        }
    }

    private fun computeAndPersist(
        mode: NumerologyMode,
        primaryInput: NumerologyProfileInput?,
        secondaryInput: NumerologyProfileInput?,
        wordInput: String,
        guideNumber: NumerologyNumber?,
        yAsVowel: Boolean,
        reduceMastersInCycles: Boolean,
        entropySnapshot: EntropySnapshot?
    ) {
        activeActionJob?.cancel()
        activeActionJob = viewModelScope.launch {
            val refDate = Instant.ofEpochMilli(nowProvider()).atOffset(ZoneOffset.UTC).toLocalDate()
            val result = withContext(dispatchers.default) {
                interpretNumerologyProfileUseCase(
                    mode = mode,
                    primaryInput = primaryInput,
                    secondaryInput = secondaryInput,
                    wordInput = wordInput,
                    guideNumber = guideNumber,
                    referenceYear = refDate.year,
                    referenceMonth = refDate.monthValue,
                    referenceDay = refDate.dayOfMonth,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles
                )
            }

            val persistable = buildPersistableNumerologyReading(
                result = result,
                entropySnapshot = entropySnapshot ?: emptyOfflineSnapshot()
            )

            _uiState.update {
                it.copy(
                    validationErrorRes = null,
                    phase = NumerologyDrawPhase.ResultComplete(result = result, animateReveal = true),
                    isAnimatingReveal = false,
                    lastEntropySnapshot = entropySnapshot,
                    activeReadingId = null
                )
            }

            launchLogRepository.insertLog(
                gameType = GameType.NUMEROLOGY,
                result = NumerologyReadingCodec.formatLaunchLogResult(result)
            )
            val savedId = divinationReadingRepository.saveReading(
                reading = persistable,
                seedHex = entropySnapshot?.shortHashHex ?: "OFFLINE",
                questionText = _uiState.value.pendingQuestionText.trim()
            )
            _uiState.update { it.copy(activeReadingId = savedId) }
        }
    }

    private fun buildProfileInput(
        firstNames: String,
        usualName: String,
        birthLastName: String,
        birthDateIso: String
    ): NumerologyProfileInput? {
        val dateParts = parseIsoDateParts(birthDateIso) ?: return null
        val normalizedLetters = PythagoreanTable.normalizeLetters("$firstNames $birthLastName")
        if (normalizedLetters.isEmpty()) return null
        val cleanFirst = firstNames.trim()
        val cleanUsual = usualName.trim()
        val cleanLast = birthLastName.trim()
        val display = buildString {
            append(cleanUsual.ifBlank { cleanFirst.split(Regex("\\s+")).firstOrNull().orEmpty() })
            if (cleanLast.isNotBlank()) {
                if (isNotEmpty()) append(' ')
                append(cleanLast)
            }
        }.ifBlank { cleanFirst }

        return NumerologyProfileInput(
            displayName = display,
            firstNames = cleanFirst,
            usualFirstName = cleanUsual,
            birthLastName = cleanLast,
            birthYear = dateParts.first,
            birthMonth = dateParts.second,
            birthDay = dateParts.third
        )
    }

    private fun applyProfileToA(
        state: NumerologyDrawUiState,
        profile: UserProfileEntity
    ): NumerologyDrawUiState {
        val input = profile.toNumerologyProfileInput()
        return state.copy(
            firstNamesA = input.firstNames,
            usualNameA = input.usualFirstName,
            birthLastNameA = input.birthLastName,
            birthDateIsoA = formatIsoDate(input.birthYear, input.birthMonth, input.birthDay)
        )
    }

    private fun applyProfileToB(
        state: NumerologyDrawUiState,
        profile: UserProfileEntity
    ): NumerologyDrawUiState {
        val input = profile.toNumerologyProfileInput()
        return state.copy(
            firstNamesB = input.firstNames,
            usualNameB = input.usualFirstName,
            birthLastNameB = input.birthLastName,
            birthDateIsoB = formatIsoDate(input.birthYear, input.birthMonth, input.birthDay)
        )
    }

    private fun formatIsoDate(year: Int, month: Int, day: Int): String =
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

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
