package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.tarot.TarotDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class TarotDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): TarotDrawViewModel = TarotDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun crossFiveMajor22_completesAfter4ManualTapsWithCalculated5thCardAndPersists() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo)

        vm.selectSpread(TarotSpreadType.CROSS_FIVE)
        vm.selectDeckMode(TarotDeckMode.MAJOR_22)
        vm.toggleAllowReversals(true)
        vm.startDraw()

        assertEquals(TarotDrawPhase.DrawingOneByOne, vm.uiState.value.phase)
        assertEquals(22, vm.uiState.value.totalDeckSize)
        assertEquals(4, vm.uiState.value.manualDrawTargetCount)

        // Duplicate tap on same card index must be ignored
        vm.drawCard(2, EntropyTrigger(touchX = 100f, touchY = 200f, pressDurationMs = 20L))
        vm.drawCard(2, EntropyTrigger(touchX = 100f, touchY = 200f, pressDurationMs = 20L))
        assertEquals(1, vm.uiState.value.drawnCards.size)

        vm.drawCard(5, EntropyTrigger(touchX = 140f, touchY = 220f, pressDurationMs = 28L))
        vm.drawCard(11, EntropyTrigger(triggeredByShake = true))
        vm.drawCard(19, EntropyTrigger(touchX = 210f, touchY = 300f, pressDurationMs = 34L))

        val finalState = vm.uiState.value
        val complete = finalState.phase as? TarotDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(5, complete!!.evaluation.reading.drawnSymbols.size)
        assertTrue(complete.evaluation.details.isCalculatedCrossSynthesis)
        assertFalse(complete.evaluation.reading.drawnSymbols[4].isReversed)
        assertEquals(18, finalState.availablePool.size)
        assertEquals(4, finalState.lastEntropySnapshot?.rollCounter)

        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.TAROT, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("CROSS_FIVE:"))

        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(DivinationSystem.TAROT.name, readingRepo.currentReadings.first().systemType)
        assertEquals("CROSS_FIVE", readingRepo.currentReadings.first().spreadId)
        assertEquals(1, finalState.recentReadings.size)
    }

    @Test
    fun astroWheelFull78WithoutReversals_draws12UniqueUprightCardsAndReplays() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 99)

        vm.selectSpread(TarotSpreadType.ASTRO_WHEEL_12)
        vm.selectDeckMode(TarotDeckMode.FULL_78)
        vm.toggleAllowReversals(false)
        vm.startDraw()

        assertEquals(78, vm.uiState.value.totalDeckSize)
        assertEquals(12, vm.uiState.value.manualDrawTargetCount)

        repeat(12) {
            vm.drawNextAvailableCard(EntropyTrigger(triggeredByShake = true))
        }

        val complete = vm.uiState.value.phase as TarotDrawPhase.ReadingComplete
        assertEquals(12, complete.evaluation.reading.drawnSymbols.size)
        assertEquals(12, complete.evaluation.reading.drawnSymbols.map { it.symbol.id }.toSet().size)
        assertTrue(complete.evaluation.reading.drawnSymbols.none { it.isReversed })

        vm.selectSlot(11)
        assertEquals(11, (vm.uiState.value.phase as TarotDrawPhase.ReadingComplete).selectedSlotIndex)

        vm.resetToSpreadSelection()
        assertEquals(TarotDrawPhase.ChoosingSpread, vm.uiState.value.phase)
        assertTrue(vm.uiState.value.drawnCards.isEmpty())
        assertNull(vm.uiState.value.lastEntropySnapshot)

        val saved = readingRepo.currentReadings.first()
        vm.openRecentReading(saved)
        val replayed = vm.uiState.value.phase as TarotDrawPhase.ReadingComplete
        assertEquals(TarotSpreadType.ASTRO_WHEEL_12, replayed.evaluation.reading.spread)
        assertEquals(
            complete.evaluation.reading.drawnSymbols.map { it.symbol.id },
            replayed.evaluation.reading.drawnSymbols.map { it.symbol.id }
        )
    }

    @Test
    fun threeLineAnalyticalVariant_assignsAnalyticalSlotTitles() = runTest {
        val vm = createViewModel()
        vm.selectSpread(TarotSpreadType.THREE_LINE)
        vm.selectThreeLineVariant(TarotThreeLineVariant.ANALYTICAL)
        vm.startDraw()

        repeat(3) {
            vm.drawNextAvailableCard()
        }

        val complete = vm.uiState.value.phase as TarotDrawPhase.ReadingComplete
        assertEquals(
            "tarot_slot_three_situation_title",
            complete.evaluation.reading.drawnSymbols[0].slot.titleResKey
        )
        assertEquals(
            "tarot_slot_three_obstacle_title",
            complete.evaluation.reading.drawnSymbols[1].slot.titleResKey
        )
        assertEquals(
            "tarot_slot_three_advice_title",
            complete.evaluation.reading.drawnSymbols[2].slot.titleResKey
        )
    }
}
