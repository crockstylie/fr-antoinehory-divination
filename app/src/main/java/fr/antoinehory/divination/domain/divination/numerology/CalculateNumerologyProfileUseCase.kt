package fr.antoinehory.divination.domain.divination.numerology

import javax.inject.Inject
import kotlin.math.abs

/**
 * Pure Kotlin deterministic calculator for Pythagorean Numerology (Lot D6).
 * Computes Life Path, Expression, Soul Urge, Personality, Active, Hereditary,
 * Maturity, Personal Cycles (Year/Month/Day + 12-month curve), 4 Pinnacles & Challenges,
 * Inclusion Grid (1..9), Pythagorean Arrows, and Word/Project vibration.
 * Zero `android.*` imports.
 */
class CalculateNumerologyProfileUseCase @Inject constructor() {

    operator fun invoke(
        input: NumerologyProfileInput,
        referenceYear: Int,
        referenceMonth: Int,
        referenceDay: Int,
        yAsVowel: Boolean = true,
        reduceMastersInCycles: Boolean = true
    ): NumerologyProfileCalculation {
        val fullIdentity = "${input.firstNames} ${input.birthLastName}".trim()
        val usualName = input.usualFirstName.ifBlank {
            input.firstNames.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        }

        // 1. Life Path: component method preserving intermediate Master Numbers
        val dayComponent = PythagoreanTable.reduceNumber(input.birthDay, preserveMasterNumbers = true)
        val monthComponent = PythagoreanTable.reduceNumber(input.birthMonth, preserveMasterNumbers = true)
        val yearDigitsSum = PythagoreanTable.sumDigits(input.birthYear)
        val yearComponent = PythagoreanTable.reduceNumber(yearDigitsSum, preserveMasterNumbers = true)
        val lifePathRawSum = dayComponent.number.value + monthComponent.number.value + yearComponent.number.value
        val lifePath = PythagoreanTable.reduceNumber(lifePathRawSum, preserveMasterNumbers = true)

        // 2. Expression (all letters)
        val expression = PythagoreanTable.reduceText(
            raw = fullIdentity,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.ALL,
            preserveMasterNumbers = true
        )

        // 3. Soul Urge (vowels)
        val soulUrge = PythagoreanTable.reduceText(
            raw = fullIdentity,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.VOWELS,
            preserveMasterNumbers = true
        )

        // 4. Personality / Realization (consonants)
        val personality = PythagoreanTable.reduceText(
            raw = fullIdentity,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.CONSONANTS,
            preserveMasterNumbers = true
        )

        // 5. Active (usual first name) & Hereditary (birth last name)
        val activeNumber = PythagoreanTable.reduceText(
            raw = usualName,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.ALL,
            preserveMasterNumbers = true
        )
        val hereditaryNumber = PythagoreanTable.reduceText(
            raw = input.birthLastName,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.ALL,
            preserveMasterNumbers = true
        )

        // 6. Maturity (Life Path + Expression)
        val maturity = PythagoreanTable.reduceNumber(
            input = lifePath.number.value + expression.number.value,
            preserveMasterNumbers = true
        )

        // 7. Personal Cycles (Year / Month / Day + 12-month forecast)
        val preserveInCycles = !reduceMastersInCycles
        val daySingle = PythagoreanTable.reduceToSingleDigit(input.birthDay)
        val monthSingle = PythagoreanTable.reduceToSingleDigit(input.birthMonth)
        val refYearSingle = PythagoreanTable.reduceToSingleDigit(PythagoreanTable.sumDigits(referenceYear))
        val personalYear = PythagoreanTable.reduceNumber(
            input = daySingle + monthSingle + refYearSingle,
            preserveMasterNumbers = preserveInCycles
        )
        val personalMonth = PythagoreanTable.reduceNumber(
            input = personalYear.number.baseValue + referenceMonth,
            preserveMasterNumbers = preserveInCycles
        )
        val personalDay = PythagoreanTable.reduceNumber(
            input = personalMonth.number.baseValue + referenceDay,
            preserveMasterNumbers = preserveInCycles
        )

        val monthlyForecast = (1..12).map { month ->
            val mVal = PythagoreanTable.reduceNumber(
                input = personalYear.number.baseValue + month,
                preserveMasterNumbers = preserveInCycles
            ).number
            MonthlyCyclePoint(month = month, personalMonth = mVal)
        }

        // 8. 4 Pinnacles & 4 Challenges
        val yearSingle = PythagoreanTable.reduceToSingleDigit(PythagoreanTable.sumDigits(input.birthYear))
        val firstPinnacleEndAge = (36 - lifePath.number.baseValue).coerceIn(25, 35)
        val p1 = PythagoreanTable.reduceNumber(monthSingle + daySingle, preserveMasterNumbers = true)
        val p2 = PythagoreanTable.reduceNumber(daySingle + yearSingle, preserveMasterNumbers = true)
        val p3 = PythagoreanTable.reduceNumber(p1.number.baseValue + p2.number.baseValue, preserveMasterNumbers = true)
        val p4 = PythagoreanTable.reduceNumber(monthSingle + yearSingle, preserveMasterNumbers = true)

        val c1 = abs(monthSingle - daySingle)
        val c2 = abs(daySingle - yearSingle)
        val c3 = abs(c1 - c2)
        val c4 = abs(monthSingle - yearSingle)

        val pinnacles = listOf(
            PinnacleCycle(1, 0, firstPinnacleEndAge, p1, c1),
            PinnacleCycle(2, firstPinnacleEndAge + 1, firstPinnacleEndAge + 9, p2, c2),
            PinnacleCycle(3, firstPinnacleEndAge + 10, firstPinnacleEndAge + 18, p3, c3),
            PinnacleCycle(4, firstPinnacleEndAge + 19, null, p4, c4)
        )

        // 9. Inclusion Grid (1..9) & Pythagorean Arrows
        val counts = PythagoreanTable.computeInclusionCounts(fullIdentity)
        val inclusionGrid = (1..9).map { digit ->
            val count = counts[digit] ?: 0
            val level = when {
                count == 0 -> InclusionHouseLevel.EMPTY
                count <= 2 -> InclusionHouseLevel.BALANCED
                else -> InclusionHouseLevel.EXCESS
            }
            InclusionHouse(digit = digit, count = count, level = level)
        }

        val arrows = PythagoreanArrowType.entries.mapNotNull { arrowType ->
            val values = arrowType.digits.map { counts[it] ?: 0 }
            when {
                values.all { it >= 1 } -> PythagoreanArrow(arrowType, ArrowStatus.PRESENT)
                values.all { it == 0 } -> PythagoreanArrow(arrowType, ArrowStatus.MISSING)
                else -> null
            }
        }

        val karmicLessons = inclusionGrid.filter { it.level == InclusionHouseLevel.EMPTY }.map { it.digit }
        val excessHouses = inclusionGrid.filter { it.level == InclusionHouseLevel.EXCESS }.map { it.digit }
        val karmicDebts = listOfNotNull(
            lifePath.karmicDebt,
            expression.karmicDebt,
            soulUrge.karmicDebt,
            personality.karmicDebt,
            activeNumber.karmicDebt,
            maturity.karmicDebt
        ).distinct()

        return NumerologyProfileCalculation(
            input = input,
            referenceYear = referenceYear,
            referenceMonth = referenceMonth,
            referenceDay = referenceDay,
            lifePath = lifePath,
            expression = expression,
            soulUrge = soulUrge,
            personality = personality,
            activeNumber = activeNumber,
            hereditaryNumber = hereditaryNumber,
            maturity = maturity,
            personalYear = personalYear,
            personalMonth = personalMonth,
            personalDay = personalDay,
            monthlyForecast = monthlyForecast,
            pinnacles = pinnacles,
            inclusionGrid = inclusionGrid,
            arrows = arrows,
            karmicLessons = karmicLessons,
            excessHouses = excessHouses,
            karmicDebts = karmicDebts
        )
    }

