package fr.antoinehory.divination.data.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Generic persisted divination spread reading shared across systems
 * (`"RUNES"` today, future `"TAROT"` tomorrow without extra Room migrations).
 */
@Entity(
    tableName = "divination_readings",
    indices = [Index(value = ["systemType", "timestamp"])]
)
data class DivinationReadingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val systemType: String,
    val spreadId: String,
    val allowReversals: Boolean,
    val drawnItemsJson: String,
    val dominantGroup: String,
    val fluidityLevel: String,
    val seedHex: String,
    val timestamp: Date = Date()
)

/**
 * Serializable entry representing a single drawn symbol inside a persisted reading.
 */
data class DrawnItemRecord(
    val symbolId: String,
    val slotIndex: Int,
    val isReversed: Boolean
)

/**
 * Pure-Kotlin, reflection-free, R8-safe JSON codec for [DrawnItemRecord] lists.
 * Works identically on Android runtime and JVM unit tests without `org.json` stubs.
 */
object DrawnItemsJsonCodec {
    private val objectRegex = Regex("""\{([^}]*)\}""")
    private val symbolIdRegex = Regex(""""symbolId"\s*:\s*"((?:[^"\\]|\\.)*)"""")
    private val slotIndexRegex = Regex(""""slotIndex"\s*:\s*(-?\d+)""")
    private val isReversedRegex = Regex(""""isReversed"\s*:\s*(true|false)""")

    fun encode(items: List<DrawnItemRecord>): String {
        if (items.isEmpty()) return "[]"
        return items.joinToString(prefix = "[", postfix = "]", separator = ",") { item ->
            val escapedId = item.symbolId
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
            """{"symbolId":"$escapedId","slotIndex":${item.slotIndex},"isReversed":${item.isReversed}}"""
        }
    }

    fun decode(json: String): List<DrawnItemRecord> {
        val trimmed = json.trim()
        if (trimmed.isBlank() || !trimmed.startsWith("[")) return emptyList()
        return runCatching {
            objectRegex.findAll(trimmed).mapNotNull { match ->
                val body = match.groupValues[1]
                val rawId = symbolIdRegex.find(body)?.groupValues?.get(1) ?: return@mapNotNull null
                val symbolId = rawId.replace("\\\"", "\"").replace("\\\\", "\\")
                val slotIndex = slotIndexRegex.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
                val isReversed = isReversedRegex.find(body)?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: false
                DrawnItemRecord(
                    symbolId = symbolId,
                    slotIndex = slotIndex,
                    isReversed = isReversed
                )
            }.toList()
        }.getOrDefault(emptyList())
    }
}
