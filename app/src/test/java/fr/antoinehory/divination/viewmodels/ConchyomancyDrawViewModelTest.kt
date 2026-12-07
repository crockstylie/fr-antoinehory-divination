package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.conchyomancy.CastConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.screens.conchyomancy.ConchyomancyDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class ConchyomancyDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): ConchyomancyDrawViewModel = ConchyomancyDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    private fun findObiSeed(targetOpenCount: Int): Int {
        val cast = CastConchyomancyUseCase(CastObjectsOnMatUseCase())
        val snap = EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L,
                nanoTime = 1L,
                uptimeNanos = 1L,
                rollCounter = 1,
                secureSaltHex = "ABCD"
            )
        ).snapshot
        for (seed in 1..2000) {
            val outcome = cast.castObiFour(Random(seed), snap)
            if (outcome.items.count { !it.isFaceDown } == targetOpenCount) {
                return seed
            }
        }
        error("Could not find Obi seed for $targetOpenCount open cowries")
    }

    @Test
    fun obiNeedsConfirmation_defersPersistenceUntilSecondThrowAndDoesNotDoubleSave() = runTest {
        val alafiaSeed = findObiSeed(targetOpenCount = 4)
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = alafiaSeed)

        vm.selectSpread(ConchyomancySpreadType.CONCHY_OBI_FOUR)
        vm.startConsultation()
        vm.castCowries(EntropyTrigger(touchX = 120f, touchY = 300f, pressDurationMs = 30L))

        val pendingPhase = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(pendingPhase)
        assertEquals(ObiFigure.ALAFIA, pendingPhase!!.evaluation.obiPrimary)
        assertTrue(pendingPhase.evaluation.obiNeedsConfirmation)
        // Not saved yet while waiting for confirmation throw
        assertEquals(0, launchRepo.currentLogs.size)
        assertEquals(0, readingRepo.currentReadings.size)

        // Cast 2nd confirmation throw -> persists 8 cowries once
        vm.handleInteractionTrigger(EntropyTrigger(triggeredByShake = true))
        val confirmedPhase = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(confirmedPhase)
        assertFalse(confirmedPhase!!.evaluation.obiNeedsConfirmation)
        assertNotNull(confirmedPhase.evaluation.obiConfirmation)
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(8, DrawnItemsJsonCodec.decode(readingRepo.currentReadings.first().drawnItemsJson).size)

        // Calling commitPendingObiIfNeeded afterward must be a no-op
        vm.commitPendingObiIfNeeded()
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)
    }

    @Test
    fun obiPending_commitsOnceOnExitWithoutSecondThrow() = runTest {
        val etawaSeed = findObiSeed(targetOpenCount = 3)
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = etawaSeed)

        vm.selectSpread(ConchyomancySpreadType.CONCHY_OBI_FOUR)
        vm.startConsultation()
        vm.castCowries(EntropyTrigger(touchX = 100f, touchY = 200f))

        val pendingPhase = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(pendingPhase)
        assertEquals(ObiFigure.ETAWA, pendingPhase!!.evaluation.obiPrimary)
        assertTrue(pendingPhase.evaluation.obiNeedsConfirmation)
        assertEquals(0, launchRepo.currentLogs.size)

        vm.resetToSpreadSelection()
        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(1, readingRepo.currentReadings.size)
        assertEquals(4, DrawnItemsJsonCodec.decode(readingRepo.currentReadings.first().drawnItemsJson).size)
    }

    @Test
    fun oduDoubleMode_castsTwicePersists32SpatialCoordsAndReplaysExactly() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 42)

        vm.selectSpread(ConchyomancySpreadType.CONCHY_ODU_SIXTEEN)
        vm.toggleDoubleOduMode(true)
        vm.startConsultation()
        assertEquals(ConchyomancyDrawPhase.CastingOrDrawing, vm.uiState.value.phase)

        // 1st cast of 16 cowries stays in CastingOrDrawing with firstOduPreview populated
        vm.castCowries(EntropyTrigger(touchX = 240f, touchY = 480f, pressDurationMs = 35L))
        assertEquals(ConchyomancyDrawPhase.CastingOrDrawing, vm.uiState.value.phase)
        assertNotNull(vm.uiState.value.firstOduPreview)
        assertEquals(0, launchRepo.currentLogs.size)

        // 2nd cast of 16 cowries completes 256-path reading
        vm.castCowries(EntropyTrigger(triggeredByShake = true))
        val complete = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertTrue(complete!!.evaluation.isDoubleOduMode)
        assertNotNull(complete.evaluation.doublePathNumber)
        assertEquals(32, complete.evaluation.reading.drawnSymbols.size)

        assertEquals(1, launchRepo.currentLogs.size)
        assertEquals(GameType.CONCHYOMANCY, launchRepo.currentLogs.first().gameType)
        assertTrue(launchRepo.currentLogs.first().result.startsWith("${ConchyomancySpreadType.CONCHY_ODU_SIXTEEN.id}:"))

        assertEquals(1, readingRepo.currentReadings.size)
        val savedReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.CONCHYOMANCY.name, savedReading.systemType)
        val decoded = DrawnItemsJsonCodec.decode(savedReading.drawnItemsJson)
        assertEquals(32, decoded.size)
        assertTrue(decoded.all { it.x != null && it.y != null && it.zone != null && it.angleDeg != null })

        // Replay from saved reading restores both mats accurately
        vm.resetToSpreadSelection()
        vm.openRecentReading(savedReading)
        val replayed = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertEquals(complete.evaluation.oduPrimary, replayed!!.evaluation.oduPrimary)
        assertEquals(complete.evaluation.oduSecondary, replayed.evaluation.oduSecondary)
        assertEquals(complete.evaluation.doublePathNumber, replayed.evaluation.doublePathNumber)
        assertEquals(
            complete.evaluation.primaryMatOutcome?.items?.map { Triple(it.symbol.id, it.x, it.isFaceDown) },
            replayed.evaluation.primaryMatOutcome?.items?.map { Triple(it.symbol.id, it.x, it.isFaceDown) }
        )
    }

    @Test
    fun crossEight_andShellPick_persistCleanly() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 77)

        vm.selectSpread(ConchyomancySpreadType.CONCHY_CROSS_EIGHT)
        vm.startConsultation()
        vm.castCowries(EntropyTrigger(triggeredByShake = true))

        val crossComplete = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(crossComplete)
        assertEquals(4, crossComplete!!.evaluation.crossAxes.size)
        assertEquals(8, crossComplete.evaluation.reading.drawnSymbols.size)
        assertEquals(1, launchRepo.currentLogs.size)

        vm.resetToSpreadSelection()
        vm.selectSpread(ConchyomancySpreadType.CONCHY_SHELL_PICK)
        vm.startConsultation()

        vm.pickSpecificShell(ShellSymbol.COWRIE, EntropyTrigger(touchX = 10f, touchY = 20f))
        assertEquals(1, vm.uiState.value.drawnShells.size)
        assertFalse(ShellSymbol.COWRIE in vm.uiState.value.availableShells)

        vm.drawNextShellFromShake(EntropyTrigger(triggeredByShake = true))
        assertEquals(2, vm.uiState.value.drawnShells.size)

        vm.pickSpecificShell(vm.uiState.value.availableShells.first(), EntropyTrigger(touchX = 30f, touchY = 40f))
        val shellComplete = vm.uiState.value.phase as? ConchyomancyDrawPhase.ReadingComplete
        assertNotNull(shellComplete)
        assertEquals(3, shellComplete!!.evaluation.reading.drawnSymbols.size)
        assertEquals(3, shellComplete.evaluation.reading.drawnSymbols.map { it.symbol }.toSet().size)
        assertEquals(2, launchRepo.currentLogs.size)
        assertEquals(2, readingRepo.currentReadings.size)
    }
}