    fun calculateWordVibration(
        rawText: String,
        yAsVowel: Boolean = true,
        guideNumber: NumerologyNumber? = null
    ): WordVibrationResult {
        val normalized = PythagoreanTable.normalizeLetters(rawText)
        val breakdown = PythagoreanTable.letterBreakdown(rawText, yAsVowel, PythagoreanTable.LetterFilter.ALL)
        val total = PythagoreanTable.reduceText(
            raw = rawText,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.ALL,
            preserveMasterNumbers = true
        )
        val vowels = PythagoreanTable.reduceText(
            raw = rawText,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.VOWELS,
            preserveMasterNumbers = true
        )
        val consonants = PythagoreanTable.reduceText(
            raw = rawText,
            yAsVowel = yAsVowel,
            filter = PythagoreanTable.LetterFilter.CONSONANTS,
            preserveMasterNumbers = true
        )
        val inclusionCounts = PythagoreanTable.computeInclusionCounts(rawText)

        return WordVibrationResult(
            rawText = rawText,
            normalizedText = normalized,
            totalValue = total,
            vowelsValue = vowels,
            consonantsValue = consonants,
            letterBreakdown = breakdown,
            inclusionCounts = inclusionCounts,
            guideNumber = guideNumber
        )
    }

    companion object {
        /**
         * Splits a single `fullBirthName` string into `(firstNames, usualFirstName, birthLastName)`.
         */
        fun splitFullBirthName(
            fullBirthName: String,
            fallbackDisplayName: String
        ): Triple<String, String, String> {
            val source = fullBirthName.trim().ifBlank { fallbackDisplayName.trim() }
            val parts = source.split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> Triple("", "", "")
                parts.size == 1 -> Triple(parts[0], parts[0], "")
                else -> {
                    val lastName = parts.last()
                    val firstNames = parts.dropLast(1).joinToString(" ")
                    val usual = parts.first()
                    Triple(firstNames, usual, lastName)
                }
            }
        }
    }
}
