package fr.antoinehory.divination.data.backup

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemRecord
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.repository.UserPreferencesSnapshot
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class OrakniumBackupCodecTest {

    @Test
    fun encodeAndDecode_roundTripsAllEntitiesWithNestedJsonAndUnicode() {
        val nestedDrawn = DrawnItemsJsonCodec.encode(
            listOf(
                DrawnItemRecord(
                    symbolId = "FEHU",
                    slotIndex = 0,
                    isReversed = false,
                    x = 0.25f,
                    y = 0.75f,
                    zone = "CENTER \"SACRED\"",
                    angleDeg = 12.5f,
                    layerIndex = 1
                ),
                DrawnItemRecord(symbolId = "OTHALA", slotIndex = 1, isReversed = true)
            )
        )
        val original = OrakniumBackupBundle(
            exportedAtEpochMs = 1_765_000_000_000L,
            appVersionName = "2.7.0",
            preferences = UserPreferencesSnapshot(
                activeInteractionMode = InteractionMode.SHAKE,
                activeDiceSetId = 42L,
                lastUsedGameType = GameType.TAROT,
                pinnedGameTypes = setOf(GameType.RUNES, GameType.ASTROLOGY),
                hapticEnabled = false,
                soundEnabled = false
            ),
            launchLogs = listOf(
                LaunchLog(id = 1L, gameType = GameType.COIN_FLIP, result = "HEADS", timestamp = Date(10_000L)),
                LaunchLog(id = 2L, gameType = GameType.DICE_ROLL, result = "Rolled \"Boss\"\nTotal: 20", timestamp = Date(20_000L))
            ),
            divinationReadings = listOf(
                DivinationReadingEntity(
                    id = 7L,
                    systemType = DivinationSystem.RUNES.name,
                    spreadId = "NORNS_THREE",
                    allowReversals = true,
                    drawnItemsJson = nestedDrawn,
                    dominantGroup = "FREYR",
                    fluidityLevel = "FLOWING",
                    seedHex = "A1B2C3D4",
                    timestamp = Date(30_000L),
                    questionText = "Quel cap pour l'automne ? 🌙",
                    personalNote = "Ligne 1\nLigne 2 avec \"guillemets\" et \\ backslash",
                    isFavorite = true
                )
            ),
            diceSets = listOf(
                DiceSet(
                    id = 42L,
                    name = "Fireball & Crit",
                    diceConfigs = listOf(
                        DiceConfig(diceType = DiceType.D6, count = 8),
                        DiceConfig(diceType = DiceType.D20, count = 1)
                    ),
                    isFavorite = true,
                    createdAt = "2026-01-15 10:30:00"
                )
            ),
            userProfiles = listOf(
                UserProfileEntity(
                    id = 3L,
                    displayName = "Aria",
                    fullBirthName = "Aria Vance",
                    birthDateIso = "1992-07-14",
                    birthTimeIso = "08:45",
                    cityName = "Lyon, France",
                    latitude = 45.7640,
                    longitude = 4.8357,
                    timeZoneId = "Europe/Paris",
                    isPrimary = true,
                    createdAt = Date(40_000L)
                ),
                UserProfileEntity(
                    id = 4L,
                    displayName = "Sol",
                    fullBirthName = "",
                    birthDateIso = "1990-01-01",
                    birthTimeIso = null,
                    cityName = "",
                    latitude = 0.0,
                    longitude = 0.0,
                    timeZoneId = "UTC",
                    isPrimary = false,
                    createdAt = Date(50_000L)
                )
            )
        )

        val encoded = OrakniumBackupCodec.encode(original)
        val decoded = OrakniumBackupCodec.decode(encoded)

        assertTrue(decoded is BackupDecodeResult.Success)
        val bundle = (decoded as BackupDecodeResult.Success).bundle
        assertEquals(original.format, bundle.format)
        assertEquals(original.schemaVersion, bundle.schemaVersion)
        assertEquals(original.exportedAtEpochMs, bundle.exportedAtEpochMs)
        assertEquals(original.appVersionName, bundle.appVersionName)
        assertEquals(original.preferences, bundle.preferences)
        assertEquals(original.launchLogs, bundle.launchLogs)
        assertEquals(original.divinationReadings, bundle.divinationReadings)
        assertEquals(original.userProfiles, bundle.userProfiles)
        assertEquals(original.diceSets.size, bundle.diceSets.size)
        assertEquals(original.diceSets.first().id, bundle.diceSets.first().id)
        assertEquals(original.diceSets.first().name, bundle.diceSets.first().name)
        assertEquals(original.diceSets.first().isFavorite, bundle.diceSets.first().isFavorite)
        assertEquals(original.diceSets.first().createdAt, bundle.diceSets.first().createdAt)
        assertEquals(
            original.diceSets.first().diceConfigs.map { it.diceType to it.count },
            bundle.diceSets.first().diceConfigs.map { it.diceType to it.count }
        )
    }

    @Test
    fun decode_rejectsInvalidFormatAndFutureSchemaVersions() {
        assertEquals(BackupDecodeResult.InvalidFormat, OrakniumBackupCodec.decode(""))
        assertEquals(BackupDecodeResult.InvalidFormat, OrakniumBackupCodec.decode("not json"))
        assertEquals(
            BackupDecodeResult.InvalidFormat,
            OrakniumBackupCodec.decode("""{"format":"other","schemaVersion":1}""")
        )
        assertEquals(
            BackupDecodeResult.UnsupportedVersion(99),
            OrakniumBackupCodec.decode("""{"format":"$ORAKNIUM_BACKUP_FORMAT_ID","schemaVersion":99}""")
        )
        assertEquals(
            BackupDecodeResult.InvalidFormat,
            OrakniumBackupCodec.decode("""{"format":"$ORAKNIUM_BACKUP_FORMAT_ID","schemaVersion":1} trailing""")
        )
    }

    @Test
    fun decode_skipsUnknownEnumValuesGracefully() {
        val json = """
            {
              "format": "$ORAKNIUM_BACKUP_FORMAT_ID",
              "schemaVersion": 1,
              "exportedAtEpochMs": 1234,
              "preferences": {
                "activeInteractionMode": "TAP",
                "activeDiceSetId": null,
                "lastUsedGameType": "FUTURE_GAME",
                "pinnedGameTypes": ["RUNES", "UNKNOWN_GAME"]
              },
              "launchLogs": [
                {"id": 1, "gameType": "UNKNOWN_GAME", "result": "X", "timestampMs": 100},
                {"id": 2, "gameType": "COIN_FLIP", "result": "HEADS", "timestampMs": 200}
              ],
              "divinationReadings": [],
              "diceSets": [],
              "userProfiles": []
            }
        """.trimIndent()

        val result = OrakniumBackupCodec.decode(json)
        assertTrue(result is BackupDecodeResult.Success)
        val bundle = (result as BackupDecodeResult.Success).bundle
        assertNull(bundle.preferences.lastUsedGameType)
        assertEquals(setOf(GameType.RUNES), bundle.preferences.pinnedGameTypes)
        assertTrue(bundle.preferences.hapticEnabled)
        assertTrue(bundle.preferences.soundEnabled)
        assertEquals(1, bundle.launchLogs.size)
        assertEquals(GameType.COIN_FLIP, bundle.launchLogs.first().gameType)
    }
}
