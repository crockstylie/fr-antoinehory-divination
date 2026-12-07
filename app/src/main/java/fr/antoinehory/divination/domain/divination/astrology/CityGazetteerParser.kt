package fr.antoinehory.divination.domain.divination.astrology

import java.io.BufferedInputStream
import java.io.InputStream
import java.text.Normalizer
import java.util.zip.GZIPInputStream

/**
 * Represents an offline city entry loaded from `assets/cities_offline.bin`.
 * Pure Kotlin (zero `android.*` imports).
 */
data class OfflineCity(
    val name: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
) {
    val searchNormalizedName: String = CityGazetteerParser.normalizeForSearch(name)
}

/**
 * Pure Kotlin parser & search engine for the offline city gazetteer (`cities_offline.bin`).
 * Supports both plain UTF-8 pipe-delimited lines and GZIP-compressed streams transparently.
 */
object CityGazetteerParser {

    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun parse(inputStream: InputStream): List<OfflineCity> {
        val buffered = BufferedInputStream(inputStream)
        buffered.mark(4)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()

        val textStream: InputStream = if (b0 == 0x1F && b1 == 0x8B) {
            GZIPInputStream(buffered)
        } else {
            buffered
        }

        return textStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            parseLines(lines)
        }
    }

    fun parseLines(lines: Sequence<String>): List<OfflineCity> {
        val result = ArrayList<OfflineCity>(512)
        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val parts = line.split('|')
            if (parts.size < 5) continue
            val name = parts[0].trim()
            val country = parts[1].trim()
            val lat = parts[2].trim().toDoubleOrNull() ?: continue
            val lon = parts[3].trim().toDoubleOrNull() ?: continue
            val tz = parts[4].trim()
            if (name.isEmpty() || tz.isEmpty()) continue
            result.add(
                OfflineCity(
                    name = name,
                    countryCode = country,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = tz
                )
            )
        }
        return result
    }

    fun search(cities: List<OfflineCity>, query: String, limit: Int = 25): List<OfflineCity> {
        val normQuery = normalizeForSearch(query)
        if (normQuery.isEmpty()) return emptyList()

        val prefixMatches = mutableListOf<OfflineCity>()
        val containsMatches = mutableListOf<OfflineCity>()

        for (city in cities) {
            when {
                city.searchNormalizedName.startsWith(normQuery) -> prefixMatches.add(city)
                city.searchNormalizedName.contains(normQuery) ||
                    city.countryCode.equals(normQuery, ignoreCase = true) -> containsMatches.add(city)
            }
        }
        return (prefixMatches + containsMatches).take(limit)
    }

    fun normalizeForSearch(input: String): String {
        val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
    }
}
