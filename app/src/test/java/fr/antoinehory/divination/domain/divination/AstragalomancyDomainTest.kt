package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalAuguryGrade
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalCastOutcome
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalDeity
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalStructurePattern
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.CastAstragalToken
import fr.antoinehory.divination.domain.divination.astragalomancy.CastAstragalsUseCase
import fr.antoinehory.divination.domain.divination.astragalomancy.GreekOracleLetter
import fr.antoinehory.divination.domain.divination.astragalomancy.InterpretAstragalomancyUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AstragalomancyDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "ASTRA001"
            )
        ).snapshot
    }

    @Test
    fun facesAndOppositePairs_respectAnatomicalLawsAndWeights() {
        assertEquals(4, AstragalFace.entries.size)
        assertEquals(listOf(1, 3, 4, 6), AstragalFace.entries.map { it.value })
        AstragalFace.entries.forEach { face ->
            assertEquals(7, face.value + face.opposite.value)
        }
        assertEquals(1.0, AstragalFace.entries.sumOf { it.realisticWeight }, 1e-6)
        assertEquals(1.0, AstragalFace.entries.sumOf { it.equiprobableWeight }, 1e-6)
        assertEquals(0.10, AstragalFace.CHIOS_1.realisticWeight, 1e-6)
        assertEquals(0.40, AstragalFace.HYPTIOS_3.realisticWeight, 1e-6)
        assertEquals(0.40, AstragalFace.PRANES_4.realisticWeight, 1e-6)
        assertEquals(0.10, AstragalFace.KOOS_6.realisticWeight, 1e-6)
    }

    @Test
    fun boura35AndAsiaMinor56Tables_areExhaustiveUniqueAndLookupConsistent() {
        val values = listOf(1, 3, 4, 6)

        // Generate all C(4+4-1, 4) = 35 sorted 4-tuples
        val expectedBouraTuples = mutableSetOf<List<Int>>()
        for (a in values) for (b in values) for (c in values) for (d in values) {
            expectedBouraTuples.add(listOf(a, b, c, d).sorted())
        }
        assertEquals(35, expectedBouraTuples.size)
        assertEquals(35, AstragalTables.BOURA_35_LIST.size)
        assertEquals(expectedBouraTuples, AstragalTables.BOURA_35_LIST.map { it.faces }.toSet())
        assertEquals((1..35).toList(), AstragalTables.BOURA_35_LIST.map { it.index })

        expectedBouraTuples.forEach { tuple ->
            val entry = AstragalTables.lookupBoura(tuple.map { AstragalFace.fromValue(it)!! })
            assertEquals(tuple, entry.faces)
            assertEquals(tuple.sum(), entry.sum)
            assertEquals(entry, AstragalTables.BOURA_BY_KEY[entry.key])
        }

        // Generate all C(5+4-1, 5) = 56 sorted 5-tuples
        val expectedAsiaTuples = mutableSetOf<List<Int>>()
        for (a in values) for (b in values) for (c in values) for (d in values) for (e in values) {
            expectedAsiaTuples.add(listOf(a, b, c, d, e).sorted())
        }
        assertEquals(56, expectedAsiaTuples.size)
        assertEquals(56, AstragalTables.ASIA_MINOR_56_LIST.size)
        assertEquals(expectedAsiaTuples, AstragalTables.ASIA_MINOR_56_LIST.map { it.faces }.toSet())
        assertEquals((1..56).toList(), AstragalTables.ASIA_MINOR_56_LIST.map { it.index })

        expectedAsiaTuples.forEach { tuple ->
            val entry = AstragalTables.lookupAsiaMinor(tuple.map { AstragalFace.fromValue(it)!! })
            assertEquals(tuple, entry.faces)
            assertEquals(tuple.sum(), entry.sum)
            assertEquals(entry, AstragalTables.ASIA_MINOR_BY_KEY[entry.key])
        }
    }

    @Test
    fun greekAlphabet24_coversAll24LettersAcross256OrderedThrows() {
        assertEquals(24, GreekOracleLetter.entries.size)
        val seen = mutableSetOf<GreekOracleLetter>()
        for (f0 in AstragalFace.entries) {
            for (f1 in AstragalFace.entries) {
                for (f2 in AstragalFace.entries) {
                    for (f3 in AstragalFace.entries) {
                        seen.add(AstragalTables.lookupGreekLetter(listOf(f0, f1, f2, f3)))
                    }
                }
            }
        }
        assertEquals(GreekOracleLetter.entries.toSet(), seen)
    }

    @Test
    fun castAstragalsUseCase_respectsRealisticAndEquiprobableDistributions() {
        val castUseCase = CastAstragalsUseCase()

        val realisticCounts = mutableMapOf<AstragalFace, Int>().withDefault { 0 }
        repeat(600) { i ->
            val outcome = castUseCase(
                spread = AstragalSpreadType.BOURA_4,
                realisticPhysics = true,
                entropySnapshot = testSnapshot(i + 1),
                randomOverride = Random(1000 + i)
            )
            assertEquals(4, outcome.tokens.size)
            outcome.tokens.forEach { token ->
                realisticCounts[token.face] = realisticCounts.getValue(token.face) + 1
                assertTrue(token.x in -0.8f..0.8f)
                assertTrue(token.y in -0.8f..0.8f)
            }
        }
        val totalReal = realisticCounts.values.sum().toDouble()
        assertEquals(2400.0, totalReal, 1e-6)
        assertTrue(realisticCounts.getValue(AstragalFace.CHIOS_1) / totalReal in 0.07..0.14)
        assertTrue(realisticCounts.getValue(AstragalFace.KOOS_6) / totalReal in 0.07..0.14)
        assertTrue(realisticCounts.getValue(AstragalFace.HYPTIOS_3) / totalReal in 0.35..0.45)
        assertTrue(realisticCounts.getValue(AstragalFace.PRANES_4) / totalReal in 0.35..0.45)

        val uniformCounts = mutableMapOf<AstragalFace, Int>().withDefault { 0 }
        repeat(480) { i ->
            val outcome = castUseCase(
                spread = AstragalSpreadType.ASIA_MINOR_5,
                realisticPhysics = false,
                entropySnapshot = testSnapshot(2000 + i),
                randomOverride = Random(5000 + i)
            )
            assertEquals(5, outcome.tokens.size)
            outcome.tokens.forEach { token ->
                uniformCounts[token.face] = uniformCounts.getValue(token.face) + 1
            }
        }
        val totalUniform = uniformCounts.values.sum().toDouble()
        assertEquals(2400.0, totalUniform, 1e-6)
        AstragalFace.entries.forEach { face ->
            val ratio = uniformCounts.getValue(face) / totalUniform
            assertTrue("Expected ~0.25 for $face, got $ratio", ratio in 0.21..0.29)
        }
    }

    @Test
    fun interpretAstragalomancyUseCase_evaluatesBouraAphroditeKyonAsiaMinorAndAlphabet() {
        val interpret = InterpretAstragalomancyUseCase()
        val snap = testSnapshot(99)

        fun outcomeOf(spread: AstragalSpreadType, faces: List<AstragalFace>, realistic: Boolean = true) =
            AstragalCastOutcome(
                spread = spread,
                realisticPhysics = realistic,
                tokens = faces.mapIndexed { idx, face ->
                    CastAstragalToken(idx, face, 0.1f * idx, -0.1f * idx, 10f * idx)
                },
                entropySnapshot = snap
            )

        // 1) Boura Aphrodite (1, 3, 4, 6) in unsorted order
        val aphroditeEval = interpret(
            outcomeOf(
                AstragalSpreadType.BOURA_4,
                listOf(AstragalFace.KOOS_6, AstragalFace.CHIOS_1, AstragalFace.PRANES_4, AstragalFace.HYPTIOS_3)
            )
        )
        assertEquals(DivinationSystem.ASTRAGALOMANCY, aphroditeEval.reading.system)
        assertEquals(14, aphroditeEval.sum)
        assertEquals(AstragalDeity.APHRODITE, aphroditeEval.deity)
        assertEquals(AstragalAuguryGrade.AUSPICIOUS, aphroditeEval.grade)
        assertEquals(AstragalStructurePattern.APHRODITE_ALL_DISTINCT, aphroditeEval.structurePattern)
        assertEquals(FluidityLevel.FLOWING, aphroditeEval.reading.synthesis.fluidityLevel)
        assertEquals("BOURA_B_1_3_4_6", aphroditeEval.reading.synthesis.dominantGroupKey)
        assertNotNull(aphroditeEval.bouraEntry)
        assertNull(aphroditeEval.asiaMinorEntry)
        assertNull(aphroditeEval.greekLetter)

        // 2) Boura Kyon (1, 1, 1, 1)
        val kyonEval = interpret(
            outcomeOf(AstragalSpreadType.BOURA_4, List(4) { AstragalFace.CHIOS_1 })
        )
        assertEquals(4, kyonEval.sum)
        assertEquals(AstragalDeity.KYON, kyonEval.deity)
        assertEquals(AstragalAuguryGrade.UNFAVORABLE, kyonEval.grade)
        assertEquals(AstragalStructurePattern.PURE_QUAD_OR_QUINTET, kyonEval.structurePattern)
        assertEquals(FluidityLevel.CHALLENGING, kyonEval.reading.synthesis.fluidityLevel)

        // 3) Asia Minor 5 (3, 3, 4, 4, 4) -> Full House, Themis
        val asiaEval = interpret(
            outcomeOf(
                AstragalSpreadType.ASIA_MINOR_5,
                listOf(AstragalFace.PRANES_4, AstragalFace.HYPTIOS_3, AstragalFace.PRANES_4, AstragalFace.HYPTIOS_3, AstragalFace.PRANES_4)
            )
        )
        assertEquals(18, asiaEval.sum)
        assertEquals(AstragalStructurePattern.FULL_HOUSE, asiaEval.structurePattern)
        assertNotNull(asiaEval.asiaMinorEntry)
        assertNotNull(asiaEval.recommendedDomain)
        assertEquals("ASIA_AM_3_3_4_4_4", asiaEval.reading.synthesis.dominantGroupKey)

        // 4) Alphabet 24 depends on throw order
        val alphaFirstOrder = outcomeOf(
            AstragalSpreadType.ALPHABET_24,
            listOf(AstragalFace.CHIOS_1, AstragalFace.HYPTIOS_3, AstragalFace.PRANES_4, AstragalFace.KOOS_6)
        )
        val alphaSecondOrder = outcomeOf(
            AstragalSpreadType.ALPHABET_24,
            listOf(AstragalFace.KOOS_6, AstragalFace.PRANES_4, AstragalFace.HYPTIOS_3, AstragalFace.CHIOS_1)
        )
        val evalA = interpret(alphaFirstOrder)
        val evalB = interpret(alphaSecondOrder)
        assertNotNull(evalA.greekLetter)
        assertNotNull(evalB.greekLetter)
        assertTrue(evalA.reading.synthesis.dominantGroupKey.startsWith("ALPHA_"))
        assertEquals(AstragalTables.lookupGreekLetter(alphaFirstOrder.facesInOrder), evalA.greekLetter)
        assertEquals(AstragalTables.lookupGreekLetter(alphaSecondOrder.facesInOrder), evalB.greekLetter)
    }
}
