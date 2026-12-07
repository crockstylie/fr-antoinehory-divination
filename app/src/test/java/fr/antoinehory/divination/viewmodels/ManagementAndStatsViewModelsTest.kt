package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.backup.BackupRestoreMode
import fr.antoinehory.divination.data.backup.ORAKNIUM_BACKUP_FORMAT_ID
import fr.antoinehory.divination.data.backup.OrakniumBackupBundle
import fr.antoinehory.divination.data.backup.OrakniumBackupCodec
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.repository.BackupExportPayload
import fr.antoinehory.divination.data.repository.BackupRepository
import fr.antoinehory.divination.data.repository.BackupRestoreSummary
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.stats.ComputeAdvancedStatsUseCase
import fr.antoinehory.divination.domain.stats.StatsTimeFilter
import fr.antoinehory.divination.domain.usecase.ComputeGameStatsUseCase
import fr.antoinehory.divination.fakes.FakeDiceSetDao
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.FakeStringProvider
import fr.antoinehory.divination.fakes.FakeUserPreferencesRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.navigation.AppDestinations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class ManagementAndStatsViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun diceSetViewModel_createsDefaultSetWhenEmptyAndReassignsOnDelete() = runTest {
        val prefs = FakeUserPreferencesRepository(initialActiveDiceSetId = null)
        val dao = FakeDiceSetDao()
        val vm = DiceSetViewModel(prefs, dao)

        assertEquals(1, dao.currentSets.size)
        val defaultId = dao.currentSets.first().id
        assertEquals(defaultId, prefs.activeDiceSetIdFlow.first())

        vm.addDiceSet("Boss Roll", listOf(DiceConfig(diceType = DiceType.D20, count = 1)))
        assertEquals(2, dao.currentSets.size)

        val defaultSet = dao.currentSets.first { it.id == defaultId }
        vm.deleteDiceSet(defaultSet)

        assertEquals(1, dao.currentSets.size)
        assertEquals(dao.currentSets.first().id, prefs.activeDiceSetIdFlow.first())
    }

    @Test
    fun diceSetViewModel_copyAndToggleFavorite() = runTest {
        val initial = DiceSet(
            id = 5L,
            name = "D6 Pair",
            diceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 2))
        )
        val prefs = FakeUserPreferencesRepository(initialActiveDiceSetId = 5L)
        val dao = FakeDiceSetDao(listOf(initial))
        val vm = DiceSetViewModel(prefs, dao)

        vm.toggleFavoriteStatus(initial)
        assertTrue(dao.currentSets.first().isFavorite)

        vm.confirmAndCopyDiceSet(dao.currentSets.first())
        assertEquals(2, dao.currentSets.size)
        val copy = dao.currentSets.first { it.id != 5L }
        assertEquals("D6 Pair (Copy)", copy.name)
        assertFalse(copy.isFavorite)
    }

    @Test
    fun createEditDiceSetViewModel_createAndEditFlow() = runTest {
        val dispatcher = mainDispatcherRule.testDispatcher
        val dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher)
        val dao = FakeDiceSetDao()
        val createVm = CreateEditDiceSetViewModel(
            stringProvider = FakeStringProvider(),
            diceSetDao = dao,
            savedStateHandle = SavedStateHandle(),
            dispatchers = dispatchers
        )

        assertFalse(createVm.isLoading.value)
        createVm.updateSetName("")
        createVm.saveDiceSet()
        assertEquals(R.string.error_set_name_empty, createVm.saveError.value)

        createVm.updateSetName("Fireball")
        createVm.updateDiceTypeForInput(DiceType.D6)
        createVm.updateDiceCountStringForInput("8")
        assertTrue(createVm.submitDiceConfig())

        createVm.saveDiceSet()
        assertEquals(1, dao.currentSets.size)
        val created = dao.currentSets.first()
        assertEquals("Fireball", created.name)
        assertEquals(listOf(DiceType.D6 to 8), created.diceConfigs.map { it.diceType to it.count })

        val editVm = CreateEditDiceSetViewModel(
            stringProvider = FakeStringProvider(),
            diceSetDao = dao,
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.DICE_SET_ID_ARG to created.id.toString())),
            dispatchers = dispatchers
        )
        assertFalse(editVm.isLoading.value)
        assertEquals("Fireball", editVm.setName.value)
        editVm.incrementDiceCount(0)
        editVm.saveDiceSet()
        assertEquals(9, dao.currentSets.first().diceConfigs.first().count)
    }

    @Test
    fun gameStatsViewModel_computesLocalizedGlobalAndSpecificStats() = runTest {
        val repo = FakeLaunchLogRepository(
            listOf(
                LaunchLog(1, GameType.COIN_FLIP, "HEADS", Date(1000L)),
                LaunchLog(2, GameType.ROCK_PAPER_SCISSORS, "ROCK", Date(2000L))
            )
        )

        val readingRepo = FakeDivinationReadingRepository()
        val globalVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            divinationReadingRepository = readingRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            computeAdvancedStatsUseCase = ComputeAdvancedStatsUseCase(),
            savedStateHandle = SavedStateHandle()
        )
        assertEquals("Global Statistics", globalVm.statsData.value?.title)
        assertEquals(2, globalVm.statsData.value?.totalPlays)
        assertEquals(2, globalVm.globalGameSharesData.value.size)
        assertEquals(2, globalVm.advancedStats.value?.globalStats?.totalSessions)
        assertEquals(4, globalVm.advancedStats.value?.globalStats?.dayPeriodRadar?.axes?.size)
        assertEquals("Rock", globalVm.advancedStats.value?.rpsStats?.favoriteMove)

        val specificVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            divinationReadingRepository = readingRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            computeAdvancedStatsUseCase = ComputeAdvancedStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.COIN_FLIP.name))
        )
        assertEquals("Coin Flip Stats", specificVm.statsData.value?.title)
        assertEquals(1, specificVm.statsData.value?.totalPlays)
        assertEquals("Heads", specificVm.statsData.value?.statItems?.first()?.displayResult)
        assertEquals(1, specificVm.fullHistoryLogs.value.size)

        val runeRepo = FakeLaunchLogRepository(
            listOf(
                LaunchLog(1, GameType.RUNES, "DAILY_ONE:FEHU+", Date(1000L)),
                LaunchLog(2, GameType.RUNES, "NORNS_THREE:FEHU+,GEBO+,OTHALA-", Date(2000L)),
                LaunchLog(3, GameType.ASTROLOGY, "NATAL_CHART:SUN=CANCER,MOON=LEO,HS=PLACIDUS,ELEM=WATER,MOD=CARDINAL,HARM=4,DYN=2", Date(3000L)),
                LaunchLog(4, GameType.NUMEROLOGY, "FULL_PROFILE:LP=7,EX=11,PY=5", Date(4000L))
            )
        )
        val runesVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = runeRepo,
            divinationReadingRepository = readingRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            computeAdvancedStatsUseCase = ComputeAdvancedStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.RUNES.name))
        )
        assertEquals("Viking Runes Stats", runesVm.statsData.value?.title)
        assertEquals(2, runesVm.statsData.value?.totalPlays)
        val runeDisplayTitles = runesVm.statsData.value?.statItems?.map { it.displayResult }?.toSet()
        assertEquals(setOf("Daily Rune", "The Three Norns"), runeDisplayTitles)
        assertEquals(StatsTimeFilter.ALL, runesVm.timeFilter.value)
        runesVm.selectTimeFilter(StatsTimeFilter.SEVEN_DAYS)
        assertEquals(StatsTimeFilter.SEVEN_DAYS, runesVm.timeFilter.value)

        val astroVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = runeRepo,
            divinationReadingRepository = readingRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            computeAdvancedStatsUseCase = ComputeAdvancedStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.ASTROLOGY.name))
        )
        assertEquals("Astrology Stats", astroVm.statsData.value?.title)
        assertEquals(1, astroVm.statsData.value?.totalPlays)
        assertEquals("Natal Chart", astroVm.statsData.value?.statItems?.first()?.displayResult)
        val astroAdvanced = astroVm.advancedStats.value?.astrologyStats
        assertEquals(1, astroAdvanced?.totalCharts)
        assertEquals("Cancer", astroAdvanced?.topSignsBar?.first()?.label)

        val numVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = runeRepo,
            divinationReadingRepository = readingRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            computeAdvancedStatsUseCase = ComputeAdvancedStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.NUMEROLOGY.name))
        )
        assertEquals("Numerology Stats", numVm.statsData.value?.title)
        assertEquals(1, numVm.statsData.value?.totalPlays)
        assertEquals("Full Profile", numVm.statsData.value?.statItems?.first()?.displayResult)
        val numAdvanced = numVm.advancedStats.value?.numerologyStats
        assertEquals(1, numAdvanced?.totalReadings)
        assertEquals("Full Profile", numAdvanced?.modeBar?.first()?.label)
        assertTrue(numAdvanced?.topKeyNumbersBar?.any { it.label == "Number 7" } == true)
    }

    @Test
    fun settingsViewModel_clearsSpecificAndAllStatsWithConfirmation() = runTest {
        val repo = FakeLaunchLogRepository(
            listOf(
                LaunchLog(1, GameType.COIN_FLIP, "HEADS", Date(1000L)),
                LaunchLog(2, GameType.DICE_ROLL, "Rolled Quick. Total: 4.", Date(2000L)),
                LaunchLog(3, GameType.RUNES, "DAILY_ONE:FEHU+", Date(3000L)),
                LaunchLog(4, GameType.ASTROLOGY, "NATAL_CHART:SUN=ARIES", Date(4000L)),
                LaunchLog(5, GameType.NUMEROLOGY, "FULL_PROFILE:LP=7,EX=11,PY=5", Date(5000L))
            )
        )
        val readingRepo = FakeDivinationReadingRepository(
            listOf(
                DivinationReadingEntity(
                    id = 10L,
                    systemType = DivinationSystem.RUNES.name,
                    spreadId = "DAILY_ONE",
                    allowReversals = true,
                    drawnItemsJson = "[]",
                    dominantGroup = "FREYR",
                    fluidityLevel = "FLOWING",
                    seedHex = "ABCD",
                    timestamp = Date(3000L)
                ),
                DivinationReadingEntity(
                    id = 11L,
                    systemType = DivinationSystem.ASTROLOGY.name,
                    spreadId = "NATAL_CHART",
                    allowReversals = false,
                    drawnItemsJson = "[]",
                    dominantGroup = "FIRE",
                    fluidityLevel = "FLOWING",
                    seedHex = "OFFLINE",
                    timestamp = Date(4000L)
                ),
                DivinationReadingEntity(
                    id = 12L,
                    systemType = DivinationSystem.NUMEROLOGY.name,
                    spreadId = "FULL_PROFILE",
                    allowReversals = true,
                    drawnItemsJson = "[]",
                    dominantGroup = "FUNDAMENTAL",
                    fluidityLevel = "FLOWING",
                    seedHex = "OFFLINE",
                    timestamp = Date(5000L)
                )
            )
        )
        val vm = SettingsViewModel(repo, readingRepo)

        vm.onClearSelectedStatsClicked()
        assertFalse(vm.showClearConfirmationDialog.value)

        vm.onClearTargetSelected(ClearStatsTarget.SpecificGame(GameType.COIN_FLIP))
        vm.onClearSelectedStatsClicked()
        assertTrue(vm.showClearConfirmationDialog.value)

        vm.onConfirmClearSelectedStats()
        assertFalse(vm.showClearConfirmationDialog.value)
        assertEquals(ClearStatsTarget.None, vm.selectedClearTarget.value)
        assertEquals(4, repo.currentLogs.size)
        assertEquals(3, readingRepo.currentReadings.size)

        vm.onClearTargetSelected(ClearStatsTarget.SpecificGame(GameType.RUNES))
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertEquals(3, repo.currentLogs.size)
        assertEquals(2, readingRepo.currentReadings.size)

        vm.onClearTargetSelected(ClearStatsTarget.SpecificGame(GameType.ASTROLOGY))
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertEquals(2, repo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)

        vm.onClearTargetSelected(ClearStatsTarget.SpecificGame(GameType.NUMEROLOGY))
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertEquals(1, repo.currentLogs.size)
        assertTrue(readingRepo.currentReadings.isEmpty())

        vm.onClearTargetSelected(ClearStatsTarget.AllGames)
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertTrue(repo.currentLogs.isEmpty())
    }

    @Test
    fun menuViewModel_tracksLastUsedModuleAndPinnedTiles() = runTest {
        val prefs = FakeUserPreferencesRepository()
        val vm = MenuViewModel(prefs)

        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val job1 = backgroundScope.launch(dispatcher) { vm.lastUsedGameType.collect {} }
        val job2 = backgroundScope.launch(dispatcher) { vm.pinnedGameTypes.collect {} }

        assertEquals(null, vm.lastUsedGameType.value)
        assertTrue(vm.pinnedGameTypes.value.isEmpty())

        vm.onModuleOpened(GameType.DICE_ROLL)
        assertEquals(GameType.DICE_ROLL, vm.lastUsedGameType.value)

        vm.onTogglePin(GameType.RUNES)
        vm.onTogglePin(GameType.DICE_ROLL)
        assertEquals(setOf(GameType.RUNES, GameType.DICE_ROLL), vm.pinnedGameTypes.value)

        vm.onTogglePin(GameType.RUNES)
        assertEquals(setOf(GameType.DICE_ROLL), vm.pinnedGameTypes.value)

        job1.cancel()
        job2.cancel()
    }

    @Test
    fun diceSetViewModel_activateDiceSetUpdatesActiveIdImmediately() = runTest {
        val first = DiceSet(id = 1L, name = "A", diceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 1)))
        val second = DiceSet(id = 2L, name = "B", diceConfigs = listOf(DiceConfig(diceType = DiceType.D20, count = 1)))
        val prefs = FakeUserPreferencesRepository(initialActiveDiceSetId = 1L)
        val dao = FakeDiceSetDao(listOf(first, second))
        val vm = DiceSetViewModel(prefs, dao)

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.activeDiceSetId.collect {}
        }
        assertEquals(1L, vm.activeDiceSetId.value)

        vm.activateDiceSet(second)
        assertEquals(2L, vm.activeDiceSetId.value)
        assertEquals(2L, prefs.activeDiceSetIdFlow.first())

        job.cancel()
    }

    @Test
    fun createEditDiceSetViewModel_visualGridIncrementDecrementDirectSetAndPresets() = runTest {
        val dispatcher = mainDispatcherRule.testDispatcher
        val dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher)
        val dao = FakeDiceSetDao()
        val vm = CreateEditDiceSetViewModel(
            stringProvider = FakeStringProvider(),
            diceSetDao = dao,
            savedStateHandle = SavedStateHandle(),
            dispatchers = dispatchers
        )

        assertTrue(vm.incrementDiceType(DiceType.D20))
        assertTrue(vm.incrementDiceType(DiceType.D6))
        assertTrue(vm.incrementDiceType(DiceType.D6))
        assertEquals(
            listOf(DiceType.D6 to 2, DiceType.D20 to 1),
            vm.diceConfigs.value.map { it.diceType to it.count }
        )

        assertTrue(vm.decrementDiceType(DiceType.D20))
        assertEquals(
            listOf(DiceType.D6 to 2),
            vm.diceConfigs.value.map { it.diceType to it.count }
        )

        assertTrue(vm.setDiceCountForType(DiceType.D8, 4))
        assertEquals(
            listOf(DiceType.D6 to 2, DiceType.D8 to 4),
            vm.diceConfigs.value.map { it.diceType to it.count }
        )

        assertFalse(vm.setDiceCountForType(DiceType.D10, MAX_TOTAL_DICE_IN_SET))
        assertEquals(
            listOf(DiceType.D6 to 2, DiceType.D8 to 4),
            vm.diceConfigs.value.map { it.diceType to it.count }
        )

        vm.applyPreset(listOf(DiceConfig(diceType = DiceType.D6, count = 5)))
        assertEquals(listOf(DiceType.D6 to 5), vm.diceConfigs.value.map { it.diceType to it.count })

        vm.saveDiceSet()
        assertEquals(1, dao.currentSets.size)
        assertEquals(listOf(DiceType.D6 to 5), dao.currentSets.first().diceConfigs.map { it.diceType to it.count })
    }

    @Test
    fun settingsViewModel_backupExportAndRestoreFlow() = runTest {
        val dispatcher = mainDispatcherRule.testDispatcher
        val dispatchers = AppDispatchers(dispatcher, dispatcher, dispatcher)
        val logRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()

        val sampleBundle = OrakniumBackupBundle(
            exportedAtEpochMs = 123_456L,
            launchLogs = listOf(LaunchLog(1L, GameType.COIN_FLIP, "HEADS", Date(1000L))),
            divinationReadings = listOf(
                DivinationReadingEntity(
                    id = 5L,
                    systemType = DivinationSystem.RUNES.name,
                    spreadId = "DAILY_ONE",
                    allowReversals = true,
                    drawnItemsJson = "[]",
                    dominantGroup = "FREYR",
                    fluidityLevel = "FLOWING",
                    seedHex = "BEEF",
                    timestamp = Date(2000L),
                    questionText = "Backup Q"
                )
            )
        )
        val encodedJson = OrakniumBackupCodec.encode(sampleBundle)
        var lastRestoredMode: BackupRestoreMode? = null
        val fakeBackupRepo = object : BackupRepository {
            override suspend fun exportBackup(): BackupExportPayload =
                BackupExportPayload(json = encodedJson, readingsCount = 1, logsCount = 1)

            override suspend fun restoreBackup(
                bundle: OrakniumBackupBundle,
                mode: BackupRestoreMode
            ): BackupRestoreSummary {
                lastRestoredMode = mode
                return BackupRestoreSummary(
                    mode = mode,
                    launchLogsRestored = bundle.launchLogs.size,
                    divinationReadingsRestored = bundle.divinationReadings.size,
                    diceSetsRestored = bundle.diceSets.size,
                    userProfilesRestored = bundle.userProfiles.size
                )
            }
        }

        val vm = SettingsViewModel(
            launchLogRepository = logRepo,
            divinationReadingRepository = readingRepo,
            backupRepository = fakeBackupRepo,
            dispatchers = dispatchers
        )

        var exportedContent = ""
        vm.exportBackup { json ->
            exportedContent = json
            true
        }
        assertEquals(encodedJson, exportedContent)
        assertEquals(BackupUiStatus.ExportSuccess(readingsCount = 1, logsCount = 1), vm.backupStatus.value)

        vm.inspectBackupJson("not-json")
        assertEquals(BackupUiStatus.ImportInvalid, vm.backupStatus.value)
        assertNull(vm.pendingBackupRestore.value)

        vm.inspectBackupJson("""{"format":"$ORAKNIUM_BACKUP_FORMAT_ID","schemaVersion":99}""")
        assertEquals(BackupUiStatus.ImportUnsupportedVersion(99), vm.backupStatus.value)

        vm.inspectBackupJson(encodedJson)
        assertEquals(BackupRestoreMode.MERGE, vm.pendingBackupRestore.value?.selectedMode)

        vm.selectRestoreMode(BackupRestoreMode.REPLACE)
        vm.confirmPendingRestore()

        assertNull(vm.pendingBackupRestore.value)
        assertEquals(BackupRestoreMode.REPLACE, lastRestoredMode)
        val status = vm.backupStatus.value as BackupUiStatus.ImportSuccess
        assertEquals(1, status.summary.divinationReadingsRestored)
        assertEquals(1, status.summary.launchLogsRestored)

        vm.clearBackupStatus()
        assertEquals(BackupUiStatus.Idle, vm.backupStatus.value)
    }
}
