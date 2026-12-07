package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.lithomancy.LithomancyDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class LithomancyDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): LithomancyDrawViewModel = LithomancyDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun castMat18Stones_persistsSpatialCoordinatesAndReplaysExactly() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo)

        vm.selectSpread(LithomancySpreadType.CAST_MAT)
        vm.selectStoneSet(LithomancyStoneSet.EXTENDED_18)
        vm.startConsultation()

        assertEquals(LithomancyDrawPhase.CastingOrDrawing, vm.uiState.value.phase)

        vm.handleInteractionTrigger(
            EntropyTrigger(touchX = 320f, touchY = 480f, pressDurationMs = 45L)
        )

        val complete = vm.uiState.value.phase as? LithomancyDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(LithomancySpreadType.CAST_MAT, complete!!.evaluation.spread)
        assertEquals(LithomancyStoneSet.EXTENDED_18, complete.evaluation.stoneSet)
        assertEquals(18, complete.evaluation.reading.drawnSymbols.size)
        assertNotNull(complete.evaluation.matOutcome)

        // Room persistence verification
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.LITHOMANCY, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("${LithomancySpreadType.CAST_MAT.id}:"))

        assertEquals(1, readingRepo.currentReadings.size)
        val savedReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.LITHOMANCY.name, savedReading.systemType)
        assertEquals(LithomancySpreadType.CAST_MAT.id, savedReading.spreadId)
        val decodedRecords = DrawnItemsJsonCodec.decode(savedReading.drawnItemsJson)
        assertEquals(18, decodedRecords.size)
        assertTrue(decodedRecords.all { it.x != null && it.y != null && it.zone != null })

        // Reset and replay exact spatial positions
        vm.resetToSpreadSelection()
        assertEquals(LithomancyDrawPhase.ChoosingSpread, vm.uiState.value.phase)

        vm.openRecentReading(savedReading)
        val replayed = vm.uiState.value.phase as? LithomancyDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertEquals(LithomancyStoneSet.EXTENDED_18, replayed!!.evaluation.stoneSet)
        assertEquals(
            complete.evaluation.matOutcome!!.items.map { it.symbol.id to it.x },
            replayed.evaluation.matOutcome!!.items.map { it.symbol.id to it.x }
        )
        assertEquals(complete.evaluation.pivotStones, replayed.evaluation.pivotStones)
    }

    @Test
    fun bagThree_drawsSequentiallyWithoutDuplicatesAndPersists() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 99)

        vm.selectSpread(LithomancySpreadType.BAG_THREE)
        vm.selectStoneSet(LithomancyStoneSet.CLASSIC_13)
        vm.startConsultation()

        vm.drawNextFromBag(EntropyTrigger(touchX = 110f, touchY = 220f, pressDurationMs = 20L))
        assertEquals(1, vm.uiState.value.drawnStones.size)
        assertEquals(12, vm.uiState.value.availablePool.size)

        vm.drawNextFromBag(EntropyTrigger(triggeredByShake = true))
        assertEquals(2, vm.uiState.value.drawnStones.size)

        vm.drawNextFromBag(EntropyTrigger(touchX = 210f, touchY = 250f, pressDurationMs = 30L))
        val complete = vm.uiState.value.phase as? LithomancyDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(3, complete!!.evaluation.reading.drawnSymbols.size)
        assertEquals(3, complete.evaluation.reading.drawnSymbols.map { it.symbol }.toSet().size)
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)
    }

    @Test
    fun yesNoAndDaily_completeAndSelectStoneUpdatesFocus() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 42)

        vm.selectSpread(LithomancySpreadType.YES_NO)
        vm.startConsultation()
        vm.castSpatial(EntropyTrigger(triggeredByShake = true))

        val yesNoComplete = vm.uiState.value.phase as? LithomancyDrawPhase.ReadingComplete
        assertNotNull(yesNoComplete)
        assertNotNull(yesNoComplete!!.evaluation.yesNoVerdict)
        assertEquals(2, yesNoComplete.evaluation.reading.drawnSymbols.size)
        assertTrue(
            launchRepo.currentLogs.first().result.startsWith("${LithomancySpreadType.YES_NO.id}:")
        )

        vm.selectStone(LithomancyStone.SATURN_OBSIDIAN)
        assertEquals(
            LithomancyStone.SATURN_OBSIDIAN.id,
            (vm.uiState.value.phase as LithomancyDrawPhase.ReadingComplete).selectedStoneId
        )

        vm.resetToSpreadSelection()
        vm.selectSpread(LithomancySpreadType.DAILY_ONE)
        vm.startConsultation()
        vm.handleInteractionTrigger(EntropyTrigger(touchX = 150f, touchY = 300f, pressDurationMs = 35L))

        val dailyComplete = vm.uiState.value.phase as? LithomancyDrawPhase.ReadingComplete
        assertNotNull(dailyComplete)
        assertEquals(1, dailyComplete!!.evaluation.reading.drawnSymbols.size)
        assertEquals(2, launchRepo.currentLogs.size)
        assertEquals(2, readingRepo.currentReadings.size)
    }
}
