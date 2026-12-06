package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.entropy.FallbackEntropyCollector
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.domain.usecase.GetCoinFlipResultUseCase
import fr.antoinehory.divination.domain.usecase.GetRpsOutcomeUseCase
import fr.antoinehory.divination.domain.usecase.PickMagicBallAnswerUseCase
import fr.antoinehory.divination.domain.usecase.RollDiceSetUseCase
import fr.antoinehory.divination.fakes.FakeDiceSetDao
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.FakeStringProvider
import fr.antoinehory.divination.fakes.FakeUserPreferencesRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
    fun coinFlipViewModel_flipUpdatesStateAndLogsResultAndEntropy() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = CoinFlipViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            getCoinFlipResultUseCase = GetCoinFlipResultUseCase(),
            flipAnimationDelayMs = 0L,
            random = Random(42)
        )

        vm.performCoinFlip(EntropyTrigger(touchX = 120f, touchY = 340f, pressDurationMs = 35L))

        val state = vm.uiState.value
        assertFalse(state.isFlipping)
        assertNotNull(state.coinFace)
        assertNotNull(state.lastEntropySnapshot)
        assertEquals(120f, state.lastEntropySnapshot?.touchX)
        assertEquals(340f, state.lastEntropySnapshot?.touchY)
        assertEquals(35L, state.lastEntropySnapshot?.pressDurationMs)
        assertEquals(1, state.flipTrigger)
        assertEquals(1, repo.currentLogs.size)
        assertEquals(GameType.COIN_FLIP, repo.currentLogs.first().gameType)
        assertEquals(state.coinFace!!.name, repo.currentLogs.first().result)
        assertEquals(1, state.recentLogs.size)
    }

    @Test
    fun magicBallViewModel_predictionAvoidsImmediateRepeatAndCapturesEntropy() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = MagicBallViewModel(
            stringProvider = FakeStringProvider(listOf("Yes", "No")),
            launchLogRepository = repo,
            pickMagicBallAnswerUseCase = PickMagicBallAnswerUseCase(),
            predictionDelayMs = 0L,
            random = Random(12)
        )

        vm.getNewPrediction(EntropyTrigger(triggeredByShake = true))
        val first = vm.uiState.value.responseText
        assertTrue(first == "Yes" || first == "No")
        assertTrue(vm.uiState.value.lastEntropySnapshot?.triggeredByShake == true)

        vm.getNewPrediction(EntropyTrigger(touchX = 50f, touchY = 90f, pressDurationMs = 19L))
        val second = vm.uiState.value.responseText
        assertTrue(second == "Yes" || second == "No")
        assertFalse(first == second)
        assertEquals(2, vm.uiState.value.predictionTrigger)
        assertEquals(2, vm.uiState.value.lastEntropySnapshot?.rollCounter)
        assertEquals(2, repo.currentLogs.size)
        assertEquals(GameType.MAGIC_EIGHT_BALL, repo.currentLogs.first().gameType)
    }

    @Test
    fun rockPaperScissorsViewModel_playUpdatesOutcomeAndLogsResultAndEntropy() = runTest {
        val repo = FakeLaunchLogRepository()
        val vm = RockPaperScissorsViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            getRpsOutcomeUseCase = GetRpsOutcomeUseCase(),
            processingDelayMs = 0L,
            random = Random(9)
        )

        vm.playGame(EntropyTrigger(touchX = 210f, touchY = 515f, pressDurationMs = 28L))

        val state = vm.uiState.value
        assertFalse(state.isProcessing)
        assertNotNull(state.rpsOutcome)
        assertNotNull(state.lastEntropySnapshot)
        assertEquals(1, state.playTrigger)
        assertEquals(1, repo.currentLogs.size)
        assertEquals(GameType.ROCK_PAPER_SCISSORS, repo.currentLogs.first().gameType)
        assertEquals(state.rpsOutcome!!.name, repo.currentLogs.first().result)
    }

    @Test
    fun diceRollViewModel_rollLockRerollUnlockAndClearWithEntropy() = runTest {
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
            entropyCollector = FallbackEntropyCollector(),
            rollAnimationDelayMs = 0L,
            randomOverride = null
        )

        assertEquals(activeSet, vm.activeDiceSet.value)

        vm.performRoll(EntropyTrigger(touchX = 300f, touchY = 400f, pressDurationMs = 55L))
        assertEquals(2, vm.diceResults.value.size)
        val firstDieInitialValue = vm.diceResults.value[0].value
        assertEquals(vm.diceResults.value.sumOf { it.value }, vm.totalRollValue.value)
        assertNotNull(vm.lastEntropySnapshot.value)
        assertEquals(1, vm.rollTrigger.value)
        assertEquals(1, repo.currentLogs.size)

        vm.toggleLockState(0)
        assertTrue(vm.diceResults.value[0].isLocked)

        vm.performRoll(EntropyTrigger(triggeredByShake = true))
        assertEquals(firstDieInitialValue, vm.diceResults.value[0].value)
        assertTrue(vm.diceResults.value[0].isLocked)
        assertEquals(2, vm.rollTrigger.value)
        assertTrue(vm.lastEntropySnapshot.value?.triggeredByShake == true)
        assertEquals(2, repo.currentLogs.size)

        vm.unlockAllDice()
        assertFalse(vm.diceResults.value.any { it.isLocked })

        vm.clearRoll()
        assertTrue(vm.diceResults.value.isEmpty())
        assertNull(vm.totalRollValue.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun diceRollViewModel_selectActiveDiceSetSwitchesActiveSetAndResetsResults() = runTest {
        val repo = FakeLaunchLogRepository()
        val firstSet = DiceSet(
            id = 1L,
            name = "Starter",
            diceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 1))
        )
        val secondSet = DiceSet(
            id = 2L,
            name = "Critique",
            diceConfigs = listOf(DiceConfig(diceType = DiceType.D20, count = 1))
        )
        val prefs = FakeUserPreferencesRepository(initialActiveDiceSetId = 1L)
        val dao = FakeDiceSetDao(listOf(firstSet, secondSet))
        val vm = DiceRollViewModel(
            stringProvider = FakeStringProvider(),
            launchLogRepository = repo,
            userPreferencesRepository = prefs,
            diceSetDao = dao,
            rollDiceSetUseCase = RollDiceSetUseCase(),
            entropyCollector = FallbackEntropyCollector(),
            rollAnimationDelayMs = 0L,
            randomOverride = null
        )

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.allDiceSets.collect {}
        }

        assertEquals(firstSet, vm.activeDiceSet.value)
        assertEquals(setOf(firstSet, secondSet), vm.allDiceSets.value.toSet())

        vm.performRoll(EntropyTrigger(touchX = 10f, touchY = 20f, pressDurationMs = 15L))
        assertEquals(1, vm.diceResults.value.size)

        vm.selectActiveDiceSet(2L)
        assertEquals(secondSet, vm.activeDiceSet.value)
        assertTrue(vm.diceResults.value.isEmpty())
        assertNull(vm.totalRollValue.value)

        job.cancel()
    }
}
