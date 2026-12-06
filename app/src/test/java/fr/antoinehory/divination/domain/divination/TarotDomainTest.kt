package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.tarot.InterpretTarotReadingUseCase
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotElement
import fr.antoinehory.divination.domain.divination.tarot.TarotMajorArcana
import fr.antoinehory.divination.domain.divination.tarot.TarotRank
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotSuit
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TarotDomainTest {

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

    @Test
    fun marseilleDeck_has78UniqueCards_andFollowsFrenchMarseilleNumbering() {
        assertEquals(22, TarotCard.MAJOR_DECK.size)
        assertEquals(56, TarotCard.MINOR_DECK.size)
        assertEquals(78, TarotCard.FULL_DECK.size)
        assertEquals(78, TarotCard.FULL_DECK.map { it.id }.toSet().size)

        assertEquals(8, TarotMajorArcana.LA_JUSTICE.number)
        assertEquals(11, TarotMajorArcana.LA_FORCE.number)
        assertEquals(13, TarotMajorArcana.ARCANE_XIII.number)
        assertEquals(22, TarotMajorArcana.LE_MAT.number)

        assertEquals("IIII", TarotMajorArcana.LEMPEREUR.romanNumeral)
        assertEquals("VIIII", TarotMajorArcana.LHERMITE.romanNumeral)
        assertEquals("XIIII", TarotMajorArcana.TEMPERANCE.romanNumeral)
        assertEquals("XVIIII", TarotMajorArcana.LE_SOLEIL.romanNumeral)
        assertEquals("—", TarotMajorArcana.LE_MAT.romanNumeral)
    }

    @Test
    fun tarotSpreads_haveConsistentSlotsAndDeckModeRules() {
        TarotSpreadType.entries.forEach { spread ->
            assertEquals(DivinationSystem.TAROT, spread.system)
            assertEquals(spread.symbolCount, spread.slots.size)
            assertEquals((0 until spread.symbolCount).toList(), spread.slots.map { it.index })
            assertTrue(spread.intentionPromptResKey.isNotBlank())
        }

        val chrono = TarotSpreadType.THREE_LINE.slotsFor(TarotThreeLineVariant.CHRONOLOGICAL)
        val analytical = TarotSpreadType.THREE_LINE.slotsFor(TarotThreeLineVariant.ANALYTICAL)
        assertEquals("tarot_slot_three_past_title", chrono[0].titleResKey)
        assertEquals("tarot_slot_three_situation_title", analytical[0].titleResKey)
        assertEquals(
            "tarot_intention_three_chrono",
            TarotSpreadType.THREE_LINE.intentionPromptResKeyFor(TarotThreeLineVariant.CHRONOLOGICAL)
        )
        assertEquals(
            "tarot_intention_three_analytical",
            TarotSpreadType.THREE_LINE.intentionPromptResKeyFor(TarotThreeLineVariant.ANALYTICAL)
        )

        assertEquals(4, TarotSpreadType.CROSS_FIVE.manualDrawCount(TarotDeckMode.MAJOR_22))
        assertEquals(5, TarotSpreadType.CROSS_FIVE.manualDrawCount(TarotDeckMode.FULL_78))
    }

    @Test
    fun drawOracleSymbol_full78DeckProducesNoDuplicatesAndRespectsReversalFlag() {
        val drawUseCase = DrawOracleSymbolUseCase()
        var pool = TarotCard.FULL_DECK
        val drawn = mutableListOf<DrawnSymbol<TarotCard>>()
        val random = Random(2026)

        for (i in 0 until 78) {
            val outcome = drawUseCase(
                availableDeck = pool,
                slot = TarotSpreadType.DAILY_ONE.slots.first().copy(index = i),
                drawOrder = i,
                allowReversals = false,
                random = random,
                entropySnapshot = testSnapshot(i + 1)
            )
            assertFalse(outcome.drawnSymbol.isReversed)
            drawn.add(outcome.drawnSymbol)
            pool = outcome.remainingPool
        }

        assertTrue(pool.isEmpty())
        assertEquals(78, drawn.map { it.symbol.id }.toSet().size)
    }

    @Test
    fun theosophicalReduction_computesExactMarseilleReduction() {
        val useCase = InterpretTarotReadingUseCase()

        // 19 + 18 + 7 = 44 -> 4 + 4 = 8 (LA_JUSTICE)
        val justice = useCase.reduceToMajorArcana(
            listOf(
                TarotCard.Major(TarotMajorArcana.LE_SOLEIL),
                TarotCard.Major(TarotMajorArcana.LA_LUNE),
                TarotCard.Major(TarotMajorArcana.LE_CHARIOT)
            )
        )
        assertEquals(TarotMajorArcana.LA_JUSTICE, justice)

        // 22 + 7 = 29 -> 2 + 9 = 11 (LA_FORCE)
        val force = useCase.reduceToMajorArcana(
            listOf(
                TarotCard.Major(TarotMajorArcana.LE_MAT),
                TarotCard.Major(TarotMajorArcana.LE_CHARIOT)
            )
        )
        assertEquals(TarotMajorArcana.LA_FORCE, force)

        // 15 + 7 = 22 -> LE_MAT
        val leMat = useCase.reduceToMajorArcana(
            listOf(
                TarotCard.Major(TarotMajorArcana.LE_DIABLE),
                TarotCard.Major(TarotMajorArcana.LE_CHARIOT)
            )
        )
        assertEquals(TarotMajorArcana.LE_MAT, leMat)
    }

    @Test
    fun crossFiveMajor22_computesFifthSynthesisCardAndDetectsResonance() {
        val useCase = InterpretTarotReadingUseCase()
        val slots = TarotSpreadType.CROSS_FIVE.slots

        // 1 + 2 + 3 + 4 = 10 -> LA_ROUE_DE_FORTUNE
        val firstFour = listOf(
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LE_BATELEUR), slots[0], false, 0, testSnapshot(1)),
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LA_PAPESSE), slots[1], false, 1, testSnapshot(2)),
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LIMPERATRICE), slots[2], false, 2, testSnapshot(3)),
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LEMPEREUR), slots[3], false, 3, testSnapshot(4))
        )
        val fifth = useCase.computeCrossSynthesisCard(firstFour, TarotSpreadType.CROSS_FIVE)
        assertEquals(TarotCard.Major(TarotMajorArcana.LA_ROUE_DE_FORTUNE), fifth.symbol)

        val eval = useCase(
            spread = TarotSpreadType.CROSS_FIVE,
            deckMode = TarotDeckMode.MAJOR_22,
            threeLineVariant = TarotThreeLineVariant.CHRONOLOGICAL,
            allowReversals = true,
            drawnCards = firstFour + fifth
        )
        assertTrue(eval.details.isCalculatedCrossSynthesis)
        assertEquals(TarotMajorArcana.LA_ROUE_DE_FORTUNE, eval.details.resultantArcana)
        assertFalse(eval.details.isResultantResonating)
        assertEquals(5, eval.details.majorCount)
        assertEquals(100, eval.details.majorRatioPercent)
    }

    @Test
    fun interpretTarotReading_detectsSynergiesMinorRankPatternsAndFluidity() {
        val useCase = InterpretTarotReadingUseCase()
        val slots = TarotSpreadType.THREE_LINE.slotsFor(TarotThreeLineVariant.ANALYTICAL)

        val acesAndBateleurMonde = listOf(
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LE_BATELEUR), slots[0], false, 0, testSnapshot(1)),
            DrawnSymbol(TarotCard.Major(TarotMajorArcana.LE_MONDE), slots[1], false, 1, testSnapshot(2)),
            DrawnSymbol(TarotCard.Minor(TarotSuit.BATONS, TarotRank.AS), slots[2], false, 2, testSnapshot(3))
        )
        val eval1 = useCase(
            spread = TarotSpreadType.THREE_LINE,
            deckMode = TarotDeckMode.FULL_78,
            threeLineVariant = TarotThreeLineVariant.ANALYTICAL,
            allowReversals = true,
            drawnCards = acesAndBateleurMonde
        )
        assertEquals("TAROT_SYNERGY_BATELEUR_MONDE", eval1.reading.synthesis.synergyKey)
        assertEquals(FluidityLevel.FLOWING, eval1.reading.synthesis.fluidityLevel)
        assertEquals(2, eval1.details.majorCount)
        assertEquals(1, eval1.details.minorCount)

        val multipleAces = listOf(
            DrawnSymbol(TarotCard.Minor(TarotSuit.BATONS, TarotRank.AS), slots[0], false, 0, testSnapshot(1)),
            DrawnSymbol(TarotCard.Minor(TarotSuit.COUPES, TarotRank.AS), slots[1], false, 1, testSnapshot(2)),
            DrawnSymbol(TarotCard.Minor(TarotSuit.BATONS, TarotRank.ROI), slots[2], false, 2, testSnapshot(3))
        )
        val eval2 = useCase(
            spread = TarotSpreadType.THREE_LINE,
            deckMode = TarotDeckMode.FULL_78,
            threeLineVariant = TarotThreeLineVariant.ANALYTICAL,
            allowReversals = false,
            drawnCards = multipleAces
        )
        assertEquals("TAROT_PATTERN_MULTIPLE_ACES", eval2.details.rankPatternKey)
        assertEquals(TarotElement.FIRE.name, eval2.reading.synthesis.dominantGroupKey)
    }
}
