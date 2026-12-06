package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.yijing.CastYiJingLineUseCase
import fr.antoinehory.divination.domain.divination.yijing.InterpretYiJingReadingUseCase
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineValue
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingMutantRule
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class YiJingDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "AABBCCDD"
            )
        ).snapshot
    }

    private fun buildLines(vararg values: YiJingLineValue): List<DrawnSymbol<YiJingLineSymbol>> {
        val slots = YiJingSpreadType.THREE_COINS.slots
        return values.mapIndexed { index, value ->
            DrawnSymbol(
                symbol = YiJingLineSymbol.fromValue(value),
                slot = slots[index],
                isReversed = value.isMutant,
                drawOrder = index,
                entropySnapshot = testSnapshot(index + 1)
            )
        }
    }

    @Test
    fun kingWenMatrix_has64UniqueBijectiveHexagramsAndExactHiddenFigures() {
        val all = YiJingHexagram.ALL_HEXAGRAMS
        assertEquals(64, all.size)
        assertEquals((1..64).toList(), all.map { it.number })
        assertEquals(64, all.map { it.id }.toSet().size)

        // Every (lowerTrigram, upperTrigram) pair among 8x8 = 64 appears exactly once
        val pairs = all.map { it.lowerTrigram to it.upperTrigram }.toSet()
        assertEquals(64, pairs.size)

        // Unicode range U+4DC0..U+4DFF
        assertEquals("\u4DC0", all.first().unicodeSymbol)
        assertEquals("\u4DFF", all.last().unicodeSymbol)

        // Classical King Wen landmarks
        val hex1 = requireNotNull(YiJingHexagram.fromNumber(1))
        assertEquals(YiJingTrigram.QIAN to YiJingTrigram.QIAN, hex1.lowerTrigram to hex1.upperTrigram)
        assertEquals(1, hex1.nuclearHexagramNumber)
        assertEquals(2, hex1.oppositeHexagramNumber)

        val hex2 = requireNotNull(YiJingHexagram.fromNumber(2))
        assertEquals(YiJingTrigram.KUN to YiJingTrigram.KUN, hex2.lowerTrigram to hex2.upperTrigram)
        assertEquals(2, hex2.nuclearHexagramNumber)
        assertEquals(1, hex2.oppositeHexagramNumber)

        // #11 Tai: Qian (111) below, Kun (000) above -> nuclear = Dui(110) below + Zhen(100) above = #54, opposite = #12 Pi
        val hex11 = requireNotNull(YiJingHexagram.fromNumber(11))
        assertEquals(YiJingTrigram.QIAN to YiJingTrigram.KUN, hex11.lowerTrigram to hex11.upperTrigram)
        assertEquals(54, hex11.nuclearHexagramNumber)
        assertEquals(12, hex11.oppositeHexagramNumber)

        // #63 Ji Ji (101010): nuclear = Kan(010) below + Li(101) above = #64; opposite = #64
        val hex63 = requireNotNull(YiJingHexagram.fromNumber(63))
        assertEquals(64, hex63.nuclearHexagramNumber)
        assertEquals(64, hex63.oppositeHexagramNumber)

        // Involution check: opposite(opposite(h)) == h for all 64 hexagrams
        all.forEach { hex ->
            val opp = requireNotNull(YiJingHexagram.fromNumber(hex.oppositeHexagramNumber))
            assertEquals(hex.number, opp.oppositeHexagramNumber)
        }
    }

    @Test
    fun yijingSpreads_haveConsistent6BottomToTopSlots() {
        YiJingSpreadType.entries.forEach { spread ->
            assertEquals(DivinationSystem.YIJING, spread.system)
            assertEquals(6, spread.symbolCount)
            assertEquals(6, spread.slots.size)
            assertEquals((0..5).toList(), spread.slots.map { it.index })
            assertTrue(spread.intentionPromptResKey.isNotBlank())
        }
    }

    @Test
    fun castYiJingLine_threeCoins_matchesSymmetricOdds1_3_3_1() {
        val castUseCase = CastYiJingLineUseCase()
        val slot = YiJingSpreadType.THREE_COINS.slots.first()
        val random = Random(2026)
        val snapshot = testSnapshot(1)
        val total = 16_000
        val counts = mutableMapOf<YiJingLineValue, Int>()

        repeat(total) { i ->
            val outcome = castUseCase(YiJingMethod.THREE_COINS, slot, i, random, snapshot)
            assertEquals(3, outcome.coinValues.size)
            assertTrue(outcome.coinValues.all { it == 2 || it == 3 })
            assertEquals(outcome.lineValue.numericValue, outcome.coinValues.sum())
            counts[outcome.lineValue] = (counts[outcome.lineValue] ?: 0) + 1
        }

        assertEquals(0.125, (counts[YiJingLineValue.OLD_YIN] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.375, (counts[YiJingLineValue.YOUNG_YANG] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.375, (counts[YiJingLineValue.YOUNG_YIN] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.125, (counts[YiJingLineValue.OLD_YANG] ?: 0) / total.toDouble(), 0.015)
    }

    @Test
    fun castYiJingLine_yarrowStalks_matchesTraditionalOdds1_5_7_3() {
        val castUseCase = CastYiJingLineUseCase()
        val slot = YiJingSpreadType.YARROW_STALKS.slots.first()
        val random = Random(4242)
        val snapshot = testSnapshot(1)
        val total = 16_000
        val counts = mutableMapOf<YiJingLineValue, Int>()

        repeat(total) { i ->
            val outcome = castUseCase(YiJingMethod.YARROW_STALKS, slot, i, random, snapshot)
            assertEquals(3, outcome.stalkRemainders.size)
            assertTrue(outcome.stalkRemainders[0] in setOf(5, 9))
            assertTrue(outcome.stalkRemainders[1] in setOf(4, 8))
            assertTrue(outcome.stalkRemainders[2] in setOf(4, 8))
            val computedSum = outcome.stalkRemainders.mapIndexed { idx, rem ->
                val isSmall = if (idx == 0) rem == 5 else rem == 4
                if (isSmall) 3 else 2
            }.sum()
            assertEquals(outcome.lineValue.numericValue, computedSum)
            counts[outcome.lineValue] = (counts[outcome.lineValue] ?: 0) + 1
        }

        assertEquals(0.0625, (counts[YiJingLineValue.OLD_YIN] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.3125, (counts[YiJingLineValue.YOUNG_YANG] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.4375, (counts[YiJingLineValue.YOUNG_YIN] ?: 0) / total.toDouble(), 0.015)
        assertEquals(0.1875, (counts[YiJingLineValue.OLD_YANG] ?: 0) / total.toDouble(), 0.015)
    }

    @Test
    fun interpretYiJingReading_appliesAllClassicalMutantRules0To6() {
        val interpret = InterpretYiJingReadingUseCase()

        // 0 mutants -> STABLE_INITIAL, no mutated hexagram
        val r0 = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.YOUNG_YIN
            )
        )
        assertEquals(11, r0.initialHexagram.number)
        assertNull(r0.mutatedHexagram)
        assertEquals(YiJingMutantRule.STABLE_INITIAL, r0.mutantRule)
        assertTrue(r0.focusLineNumbers.isEmpty())
        assertEquals(FluidityLevel.FLOWING, r0.reading.synthesis.fluidityLevel)

        // 1 mutant (Line 3) -> focus [3]
        val r1 = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.YOUNG_YIN
            )
        )
        assertEquals(YiJingMutantRule.ONE_MUTANT, r1.mutantRule)
        assertEquals(listOf(3), r1.focusLineNumbers)
        assertEquals(19, r1.mutatedHexagram?.number)

        // 2 mutants (Lines 2, 5) -> upper mutant first [5, 2]
        val r2 = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.YOUNG_YIN
            )
        )
        assertEquals(YiJingMutantRule.TWO_MUTANTS, r2.mutantRule)
        assertEquals(listOf(5, 2), r2.focusLineNumbers)
        assertEquals(FluidityLevel.BALANCED, r2.reading.synthesis.fluidityLevel)

        // 3 mutants (Lines 1, 3, 6) -> middle mutant [3]
        val r3 = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.OLD_YIN
            )
        )
        assertEquals(YiJingMutantRule.THREE_MUTANTS, r3.mutantRule)
        assertEquals(listOf(3), r3.focusLineNumbers)

        // 4 mutants -> focus on 2 stable lines [2, 5]
        val r4 = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.YOUNG_YANG,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.OLD_YANG
            )
        )
        assertEquals(YiJingMutantRule.FOUR_MUTANTS, r4.mutantRule)
        assertEquals(listOf(2, 5), r4.focusLineNumbers)
        assertEquals(FluidityLevel.CHALLENGING, r4.reading.synthesis.fluidityLevel)

        // 5 mutants -> focus on single stable line [4]
        val r5 = interpret(
            YiJingMethod.YARROW_STALKS,
            buildLines(
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.YOUNG_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YANG
            )
        )
        assertEquals(YiJingMutantRule.FIVE_MUTANTS, r5.mutantRule)
        assertEquals(listOf(4), r5.focusLineNumbers)

        // 6 mutants: Qian (#1 -> #2)
        val r6Qian = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG
            )
        )
        assertEquals(1, r6Qian.initialHexagram.number)
        assertEquals(2, r6Qian.mutatedHexagram?.number)
        assertEquals(YiJingMutantRule.SIX_MUTANTS_QIAN, r6Qian.mutantRule)

        // 6 mutants: Kun (#2 -> #1)
        val r6Kun = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN
            )
        )
        assertEquals(2, r6Kun.initialHexagram.number)
        assertEquals(1, r6Kun.mutatedHexagram?.number)
        assertEquals(YiJingMutantRule.SIX_MUTANTS_KUN, r6Kun.mutantRule)

        // 6 mutants: Other (#11 -> #12)
        val r6Other = interpret(
            YiJingMethod.THREE_COINS,
            buildLines(
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YANG,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN,
                YiJingLineValue.OLD_YIN
            )
        )
        assertEquals(11, r6Other.initialHexagram.number)
        assertEquals(12, r6Other.mutatedHexagram?.number)
        assertEquals(YiJingMutantRule.SIX_MUTANTS_OTHER, r6Other.mutantRule)
    }
}
