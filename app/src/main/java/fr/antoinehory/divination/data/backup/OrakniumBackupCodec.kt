package fr.antoinehory.divination.data.backup

import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.repository.UserPreferencesSnapshot
import java.util.Date

const val ORAKNIUM_BACKUP_FORMAT_ID = "oraknium_backup"
const val ORAKNIUM_BACKUP_SCHEMA_VERSION = 1

/**
 * Conflict resolution strategy when restoring an offline JSON archive.
 */
enum class BackupRestoreMode {
    MERGE,
    REPLACE
}

/**
 * Complete offline backup snapshot of all user data stored in Oraknium.
 */
data class OrakniumBackupBundle(
    val format: String = ORAKNIUM_BACKUP_FORMAT_ID,
    val schemaVersion: Int = ORAKNIUM_BACKUP_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val appVersionName: String = "",
    val preferences: UserPreferencesSnapshot = UserPreferencesSnapshot(),
    val launchLogs: List<LaunchLog> = emptyList(),
    val divinationReadings: List<DivinationReadingEntity> = emptyList(),
    val diceSets: List<DiceSet> = emptyList(),
    val userProfiles: List<UserProfileEntity> = emptyList()
)

/**
 * Result of decoding and validating an imported JSON archive.
 */
sealed interface BackupDecodeResult {
    data class Success(val bundle: OrakniumBackupBundle) : BackupDecodeResult
    data class UnsupportedVersion(val schemaVersion: Int) : BackupDecodeResult
    data object InvalidFormat : BackupDecodeResult
}

/**
 * Pure-Kotlin, reflection-free, R8-safe JSON codec for [OrakniumBackupBundle].
 * Uses a self-contained recursive-descent parser so nested JSON strings (like `drawnItemsJson`)
 * and Unicode/newline escapes round-trip identically on Android and JVM unit tests.
 */
object OrakniumBackupCodec {

