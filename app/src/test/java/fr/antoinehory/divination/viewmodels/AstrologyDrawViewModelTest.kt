package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CalculateHousesUseCase
import fr.antoinehory.divination.domain.divination.astrology.CityGazetteerParser
import fr.antoinehory.divination.domain.divination.astrology.ComputeAspectsUseCase
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.InterpretAstrologyChartUseCase
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.divination.astrology.parseAstroLaunchLogResult
import fr.antoinehory.divination.ui.screens.astrology.AstrologyDrawPhase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.util.Date

class AstrologyDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeUserProfileRepository(
        initialProfiles: List<UserProfileEntity> = emptyList()
    ) : UserProfileRepository {
        private val state = MutableStateFlow(initialProfiles)
        private var nextId = (initialProfiles.maxOfOrNull { it.id } ?: 0L) + 1L

        val currentProfiles: List<UserProfileEntity>
            get() = state.value

        override fun getAllProfiles(): Flow<List<UserProfileEntity>> = state.asStateFlow()

        override suspend fun getProfileById(id: Long): UserProfileEntity? =
            state.value.firstOrNull { it.id == id }

        override suspend fun saveProfile(profile: UserProfileEntity): Long {
            val assignedId = if (profile.id == 0L) nextId++ else profile.id
            val toSave = profile.copy(id = assignedId)
            state.update { existing ->
                val cleared = if (toSave.isPrimary) existing.map { it.copy(isPrimary = false) } else existing
                val filtered = cleared.filterNot { it.id == assignedId }
                (filtered + toSave).sortedWith(
                    compareByDescending<UserProfileEntity> { it.isPrimary }.thenBy { it.displayName }
                )
            }
            return assignedId
        }

        override suspend fun deleteProfile(id: Long) {
            state.update { list -> list.filterNot { it.id == id } }
        }

        override suspend fun setPrimaryProfile(id: Long) {
            state.update { list ->
                list.map { it.copy(isPrimary = it.id == id) }
                    .sortedWith(compareByDescending<UserProfileEntity> { it.isPrimary }.thenBy { it.displayName })
            }
        }

        override suspend fun deleteAllProfiles() {
            state.value = emptyList()
        }
    }

    private class FakeOfflineCityRepository(
        private val cities: List<OfflineCity>
    ) : OfflineCityRepository {
        override suspend fun searchCities(query: String, limit: Int): List<OfflineCity> =
            CityGazetteerParser.search(cities, query, limit)

        override suspend fun getAllCities(): List<OfflineCity> = cities
    }

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        profileRepo: FakeUserProfileRepository = FakeUserProfileRepository(),
        cityRepo: FakeOfflineCityRepository = FakeOfflineCityRepository(
            listOf(
                OfflineCity("Paris", "FR", 48.8566, 2.3522, "Europe/Paris"),
                OfflineCity("Lyon", "FR", 45.7640, 4.8357, "Europe/Paris"),
                OfflineCity("Tokyo", "JP", 35.6762, 139.6503, "Asia/Tokyo")
            )
        ),
        fixedNowMillis: Long = Instant.parse("2026-05-01T12:00:00Z").toEpochMilli()
    ): AstrologyDrawViewModel {
        val dispatcher = mainDispatcherRule.testDispatcher
        return AstrologyDrawViewModel(
            launchLogRepository = launchRepo,
            divinationReadingRepository = readingRepo,
            userProfileRepository = profileRepo,
            offlineCityRepository = cityRepo,
            interpretAstrologyChartUseCase = InterpretAstrologyChartUseCase(
                calculateHousesUseCase = CalculateHousesUseCase(),
                computeAspectsUseCase = ComputeAspectsUseCase()
            ),
            entropyCollector = FallbackEntropyCollector(),
            dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher),
            revealTransitionDelayMs = 0L,
            nowProvider = { fixedNowMillis }
        )
    }

    @Test
    fun profileCrudAndCitySearch_updateStateAndPrimarySelection() = runTest {
        val profileRepo = FakeUserProfileRepository()
        val vm = createViewModel(profileRepo = profileRepo)

        vm.searchCities("Par")
        assertEquals(listOf("Paris"), vm.uiState.value.citySearchResults.map { it.name })
        vm.searchCities("")
        assertTrue(vm.uiState.value.citySearchResults.isEmpty())

        val alice = UserProfileEntity(
            displayName = "Alice",
            fullBirthName = "Alice Lumiere",
            birthDateIso = "1992-07-18",
            birthTimeIso = "09:15",
            cityName = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            isPrimary = true,
            createdAt = Date(1000L)
        )
        val bob = UserProfileEntity(
            displayName = "Bob",
            birthDateIso = "1990-11-04",
            birthTimeIso = null,
            cityName = "Lyon",
            latitude = 45.7640,
            longitude = 4.8357,
            timeZoneId = "Europe/Paris",
            isPrimary = false,
            createdAt = Date(2000L)
        )

        vm.saveProfile(alice)
        vm.saveProfile(bob)
        assertEquals(2, vm.uiState.value.profiles.size)
        val savedBobId = profileRepo.currentProfiles.first { it.displayName == "Bob" }.id

        vm.setPrimaryProfile(savedBobId)
        assertEquals(savedBobId, vm.uiState.value.selectedPrimaryProfileId)
        assertTrue(profileRepo.currentProfiles.first { it.id == savedBobId }.isPrimary)

        vm.deleteProfile(savedBobId)
        assertEquals(1, vm.uiState.value.profiles.size)
    }

    @Test
    fun natalChartTransitsAndSynastry_calculatePersistAndReplayExactly() = runTest {
        val alice = UserProfileEntity(
            id = 1L,
            displayName = "Alice",
            birthDateIso = "1992-07-18",
            birthTimeIso = "09:15",
            cityName = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            timeZoneId = "Europe/Paris",
            isPrimary = true
        )
        val bob = UserProfileEntity(
            id = 2L,
            displayName = "Bob",
            birthDateIso = "1990-11-04",
            birthTimeIso = "18:45",
            cityName = "Lyon",
            latitude = 45.7640,
            longitude = 4.8357,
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

        // 1) Natal chart with Whole Sign & Minor aspects
        vm.selectMode(AstrologyMode.NATAL_CHART)
        vm.selectHouseSystem(HouseSystem.WHOLE_SIGN)
        vm.toggleMinorAspects(true)
        vm.startConsultation()

        val natalPhase = vm.uiState.value.phase as? AstrologyDrawPhase.ChartComplete
        assertNotNull(natalPhase)
        assertEquals(AstrologyMode.NATAL_CHART, natalPhase!!.result.mode)
        assertEquals(HouseSystem.WHOLE_SIGN, natalPhase.result.effectiveHouseSystem)
        assertEquals(ZodiacSign.CANCER, natalPhase.result.synthesis.sunSign)
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.ASTROLOGY, launchRepo.currentLogs.first().gameType)
        val parsedNatalLog = parseAstroLaunchLogResult(launchRepo.currentLogs.first().result)
        assertEquals(AstrologyMode.NATAL_CHART, parsedNatalLog.mode)
        assertEquals(ZodiacSign.CANCER, parsedNatalLog.sunSign)

        assertEquals(1, readingRepo.currentReadings.size)
        val savedNatalReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.ASTROLOGY.name, savedNatalReading.systemType)
        assertTrue(savedNatalReading.allowReversals)
        assertEquals(1, DrawnItemsJsonCodec.decode(savedNatalReading.drawnItemsJson).size)

        // 2) Synastry
        vm.resetToModeSelection()
        assertEquals(AstrologyDrawPhase.ChoosingMode, vm.uiState.value.phase)
        vm.selectMode(AstrologyMode.SYNASTRY)
        vm.selectPrimaryProfile(1L)
        vm.selectSecondaryProfile(2L)
        vm.startConsultation()

        val synPhase = vm.uiState.value.phase as? AstrologyDrawPhase.ChartComplete
        assertNotNull(synPhase)
        assertEquals(AstrologyMode.SYNASTRY, synPhase!!.result.mode)
        assertEquals("Bob", synPhase.result.secondaryProfileName)
        assertNotNull(synPhase.result.synthesis.synastryHarmonyPercent)

        // 3) Replay the saved Natal reading from Room
        vm.resetToModeSelection()
        vm.openRecentReading(savedNatalReading)
        val replayed = vm.uiState.value.phase as? AstrologyDrawPhase.ChartComplete
        assertNotNull(replayed)
        assertFalse(replayed!!.animateReveal)
        assertEquals(AstrologyMode.NATAL_CHART, replayed.result.mode)
        assertEquals(HouseSystem.WHOLE_SIGN, replayed.result.effectiveHouseSystem)
        assertEquals(natalPhase.result.synthesis.sunSign, replayed.result.synthesis.sunSign)
        assertEquals(natalPhase.result.synthesis.ascendantSign, replayed.result.synthesis.ascendantSign)
    }

    @Test
    fun astroDiceMode_rollsWithEntropyPersistsAndReplaysExactDiceOutcome() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo = launchRepo, readingRepo = readingRepo)

        vm.selectMode(AstrologyMode.ASTRO_DICE)
        vm.startConsultation()
        assertEquals(AstrologyDrawPhase.RollingAstroDice, vm.uiState.value.phase)

        vm.rollAstroDice(EntropyTrigger(touchX = 240f, touchY = 520f, triggeredByShake = true))
        val complete = vm.uiState.value.phase as? AstrologyDrawPhase.ChartComplete
        assertNotNull(complete)
        val outcome = complete!!.result.astroDiceOutcome
        assertNotNull(outcome)
        assertNotNull(vm.uiState.value.lastEntropySnapshot)

        assertEquals(1, launchRepo.currentLogs.size)
        val parsed = parseAstroLaunchLogResult(launchRepo.currentLogs.first().result)
        assertEquals(AstrologyMode.ASTRO_DICE, parsed.mode)
        assertEquals(outcome!!.planet, parsed.dicePlanet)
        assertEquals(outcome.sign, parsed.diceSign)
        assertEquals(outcome.houseNumber, parsed.diceHouse)

        assertEquals(1, readingRepo.currentReadings.size)
        val savedDice = readingRepo.currentReadings.first()

        vm.resetToModeSelection()
        vm.openRecentReading(savedDice)
        val replayed = vm.uiState.value.phase as? AstrologyDrawPhase.ChartComplete
        assertNotNull(replayed)
        assertFalse(replayed!!.animateReveal)
        assertEquals(outcome, replayed.result.astroDiceOutcome)
    }
}
