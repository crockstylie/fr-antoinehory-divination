package fr.antoinehory.divination.viewmodels

import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.domain.divination.kaucim.InterpretKauCimUseCase
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.fakes.FakeDivinationReadingRepository
import fr.antoinehory.divination.fakes.FakeLaunchLogRepository
import fr.antoinehory.divination.fakes.MainDispatcherRule
import fr.antoinehory.divination.ui.divination.kaucim.parseKauCimLaunchLogResult
import fr.antoinehory.divination.ui.screens.kaucim.KauCimDrawPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

class KauCimDrawViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class ScriptedRandom(
        private val ints: List<Int> = emptyList(),
        private val booleans: List<Boolean> = emptyList()
    ) : Random() {
        private var intIdx = 0
        private var boolIdx = 0

        override fun nextBits(bitCount: Int): Int = 0

        override fun nextInt(until: Int): Int {
            val raw = ints.getOrElse(intIdx++) { 0 }
            return ((raw % until) + until) % until
        }

        override fun nextBoolean(): Boolean {
            return booleans.getOrElse(boolIdx++) { true }
        }
    }

    @Test
    fun templeRitual_yinJiaoExcludesStick_xiaoJiaoRethrows_shengJiaoPersistsAndReplays() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        // 1st draw index 0 -> Lot #1; 2nd draw index 17 -> (1..100 \ {1})[17] = Lot #19
        // Jiaobei 1: (false, false) = YIN_JIAO
        // Jiaobei 2: (true, true) = XIAO_JIAO
        // Jiaobei 3: (true, false) = SHENG_JIAO
        val scripted = ScriptedRandom(
            ints = listOf(0, 17),
            booleans = listOf(false, false, true, true, true, false)
        )
        val vm = KauCimDrawViewModel(
            launchLogRepository = launchRepo,
            divinationReadingRepository = readingRepo,
            revealTransitionDelayMs = 0L,
            random = scripted
        )

        vm.selectTopic(KauCimTopic.CAREER)
        vm.startConsultation()
        assertEquals(KauCimDrawPhase.ShakingTube, vm.uiState.value.phase)

        // Draw first stick (#1)
        vm.shakeQiantong(EntropyTrigger(touchX = 100f, touchY = 200f))
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        val firstLot = vm.uiState.value.candidateLot
        assertNotNull(firstLot)
        assertEquals(1, firstLot!!.number)

        // Yin Jiao -> refuses stick #1 and returns to tube
        vm.throwJiaobei(EntropyTrigger(triggeredByShake = true))
        assertEquals(KauCimDrawPhase.ShakingTube, vm.uiState.value.phase)
        assertNull(vm.uiState.value.candidateLot)
        assertEquals(setOf(1), vm.uiState.value.excludedLotNumbers)
        assertEquals(1, vm.uiState.value.lastRejectedLot?.number)
        assertEquals(listOf(JiaobeiResult.YIN_JIAO), vm.uiState.value.jiaobeiHistory)

        // Draw second stick (cannot be #1)
        vm.shakeQiantong(EntropyTrigger(triggeredByShake = true))
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        val secondLot = vm.uiState.value.candidateLot
        assertNotNull(secondLot)
        assertEquals(19, secondLot!!.number)

        // Xiao Jiao -> stays on stick #19 for rethrow
        vm.throwJiaobei(EntropyTrigger(touchX = 140f, touchY = 240f))
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        assertEquals(JiaobeiResult.XIAO_JIAO, vm.uiState.value.lastJiaobeiOutcome?.result)
        assertEquals(0, vm.uiState.value.consecutiveShengCount)

        // Sheng Jiao -> validates stick #19 and persists
        vm.throwJiaobei(EntropyTrigger(touchX = 160f, touchY = 260f))
        val complete = vm.uiState.value.phase as? KauCimDrawPhase.ReadingComplete
        assertNotNull(complete)
        assertEquals(19, complete!!.evaluation.lot.number)
        assertEquals(KauCimTopic.CAREER, complete.evaluation.topic)
        assertEquals(1, complete.evaluation.rejectedLotsCount)
        assertEquals(
            listOf(JiaobeiResult.YIN_JIAO, JiaobeiResult.XIAO_JIAO, JiaobeiResult.SHENG_JIAO),
            complete.evaluation.jiaobeiThrows
        )
        assertFalse(complete.evaluation.wasDirectBypass)

        assertEquals(1, launchRepo.currentLogs.size)
        val log = launchRepo.currentLogs.first()
        assertEquals(GameType.KAU_CIM, log.gameType)
        val parsed = parseKauCimLaunchLogResult(log.result)
        assertEquals(KauCimSpreadType.TEMPLE_RITUAL, parsed.spread)
        assertEquals(19, parsed.lot?.number)
        assertEquals(KauCimTopic.CAREER, parsed.topic)
        assertEquals(1, parsed.rejectedLotsCount)
        assertEquals(3, parsed.jiaobeiThrows.size)

        assertEquals(1, readingRepo.currentReadings.size)
        val savedReading = readingRepo.currentReadings.first()
        assertEquals(DivinationSystem.KAU_CIM.name, savedReading.systemType)
        val decoded = DrawnItemsJsonCodec.decode(savedReading.drawnItemsJson)
        assertEquals(1, decoded.size)
        val meta = InterpretKauCimUseCase.decodeZoneMeta(decoded.first().zone)
        assertEquals(KauCimTopic.CAREER, meta.topic)
        assertEquals(1, meta.rejectedLotsCount)

        // Exact Room replay
        vm.resetToSpreadSelection()
        assertEquals(KauCimDrawPhase.ChoosingSpread, vm.uiState.value.phase)

        vm.openRecentReading(savedReading)
        val replayed = vm.uiState.value.phase as? KauCimDrawPhase.ReadingComplete
        assertNotNull(replayed)
        assertFalse(replayed!!.animateReveal)
        assertEquals(19, replayed.evaluation.lot.number)
        assertEquals(KauCimTopic.CAREER, replayed.evaluation.topic)
        assertEquals(1, replayed.evaluation.rejectedLotsCount)
        assertEquals(complete.evaluation.jiaobeiThrows, replayed.evaluation.jiaobeiThrows)
    }

    @Test
    fun puristThreeShengJiaoMode_resetsStreakOnXiaoJiaoAndSupportsDirectValidationAndQuickDraw() = runTest {
        val launchRepo = FakeLaunchLogRepository()
        val readingRepo = FakeDivinationReadingRepository()
        // Quick draw index 63 -> Lot #64 (SHANG_SHANG)
        // Purist mode: draw index 35 -> Lot #36; then SHENG, SHENG, XIAO (resets streak), then validateDirectly
        val scripted = ScriptedRandom(
            ints = listOf(63, 35),
            booleans = listOf(
                true, false,  // SHENG_JIAO (1/3)
                false, true,  // SHENG_JIAO (2/3)
                true, true    // XIAO_JIAO (resets streak to 0)
            )
        )
        val vm = KauCimDrawViewModel(
            launchLogRepository = launchRepo,
            divinationReadingRepository = readingRepo,
            revealTransitionDelayMs = 0L,
            random = scripted
        )

        // 1) Quick Draw skips Jiaobei
        vm.selectSpread(KauCimSpreadType.QUICK_DRAW)
        vm.selectTopic(KauCimTopic.LOVE)
        vm.startConsultation()
        vm.shakeQiantong(EntropyTrigger(touchX = 80f, touchY = 90f))

        val quickComplete = vm.uiState.value.phase as? KauCimDrawPhase.ReadingComplete
        assertNotNull(quickComplete)
        assertEquals(KauCimSpreadType.QUICK_DRAW, quickComplete!!.evaluation.spread)
        assertEquals(64, quickComplete.evaluation.lot.number)
        assertEquals(KauCimTopic.LOVE, quickComplete.evaluation.topic)
        assertTrue(quickComplete.evaluation.jiaobeiThrows.isEmpty())

        // 2) Purist 3-Sheng-Jiao mode + Validate Directly bypass
        vm.resetToSpreadSelection()
        vm.selectSpread(KauCimSpreadType.TEMPLE_RITUAL)
        vm.toggleRequireThreeShengJiao(true)
        assertTrue(vm.uiState.value.requireThreeShengJiao)

        vm.startConsultation()
        vm.shakeQiantong(EntropyTrigger(touchX = 50f, touchY = 50f))
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)

        vm.throwJiaobei()
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        assertEquals(1, vm.uiState.value.consecutiveShengCount)

        vm.throwJiaobei()
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        assertEquals(2, vm.uiState.value.consecutiveShengCount)

        vm.throwJiaobei() // XIAO_JIAO resets streak
        assertEquals(KauCimDrawPhase.JiaobeiConfirmation, vm.uiState.value.phase)
        assertEquals(0, vm.uiState.value.consecutiveShengCount)

        vm.validateDirectly()
        val bypassComplete = vm.uiState.value.phase as? KauCimDrawPhase.ReadingComplete
        assertNotNull(bypassComplete)
        assertEquals(36, bypassComplete!!.evaluation.lot.number)
        assertTrue(bypassComplete.evaluation.requireThreeShengJiao)
        assertEquals(2, launchRepo.currentLogs.size)
        assertEquals(2, readingRepo.currentReadings.size)
        assertTrue(readingRepo.currentReadings.first { it.spreadId == KauCimSpreadType.TEMPLE_RITUAL.id }.allowReversals)
    }
}