    fun encode(bundle: OrakniumBackupBundle): String {
        val sb = StringBuilder(2048)
        sb.append("{\n")
        sb.append("""  "format": ${quote(bundle.format)},""").append('\n')
        sb.append("""  "schemaVersion": ${bundle.schemaVersion},""").append('\n')
        sb.append("""  "exportedAtEpochMs": ${bundle.exportedAtEpochMs},""").append('\n')
        sb.append("""  "appVersionName": ${quote(bundle.appVersionName)},""").append('\n')

        sb.append("""  "preferences": {""").append('\n')
        sb.append("""    "activeInteractionMode": ${quote(bundle.preferences.activeInteractionMode.name)},""").append('\n')
        sb.append("""    "activeDiceSetId": ${bundle.preferences.activeDiceSetId ?: "null"},""").append('\n')
        sb.append("""    "lastUsedGameType": ${bundle.preferences.lastUsedGameType?.let { quote(it.name) } ?: "null"},""").append('\n')
        val pinnedList = bundle.preferences.pinnedGameTypes
            .sortedBy { it.name }
            .joinToString(", ") { quote(it.name) }
        sb.append("""    "pinnedGameTypes": [$pinnedList],""").append('\n')
        sb.append("""    "hapticEnabled": ${bundle.preferences.hapticEnabled},""").append('\n')
        sb.append("""    "soundEnabled": ${bundle.preferences.soundEnabled}""").append('\n')
        sb.append("  },\n")

        sb.append("""  "launchLogs": """)
        appendArray(sb, bundle.launchLogs) { log ->
            append("""{"id":${log.id},"gameType":${quote(log.gameType.name)},"result":${quote(log.result)},"timestampMs":${log.timestamp.time}}""")
        }
        sb.append(",\n")

        sb.append("""  "divinationReadings": """)
        appendArray(sb, bundle.divinationReadings) { reading ->
            append("{")
            append(""""id":${reading.id},""")
            append(""""systemType":${quote(reading.systemType)},""")
            append(""""spreadId":${quote(reading.spreadId)},""")
            append(""""allowReversals":${reading.allowReversals},""")
            append(""""drawnItemsJson":${quote(reading.drawnItemsJson)},""")
            append(""""dominantGroup":${quote(reading.dominantGroup)},""")
            append(""""fluidityLevel":${quote(reading.fluidityLevel)},""")
            append(""""seedHex":${quote(reading.seedHex)},""")
            append(""""timestampMs":${reading.timestamp.time},""")
            append(""""questionText":${quote(reading.questionText)},""")
            append(""""personalNote":${quote(reading.personalNote)},""")
            append(""""isFavorite":${reading.isFavorite}""")
            append("}")
        }
        sb.append(",\n")

        sb.append("""  "diceSets": """)
        appendArray(sb, bundle.diceSets) { diceSet ->
            append("{")
            append(""""id":${diceSet.id},""")
            append(""""name":${quote(diceSet.name)},""")
            append(""""diceConfigs":[""")
            diceSet.diceConfigs.forEachIndexed { idx, cfg ->
                if (idx > 0) append(',')
                append("""{"diceType":${quote(cfg.diceType.name)},"count":${cfg.count}}""")
            }
            append("],")
            append(""""isFavorite":${diceSet.isFavorite},""")
            append(""""createdAt":${diceSet.createdAt?.let(::quote) ?: "null"}""")
            append("}")
        }
        sb.append(",\n")

        sb.append("""  "userProfiles": """)
        appendArray(sb, bundle.userProfiles) { profile ->
            append("{")
            append(""""id":${profile.id},""")
            append(""""displayName":${quote(profile.displayName)},""")
            append(""""fullBirthName":${quote(profile.fullBirthName)},""")
            append(""""birthDateIso":${quote(profile.birthDateIso)},""")
            append(""""birthTimeIso":${profile.birthTimeIso?.let(::quote) ?: "null"},""")
            append(""""cityName":${quote(profile.cityName)},""")
            append(""""latitude":${profile.latitude},""")
            append(""""longitude":${profile.longitude},""")
            append(""""timeZoneId":${quote(profile.timeZoneId)},""")
            append(""""isPrimary":${profile.isPrimary},""")
            append(""""createdAtMs":${profile.createdAt.time}""")
            append("}")
        }
        sb.append('\n')
        sb.append('}')
        return sb.toString()
    }

    fun decode(rawJson: String): BackupDecodeResult {
        val root = JsonParser(rawJson).parseRootObject() ?: return BackupDecodeResult.InvalidFormat
        val format = root.stringOrNull("format") ?: return BackupDecodeResult.InvalidFormat
        if (format != ORAKNIUM_BACKUP_FORMAT_ID) return BackupDecodeResult.InvalidFormat

        val schemaVersion = root.intOrNull("schemaVersion") ?: return BackupDecodeResult.InvalidFormat
        if (schemaVersion < 1) return BackupDecodeResult.InvalidFormat
        if (schemaVersion > ORAKNIUM_BACKUP_SCHEMA_VERSION) {
            return BackupDecodeResult.UnsupportedVersion(schemaVersion)
        }

        val exportedAtEpochMs = root.longOrNull("exportedAtEpochMs") ?: 0L
        val appVersionName = root.stringOrNull("appVersionName").orEmpty()
        val preferences = decodePreferences(root.objectOrNull("preferences"))

        val launchLogs = root.arrayOrNull("launchLogs")?.let(::decodeLaunchLogs)
            ?: if ("launchLogs" in root.entries) return BackupDecodeResult.InvalidFormat else emptyList()

        val divinationReadings = root.arrayOrNull("divinationReadings")?.let(::decodeDivinationReadings)
            ?: if ("divinationReadings" in root.entries) return BackupDecodeResult.InvalidFormat else emptyList()

        val diceSets = root.arrayOrNull("diceSets")?.let(::decodeDiceSets)
            ?: if ("diceSets" in root.entries) return BackupDecodeResult.InvalidFormat else emptyList()

        val userProfiles = root.arrayOrNull("userProfiles")?.let(::decodeUserProfiles)
            ?: if ("userProfiles" in root.entries) return BackupDecodeResult.InvalidFormat else emptyList()

        return BackupDecodeResult.Success(
            OrakniumBackupBundle(
                format = format,
                schemaVersion = schemaVersion,
                exportedAtEpochMs = exportedAtEpochMs,
                appVersionName = appVersionName,
                preferences = preferences,
                launchLogs = launchLogs,
                divinationReadings = divinationReadings,
                diceSets = diceSets,
                userProfiles = userProfiles
            )
        )
    }

