package fr.antoinehory.divination.data.database.entity

import androidx.room.ColumnInfo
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
    val timestamp: Date = Date(),
    @ColumnInfo(defaultValue = "''")
    val questionText: String = "",
    @ColumnInfo(defaultValue = "''")
    val personalNote: String = "",
    @ColumnInfo(defaultValue = "0")
    val isFavorite: Boolean = false
)

/**
 * Serializable entry representing a single drawn symbol inside a persisted reading.
 * Optional spatial coordinates `(x, y, zone, angleDeg, layerIndex)` enable exact replay of 2D mat throws
 * (Lithomancy, Charm Casting, Conchyomancy) without extra Room migrations.
 */
data class DrawnItemRecord(
    val symbolId: String,
    val slotIndex: Int,
    val isReversed: Boolean,
    val x: Float? = null,
    val y: Float? = null,
    val zone: String? = null,
    val angleDeg: Float? = null,
    val layerIndex: Int? = null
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
    private val xRegex = Regex(""""x"\s*:\s*(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)""")
    private val yRegex = Regex(""""y"\s*:\s*(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)""")
    private val zoneRegex = Regex(""""zone"\s*:\s*"((?:[^"\\]|\\.)*)"""")
    private val angleDegRegex = Regex(""""angleDeg"\s*:\s*(-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?)""")
    private val layerIndexRegex = Regex(""""layerIndex"\s*:\s*(-?\d+)""")

    fun encode(items: List<DrawnItemRecord>): String {
        if (items.isEmpty()) return "[]"
        return items.joinToString(prefix = "[", postfix = "]", separator = ",") { item ->
            val escapedId = escapeJson(item.symbolId)
            val sb = StringBuilder()
            sb.append("""{"symbolId":"$escapedId","slotIndex":${item.slotIndex},"isReversed":${item.isReversed}""")
            if (item.x != null && item.y != null) {
                sb.append(""","x":${item.x},"y":${item.y}""")
            }
            if (item.zone != null) {
                sb.append(""","zone":"${escapeJson(item.zone)}"""")
            }
            if (item.angleDeg != null) {
                sb.append(""","angleDeg":${item.angleDeg}""")
            }
            if (item.layerIndex != null) {
                sb.append(""","layerIndex":${item.layerIndex}""")
            }
            sb.append("}")
            sb.toString()
        }
    }

    fun decode(json: String): List<DrawnItemRecord> {
        val trimmed = json.trim()
        if (trimmed.isBlank() || !trimmed.startsWith("[")) return emptyList()
        return runCatching {
            objectRegex.findAll(trimmed).mapNotNull { match ->
                val body = match.groupValues[1]
                val rawId = symbolIdRegex.find(body)?.groupValues?.get(1) ?: return@mapNotNull null
                val symbolId = unescapeJson(rawId)
                val slotIndex = slotIndexRegex.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
                val isReversed = isReversedRegex.find(body)?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: false
                val x = xRegex.find(body)?.groupValues?.get(1)?.toFloatOrNull()
                val y = yRegex.find(body)?.groupValues?.get(1)?.toFloatOrNull()
                val zone = zoneRegex.find(body)?.groupValues?.get(1)?.let(::unescapeJson)
                val angleDeg = angleDegRegex.find(body)?.groupValues?.get(1)?.toFloatOrNull()
                val layerIndex = layerIndexRegex.find(body)?.groupValues?.get(1)?.toIntOrNull()
                DrawnItemRecord(
                    symbolId = symbolId,
                    slotIndex = slotIndex,
                    isReversed = isReversed,
                    x = x,
                    y = y,
                    zone = zone,
                    angleDeg = angleDeg,
                    layerIndex = layerIndex
                )
            }.toList()
        }.getOrDefault(emptyList())
    }

    private fun escapeJson(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

    private fun unescapeJson(value: String): String = value
        .replace("\\\"", "\"")
        .replace("\\\\", "\\")
}
