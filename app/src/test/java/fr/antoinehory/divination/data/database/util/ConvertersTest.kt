package fr.antoinehory.divination.data.database.util

import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class ConvertersTest {

    private val dateConverter = DateConverter()
    private val gameTypeConverter = GameTypeConverter()
    private val diceConfigConverter = DiceConfigListConverter()

    @Test
    fun dateConverter_roundtripAndNullSafety() {
        val now = Date(1_735_689_600_000L)
        val timestamp = dateConverter.toTimestamp(now)
        assertEquals(1_735_689_600_000L, timestamp)
        assertEquals(now, dateConverter.toDate(timestamp))
        assertNull(dateConverter.toTimestamp(null))
        assertNull(dateConverter.toDate(null))
    }

    @Test
    fun gameTypeConverter_roundtripAndUnknownHandling() {
        for (type in GameType.entries) {
            val serialized = gameTypeConverter.fromGameType(type)
            assertEquals(type.name, serialized)
            assertEquals(type, gameTypeConverter.toGameType(serialized))
        }
        assertNull(gameTypeConverter.fromGameType(null))
        assertNull(gameTypeConverter.toGameType(null))
        assertNull(gameTypeConverter.toGameType("UNKNOWN_GAME"))
    }

    @Test
    fun diceConfigListConverter_roundtripAndMalformedItems() {
        val configs = listOf(
            DiceConfig(diceType = DiceType.D6, count = 2),
            DiceConfig(diceType = DiceType.D20, count = 1),
            DiceConfig(diceType = DiceType.D10, count = 4)
        )
        val encoded = diceConfigConverter.fromDiceConfigList(configs)
        assertEquals("D6:2;D20:1;D10:4", encoded)
        assertEquals(
            configs.map { it.diceType to it.count },
            diceConfigConverter.toDiceConfigList(encoded)?.map { it.diceType to it.count }
        )

        assertNull(diceConfigConverter.fromDiceConfigList(null))
        assertNull(diceConfigConverter.toDiceConfigList(null))
        assertTrue(diceConfigConverter.toDiceConfigList("")?.isEmpty() == true)

        val partiallyValid = diceConfigConverter.toDiceConfigList("D4:3;BAD_ITEM;D99:2;D8:abc;D12:1")
        assertEquals(
            listOf(DiceType.D4 to 3, DiceType.D12 to 1),
            partiallyValid?.map { it.diceType to it.count }
        )
    }
}
