package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.conchyomancy.CastConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyMatPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CowrieToken
import fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole
import fr.antoinehory.divination.domain.divination.conchyomancy.InterpretConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiAnswerPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot
import kotlin.random.Random

class ConchyomancyDomainTest {

    private fun testSnapshot(counter: Int = 1): EntropySnapshot {
        return EntropySeedGenerator.generateSeededRandom(
            EntropyRawSample(
                epochMillis = 1700000000000L + counter,
                nanoTime = 123456789L + counter,
                uptimeNanos = 987654321L + counter,
                rollCounter = counter,
                secureSaltHex = "CONCHY12"
            )
        ).snapshot
    }

    @Test
    fun catalogDefinitions_haveExactTraditionalCounts() {
        assertEquals(5, ObiFigure.entries.size)
        assertEquals(listOf(4, 3, 2, 1, 0), ObiFigure.entries.map { it.openCount })
        assertTrue(ObiFigure.ALAFIA.needsConfirmation)
        assertTrue(ObiFigure.ETAWA.needsConfirmation)
        assertFalse(ObiFigure.EYEIFE.needsConfirmation)
        assertFalse(ObiFigure.OKANA.needsConfirmation)
        assertFalse(ObiFigure.OYEKUN.needsConfirmation)

        assertEquals(17, OduSign.entries.size)
        assertEquals((0..16).toList(), OduSign.entries.map { it.openCount })
        assertEquals(OduSign.OPIRA, OduSign.fromOpenCount(0))
        assertEquals(OduSign.EJIONLE, OduSign.fromOpenCount(8))
        assertEquals(OduSign.MERINDINLOGUN, OduSign.fromOpenCount(16))

        assertEquals(6, ShellSymbol.ALL_SHELLS.size)
        assertEquals((1..6).toList(), ShellSymbol.ALL_SHELLS.map { it.order })
        assertEquals(16, CowrieToken.ALL_SIXTEEN.size)
        assertEquals(8, CowrieToken.EIGHT.size)
        assertEquals(4, CowrieToken.FOUR.size)
    }

    @Test
    fun castConchyomancyUseCase_respectsFair5050CowrieDistribution() {
        val castObjects = CastObjectsOnMatUseCase()
        val castUseCase = CastConchyomancyUseCase(castObjects)

        var totalCowries = 0
        var openCowries = 0
        repeat(80) { i ->
            val outcome = castUseCase.castOduSixteenOnMat(
                random = Random(3000 + i),
                entropySnapshot = testSnapshot(i + 1)
            )
            assertEquals(16, outcome.items.size)
            totalCowries += outcome.items.size
            openCowries += outcome.items.count { !it.isFaceDown }
        }
        val ratio = openCowries.toFloat() / totalCowries.toFloat()
        assertTrue("Expected ~50% open cowries, got $ratio", ratio in 0.44f..0.56f)
    }

    @Test
    fun interpretObi_handlesNeedsConfirmationAndConfirmedSecondThrows() {
        val castObjects = CastObjectsOnMatUseCase()
        val interpret = InterpretConchyomancyUseCase()

        fun makeObiOutcome(openCount: Int) = castObjects.analyzePlacedItems(
            placedItems = CowrieToken.FOUR.mapIndexed { idx, token ->
                CastObjectItem(
                    symbol = token,
                    x = (idx - 1.5f) * 0.25f,
                    y = 0.05f,
                    radius = hypot((idx - 1.5f) * 0.25f, 0.05f),
                    zone = MatZone.HEART,
                    angleDeg = idx * 30f,
                    isFaceDown = idx >= openCount,
                    layerIndex = idx
                )
            },
            entropySnapshot = testSnapshot(openCount + 1),
            config = CastConchyomancyUseCase.OBI_MAT_CONFIG
        )

        // Alafia needs 2nd confirmation
        val alafiaPending = interpret.evaluateObi(makeObiOutcome(4))
        assertEquals(ObiFigure.ALAFIA, alafiaPending.obiPrimary)
        assertTrue(alafiaPending.obiNeedsConfirmation)
        assertNull(alafiaPending.obiConfirmation)
        assertEquals(ObiAnswerPolarity.YES_BRIGHT, alafiaPending.obiConfirmedPolarity)

        // Alafia confirmed by Okana -> caution/no warning
        val alafiaThenOkana = interpret.evaluateObi(makeObiOutcome(4), makeObiOutcome(1))
        assertFalse(alafiaThenOkana.obiNeedsConfirmation)
        assertEquals(ObiFigure.OKANA, alafiaThenOkana.obiConfirmation)
        assertEquals(ObiAnswerPolarity.NO_WARNING, alafiaThenOkana.obiConfirmedPolarity)
        assertEquals(FluidityLevel.CHALLENGING, alafiaThenOkana.reading.synthesis.fluidityLevel)

        // Eyeife does not need confirmation -> definitive firm Yes
        val eyeife = interpret.evaluateObi(makeObiOutcome(2))
        assertEquals(ObiFigure.EYEIFE, eyeife.obiPrimary)
        assertFalse(eyeife.obiNeedsConfirmation)
        assertEquals(ObiAnswerPolarity.YES_FIRM, eyeife.obiConfirmedPolarity)
        assertEquals(FluidityLevel.FLOWING, eyeife.reading.synthesis.fluidityLevel)
    }

