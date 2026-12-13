package fr.antoinehory.divination.domain.divination.astrology

import java.io.BufferedInputStream
import java.io.InputStream
import java.text.Normalizer
import java.util.zip.GZIPInputStream

/**
 * Represents an offline city entry loaded from `assets/cities_offline.bin`.
 * Pure Kotlin (zero `android.*` imports).
 *
 * Backward-compatible with legacy 5-column entries (`City|Country|Lat|Lon|TimeZoneId`)
 * and full 7-column GeoNames entries (`City|Country|Region|Lat|Lon|TimeZoneId|Population`).
 */
data class OfflineCity(
    val name: String,
    val countryCode: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val region: String = "",
    val population: Int = 0
) {
    /** Normalized city name (lowercase, accent-free, punctuation/hyphens collapsed to spaces). */
    val searchNormalizedName: String = CityGazetteerParser.normalizeForSearch(name)

    /** Space-free normalized city name for tolerant matching (`saintmalo` == `Saint-Malo`). */
    val searchCompactName: String = searchNormalizedName.replace(" ", "")

    /** Canonical normalized name with `st`/`ste` expanded to `saint`/`sainte`. */
    val searchCanonicalName: String = CityGazetteerParser.expandFrenchSaintAbbreviations(searchNormalizedName)

    /** Normalized region/department name for display disambiguation and secondary search. */
    val searchNormalizedRegion: String = if (region.isEmpty()) "" else CityGazetteerParser.normalizeForSearch(region)

    /** Short saved label stored on [fr.antoinehory.divination.data.database.entity.UserProfileEntity.cityName]. */
    fun formatSavedLabel(): String = if (countryCode.isNotBlank()) "$name, $countryCode" else name

    /** Subtitle showing region/department (when known) and ISO-2 country code. */
    fun formatLocationSubtitle(): String = if (region.isNotBlank() && countryCode.isNotBlank()) {
        "$region • $countryCode"
    } else if (region.isNotBlank()) {
        region
    } else {
        countryCode
    }
}

/**
 * Pure Kotlin parser & ranked search engine for the offline city gazetteer (`cities_offline.bin`).
 * Supports both plain UTF-8 pipe-delimited lines and GZIP-compressed streams transparently,
 * as well as both legacy 5-column and extended 7-column formats.
 */
object CityGazetteerParser {

    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val saintAbbrevRegex = Regex("(?<=^| )st(?= |$)")
    private val sainteAbbrevRegex = Regex("(?<=^| )ste(?= |$)")
    private val countryCodeTokenRegex = Regex("^[a-z]{2}$")

