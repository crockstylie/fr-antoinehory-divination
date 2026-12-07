package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astrology.CityGazetteerParser
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.CalculateNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.InterpretNumerologyProfileUseCase
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.numerology.NumerologyDrawPhase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class NumerologyDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeUserProfileRepository(
        initialProfiles: List<UserProfileEntity> = emptyList()
    ) : UserProfileRepository {
        private val state = MutableStateFlow(initialProfiles)
        private var nextId = (initialProfiles.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun getAllProfiles(): Flow<List<UserProfileEntity>> = state.asStateFlow()

        override suspend fun getProfileById(id: Long): UserProfileEntity? =
            state.value.firstOrNull { it.id == id }

        override suspend fun saveProfile(profile: UserProfileEntity): Long {
            val assignedId = if (profile.id == 0L) nextId++ else profile.id
            val toSave = profile.copy(id = assignedId)
            state.update { existing ->
                val cleared = if (toSave.isPrimary) existing.map { it.copy(isPrimary = false) } else existing
                (cleared.filterNot { it.id == assignedId } + toSave)
                    .sortedWith(compareByDescending<UserProfileEntity> { it.isPrimary }.thenBy { it.displayName })
            }
            return assignedId
        }

        override suspend fun deleteProfile(id: Long) {
            state.update { list -> list.filterNot { it.id == id } }
        }

        override suspend fun setPrimaryProfile(id: Long) {
            state.update { list -> list.map { it.copy(isPrimary = it.id == id) } }
        }

        override suspend fun deleteAllProfiles() {
            state.value = emptyList()
        }
    }

    private class FakeOfflineCityRepository : OfflineCityRepository {
        private val cities = listOf(OfflineCity("Paris", "FR", 48.8566, 2.3522, "Europe/Paris"))
        override suspend fun searchCities(query: String, limit: Int): List<OfflineCity> =
            CityGazetteerParser.search(cities, query, limit)

        override suspend fun getAllCities(): List<OfflineCity> = cities
    }

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        profileRepo: FakeUserProfileRepository = FakeUserProfileRepository(),
        fixedNowMillis: Long = Instant.parse("2026-05-01T12:00:00Z").toEpochMilli()
    ): NumerologyDrawViewModel {
        val dispatcher = mainDispatcherRule.testDispatcher
        return NumerologyDrawViewModel(
            launchLogRepository = launchRepo,
            divinationReadingRepository = readingRepo,
            userProfileRepository = profileRepo,
            offlineCityRepository = FakeOfflineCityRepository(),
            interpretNumerologyProfileUseCase = InterpretNumerologyProfileUseCase(CalculateNumerologyProfileUseCase()),
            entropyCollector = FallbackEntropyCollector(),
            dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher),
            revealTransitionDelayMs = 0L,
            nowProvider = { fixedNowMillis }
        )
    }

    @Test
    fun profileHydrationAndValidationErrors_workAcrossIdentityAndWordModes() = runTest {
        val alice = UserProfileEntity(
            id = 1L,
            displayName = "Alice",
            fullBirthName = "Alice Marie Lovelace",
            birthDateIso = "1992-07-18",
            birthTimeIso = null,
            cityName = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            isPrimary = true
        )
        val vm = createViewModel(profileRepo = FakeUserProfileRepository(listOf(alice)))

        // Auto-hydrated from primary profile
        assertEquals("Alice Marie", vm.uiState.value.firstNamesA)
        assertEquals("Alice", vm.uiState.value.usualNameA)
        assertEquals("Lovelace", vm.uiState.value.birthLastNameA)
        assertEquals("1992-07-18", vm.uiState.value.birthDateIsoA)

        // Blank identity triggers validation error
        vm.updateFirstNamesA("")
        vm.updateBirthLastNameA("")
        vm.startConsultation()
        assertEquals(R.string.num_validation_error_identity, vm.uiState.value.validationErrorRes)
        assertEquals(NumerologyDrawPhase.ChoosingMode, vm.uiState.value.phase)

        // Word mode with blank word triggers word validation error
        vm.selectMode(NumerologyMode.WORD_VIBRATION)
        vm.updateWordInput("   ")
        vm.startConsultation()
        assertEquals(R.string.num_validation_error_word, vm.uiState.value.validationErrorRes)
    }

    @Test
    fun fullProfileWeatherAndCompatibility_calculatePersistAndReplay() = runTest {
        val alice = UserProfileEntity(
            id = 1L,
            displayName = "Alice",
            fullBirthName = "Alice Lovelace",
            birthDateIso = "1992-07-18",
            cityName = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            isPrimary = true
        )
        val bob = UserProfileEntity(
            id = 2L,
            displayName = "Bob",
            fullBirthName = "Robert Martin",
            birthDateIso = "1990-11-04",
            cityName = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            isPrimary = false
        )
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(
            launchRepo = launchRepo,
            readingRepo = readingRepo,
            profileRepo = FakeUserProfileRepository(listOf(alice, bob))
        )

        // 1) FULL_PROFILE
        vm.selectMode(NumerologyMode.FULL_PROFILE)
        vm.startConsultation()
        val fullPhase = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        assertEquals(NumerologyMode.FULL_PROFILE, fullPhase.result.mode)
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.NUMEROLOGY, launchRepo.currentLogs.first().gameType)
        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(DivinationSystem.NUMEROLOGY.name, readingRepo.currentReadings.first().systemType)

        val savedFull = readingRepo.currentReadings.first()

        // 2) PERSONAL_WEATHER
        vm.resetToModeSelection()
        vm.selectMode(NumerologyMode.PERSONAL_WEATHER)
        vm.startConsultation()
        val weatherPhase = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        assertEquals(NumerologyMode.PERSONAL_WEATHER, weatherPhase.result.mode)

        // 3) COMPATIBILITY
        vm.resetToModeSelection()
        vm.selectMode(NumerologyMode.COMPATIBILITY)
        vm.loadProfileB(bob)
        vm.startConsultation()
        val compatPhase = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        val compat = requireNotNull(compatPhase.result.compatibility)
        assertTrue(compat.harmonyScorePercent in 50..98)

        // 4) Replay saved FULL_PROFILE
        vm.resetToModeSelection()
        vm.openRecentReading(savedFull)
        val replayed = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        assertFalse(replayed.animateReveal)
        assertEquals(
            fullPhase.result.primaryProfile?.lifePath?.number,
            replayed.result.primaryProfile?.lifePath?.number
        )
    }

    @Test
    fun wordVibration_directAndWithSha256GuideNumber_persistAndReplay() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo = launchRepo, readingRepo = readingRepo)

        // Direct word vibration without Guide Number
        vm.selectMode(NumerologyMode.WORD_VIBRATION)
        vm.updateWordInput("Oraknium")
        vm.toggleGuideNumber(false)
        vm.startConsultation()
        val directPhase = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        assertNull(directPhase.result.wordVibration?.guideNumber)

        // Word vibration with SHA-256 Guide Number draw
        vm.resetToModeSelection()
        vm.selectMode(NumerologyMode.WORD_VIBRATION)
        vm.updateWordInput("Aurelia")
        vm.toggleGuideNumber(true)
        vm.startConsultation()
        assertEquals(NumerologyDrawPhase.DrawingGuideNumber, vm.uiState.value.phase)

        vm.drawGuideNumber(EntropyTrigger(touchX = 180f, touchY = 400f, triggeredByShake = true))
        val guidedPhase = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        val guideNum = requireNotNull(guidedPhase.result.wordVibration?.guideNumber)
        assertNotNull(vm.uiState.value.lastEntropySnapshot)

        val latestLog = launchRepo.currentLogs.first()
        val parsed = NumerologyReadingCodec.parseLaunchLogResult(latestLog.result)
        assertEquals(NumerologyMode.WORD_VIBRATION, parsed.mode)
        assertEquals(guideNum.value, parsed.secondaryNumberValue)

        val savedGuided = readingRepo.currentReadings.first()
        vm.resetToModeSelection()
        vm.openRecentReading(savedGuided)
        val replayed = requireNotNull(vm.uiState.value.phase as? NumerologyDrawPhase.ResultComplete)
        assertFalse(replayed.animateReveal)
        assertEquals(guideNum, replayed.result.wordVibration?.guideNumber)
        assertEquals("Aurelia", replayed.result.wordVibration?.rawText)
    }
}
