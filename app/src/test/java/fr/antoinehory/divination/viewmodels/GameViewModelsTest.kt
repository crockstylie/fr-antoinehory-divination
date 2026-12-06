package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.usecase.GetCoinFlipResultUseCase
import fr.antoinehory.divination.domain.usecase.GetRpsOutcomeUseCase
import fr.antoinehory.divination.domain.usecase.PickMagicBallAnswerUseCase
import fr.antoinehory.divination.domain.usecase.RollDiceSetUseCase
import fr.antoinehory.divination.fakes.FakeDiceSetDao
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.FakeStringProvider
import fr.antoinehory.divination.fakes.FakeUserPreferencesRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class GameViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun coinFlipViewModel_flipUpdatesStateAndLogsResult() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = CoinFlipViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            getCoinFlipResultUseCase = GetCoinFlipResultUseCase(),
            flipAnimationDelayMs = 0L,
            random = Random(42)
        )

        vm.performCoinFlip()

        val state = vm.uiState.value
        assertFalse(state.isFlipping)
        assertNotNull(state.coinFace)
        assertEquals(1, repo.currentLogs.size)
        assertEquals(GameType.COIN_FLIP, repo.currentLogs.first().gameType)
        assertEquals(state.coinFace!!.name, repo.currentLogs.first().result)
        assertEquals(1, state.recentLogs.size)
    }

    @Test
    fun magicBallViewModel_predictionAvoidsImmediateRepeatAndLogsResult() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = MagicBallViewModel(
            stringProvider = FakeStringProvider(listOf("Yes", "No")),
            launchLogRepository = repo,
            pickMagicBallAnswerUseCase = PickMagicBallAnswerUseCase(),
            predictionDelayMs = 0L,
            random = Random(12)
        )

        vm.getNewPrediction()
        val first = vm.uiState.value.responseText
        assertTrue(first == "Yes" || first == "No")

        vm.getNewPrediction()
        val second = vm.uiState.value.responseText
        assertTrue(second == "Yes" || second == "No")
        assertFalse(first == second)
        assertEquals(2, repo.currentLogs.size)
        assertEquals(GameType.MAGIC_EIGHT_BALL, repo.currentLogs.first().gameType)
    }

    @Test
    fun rockPaperScissorsViewModel_playUpdatesOutcomeAndLogsResult() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = RockPaperScissorsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            getRpsOutcomeUseCase = GetRpsOutcomeUseCase(),
            processingDelayMs = 0L,
            random = Random(9)
        )

        vm.playGame()

        val state = vm.uiState.value
        assertFalse(state.isProcessing)
        assertNotNull(state.rpsOutcome)
        assertEquals(1, repo.currentLogs.size)
        assertEquals(GameType.ROCK_PAPER_SCISSORS, repo.currentLogs.first().gameType)
        assertEquals(state.rpsOutcome!!.name, repo.currentLogs.first().result)
    }

    @Test
    fun diceRollViewModel_rollLockRerollUnlockAndClear() = runTest {
        val repo = FakeLaunchLogRepository()
        val activeSet = DiceSet(
            id = 1L,
            name = "Hero Set",
            diceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 2))
        )
        val prefs = FakeUserPreferencesRepository(initialActiveDiceSetId = 1L)
        val dao = FakeDiceSetDao(listOf(activeSet))
        val vm = DiceRollViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            userPreferencesRepository = prefs,
            diceSetDao = dao,
            rollDiceSetUseCase = RollDiceSetUseCase(),
            rollAnimationDelayMs = 0L,
            random = Random(101)
        )

        assertEquals(activeSet, vm.activeDiceSet.value)

        vm.performRoll()
        assertEquals(2, vm.diceResults.value.size)
        val firstDieInitialValue = vm.diceResults.value[0].value
        assertEquals(vm.diceResults.value.sumOf { it.value }, vm.totalRollValue.value)
        assertEquals(1, repo.currentLogs.size)

        vm.toggleLockState(0)
        assertTrue(vm.diceResults.value[0].isLocked)

        vm.performRoll()
        assertEquals(firstDieInitialValue, vm.diceResults.value[0].value)
        assertTrue(vm.diceResults.value[0].isLocked)
        assertEquals(2, repo.currentLogs.size)

        vm.unlockAllDice()
        assertFalse(vm.diceResults.value.any { it.isLocked })

        vm.clearRoll()
        assertTrue(vm.diceResults.value.isEmpty())
        assertNull(vm.totalRollValue.value)
    }
}
