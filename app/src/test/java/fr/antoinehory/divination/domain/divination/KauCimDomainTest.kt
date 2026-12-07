package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.kaucim.DrawKauCimStickUseCase
import fr.antoinehory.divination.domain.divination.kaucim.InterpretKauCimUseCase
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic
import fr.antoinehory.divination.domain.divination.kaucim.ThrowJiaobeiUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class KauCimDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "KAUCIM01"
            )
        ).snapshot
    }

    @Test
    fun kauCimLots_100EntriesHaveExactTempleGradeDistributionAndChineseNumerals() {
        assertEquals(100, KauCimLots.ALL_100.size)
        assertEquals((1..100).toList(), KauCimLots.ALL_100.map { it.number })
        assertEquals(100, KauCimLots.ALL_100.map { it.id }.toSet().size)

        assertEquals(6, KauCimLots.ALL_100.count { it.grade == KauCimFortuneGrade.SHANG_SHANG })
        assertEquals(24, KauCimLots.ALL_100.count { it.grade == KauCimFortuneGrade.SHANG_JI })
        assertEquals(30, KauCimLots.ALL_100.count { it.grade == KauCimFortuneGrade.ZHONG_JI })
        assertEquals(26, KauCimLots.ALL_100.count { it.grade == KauCimFortuneGrade.ZHONG_PING })
        assertEquals(14, KauCimLots.ALL_100.count { it.grade == KauCimFortuneGrade.XIA_XIA })

        assertEquals(
            100f,
            KauCimFortuneGrade.entries.sumOf { it.theoreticalPercent.toDouble() }.toFloat(),
            0.001f
        )

        assertEquals("第一籤", KauCimLots.toChineseStickLabel(1))
        assertEquals("第十籤", KauCimLots.toChineseStickLabel(10))
        assertEquals("第十八籤", KauCimLots.toChineseStickLabel(18))
        assertEquals("第二十籤", KauCimLots.toChineseStickLabel(20))
        assertEquals("第六十四籤", KauCimLots.toChineseStickLabel(64))
        assertEquals("第一百籤", KauCimLots.toChineseStickLabel(100))

        assertEquals("LOT_001", KauCimLots.fromNumber(1)?.id)
        assertEquals(100, KauCimLots.fromId("LOT_100")?.number)
    }

    @Test
    fun drawKauCimStickUseCase_excludesRejectedLotsAndFallsBackIfAllExcluded() {
        val useCase = DrawKauCimStickUseCase()
        val snapshot = testSnapshot()
        val excluded = (1..99).toSet()

        val outcome = useCase(
            excludedLotNumbers = excluded,
            entropySnapshot = snapshot,
            randomOverride = Random(123)
        )
        assertEquals(100, outcome.lot.number)
        assertEquals(0, outcome.remainingPoolSize)

        val fallback = useCase(
            excludedLotNumbers = (1..100).toSet(),
            entropySnapshot = snapshot,
            randomOverride = Random(456)
        )
        assertNotNull(fallback.lot)
        assertEquals(99, fallback.remainingPoolSize)
    }

    @Test
    fun throwJiaobeiUseCase_follows50_25_25DistributionOverManyThrows() {
        val useCase = ThrowJiaobeiUseCase()
        val snapshot = testSnapshot()
        val rng = Random(2026)
        val counts = mutableMapOf<JiaobeiResult, Int>()
        val total = 4000

        repeat(total) {
            val outcome = useCase(entropySnapshot = snapshot, randomOverride = rng)
            counts[outcome.result] = (counts[outcome.result] ?: 0) + 1
            when (outcome.result) {
                JiaobeiResult.SHENG_JIAO -> assertTrue(outcome.firstBlockYang != outcome.secondBlockYang)
                JiaobeiResult.XIAO_JIAO -> assertTrue(outcome.firstBlockYang && outcome.secondBlockYang)
                JiaobeiResult.YIN_JIAO -> assertFalse(outcome.firstBlockYang || outcome.secondBlockYang)
            }
        }

        val shengRatio = (counts[JiaobeiResult.SHENG_JIAO] ?: 0).toDouble() / total
        val xiaoRatio = (counts[JiaobeiResult.XIAO_JIAO] ?: 0).toDouble() / total
        val yinRatio = (counts[JiaobeiResult.YIN_JIAO] ?: 0).toDouble() / total

        assertEquals(0.50, shengRatio, 0.035)
        assertEquals(0.25, xiaoRatio, 0.03)
        assertEquals(0.25, yinRatio, 0.03)
    }

    @Test
    fun interpretKauCimUseCase_mapsGradesFluidityTopicAndZoneCodecRoundTrip() {
        val useCase = InterpretKauCimUseCase()
        val lot1 = KauCimLots.fromNumber(1)!!
        val lot7 = KauCimLots.fromNumber(7)!!
        val snapshot = testSnapshot(9)

        assertEquals(FluidityLevel.FLOWING, InterpretKauCimUseCase.gradeToFluidity(KauCimFortuneGrade.SHANG_SHANG))
        assertEquals(FluidityLevel.FLOWING, InterpretKauCimUseCase.gradeToFluidity(KauCimFortuneGrade.SHANG_JI))
        assertEquals(FluidityLevel.BALANCED, InterpretKauCimUseCase.gradeToFluidity(KauCimFortuneGrade.ZHONG_JI))
        assertEquals(FluidityLevel.BALANCED, InterpretKauCimUseCase.gradeToFluidity(KauCimFortuneGrade.ZHONG_PING))
        assertEquals(FluidityLevel.CHALLENGING, InterpretKauCimUseCase.gradeToFluidity(KauCimFortuneGrade.XIA_XIA))

        val eval = useCase(
            spread = KauCimSpreadType.TEMPLE_RITUAL,
            lot = lot1,
            topic = KauCimTopic.CAREER,
            jiaobeiThrows = listOf(JiaobeiResult.YIN_JIAO, JiaobeiResult.XIAO_JIAO, JiaobeiResult.SHENG_JIAO),
            rejectedLotsCount = 1,
            requireThreeShengJiao = true,
            entropySnapshot = snapshot
        )

        assertEquals(DivinationSystem.KAU_CIM, eval.reading.system)
        assertEquals(KauCimFortuneGrade.SHANG_SHANG, eval.grade)
        assertEquals(FluidityLevel.FLOWING, eval.reading.synthesis.fluidityLevel)
        assertEquals(lot1.careerResKey, eval.reading.synthesis.synergyKey)
        assertFalse(eval.wasDirectBypass)

        val encodedZone = eval.reading.drawnSymbols.first().spatialZone
        val decodedMeta = InterpretKauCimUseCase.decodeZoneMeta(encodedZone)
        assertEquals(KauCimTopic.CAREER, decodedMeta.topic)
        assertEquals(
            listOf(JiaobeiResult.YIN_JIAO, JiaobeiResult.XIAO_JIAO, JiaobeiResult.SHENG_JIAO),
            decodedMeta.jiaobeiThrows
        )
        assertEquals(1, decodedMeta.rejectedLotsCount)

        val bypassEval = useCase(
            spread = KauCimSpreadType.TEMPLE_RITUAL,
            lot = lot7,
            topic = KauCimTopic.GENERAL,
            jiaobeiThrows = listOf(JiaobeiResult.XIAO_JIAO),
            rejectedLotsCount = 0,
            requireThreeShengJiao = false,
            entropySnapshot = snapshot
        )
        assertTrue(bypassEval.wasDirectBypass)
        assertEquals(lot7.grade.adviceResKey, bypassEval.reading.synthesis.synergyKey)
        assertEquals(FluidityLevel.CHALLENGING, bypassEval.reading.synthesis.fluidityLevel)
    }
}