    private fun decodePreferences(obj: JsonObject?): UserPreferencesSnapshot {
        if (obj == null) return UserPreferencesSnapshot()
        val mode = obj.stringOrNull("activeInteractionMode")
            ?.let { raw -> runCatching { InteractionMode.valueOf(raw) }.getOrNull() }
            ?: InteractionMode.TAP
        val activeDiceSetId = obj.longOrNull("activeDiceSetId")
        val lastUsedGameType = obj.stringOrNull("lastUsedGameType")
            ?.let { raw -> runCatching { GameType.valueOf(raw) }.getOrNull() }
        val pinned = obj.arrayOrNull("pinnedGameTypes")
            ?.items
            ?.mapNotNull { item ->
                (item as? JsonString)?.value?.let { raw ->
                    runCatching { GameType.valueOf(raw) }.getOrNull()
                }
            }
            ?.toSet()
            ?: emptySet()

        val hapticEnabled = obj.booleanOrNull("hapticEnabled") ?: true
        val soundEnabled = obj.booleanOrNull("soundEnabled") ?: true

        return UserPreferencesSnapshot(
            activeInteractionMode = mode,
            activeDiceSetId = activeDiceSetId,
            lastUsedGameType = lastUsedGameType,
            pinnedGameTypes = pinned,
            hapticEnabled = hapticEnabled,
            soundEnabled = soundEnabled
        )
    }