    fun parse(inputStream: InputStream): List<OfflineCity> {
        val buffered = BufferedInputStream(inputStream, 16 * 1024)
        buffered.mark(4)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()

        val textStream: InputStream = if (b0 == 0x1F && b1 == 0x8B) {
            GZIPInputStream(buffered, 16 * 1024)
        } else {
            buffered
        }

        return textStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            parseLines(lines)
        }
    }

    fun parseLines(lines: Sequence<String>): List<OfflineCity> {
        val result = ArrayList<OfflineCity>(4096)
        // Local string pool dramatically reduces retained heap for repeated country, region, and timezone IDs.
        val internPool = HashMap<String, String>(2048)
        fun intern(value: String): String = internPool.getOrPut(value) { value }

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val parts = line.split('|')
            val city = when {
                parts.size >= 7 -> {
                    val name = parts[0].trim()
                    val country = parts[1].trim()
                    val region = parts[2].trim()
                    val lat = parts[3].trim().toDoubleOrNull() ?: continue
                    val lon = parts[4].trim().toDoubleOrNull() ?: continue
                    val tz = parts[5].trim()
                    val population = parts[6].trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
                    if (name.isEmpty() || tz.isEmpty()) continue
                    OfflineCity(
                        name = name,
                        countryCode = intern(country),
                        latitude = lat,
                        longitude = lon,
                        timeZoneId = intern(tz),
                        region = if (region.isEmpty()) "" else intern(region),
                        population = population
                    )
                }
                parts.size >= 5 -> {
                    val name = parts[0].trim()
                    val country = parts[1].trim()
                    val lat = parts[2].trim().toDoubleOrNull() ?: continue
                    val lon = parts[3].trim().toDoubleOrNull() ?: continue
                    val tz = parts[4].trim()
                    if (name.isEmpty() || tz.isEmpty()) continue
                    OfflineCity(
                        name = name,
                        countryCode = intern(country),
                        latitude = lat,
                        longitude = lon,
                        timeZoneId = intern(tz)
                    )
                }
                else -> continue
            }
            result.add(city)
        }
        return result
    }

    /**
     * Searches [cities] with accent/hyphen/apostrophe/space-insensitive normalization,
     * `st`/`ste` abbreviation expansion (`st malo` → `Saint-Malo`), optional trailing
     * country code filter (`Paris FR` vs `Paris US`), and relevance ranking:
     * exact match > prefix weighted by population > substring inclusion weighted by population.
     */
    fun search(cities: List<OfflineCity>, query: String, limit: Int = 25): List<OfflineCity> {
        if (limit <= 0) return emptyList()
        val normQuery = normalizeForSearch(query)
        if (normQuery.isEmpty()) return emptyList()

        val canonicalQuery = expandFrenchSaintAbbreviations(normQuery)
        val compactQuery = normQuery.replace(" ", "")
        val compactCanonicalQuery = canonicalQuery.replace(" ", "")

        // Optional trailing 2-letter ISO country code filter (e.g. "Paris FR", "Paris US", "st malo fr").
        val tokens = normQuery.split(' ')
        val hasTrailingCountry = tokens.size >= 2 && countryCodeTokenRegex.matches(tokens.last())
        val countryFilter = if (hasTrailingCountry) tokens.last().uppercase() else null
        val cityOnlyQuery = if (hasTrailingCountry) tokens.dropLast(1).joinToString(" ") else ""
        val cityOnlyCanonical = if (hasTrailingCountry) expandFrenchSaintAbbreviations(cityOnlyQuery) else ""
        val cityOnlyCompact = if (hasTrailingCountry) cityOnlyQuery.replace(" ", "") else ""

        // If user types "Paris FR" and there are matches with countryCode == FR, keep only country-filtered hits.
        val countryFilteredMatches = if (countryFilter != null && cityOnlyQuery.isNotEmpty()) {
            collectMatches(
                cities = cities,
                normQuery = cityOnlyQuery,
                canonicalQuery = cityOnlyCanonical,
                compactQuery = cityOnlyCompact,
                compactCanonicalQuery = cityOnlyCanonical.replace(" ", ""),
                requiredCountryCode = countryFilter
            )
        } else {
            emptyList()
        }

        val matches = if (countryFilteredMatches.isNotEmpty()) {
            countryFilteredMatches
        } else {
            collectMatches(
                cities = cities,
                normQuery = normQuery,
                canonicalQuery = canonicalQuery,
                compactQuery = compactQuery,
                compactCanonicalQuery = compactCanonicalQuery,
                requiredCountryCode = null
            )
        }

        val sorted = matches.sortedWith(SEARCH_RANK_COMPARATOR)
        return if (sorted.size <= limit) {
            sorted.map { it.city }
        } else {
            ArrayList<OfflineCity>(limit).apply {
                for (i in 0 until limit) add(sorted[i].city)
            }
        }
    }

    private fun collectMatches(
        cities: List<OfflineCity>,
        normQuery: String,
        canonicalQuery: String,
        compactQuery: String,
        compactCanonicalQuery: String,
        requiredCountryCode: String?
    ): ArrayList<RankedMatch> {
        val matches = ArrayList<RankedMatch>(64)
        val isTwoLetterCountryOnly = requiredCountryCode == null && countryCodeTokenRegex.matches(normQuery)
        val upperCountryQuery = if (isTwoLetterCountryOnly) normQuery.uppercase() else null
        val allowRegionFallback = requiredCountryCode == null && normQuery.length >= 3

        for (city in cities) {
            if (requiredCountryCode != null && !city.countryCode.equals(requiredCountryCode, ignoreCase = true)) {
                continue
            }

            val nameNorm = city.searchNormalizedName
            val nameCanon = city.searchCanonicalName
            val nameCompact = city.searchCompactName

            val rank = when {
                nameNorm == normQuery -> RANK_EXACT_RAW
                nameCanon == canonicalQuery -> RANK_EXACT_CANONICAL
                nameCompact == compactQuery || nameCompact == compactCanonicalQuery -> RANK_EXACT_COMPACT
                nameNorm.startsWith(normQuery) -> RANK_PREFIX_RAW
                nameCanon.startsWith(canonicalQuery) -> RANK_PREFIX_CANONICAL
                nameCompact.startsWith(compactQuery) || nameCompact.startsWith(compactCanonicalQuery) -> RANK_PREFIX_COMPACT
                nameNorm.contains(normQuery) || nameCanon.contains(canonicalQuery) -> RANK_CONTAINS_NAME
                nameCompact.contains(compactQuery) -> RANK_CONTAINS_COMPACT
                upperCountryQuery != null && city.countryCode.equals(upperCountryQuery, ignoreCase = true) -> RANK_COUNTRY_CODE
                allowRegionFallback && city.searchNormalizedRegion.contains(normQuery) -> RANK_CONTAINS_REGION
                else -> -1
            }

            if (rank >= 0) {
                matches.add(RankedMatch(city, rank))
            }
        }
        return matches
    }

    /**
     * Expands standalone French/English `st` and `ste` abbreviations into `saint` / `sainte`
     * without affecting words like `strasbourg` or `stuttgart`.
     */
    fun expandFrenchSaintAbbreviations(normalized: String): String {
        if (!normalized.contains("st")) return normalized
        val step1 = saintAbbrevRegex.replace(normalized, "saint")
        return sainteAbbrevRegex.replace(step1, "sainte")
    }

    /**
     * Normalizes a city or query string for tolerant offline search:
     * lowercases, folds accents and ligatures (`œ→oe`, `æ→ae`, `ß→ss`, `ø→o`, `ł→l`),
     * replaces hyphens, apostrophes, and punctuation with single spaces, and trims.
     */
    fun normalizeForSearch(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""

        // Fast-path for plain ASCII strings to minimize allocations when parsing ~40k entries.
        val needsUnicodeNorm = trimmed.any { it.code > 127 }
        val folded = if (needsUnicodeNorm) {
            val decomposed = Normalizer.normalize(trimmed.lowercase(), Normalizer.Form.NFD)
            val withoutMarks = combiningMarksRegex.replace(decomposed, "")
            buildString(withoutMarks.length + 2) {
                for (ch in withoutMarks) {
                    when (ch) {
                        'œ' -> append("oe")
                        'æ' -> append("ae")
                        'ß' -> append("ss")
                        'ø' -> append('o')
                        'ł' -> append('l')
                        'đ' -> append('d')
                        'ı' -> append('i')
                        'þ' -> append("th")
                        else -> append(ch)
                    }
                }
            }
        } else {
            trimmed.lowercase()
        }

        val out = StringBuilder(folded.length)
        var lastWasSpace = true
        for (ch in folded) {
            if (ch in 'a'..'z' || ch in '0'..'9') {
                out.append(ch)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                out.append(' ')
                lastWasSpace = true
            }
        }
        if (out.isNotEmpty() && out[out.length - 1] == ' ') {
            out.setLength(out.length - 1)
        }
        return out.toString()
    }

    private data class RankedMatch(val city: OfflineCity, val rank: Int)

    private const val RANK_EXACT_RAW = 0
    private const val RANK_EXACT_CANONICAL = 1
    private const val RANK_EXACT_COMPACT = 2
    private const val RANK_PREFIX_RAW = 3
    private const val RANK_PREFIX_CANONICAL = 4
    private const val RANK_PREFIX_COMPACT = 5
    private const val RANK_CONTAINS_NAME = 6
    private const val RANK_CONTAINS_COMPACT = 7
    private const val RANK_COUNTRY_CODE = 8
    private const val RANK_CONTAINS_REGION = 9

    private val SEARCH_RANK_COMPARATOR = Comparator<RankedMatch> { a, b ->
        val rankCmp = a.rank.compareTo(b.rank)
        if (rankCmp != 0) return@Comparator rankCmp

        val popCmp = b.city.population.compareTo(a.city.population)
        if (popCmp != 0) return@Comparator popCmp

        val lenCmp = a.city.name.length.compareTo(b.city.name.length)
        if (lenCmp != 0) return@Comparator lenCmp

        a.city.name.compareTo(b.city.name, ignoreCase = true)
    }
}
