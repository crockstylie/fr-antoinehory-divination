package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.charms.CastCharmsUseCase
import fr.antoinehory.divination.domain.divination.charms.CharmCategory
import fr.antoinehory.divination.domain.divination.charms.CharmInsight
import fr.antoinehory.divination.domain.divination.charms.CharmMatType
import fr.antoinehory.divination.domain.divination.charms.CharmMatZone
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.charms.InterpretCharmCastUseCase
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.CastObjectsOnMatUseCase
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class CharmCastingDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "ABCD1234"
            )
        ).snapshot
    }

    @Test
    fun charmCatalog_has26BalancedCharmsWith8DirectionalAnd4Challenges() {
        assertEquals(26, CharmSymbol.ALL_CHARMS.size)
        assertEquals((1..26).toList(), CharmSymbol.ALL_CHARMS.map { it.order })
        assertEquals(25, CharmSymbol.NON_SIGNIFIER_CHARMS.size)
        assertEquals(8, CharmSymbol.DIRECTIONAL_CHARMS.size)
        assertEquals(4, CharmSymbol.CHALLENGE_CHARMS.size)
        assertEquals(1, CharmSymbol.ALL_CHARMS.count { it.isSignifier })
        assertEquals(4, CharmSymbol.ALL_CHARMS.count { it.category == CharmCategory.CHALLENGE })
        assertTrue(CharmSymbol.ALL_CHARMS.all { it.canBeReversed })
    }

    @Test
    fun castCharmsUseCase_selfConcentricForcesSignifierPlus9AndApplies15PercentFaceDown() {
        val castObjects = CastObjectsOnMatUseCase()
        val castCharms = CastCharmsUseCase(castObjects)

        val outcome = castCharms.castOnMat(
            spread = CharmSpreadType.SELF_CONCENTRIC,
            allowFaceDown = true,
            random = Random(2026),
            entropySnapshot = testSnapshot()
        )
        assertEquals(10, outcome.items.size)
        assertEquals(10, outcome.items.map { it.symbol }.toSet().size)
        assertTrue(outcome.items.any { it.symbol == CharmSymbol.SIGNIFIER_RING })

        // Verify no-face-down respects allowFaceDown = false
        val faceUpOnly = castCharms.castOnMat(
            spread = CharmSpreadType.LIFE_QUADRANTS,
            allowFaceDown = false,
            random = Random(77),
            entropySnapshot = testSnapshot(2)
        )
        assertEquals(9, faceUpOnly.items.size)
        assertTrue(faceUpOnly.items.none { it.isFaceDown })

        // Verify approximate 15% face-down probability across many throws
        var totalThrows = 0
        var totalFaceDown = 0
        repeat(80) { i ->
            val sample = castCharms.castOnMat(
                spread = CharmSpreadType.ZODIAC_WHEEL_12,
                allowFaceDown = true,
                random = Random(1000 + i),
                entropySnapshot = testSnapshot(i + 10)
            )
            totalThrows += sample.items.size
            totalFaceDown += sample.items.count { it.isFaceDown }
        }
        val ratio = totalFaceDown.toFloat() / totalThrows.toFloat()
        assertTrue("Expected ~15% face-down ratio, got $ratio", ratio in 0.10f..0.21f)
    }

    @Test
    fun charmMatZone_classifiesAll4MatsAccurately() {
        // 1. SELF_CONCENTRIC
        assertEquals(CharmMatZone.SELF_HEART, CharmMatZone.classify(CharmMatType.SELF_CONCENTRIC, 0.2f, 0.1f))
        assertEquals(CharmMatZone.SELF_ACTIVE, CharmMatZone.classify(CharmMatType.SELF_CONCENTRIC, 0.6f, 0.0f))
        assertEquals(CharmMatZone.SELF_PERIPHERY, CharmMatZone.classify(CharmMatType.SELF_CONCENTRIC, 0.9f, 0.0f))
        assertEquals(CharmMatZone.OUTSIDE, CharmMatZone.classify(CharmMatType.SELF_CONCENTRIC, 1.05f, 0.0f))

        // 2. TIMELINE_BANDS
        assertEquals(CharmMatZone.TIMELINE_PAST, CharmMatZone.classify(CharmMatType.TIMELINE_BANDS, -0.6f, 0.1f))
        assertEquals(CharmMatZone.TIMELINE_PRESENT, CharmMatZone.classify(CharmMatType.TIMELINE_BANDS, 0.0f, 0.2f))
        assertEquals(CharmMatZone.TIMELINE_FUTURE, CharmMatZone.classify(CharmMatType.TIMELINE_BANDS, 0.6f, -0.2f))
        assertEquals(CharmMatZone.OUTSIDE, CharmMatZone.classify(CharmMatType.TIMELINE_BANDS, 1.2f, 0.0f))

        // 3. LIFE_QUADRANTS
        assertEquals(CharmMatZone.QUADRANT_CENTER, CharmMatZone.classify(CharmMatType.LIFE_QUADRANTS, 0.1f, 0.1f))
        assertEquals(CharmMatZone.QUADRANT_HEART, CharmMatZone.classify(CharmMatType.LIFE_QUADRANTS, -0.5f, -0.4f))
        assertEquals(CharmMatZone.QUADRANT_WORK, CharmMatZone.classify(CharmMatType.LIFE_QUADRANTS, 0.5f, -0.4f))
        assertEquals(CharmMatZone.QUADRANT_ENERGY, CharmMatZone.classify(CharmMatType.LIFE_QUADRANTS, -0.5f, 0.4f))
        assertEquals(CharmMatZone.QUADRANT_SPIRIT, CharmMatZone.classify(CharmMatType.LIFE_QUADRANTS, 0.5f, 0.4f))

        // 4. ZODIAC_WHEEL_12 (0° top = House I, 90° right = House IV, 180° bottom = House VII, 270° left = House X)
        assertEquals(CharmMatZone.HOUSE_1, CharmMatZone.classify(CharmMatType.ZODIAC_WHEEL_12, 0.1f, -0.6f))
        assertEquals(CharmMatZone.HOUSE_4, CharmMatZone.classify(CharmMatType.ZODIAC_WHEEL_12, 0.6f, 0.05f))
        assertEquals(CharmMatZone.HOUSE_7, CharmMatZone.classify(CharmMatType.ZODIAC_WHEEL_12, -0.05f, 0.6f))
        assertEquals(CharmMatZone.HOUSE_10, CharmMatZone.classify(CharmMatType.ZODIAC_WHEEL_12, -0.6f, -0.05f))
    }

    @Test
    fun interpretMatCast_detectsDirectionalConesOverlapDominanceAndAnchorProximity() {
        val castObjects = CastObjectsOnMatUseCase()
        val castCharms = CastCharmsUseCase(castObjects)
        val interpret = InterpretCharmCastUseCase()
        val config = castCharms.configForMat(CharmMatType.SELF_CONCENTRIC)

        // Place SIGNIFIER_RING at (0.05, 0.05)
        // Place ARROW at (-0.20, 0.20) pointing at 90° (right, +x) toward HEART at (0.30, 0.20)
        // Place KEY overlapping ANCHOR within overlapDistance (0.12f) with higher layerIndex
        val items = listOf(
            CastObjectItem(
                symbol = CharmSymbol.SIGNIFIER_RING,
                x = 0.05f,
                y = 0.05f,
                radius = hypot(0.05f, 0.05f),
                zone = MatZone.HEART,
                angleDeg = 0f,
                isFaceDown = false,
                layerIndex = 0
            ),
            CastObjectItem(
                symbol = CharmSymbol.KEY,
                x = -0.15f,
                y = -0.10f,
                radius = hypot(-0.15f, -0.10f),
                zone = MatZone.HEART,
                angleDeg = 0f, // pointing UP (0,-1) away from others
                isFaceDown = true,
                layerIndex = 4 // top of ANCHOR
            ),
            CastObjectItem(
                symbol = CharmSymbol.ANCHOR,
                x = -0.18f,
                y = -0.12f,
                radius = hypot(-0.18f, -0.12f),
                zone = MatZone.HEART,
                angleDeg = 120f,
                isFaceDown = false,
                layerIndex = 1 // underneath KEY
            ),
            CastObjectItem(
                symbol = CharmSymbol.ARROW,
                x = -0.20f,
                y = 0.20f,
                radius = hypot(-0.20f, 0.20f),
                zone = MatZone.HEART,
                angleDeg = 90f, // pointing EAST (+1, 0) toward HEART at (0.30, 0.20)
                isFaceDown = false,
                layerIndex = 2
            ),
            CastObjectItem(
                symbol = CharmSymbol.HEART,
                x = 0.30f,
                y = 0.20f,
                radius = hypot(0.30f, 0.20f),
                zone = MatZone.HEART,
                angleDeg = 15f,
                isFaceDown = false,
                layerIndex = 3
            )
        )

        val analyzed = castObjects.analyzePlacedItems(items, testSnapshot(), config)
        val eval = interpret.evaluateMatCast(
            spread = CharmSpreadType.SELF_CONCENTRIC,
            matOutcome = analyzed,
            allowFaceDown = true
        )

        assertEquals(DivinationSystem.CHARM_CASTING, eval.reading.system)
        assertEquals(CharmSymbol.KEY, eval.dominantCharms.first())

        val overlap = eval.overlapInsights.firstOrNull()
        assertNotNull(overlap)
        assertEquals(CharmSymbol.KEY, overlap!!.topCharm)
        assertEquals(CharmSymbol.ANCHOR, overlap.bottomCharm)
        assertTrue(overlap.isTopFaceDown)

        val arrowPointer = eval.directionalInsights.firstOrNull { it.sourceCharm == CharmSymbol.ARROW }
        assertNotNull(arrowPointer)
        assertEquals(CharmSymbol.HEART, arrowPointer!!.targetCharm)
        assertEquals(CharmMatZone.SELF_HEART, arrowPointer.targetZone)

        assertTrue(eval.insights.any { it is CharmInsight.TightCluster })
    }

    @Test
    fun interpretBagDraw_evaluatesThreeFiveAndSevenSpreads() {
        val interpret = InterpretCharmCastUseCase()

        val slots3 = CharmSpreadType.BAG_THREE.slots
        val drawn3 = listOf(
            DrawnSymbol(CharmSymbol.SUN, slots3[0], false, 0, testSnapshot(1)),
            DrawnSymbol(CharmSymbol.THORN, slots3[1], false, 1, testSnapshot(2)),
            DrawnSymbol(CharmSymbol.KEY, slots3[2], false, 2, testSnapshot(3))
        )
        val eval3 = interpret.evaluateBagDraw(CharmSpreadType.BAG_THREE, allowFaceDown = true, drawnSymbols = drawn3)
        assertEquals(3, eval3.reading.drawnSymbols.size)
        assertEquals(1, eval3.challengeCount)
        assertEquals(FluidityLevel.BALANCED, eval3.reading.synthesis.fluidityLevel)

        val slots7 = CharmSpreadType.BAG_SEVEN.slots
        val charms7 = listOf(
            CharmSymbol.STAR,
            CharmSymbol.TREE,
            CharmSymbol.OWL,
            CharmSymbol.BEE,
            CharmSymbol.BIRD,
            CharmSymbol.BUTTERFLY,
            CharmSymbol.PHOENIX
        )
        val drawn7 = charms7.mapIndexed { idx, charm ->
            DrawnSymbol(charm, slots7[idx], false, idx, testSnapshot(idx + 10))
        }
        val eval7 = interpret.evaluateBagDraw(CharmSpreadType.BAG_SEVEN, allowFaceDown = false, drawnSymbols = drawn7)
        assertEquals(7, eval7.reading.drawnSymbols.size)
        assertEquals(0, eval7.challengeCount)
        assertEquals(FluidityLevel.FLOWING, eval7.reading.synthesis.fluidityLevel)
    }
}