    @Test
    fun interpretCrossEight_computesFourCardinalAxesAndPolarity() {
        val interpret = InterpretConchyomancyUseCase()
        // Top(2 open), Bottom(1 open), Left(2 open), Right(1 open) => 6 open / 2 closed => IRE
        val closedFlags = listOf(false, false, false, true, false, false, false, true)
        val items = CowrieToken.EIGHT.mapIndexed { idx, token ->
            CastObjectItem(
                symbol = token,
                x = 0.2f,
                y = 0.2f,
                radius = hypot(0.2f, 0.2f),
                zone = MatZone.HEART,
                angleDeg = idx * 20f,
                isFaceDown = closedFlags[idx],
                layerIndex = idx
            )
        }

        val eval = interpret.evaluateCrossEight(items, testSnapshot())
        assertEquals(DivinationSystem.CONCHYOMANCY, eval.reading.system)
        assertEquals(6, eval.openCount)
        assertEquals(2, eval.closedCount)
        assertEquals(ConchyMatPolarity.IRE, eval.polarity)
        assertEquals(4, eval.crossAxes.size)
        val topAxis = eval.crossAxes.first { it.role == CrossAxisRole.TOP_PROTECTION }
        assertEquals(2, topAxis.openCount)
        assertEquals(0, topAxis.closedCount)
        assertEquals(ConchyMatPolarity.IRE, topAxis.polarity)
    }

    @Test
    fun interpretOduSixteen_detectsInnerOuterRingsClustersAndDoublePath256() {
        val castObjects = CastObjectsOnMatUseCase()
        val interpret = InterpretConchyomancyUseCase()

        // 8 open cowries (Ejionle): 4 clustered open inside inner ring (r <= 0.62) + 4 open outer, 8 closed outer
        val primaryItems = CowrieToken.ALL_SIXTEEN.mapIndexed { idx, token ->
            val (x, y, isClosed) = when (idx) {
                0 -> Triple(0.10f, 0.10f, false)
                1 -> Triple(0.16f, 0.14f, false)
                2 -> Triple(0.12f, 0.20f, false)
                3 -> Triple(0.18f, 0.18f, false)
                4 -> Triple(0.75f, 0.00f, false)
                5 -> Triple(0.78f, 0.15f, false)
                6 -> Triple(-0.75f, 0.10f, false)
                7 -> Triple(-0.72f, -0.20f, false)
                else -> {
                    val angle = idx * 0.4f
                    Triple(0.82f * kotlin.math.cos(angle), 0.82f * kotlin.math.sin(angle), true)
                }
            }
            val r = hypot(x, y)
            CastObjectItem(
                symbol = token,
                x = x,
                y = y,
                radius = r,
                zone = castObjects.classifyZone(r, CastConchyomancyUseCase.ATE_MAT_CONFIG),
                angleDeg = idx * 15f,
                isFaceDown = isClosed,
                layerIndex = idx
            )
        }
        val primaryOutcome = castObjects.analyzePlacedItems(
            placedItems = primaryItems,
            entropySnapshot = testSnapshot(10),
            config = CastConchyomancyUseCase.ATE_MAT_CONFIG
        )

        // Secondary throw with 5 open cowries (Oshe)
        val secondaryItems = CowrieToken.ALL_SIXTEEN.mapIndexed { idx, token ->
            CastObjectItem(
                symbol = token,
                x = (idx % 4 - 1.5f) * 0.35f,
                y = (idx / 4 - 1.5f) * 0.35f,
                radius = hypot((idx % 4 - 1.5f) * 0.35f, (idx / 4 - 1.5f) * 0.35f),
                zone = MatZone.ACTIVE,
                angleDeg = idx * 10f,
                isFaceDown = idx >= 5,
                layerIndex = idx
            )
        }
        val secondaryOutcome = castObjects.analyzePlacedItems(
            placedItems = secondaryItems,
            entropySnapshot = testSnapshot(11),
            config = CastConchyomancyUseCase.ATE_MAT_CONFIG
        )

        val eval = interpret.evaluateOduSixteen(primaryOutcome, secondaryOutcome)
        assertEquals(OduSign.EJIONLE, eval.oduPrimary)
        assertEquals(OduSign.OSHE, eval.oduSecondary)
        assertTrue(eval.isDoubleOduMode)
        // (8 - 1) * 16 + (5 - 1) + 1 = 112 + 4 + 1 = 117
        assertEquals(117, eval.doublePathNumber)
        assertEquals(32, eval.reading.drawnSymbols.size)
        assertEquals(4, eval.insideCircleOpen)
        assertEquals(0, eval.insideCircleClosed)
        assertEquals(4, eval.outsideCircleOpen)
        assertEquals(8, eval.outsideCircleClosed)
        assertTrue(eval.ireClusters.isNotEmpty())
        assertEquals(ConchyMatPolarity.IRE, eval.polarity)
    }

    @Test
    fun interpretShellPick_evaluatesThreeIntuitiveShells() {
        val interpret = InterpretConchyomancyUseCase()
        val slots = ConchyomancySpreadType.CONCHY_SHELL_PICK.slots
        val drawn = listOf(
            DrawnSymbol(ShellSymbol.SCALLOP, slots[0], false, 0, testSnapshot(1)),
            DrawnSymbol(ShellSymbol.ABALONE, slots[1], false, 1, testSnapshot(2)),
            DrawnSymbol(ShellSymbol.CONCH, slots[2], false, 2, testSnapshot(3))
        )

        val eval = interpret.evaluateShellPick(drawn)
        assertEquals(3, eval.reading.drawnSymbols.size)
        assertEquals(ConchyMatPolarity.IRE, eval.polarity)
        assertEquals("CONCHY_ADVICE_SHELL_CONCH", eval.adviceKey)
        assertNotNull(eval.reading.synthesis.archetypeTitleKey)
    }
}
