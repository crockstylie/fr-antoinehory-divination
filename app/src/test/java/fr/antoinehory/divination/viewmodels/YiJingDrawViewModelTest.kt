package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastSpeed
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.yijing.YiJingDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class YiJingDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): YiJingDrawViewModel = YiJingDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        lightningStepDelayMs = 0L,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun stepByStepThreeCoins_casts6LinesPersistsAndReplays() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo)

        vm.selectMethod(YiJingMethod.THREE_COINS)
        vm.selectSpeed(YiJingCastSpeed.STEP_BY_STEP)
        vm.startConsultation()

        assertEquals(YiJingDrawPhase.CastingLines, vm.uiState.value.phase)
        assertFalse(vm.uiState.value.isAutoCasting)

        repeat(6) { idx ->
            val trigger = if (idx % 2 == 0) {
                EntropyTrigger(touchX = 120f + idx * 10f, touchY = 240f, pressDurationMs = 25L)
            } else {
                EntropyTrigger(triggeredByShake = true)
            }
            vm.castNextLine(trigger)
        }

        val finalState = vm.uiState.value
        val complete = finalState.phase as? YiJingDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(YiJingMethod.THREE_COINS, complete!!.evaluation.method)
        assertEquals(6, complete.evaluation.lines.size)
        assertEquals(6, finalState.castOutcomes.size)
        assertEquals(6, finalState.lastEntropySnapshot?.rollCounter)

        // Toggle line selection in ReadingComplete
        vm.selectLine(3)
        assertEquals(3, (vm.uiState.value.phase as YiJingDrawPhase.ReadingComplete).selectedLineNumber)
        vm.selectLine(3)
        assertNull((vm.uiState.value.phase as YiJingDrawPhase.ReadingComplete).selectedLineNumber)

        // Persistence checks
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.YIJING, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("THREE_COINS:HEX_"))

        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(DivinationSystem.YIJING.name, readingRepo.currentReadings.first().systemType)
        assertEquals("THREE_COINS", readingRepo.currentReadings.first().spreadId)
        assertEquals(1, finalState.recentReadings.size)

        // Reset and replay
        vm.resetToMethodSelection()
        assertEquals(YiJingDrawPhase.ChoosingMethod, vm.uiState.value.phase)
        assertTrue(vm.uiState.value.castOutcomes.isEmpty())

        vm.openRecentReading(readingRepo.currentReadings.first())
        val replayed = vm.uiState.value.phase as YiJingDrawPhase.ReadingComplete
        assertEquals(complete.evaluation.initialHexagram.number, replayed.evaluation.initialHexagram.number)
        assertEquals(complete.evaluation.lines, replayed.evaluation.lines)
    }

    @Test
    fun lightningYarrowStalks_autoCasts6LinesAndPersists() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 777)

        vm.selectMethod(YiJingMethod.YARROW_STALKS)
        vm.selectSpeed(YiJingCastSpeed.LIGHTNING)
        vm.startConsultation(EntropyTrigger(touchX = 200f, touchY = 300f, pressDurationMs = 30L))

        val finalState = vm.uiState.value
        val complete = finalState.phase as? YiJingDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(YiJingMethod.YARROW_STALKS, complete!!.evaluation.method)
        assertEquals(6, complete.evaluation.lines.size)
        assertFalse(finalState.isAutoCasting)
        assertFalse(finalState.isTransitioning)

        assertEquals(1, launchRepo.currentLogs.size)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("YARROW_STALKS:HEX_"))
        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals("YARROW_STALKS", readingRepo.currentReadings.first().spreadId)
    }
}
