package fr.antoinehory.divination.domain.divination.numerology

import java.text.Normalizer

/**
 * Pure Kotlin Pythagorean letter-to-number table, Unicode NFD normalization,
 * and theosophical reduction preserving Master Numbers (`11/2`, `22/4`, `33/6`)
 * and detecting Karmic Debts (`13/4`, `14/5`, `16/7`, `19/1`).
 */
object PythagoreanTable {

    enum class LetterFilter {
        ALL,
        VOWELS,
        CONSONANTS
    }

    private val STANDARD_VOWELS = setOf('A', 'E', 'I', 'O', 'U')
    private val MASTER_VALUES = setOf(11, 22, 33)
    private val KARMIC_VALUES = setOf(13, 14, 16, 19)
    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

    /**
     * Maps normalized uppercase A–Z characters to Pythagorean values 1..9.
     */
    fun valueOf(ch: Char): Int = when (ch) {
        'A', 'J', 'S' -> 1
        'B', 'K', 'T' -> 2
        'C', 'L', 'U' -> 3
        'D', 'M', 'V' -> 4
        'E', 'N', 'W' -> 5
        'F', 'O', 'X' -> 6
        'G', 'P', 'Y' -> 7
        'H', 'Q', 'Z' -> 8
        'I', 'R' -> 9
        else -> 0
    }

    fun isVowel(ch: Char, yAsVowel: Boolean = true): Boolean {
        val upper = ch.uppercaseChar()
        return upper in STANDARD_VOWELS || (yAsVowel && upper == 'Y')
    }

    /**
     * Normalizes Unicode text via NFD, expands ligatures (`æ->AE`, `œ->OE`, `ß->SS`, etc.),
     * strips diacritics, and retains only ASCII letters `[A-Z]`.
     */
    fun normalizeLetters(raw: String): String {
        if (raw.isBlank()) return ""
        val expanded = buildString(raw.length) {
            raw.forEach { ch ->
                when (ch) {
                    'æ', 'Æ' -> append("AE")
                    'œ', 'Œ' -> append("OE")
                    'ß' -> append("SS")
                    'ø', 'Ø' -> append('O')
                    'ł', 'Ł' -> append('L')
                    'ð', 'Ð' -> append('D')
                    'þ', 'Þ' -> append("TH")
                    else -> append(ch)
                }
            }
        }
        val nfd = Normalizer.normalize(expanded, Normalizer.Form.NFD)
        val stripped = COMBINING_MARKS_REGEX.replace(nfd, "")
        return buildString(stripped.length) {
            stripped.forEach { ch ->
                val u = ch.uppercaseChar()
                if (u in 'A'..'Z') append(u)
            }
        }
    }

    fun sumDigits(n: Int): Int {
        var x = kotlin.math.abs(n)
        var sum = 0
        while (x > 0) {
            sum += x % 10
            x /= 10
        }
        return sum
    }

    fun reduceToSingleDigit(input: Int): Int {
        var current = kotlin.math.abs(input)
        if (current == 0) return 0
        while (current >= 10) {
            current = sumDigits(current)
        }
        return current
    }

    /**
     * Performs theosophical reduction on [input], recording the first encountered
     * [KarmicDebt] (`13, 14, 16, 19`) and stopping at Master Numbers (`11, 22, 33`)
     * when [preserveMasterNumbers] is `true`.
     */
    fun reduceNumber(
        input: Int,
        preserveMasterNumbers: Boolean = true
    ): ReducedNumerologyValue {
        val raw = kotlin.math.abs(input)
        if (raw == 0) {
            return ReducedNumerologyValue(
                number = NumerologyNumber.NINE,
                rawSum = 0,
                karmicDebt = null
            )
        }

        var current = raw
        var detectedKarmic: KarmicDebt? = if (current in KARMIC_VALUES) KarmicDebt.fromRaw(current) else null

        while (current >= 10) {
            if (preserveMasterNumbers && current in MASTER_VALUES) {
                return ReducedNumerologyValue(
                    number = NumerologyNumber.fromValue(current),
                    rawSum = raw,
                    karmicDebt = detectedKarmic
                )
            }
            current = sumDigits(current)
            if (detectedKarmic == null && current in KARMIC_VALUES) {
                detectedKarmic = KarmicDebt.fromRaw(current)
            }
        }

        return ReducedNumerologyValue(
            number = NumerologyNumber.fromValue(current),
            rawSum = raw,
            karmicDebt = detectedKarmic
        )
    }

    /**
     * Computes letter-by-letter Pythagorean values for [raw] using [filter].
     */
    fun letterBreakdown(
        raw: String,
        yAsVowel: Boolean = true,
        filter: LetterFilter = LetterFilter.ALL
    ): List<Pair<Char, Int>> {
        val normalized = normalizeLetters(raw)
        if (normalized.isEmpty()) return emptyList()
        return normalized.mapNotNull { ch ->
            val include = when (filter) {
                LetterFilter.ALL -> true
                LetterFilter.VOWELS -> isVowel(ch, yAsVowel)
                LetterFilter.CONSONANTS -> !isVowel(ch, yAsVowel)
            }
            if (include) ch to valueOf(ch) else null
        }
    }

    fun reduceText(
        raw: String,
        yAsVowel: Boolean = true,
        filter: LetterFilter = LetterFilter.ALL,
        preserveMasterNumbers: Boolean = true
    ): ReducedNumerologyValue {
        val sum = letterBreakdown(raw, yAsVowel, filter).sumOf { it.second }
        if (sum == 0) {
            return ReducedNumerologyValue(
                number = NumerologyNumber.ONE,
                rawSum = 0,
                karmicDebt = null
            )
        }
        return reduceNumber(sum, preserveMasterNumbers = preserveMasterNumbers)
    }

    /**
     * Counts occurrences of digits `1..9` in the normalized letters of [raw].
     */
    fun computeInclusionCounts(raw: String): Map<Int, Int> {
        val counts = (1..9).associateWith { 0 }.toMutableMap()
        val normalized = normalizeLetters(raw)
        normalized.forEach { ch ->
            val v = valueOf(ch)
            if (v in 1..9) {
                counts[v] = (counts[v] ?: 0) + 1
            }
        }
        return counts
    }
}
