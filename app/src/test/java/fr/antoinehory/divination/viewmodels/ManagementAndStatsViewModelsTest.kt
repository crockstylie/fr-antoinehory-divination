package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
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
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

        val globalVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            savedStateHandle = SavedStateHandle()
        )
        assertEquals("Global Statistics", globalVm.statsData.value?.title)
        assertEquals(2, globalVm.statsData.value?.totalPlays)
        assertEquals(2, globalVm.globalGameSharesData.value.size)

        val specificVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.COIN_FLIP.name))
        )
        assertEquals("Coin Flip Stats", specificVm.statsData.value?.title)
        assertEquals(1, specificVm.statsData.value?.totalPlays)
        assertEquals("Heads", specificVm.statsData.value?.statItems?.first()?.displayResult)
        assertEquals(1, specificVm.fullHistoryLogs.value.size)

        val runeRepo = FakeLaunchLogRepository(
            listOf(
                LaunchLog(1, GameType.RUNES, "DAILY_ONE:FEHU+", Date(1000L)),
                LaunchLog(2, GameType.RUNES, "NORNS_THREE:FEHU+,GEBO+,OTHALA-", Date(2000L))
            )
        )
        val runesVm = GameStatsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = runeRepo,
            computeGameStatsUseCase = ComputeGameStatsUseCase(),
            savedStateHandle = SavedStateHandle(mapOf(AppDestinations.STATS_GAME_TYPE_ARG to GameType.RUNES.name))
        )
        assertEquals("Viking Runes Stats", runesVm.statsData.value?.title)
        assertEquals(2, runesVm.statsData.value?.totalPlays)
        val runeDisplayTitles = runesVm.statsData.value?.statItems?.map { it.displayResult }?.toSet()
        assertEquals(setOf("Daily Rune", "The Three Norns"), runeDisplayTitles)
    }

    @Test
    fun settingsViewModel_clearsSpecificAndAllStatsWithConfirmation() = runTest {
        val repo = FakeLaunchLogRepository(
            listOf(
                LaunchLog(1, GameType.COIN_FLIP, "HEADS", Date(1000L)),
                LaunchLog(2, GameType.DICE_ROLL, "Rolled Quick. Total: 4.", Date(2000L)),
                LaunchLog(3, GameType.RUNES, "DAILY_ONE:FEHU+", Date(3000L))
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
        assertEquals(2, repo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)

        vm.onClearTargetSelected(ClearStatsTarget.SpecificGame(GameType.RUNES))
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertEquals(1, repo.currentLogs.size)
        assertTrue(readingRepo.currentReadings.isEmpty())

        vm.onClearTargetSelected(ClearStatsTarget.AllGames)
        vm.onClearSelectedStatsClicked()
        vm.onConfirmClearSelectedStats()
        assertTrue(repo.currentLogs.isEmpty())
    }
}
