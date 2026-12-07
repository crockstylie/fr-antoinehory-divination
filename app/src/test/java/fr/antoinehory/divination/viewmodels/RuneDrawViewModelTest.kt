package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.runes.RuneDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class RuneDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): RuneDrawViewModel = RuneDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun completeCrossSpreadDraw_drawsFiveUniqueRunesPersistsLogsAndReadingsAndCapturesEntropy() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo)

        vm.selectSpread(RuneSpreadType.CROSS_FIVE)
        vm.toggleAllowReversals(true)
        vm.startDraw()

        assertEquals(RuneDrawPhase.DrawingOneByOne, vm.uiState.value.phase)

        // Attempt drawing same stone twice should be ignored on second tap
        vm.drawStone(3, EntropyTrigger(touchX = 100f, touchY = 200f, pressDurationMs = 25L))
        vm.drawStone(3, EntropyTrigger(touchX = 100f, touchY = 200f, pressDurationMs = 25L))
        assertEquals(1, vm.uiState.value.drawnRunes.size)

        vm.drawStone(7, EntropyTrigger(touchX = 150f, touchY = 250f, pressDurationMs = 30L))
        vm.drawStone(11, EntropyTrigger(triggeredByShake = true))
        vm.drawStone(18, EntropyTrigger(touchX = 220f, touchY = 310f, pressDurationMs = 19L))
        vm.drawStone(23, EntropyTrigger(touchX = 80f, touchY = 140f, pressDurationMs = 40L))

        val finalState = vm.uiState.value
        val complete = finalState.phase as? RuneDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(5, complete!!.reading.drawnSymbols.size)
        assertEquals(5, complete.reading.drawnSymbols.map { it.symbol }.toSet().size)
        assertEquals(19, finalState.availablePool.size)
        assertNotNull(finalState.lastEntropySnapshot)
        assertEquals(5, finalState.lastEntropySnapshot?.rollCounter)

        // Symmetric runes must never be reversed
        complete.reading.drawnSymbols.forEach { drawn ->
            if (!drawn.symbol.canBeReversed) {
                assertFalse(drawn.isReversed)
            }
        }

        // Persisted in both launch_logs and divination_readings
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.RUNES, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("CROSS_FIVE:"))

        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(DivinationSystem.RUNES.name, readingRepo.currentReadings.first().systemType)
        assertEquals("CROSS_FIVE", readingRepo.currentReadings.first().spreadId)
        assertEquals(1, finalState.recentReadings.size)
    }

    @Test
    fun odinSpreadWithReversalsDisabled_drawsSevenUprightRunesAndReplaysFromHistory() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 77)

        vm.selectSpread(RuneSpreadType.ODIN_SEVEN)
        vm.toggleAllowReversals(false)
        vm.startDraw()

        repeat(7) {
            vm.drawNextAvailableStone(EntropyTrigger(triggeredByShake = true))
        }

        val complete = vm.uiState.value.phase as RuneDrawPhase.ReadingComplete
        assertEquals(7, complete.reading.drawnSymbols.size)
        assertEquals(7, complete.reading.drawnSymbols.map { it.symbol }.toSet().size)
        assertTrue(complete.reading.drawnSymbols.none { it.isReversed })

        vm.selectSlot(6)
        assertEquals(6, (vm.uiState.value.phase as RuneDrawPhase.ReadingComplete).selectedSlotIndex)

        vm.resetToSpreadSelection()
        assertEquals(RuneDrawPhase.ChoosingSpread, vm.uiState.value.phase)
        assertTrue(vm.uiState.value.drawnRunes.isEmpty())
        assertNull(vm.uiState.value.lastEntropySnapshot)

        val savedEntity = readingRepo.currentReadings.first()
        vm.openRecentReading(savedEntity)
        val replayed = vm.uiState.value.phase as RuneDrawPhase.ReadingComplete
        assertEquals(RuneSpreadType.ODIN_SEVEN, replayed.reading.spread)
        assertEquals(
            complete.reading.drawnSymbols.map { it.symbol },
            replayed.reading.drawnSymbols.map { it.symbol }
        )
    }

    @Test
    fun pendingQuestionIsSavedWithReadingAndLoadReadingByIdReplaysIt() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 99)

        vm.selectSpread(RuneSpreadType.DAILY_ONE)
        vm.updatePendingQuestion("  Focus for today  ")
        vm.startDraw()
        vm.drawNextAvailableStone(EntropyTrigger(triggeredByShake = true))

        val savedId = vm.uiState.value.activeReadingId
        assertNotNull(savedId)
        assertEquals("Focus for today", readingRepo.getReadingById(savedId!!)?.questionText)

        val replayVm = createViewModel(launchRepo, readingRepo, seed = 100)
        replayVm.loadReadingById(savedId)
        val replayed = replayVm.uiState.value.phase as? RuneDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertEquals(savedId, replayVm.uiState.value.activeReadingId)
        assertEquals(RuneSpreadType.DAILY_ONE, replayed!!.reading.spread)
    }
}
