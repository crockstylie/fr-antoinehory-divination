package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.lithomancy.InterpretLithomancyUseCase
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyElement
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyGroup
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyInsight
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyYesNoVerdict
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.divination.spatial.MatZoneConfig
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class LithomancyDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "1234ABCD"
            )
        ).snapshot
    }

    @Test
    fun lithomancyCatalog_has13ClassicAnd5ExtendedStonesWithNormalizedElements() {
        assertEquals(18, LithomancyStone.ALL_STONES.size)
        assertEquals(13, LithomancyStone.CLASSIC_STONES.size)
        assertEquals(7, LithomancyStone.ALL_STONES.count { it.group == LithomancyGroup.PLANETARY })
        assertEquals(6, LithomancyStone.ALL_STONES.count { it.group == LithomancyGroup.THEMATIC })
        assertEquals(5, LithomancyStone.ALL_STONES.count { it.group == LithomancyGroup.EXTENDED })
        assertEquals((1..18).toList(), LithomancyStone.ALL_STONES.map { it.order })

        assertEquals(13, LithomancyStone.stonesForSet(LithomancyStoneSet.CLASSIC_13).size)
        assertEquals(18, LithomancyStone.stonesForSet(LithomancyStoneSet.EXTENDED_18).size)

        LithomancyStone.ALL_STONES.forEach { stone ->
            val sum = stone.elementWeights().values.sum()
            assertEquals(1.0f, sum, 0.001f)
            assertFalse(stone.canBeReversed)
        }
    }

    @Test
    fun castObjectsOnMat_projectsWithinBoundsAndDetectsZonesAndClusters() {
        val castUseCase = CastObjectsOnMatUseCase()
        val config = MatZoneConfig()
        val outcome = castUseCase(
            objects = LithomancyStone.CLASSIC_STONES,
            random = Random(2026),
            entropySnapshot = testSnapshot(),
            config = config
        )

        assertEquals(13, outcome.items.size)
        assertEquals(13, outcome.items.map { it.symbol }.toSet().size)
        assertEquals(
            outcome.items.map { it.radius },
            outcome.items.map { it.radius }.sorted()
        )
        outcome.items.forEach { item ->
            assertTrue(item.x in -config.maxCoord..config.maxCoord)
            assertTrue(item.y in -config.maxCoord..config.maxCoord)
            assertEquals(castUseCase.classifyZone(item.radius, config), item.zone)
        }

        // Verify deterministic cluster detection via analyzePlacedItems
        val clusteredItems = listOf(
            CastObjectItem(LithomancyStone.SUN_TIGER_EYE, 0.10f, 0.05f, hypot(0.10f, 0.05f), MatZone.HEART, 0f),
            CastObjectItem(LithomancyStone.NEWS_UNAKITE, 0.16f, 0.12f, hypot(0.16f, 0.12f), MatZone.HEART, 45f),
            CastObjectItem(LithomancyStone.SATURN_OBSIDIAN, 0.90f, 0.00f, 0.90f, MatZone.PERIPHERY, 90f)
        )
        val analyzed = castUseCase.analyzePlacedItems(clusteredItems, testSnapshot(), config)
        assertEquals(1, analyzed.clusters.size)
        assertEquals(2, analyzed.clusters.first().items.size)
        assertTrue(analyzed.closestPair!!.distance < config.clusterDistance)
    }

    @Test
    fun interpretMatCast_weightsElementsByZoneAndEvaluatesNewsNeighborRule() {
        val castUseCase = CastObjectsOnMatUseCase()
        val interpretUseCase = InterpretLithomancyUseCase()

        // NEWS_UNAKITE right next to JUPITER_AMETHYST (positive neighbor) in HEART; SATURN_OBSIDIAN OUTSIDE
        val placed = listOf(
            CastObjectItem(LithomancyStone.JUPITER_AMETHYST, 0.10f, 0.05f, hypot(0.10f, 0.05f), MatZone.HEART, 0f),
            CastObjectItem(LithomancyStone.NEWS_UNAKITE, 0.15f, 0.08f, hypot(0.15f, 0.08f), MatZone.HEART, 20f),
            CastObjectItem(LithomancyStone.SUN_TIGER_EYE, 0.25f, 0.10f, hypot(0.25f, 0.10f), MatZone.HEART, 60f),
            CastObjectItem(LithomancyStone.SATURN_OBSIDIAN, 1.05f, 0.10f, hypot(1.05f, 0.10f), MatZone.OUTSIDE, 180f)
        )
        val analyzed = castUseCase.analyzePlacedItems(placed, testSnapshot())
        val eval = interpretUseCase.evaluateMatCast(LithomancyStoneSet.CLASSIC_13, analyzed)

        assertEquals(DivinationSystem.LITHOMANCY, eval.reading.system)
        assertEquals(LithomancySpreadType.CAST_MAT, eval.spread)
        assertEquals(3, eval.pivotStones.size)
        assertEquals(LithomancyStone.JUPITER_AMETHYST, eval.pivotStones.first())
        assertEquals(3, eval.zoneCounts[MatZone.HEART])
        assertEquals(1, eval.zoneCounts[MatZone.OUTSIDE])
        assertNotNull(eval.tightestCluster)

        val newsInsight = eval.insights.filterIsInstance<LithomancyInsight.NewsWithNeighbor>().firstOrNull()
        assertNotNull(newsInsight)
        assertEquals(LithomancyStone.JUPITER_AMETHYST, newsInsight?.neighbor)
        assertTrue(newsInsight!!.isPositiveNeighbor)

        val saturnInsight = eval.insights.filterIsInstance<LithomancyInsight.SaturnPlacement>().firstOrNull()
        assertEquals(MatZone.OUTSIDE, saturnInsight?.zone)

        val jupiterInsight = eval.insights.filterIsInstance<LithomancyInsight.JupiterPlacement>().firstOrNull()
        assertEquals(MatZone.HEART, jupiterInsight?.zone)
    }

    @Test
    fun interpretYesNoCast_comparesSunAndSaturnDistanceToCenter() {
        val castUseCase = CastObjectsOnMatUseCase()
        val interpretUseCase = InterpretLithomancyUseCase()

        // Sun closer -> YES
        val yesOutcome = castUseCase.analyzePlacedItems(
            listOf(
                CastObjectItem(LithomancyStone.SUN_TIGER_EYE, 0.10f, 0.10f, hypot(0.10f, 0.10f), MatZone.HEART, 0f),
                CastObjectItem(LithomancyStone.SATURN_OBSIDIAN, 0.75f, 0.10f, hypot(0.75f, 0.10f), MatZone.ACTIVE, 180f)
            ),
            testSnapshot(1)
        )
        val yesEval = interpretUseCase.evaluateYesNoCast(LithomancyStoneSet.CLASSIC_13, yesOutcome)
        assertEquals(LithomancyYesNoVerdict.YES, yesEval.yesNoVerdict)
        assertEquals(FluidityLevel.FLOWING, yesEval.reading.synthesis.fluidityLevel)

        // Saturn closer -> NO
        val noOutcome = castUseCase.analyzePlacedItems(
            listOf(
                CastObjectItem(LithomancyStone.SUN_TIGER_EYE, 0.80f, 0.00f, 0.80f, MatZone.ACTIVE, 0f),
                CastObjectItem(LithomancyStone.SATURN_OBSIDIAN, 0.15f, 0.00f, 0.15f, MatZone.HEART, 180f)
            ),
            testSnapshot(2)
        )
        val noEval = interpretUseCase.evaluateYesNoCast(LithomancyStoneSet.CLASSIC_13, noOutcome)
        assertEquals(LithomancyYesNoVerdict.NO, noEval.yesNoVerdict)
        assertEquals(FluidityLevel.CHALLENGING, noEval.reading.synthesis.fluidityLevel)

        // Nearly equal distance -> NUANCED
        val nuancedOutcome = castUseCase.analyzePlacedItems(
            listOf(
                CastObjectItem(LithomancyStone.SUN_TIGER_EYE, 0.40f, 0.00f, 0.40f, MatZone.ACTIVE, 0f),
                CastObjectItem(LithomancyStone.SATURN_OBSIDIAN, 0.42f, 0.00f, 0.42f, MatZone.ACTIVE, 180f)
            ),
            testSnapshot(3)
        )
        val nuancedEval = interpretUseCase.evaluateYesNoCast(LithomancyStoneSet.CLASSIC_13, nuancedOutcome)
        assertEquals(LithomancyYesNoVerdict.NUANCED, nuancedEval.yesNoVerdict)
        assertEquals(FluidityLevel.BALANCED, nuancedEval.reading.synthesis.fluidityLevel)
    }

    @Test
    fun interpretBagAndDaily_evaluatesAllSlotsAndDominantElement() {
        val interpretUseCase = InterpretLithomancyUseCase()
        val bagSlots = LithomancySpreadType.BAG_THREE.slots
        val bagDrawn = listOf(
            DrawnSymbol(LithomancyStone.SUN_TIGER_EYE, bagSlots[0], false, 0, testSnapshot(1)),
            DrawnSymbol(LithomancyStone.SATURN_OBSIDIAN, bagSlots[1], false, 1, testSnapshot(2)),
            DrawnSymbol(LithomancyStone.JUPITER_AMETHYST, bagSlots[2], false, 2, testSnapshot(3))
        )
        val bagEval = interpretUseCase.evaluateBagOrDaily(
            spread = LithomancySpreadType.BAG_THREE,
            stoneSet = LithomancyStoneSet.CLASSIC_13,
            drawnSymbols = bagDrawn
        )
        assertEquals(3, bagEval.reading.drawnSymbols.size)
        assertEquals(LithomancyElement.FIRE, bagEval.dominantElement)
        assertEquals(FluidityLevel.FLOWING, bagEval.reading.synthesis.fluidityLevel)

        val dailyDrawn = listOf(
            DrawnSymbol(
                LithomancyStone.LOVE_ROSE_QUARTZ,
                LithomancySpreadType.DAILY_ONE.slots.first(),
                false,
                0,
                testSnapshot(4)
            )
        )
        val dailyEval = interpretUseCase.evaluateBagOrDaily(
            spread = LithomancySpreadType.DAILY_ONE,
            stoneSet = LithomancyStoneSet.EXTENDED_18,
            drawnSymbols = dailyDrawn
        )
        assertEquals(1, dailyEval.reading.drawnSymbols.size)
        assertEquals(LithomancyElement.WATER, dailyEval.dominantElement)
        assertEquals("LITHOMANCY_NARRATIVE_DAILY", dailyEval.reading.synthesis.narrativeKey)
    }
}
