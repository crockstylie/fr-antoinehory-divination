package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.charms.CharmCastingDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class CharmCastingDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): CharmCastingDrawViewModel = CharmCastingDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun selfConcentricCast_persistsSpatialCoordsAnglesLayersAndReplaysExactly() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo)

        vm.selectSpread(CharmSpreadType.SELF_CONCENTRIC)
        vm.toggleAllowFaceDown(true)
        vm.startConsultation()

        assertEquals(CharmCastingDrawPhase.CastingOrDrawing, vm.uiState.value.phase)

        vm.handleInteractionTrigger(
            EntropyTrigger(touchX = 280f, touchY = 510f, pressDurationMs = 40L)
        )

        val complete = vm.uiState.value.phase as? CharmCastingDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(CharmSpreadType.SELF_CONCENTRIC, complete!!.evaluation.spread)
        assertEquals(10, complete.evaluation.reading.drawnSymbols.size)
        assertTrue(complete.evaluation.placedItems.any { it.item.symbol == CharmSymbol.SIGNIFIER_RING })
        assertNotNull(complete.evaluation.matOutcome)

        // Room persistence verification
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.CHARM_CASTING, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("${CharmSpreadType.SELF_CONCENTRIC.id}:"))

        assertEquals(1, readingRepo.currentReadings.size)
        val savedReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.CHARM_CASTING.name, savedReading.systemType)
        assertEquals(CharmSpreadType.SELF_CONCENTRIC.id, savedReading.spreadId)
        val decodedRecords = DrawnItemsJsonCodec.decode(savedReading.drawnItemsJson)
        assertEquals(10, decodedRecords.size)
        assertTrue(
            decodedRecords.all {
                it.x != null && it.y != null && it.zone != null && it.angleDeg != null && it.layerIndex != null
            }
        )

        // Reset and replay exact spatial positions, angles, and layer orders
        vm.resetToSpreadSelection()
        assertEquals(CharmCastingDrawPhase.ChoosingSpread, vm.uiState.value.phase)

        vm.openRecentReading(savedReading)
        val replayed = vm.uiState.value.phase as? CharmCastingDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertEquals(CharmSpreadType.SELF_CONCENTRIC, replayed!!.evaluation.spread)
        assertEquals(
            complete.evaluation.placedItems.map { Triple(it.item.symbol.id, it.item.x, it.item.angleDeg) },
            replayed.evaluation.placedItems.map { Triple(it.item.symbol.id, it.item.x, it.item.angleDeg) }
        )
        assertEquals(
            complete.evaluation.placedItems.map { it.item.layerIndex },
            replayed.evaluation.placedItems.map { it.item.layerIndex }
        )
    }

    @Test
    fun bagThree_drawsSequentiallyWithoutDuplicatesAndRespectsFaceUpOption() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 99)

        vm.selectSpread(CharmSpreadType.BAG_THREE)
        vm.toggleAllowFaceDown(false)
        vm.startConsultation()

        vm.drawNextFromBag(EntropyTrigger(touchX = 120f, touchY = 240f, pressDurationMs = 25L))
        assertEquals(1, vm.uiState.value.drawnCharms.size)
        assertEquals(25, vm.uiState.value.availablePool.size)

        vm.drawNextFromBag(EntropyTrigger(triggeredByShake = true))
        assertEquals(2, vm.uiState.value.drawnCharms.size)

        vm.drawNextFromBag(EntropyTrigger(touchX = 220f, touchY = 260f, pressDurationMs = 30L))
        val complete = vm.uiState.value.phase as? CharmCastingDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(3, complete!!.evaluation.reading.drawnSymbols.size)
        assertEquals(3, complete.evaluation.reading.drawnSymbols.map { it.symbol }.toSet().size)
        assertTrue(complete.evaluation.reading.drawnSymbols.none { it.isReversed })
        assertFalse(complete.evaluation.spread.isSpatialCast)
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)
    }

    @Test
    fun zodiacWheelCast_andSelectCharm_updatesFocusedCharm() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 42)

        vm.selectSpread(CharmSpreadType.ZODIAC_WHEEL_12)
        vm.startConsultation()
        vm.castSpatial(EntropyTrigger(triggeredByShake = true))

        val complete = vm.uiState.value.phase as? CharmCastingDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(12, complete!!.evaluation.reading.drawnSymbols.size)

        val picked = complete.evaluation.placedItems.last().item.symbol
        vm.selectCharm(picked)
        assertEquals(
            picked.id,
            (vm.uiState.value.phase as CharmCastingDrawPhase.ReadingComplete).selectedCharmId
        )
    }
}