    private fun decodeLaunchLogs(array: JsonArray): List<LaunchLog> =
        array.items.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val gameTypeName = obj.stringOrNull("gameType") ?: return@mapNotNull null
            val gameType = runCatching { GameType.valueOf(gameTypeName) }.getOrNull() ?: return@mapNotNull null
            val result = obj.stringOrNull("result") ?: return@mapNotNull null
            val id = obj.longOrNull("id")?.coerceAtLeast(0L) ?: 0L
            val timestampMs = obj.longOrNull("timestampMs") ?: 0L
            LaunchLog(
                id = id,
                gameType = gameType,
                result = result,
                timestamp = Date(timestampMs)
            )
        }

    private fun decodeDivinationReadings(array: JsonArray): List<DivinationReadingEntity> =
        array.items.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val systemType = obj.stringOrNull("systemType")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val spreadId = obj.stringOrNull("spreadId")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val id = obj.longOrNull("id")?.coerceAtLeast(0L) ?: 0L
            val allowReversals = obj.booleanOrNull("allowReversals") ?: true
            val drawnItemsJson = obj.stringOrNull("drawnItemsJson") ?: "[]"
            val dominantGroup = obj.stringOrNull("dominantGroup").orEmpty()
            val fluidityLevel = obj.stringOrNull("fluidityLevel").orEmpty()
            val seedHex = obj.stringOrNull("seedHex").orEmpty()
            val timestampMs = obj.longOrNull("timestampMs") ?: 0L
            val questionText = obj.stringOrNull("questionText").orEmpty()
            val personalNote = obj.stringOrNull("personalNote").orEmpty()
            val isFavorite = obj.booleanOrNull("isFavorite") ?: false
            DivinationReadingEntity(
                id = id,
                systemType = systemType,
                spreadId = spreadId,
                allowReversals = allowReversals,
                drawnItemsJson = drawnItemsJson,
                dominantGroup = dominantGroup,
                fluidityLevel = fluidityLevel,
                seedHex = seedHex,
                timestamp = Date(timestampMs),
                questionText = questionText,
                personalNote = personalNote,
                isFavorite = isFavorite
            )
        }

    private fun decodeDiceSets(array: JsonArray): List<DiceSet> =
        array.items.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val name = obj.stringOrNull("name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val id = obj.longOrNull("id")?.coerceAtLeast(0L) ?: 0L
            val configs = obj.arrayOrNull("diceConfigs")
                ?.items
                ?.mapNotNull { cfgItem ->
                    val cfgObj = cfgItem as? JsonObject ?: return@mapNotNull null
                    val diceTypeName = cfgObj.stringOrNull("diceType") ?: return@mapNotNull null
                    val diceType = runCatching { DiceType.valueOf(diceTypeName) }.getOrNull()
                        ?: return@mapNotNull null
                    val count = cfgObj.intOrNull("count")?.coerceAtLeast(1) ?: return@mapNotNull null
                    DiceConfig(diceType = diceType, count = count)
                }
                .orEmpty()
            if (configs.isEmpty()) return@mapNotNull null
            DiceSet(
                id = id,
                name = name,
                diceConfigs = configs,
                isFavorite = obj.booleanOrNull("isFavorite") ?: false,
                createdAt = obj.stringOrNull("createdAt")
            )
        }

    private fun decodeUserProfiles(array: JsonArray): List<UserProfileEntity> =
        array.items.mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val displayName = obj.stringOrNull("displayName")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val birthDateIso = obj.stringOrNull("birthDateIso")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            UserProfileEntity(
                id = obj.longOrNull("id")?.coerceAtLeast(0L) ?: 0L,
                displayName = displayName,
                fullBirthName = obj.stringOrNull("fullBirthName").orEmpty(),
                birthDateIso = birthDateIso,
                birthTimeIso = obj.stringOrNull("birthTimeIso"),
                cityName = obj.stringOrNull("cityName").orEmpty(),
                latitude = obj.doubleOrNull("latitude") ?: 0.0,
                longitude = obj.doubleOrNull("longitude") ?: 0.0,
                timeZoneId = obj.stringOrNull("timeZoneId")?.ifBlank { "UTC" } ?: "UTC",
                isPrimary = obj.booleanOrNull("isPrimary") ?: false,
                createdAt = Date(obj.longOrNull("createdAtMs") ?: 0L)
            )
        }

    private inline fun <T> appendArray(
        sb: StringBuilder,
        items: List<T>,
        crossinline writeElement: StringBuilder.(T) -> Unit
    ) {
        if (items.isEmpty()) {
            sb.append("[]")
            return
        }
        sb.append("[\n")
        items.forEachIndexed { index, element ->
            sb.append("    ")
            sb.writeElement(element)
            if (index < items.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append("  ]")
    }

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) {
                    sb.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                } else {
                    sb.append(ch)
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private sealed interface JsonValue
    private data class JsonObject(val entries: Map<String, JsonValue>) : JsonValue {
        fun stringOrNull(key: String): String? = (entries[key] as? JsonString)?.value
        fun booleanOrNull(key: String): Boolean? = (entries[key] as? JsonBoolean)?.value
        fun longOrNull(key: String): Long? = (entries[key] as? JsonNumber)?.raw?.toDoubleOrNull()?.toLong()
            ?.takeIf { rawNum -> (entries[key] as? JsonNumber)?.raw?.toLongOrNull() != null || rawNum.toDouble().toString().isNotEmpty() }
            ?.let { (entries[key] as? JsonNumber)?.raw?.toLongOrNull() ?: it }
        fun intOrNull(key: String): Int? = (entries[key] as? JsonNumber)?.raw?.toLongOrNull()?.toInt()
            ?: (entries[key] as? JsonNumber)?.raw?.toDoubleOrNull()?.toInt()
        fun doubleOrNull(key: String): Double? = (entries[key] as? JsonNumber)?.raw?.toDoubleOrNull()
        fun objectOrNull(key: String): JsonObject? = entries[key] as? JsonObject
        fun arrayOrNull(key: String): JsonArray? = entries[key] as? JsonArray
    }
    private data class JsonArray(val items: List<JsonValue>) : JsonValue
    private data class JsonString(val value: String) : JsonValue
    private data class JsonNumber(val raw: String) : JsonValue
    private data class JsonBoolean(val value: Boolean) : JsonValue
    private data object JsonNull : JsonValue

    private class JsonParser(private val input: String) {
        private var pos = 0

        fun parseRootObject(): JsonObject? {
            return try {
                skipWhitespace()
                if (pos >= input.length || input[pos] != '{') return null
                val obj = parseObject()
                skipWhitespace()
                if (pos != input.length) null else obj
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        private fun parseValue(): JsonValue {
            skipWhitespace()
            if (pos >= input.length) throw IllegalArgumentException("Unexpected EOF")
            return when (input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> JsonString(parseString())
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected char at $pos")
            }
        }

        private fun parseObject(): JsonObject {
            expect('{')
            skipWhitespace()
            val map = LinkedHashMap<String, JsonValue>()
            if (peek('}')) {
                pos++
                return JsonObject(map)
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek('}') -> {
                        pos++
                        return JsonObject(map)
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' at $pos")
                }
            }
        }

        private fun parseArray(): JsonArray {
            expect('[')
            skipWhitespace()
            val list = ArrayList<JsonValue>()
            if (peek(']')) {
                pos++
                return JsonArray(list)
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek(']') -> {
                        pos++
                        return JsonArray(list)
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' at $pos")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < input.length) {
                val ch = input[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) throw IllegalArgumentException("Unterminated escape")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > input.length) throw IllegalArgumentException("Invalid unicode escape")
                                val hex = input.substring(pos, pos + 4)
                                val code = hex.toIntOrNull(16)
                                    ?: throw IllegalArgumentException("Invalid unicode hex")
                                sb.append(code.toChar())
                                pos += 4
                            }
                            else -> throw IllegalArgumentException("Unknown escape \\$esc")
                        }
                    }
                    else -> {
                        if (ch.code < 0x20) throw IllegalArgumentException("Unescaped control char")
                        sb.append(ch)
                    }
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        private fun parseNumber(): JsonNumber {
            val start = pos
            if (input[pos] == '-') pos++
            if (pos >= input.length || input[pos] !in '0'..'9') {
                throw IllegalArgumentException("Invalid number")
            }
            while (pos < input.length && input[pos] in '0'..'9') pos++
            if (pos < input.length && input[pos] == '.') {
                pos++
                if (pos >= input.length || input[pos] !in '0'..'9') {
                    throw IllegalArgumentException("Invalid fraction")
                }
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
                pos++
                if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
                if (pos >= input.length || input[pos] !in '0'..'9') {
                    throw IllegalArgumentException("Invalid exponent")
                }
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            return JsonNumber(input.substring(start, pos))
        }

        private fun parseBoolean(): JsonBoolean {
            return if (input.startsWith("true", pos)) {
                pos += 4
                JsonBoolean(true)
            } else if (input.startsWith("false", pos)) {
                pos += 5
                JsonBoolean(false)
            } else {
                throw IllegalArgumentException("Invalid boolean")
            }
        }

        private fun parseNull(): JsonNull {
            if (!input.startsWith("null", pos)) throw IllegalArgumentException("Invalid null")
            pos += 4
            return JsonNull
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos] in charArrayOf(' ', '\t', '\n', '\r')) {
                pos++
            }
        }

        private fun peek(expected: Char): Boolean = pos < input.length && input[pos] == expected

        private fun expect(expected: Char) {
            if (!peek(expected)) throw IllegalArgumentException("Expected '$expected' at $pos")
            pos++
        }
    }
}
