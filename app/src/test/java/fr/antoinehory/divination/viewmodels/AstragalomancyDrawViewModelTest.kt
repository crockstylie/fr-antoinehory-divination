package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.divination.astragalomancy.parseAstragalLaunchLogResult
import fr.antoinehory.divination.ui.screens.astragalomancy.AstragalomancyDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class AstragalomancyDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        launchRepo: FakeLaunchLogRepository = FakeLaunchLogRepository(),
        readingRepo: FakeDivinationReadingRepository = FakeDivinationReadingRepository(),
        seed: Int = 2026
    ): AstragalomancyDrawViewModel = AstragalomancyDrawViewModel(
        launchLogRepository = launchRepo,
        divinationReadingRepository = readingRepo,
        revealTransitionDelayMs = 0L,
        random = Random(seed)
    )

    @Test
    fun bouraCast_persistsRoomAndLaunchLogAndSupportsBoneSelectionAndReplay() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 42)

        assertEquals(AstragalSpreadType.BOURA_4, vm.uiState.value.selectedSpread)
        assertTrue(vm.uiState.value.realisticPhysics)

        vm.toggleRealisticPhysics(false)
        assertFalse(vm.uiState.value.realisticPhysics)

        vm.startConsultation()
        assertEquals(AstragalomancyDrawPhase.Casting, vm.uiState.value.phase)

        vm.castAstragals(EntropyTrigger(touchX = 120f, touchY = 260f, pressDurationMs = 30L))

        val complete = vm.uiState.value.phase as? AstragalomancyDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(4, complete!!.evaluation.tokens.size)
        assertNotNull(complete.evaluation.bouraEntry)
        assertFalse(complete.evaluation.realisticPhysics)
        assertEquals(0, complete.selectedBoneSlotIndex)

        vm.selectBoneSlot(2)
        val afterSelect = vm.uiState.value.phase as AstragalomancyDrawPhase.ReadingComplete
        assertEquals(2, afterSelect.selectedBoneSlotIndex)

        assertEquals(1, launchRepo.currentLogs.size)
        val log = launchRepo.currentLogs.first()
        assertEquals(GameType.ASTRAGALOMANCY, log.gameType)
        val parsedLog = parseAstragalLaunchLogResult(log.result)
        assertEquals(AstragalSpreadType.BOURA_4, parsedLog.spread)
        assertEquals(complete.evaluation.bouraEntry, parsedLog.bouraEntry)
        assertFalse(parsedLog.realisticPhysics)

        assertEquals(1, readingRepo.currentReadings.size)
        val savedReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.ASTRAGALOMANCY.name, savedReading.systemType)
        assertFalse(savedReading.allowReversals)
        val decoded = DrawnItemsJsonCodec.decode(savedReading.drawnItemsJson)
        assertEquals(4, decoded.size)
        assertTrue(decoded.all { it.x != null && it.y != null && it.angleDeg != null })

        vm.resetToSpreadSelection()
        assertEquals(AstragalomancyDrawPhase.ChoosingSpread, vm.uiState.value.phase)

        vm.openRecentReading(savedReading)
        val replayed = vm.uiState.value.phase as? AstragalomancyDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertFalse(replayed!!.animateCast)
        assertEquals(complete.evaluation.bouraEntry, replayed.evaluation.bouraEntry)
        assertEquals(
            complete.evaluation.tokens.map { Triple(it.face, it.x, it.y) },
            replayed.evaluation.tokens.map { Triple(it.face, it.x, it.y) }
        )
    }

    @Test
    fun asiaMinorAndAlphabetCasts_persistAndReplayExactGreekLetterOrder() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        val vm = createViewModel(launchRepo, readingRepo, seed = 99)

        // Asia Minor 5 bones
        vm.selectSpread(AstragalSpreadType.ASIA_MINOR_5)
        vm.startConsultation()
        vm.castAstragals(EntropyTrigger(triggeredByShake = true))

        val asiaComplete = vm.uiState.value.phase as? AstragalomancyDrawPhase.ReadingComplete
        assertNotNull(asiaComplete)
        assertEquals(5, asiaComplete!!.evaluation.tokens.size)
        assertNotNull(asiaComplete.evaluation.asiaMinorEntry)
        assertNotNull(asiaComplete.evaluation.recommendedDomain)

        // Alphabet 24 (4 bones ordered)
        vm.resetToSpreadSelection()
        vm.selectSpread(AstragalSpreadType.ALPHABET_24)
        vm.startConsultation()
        vm.castAstragals(EntropyTrigger(touchX = 200f, touchY = 300f))

        val alphaComplete = vm.uiState.value.phase as? AstragalomancyDrawPhase.ReadingComplete
        assertNotNull(alphaComplete)
        assertEquals(4, alphaComplete!!.evaluation.tokens.size)
        assertNotNull(alphaComplete.evaluation.greekLetter)

        assertEquals(2, launchRepo.currentLogs.size)
        assertEquals(2, readingRepo.currentReadings.size)

        val alphaSaved = readingRepo.currentReadings.first { it.spreadId == AstragalSpreadType.ALPHABET_24.id }
        vm.resetToSpreadSelection()
        vm.openRecentReading(alphaSaved)

        val alphaReplayed = vm.uiState.value.phase as? AstragalomancyDrawPhase.ReadingComplete
        assertNotNull(alphaReplayed)
        assertEquals(alphaComplete.evaluation.greekLetter, alphaReplayed!!.evaluation.greekLetter)
        assertEquals(alphaComplete.evaluation.deity, alphaReplayed.evaluation.deity)
    }
}
