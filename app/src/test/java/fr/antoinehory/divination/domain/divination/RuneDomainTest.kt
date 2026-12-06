package fr.antoinehory.divination.domain.divination

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.runes.InterpretRuneReadingUseCase
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.domain.divination.usecase.DrawOracleSymbolUseCase
import fr.antoinehory.divination.domain.entropy.EntropySeedGenerator
import fr.antoinehory.divination.domain.model.EntropyRawSample
import fr.antoinehory.divination.domain.model.EntropySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RuneDomainTest {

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
    fun elderFutharkDeck_has24Runes_3AettirOf8_andExact9Symmetric() {
        val all = Rune.ALL_RUNES
        assertEquals(24, all.size)
        assertEquals((1..24).toList(), all.map { it.order })

        assertEquals(8, all.count { it.aett == RuneAett.FREYR })
        assertEquals(8, all.count { it.aett == RuneAett.HEIMDALL })
        assertEquals(8, all.count { it.aett == RuneAett.TYR })

        val expectedSymmetric = setOf(
            Rune.GEBO,
            Rune.HAGALAZ,
            Rune.NAUTHIZ,
            Rune.ISA,
            Rune.JERA,
            Rune.EIHWAZ,
            Rune.SOWILO,
            Rune.INGWAZ,
            Rune.DAGAZ
        )
        val actualSymmetric = all.filter { !it.canBeReversed }.toSet()
        assertEquals(9, actualSymmetric.size)
        assertEquals(expectedSymmetric, actualSymmetric)
        assertEquals(15, all.count { it.canBeReversed })
    }

    @Test
    fun spreads_haveConsistentSlotCountsAndIndices() {
        RuneSpreadType.entries.forEach { spread ->
            assertEquals(DivinationSystem.RUNES, spread.system)
            assertEquals(spread.symbolCount, spread.slots.size)
            assertEquals((0 until spread.symbolCount).toList(), spread.slots.map { it.index })
            assertTrue(spread.intentionPromptResKey.isNotBlank())
        }
    }

    @Test
    fun drawOracleSymbol_fullDeckDrawProducesNoDuplicatesAndRespectsSymmetry() {
        val drawUseCase = DrawOracleSymbolUseCase()
        var pool = Rune.ALL_RUNES
        val drawn = mutableListOf<DrawnSymbol<Rune>>()
        val random = Random(2026)

        for (i in 0 until 24) {
            val slot = RuneSpreadType.DAILY_ONE.slots.first().copy(index = i)
            val outcome = drawUseCase(
                availableDeck = pool,
                slot = slot,
                drawOrder = i + 1,
                allowReversals = true,
                random = random,
                entropySnapshot = testSnapshot(i + 1)
            )
            drawn.add(outcome.drawnSymbol)
            pool = outcome.remainingPool
        }

        assertTrue(pool.isEmpty())
        assertEquals(24, drawn.map { it.symbol }.toSet().size)
        drawn.filter { !it.symbol.canBeReversed }.forEach {
            assertFalse("${it.symbol} is symmetric and must never be reversed", it.isReversed)
        }
    }

    @Test
    fun drawOracleSymbol_allowReversalsFalse_neverReverses() {
        val drawUseCase = DrawOracleSymbolUseCase()
        var pool = Rune.ALL_RUNES
        val random = Random(77)

        repeat(24) { i ->
            val outcome = drawUseCase(
                availableDeck = pool,
                slot = RuneSpreadType.DAILY_ONE.slots.first(),
                drawOrder = i + 1,
                allowReversals = false,
                random = random,
                entropySnapshot = testSnapshot(i + 1)
            )
            assertFalse(outcome.drawnSymbol.isReversed)
            pool = outcome.remainingPool
        }
    }

    @Test
    fun interpretRuneReading_isDeterministicAndDetectsSynergyAettAndFluidity() {
        val interpretUseCase = InterpretRuneReadingUseCase()
        val slots = RuneSpreadType.NORNS_THREE.slots

        val drawnFlowing = listOf(
            DrawnSymbol(Rune.FEHU, slots[0], isReversed = false, drawOrder = 1, entropySnapshot = testSnapshot(1)),
            DrawnSymbol(Rune.ANSUZ, slots[1], isReversed = false, drawOrder = 2, entropySnapshot = testSnapshot(2)),
            DrawnSymbol(Rune.JERA, slots[2], isReversed = false, drawOrder = 3, entropySnapshot = testSnapshot(3))
        )

        val reading1 = interpretUseCase(RuneSpreadType.NORNS_THREE, allowReversals = true, drawnRunes = drawnFlowing)
        val reading2 = interpretUseCase(RuneSpreadType.NORNS_THREE, allowReversals = true, drawnRunes = drawnFlowing)

        assertEquals(reading1, reading2)
        assertEquals(RuneAett.FREYR.name, reading1.synthesis.dominantGroupKey)
        assertEquals(FluidityLevel.FLOWING, reading1.synthesis.fluidityLevel)
        assertEquals("SYNERGY_FEHU_JERA", reading1.synthesis.synergyKey)
        assertEquals(Rune.ANSUZ.id, reading1.synthesis.focusSymbolId)
        assertEquals(Rune.JERA.id, reading1.synthesis.adviceSymbolId)

        // Balanced Ætt when 1 from each Ætt + Challenging fluidity when reversed/challenge
        val drawnChallenging = listOf(
            DrawnSymbol(Rune.THURISAZ, slots[0], isReversed = true, drawOrder = 1, entropySnapshot = testSnapshot(1)),
            DrawnSymbol(Rune.HAGALAZ, slots[1], isReversed = false, drawOrder = 2, entropySnapshot = testSnapshot(2)),
            DrawnSymbol(Rune.TIWAZ, slots[2], isReversed = true, drawOrder = 3, entropySnapshot = testSnapshot(3))
        )
        val challengingReading = interpretUseCase(RuneSpreadType.NORNS_THREE, allowReversals = true, drawnRunes = drawnChallenging)
        assertEquals("BALANCED", challengingReading.synthesis.dominantGroupKey)
        assertEquals(FluidityLevel.CHALLENGING, challengingReading.synthesis.fluidityLevel)
        assertNull(challengingReading.synthesis.synergyKey)
    }

    @Test
    fun interpretRuneReading_dailyOneHasNoSynergy() {
        val interpretUseCase = InterpretRuneReadingUseCase()
        val drawn = listOf(
            DrawnSymbol(
                symbol = Rune.SOWILO,
                slot = RuneSpreadType.DAILY_ONE.slots.first(),
                isReversed = false,
                drawOrder = 1,
                entropySnapshot = testSnapshot(1)
            )
        )
        val reading = interpretUseCase(RuneSpreadType.DAILY_ONE, allowReversals = true, drawnRunes = drawn)
        assertNull(reading.synthesis.synergyKey)
        assertEquals(RuneAett.HEIMDALL.name, reading.synthesis.dominantGroupKey)
        assertEquals(FluidityLevel.FLOWING, reading.synthesis.fluidityLevel)
    }
}
