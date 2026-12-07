package fr.antoinehory.divination.domain.divination.numerology

import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import javax.inject.Inject

/**
 * Pure Kotlin orchestrator & deterministic synthesis engine for Pythagorean Numerology (Lot D6).
 * Handles all 4 consultation modes: Full Profile, Personal Weather, Compatibility, and Word Vibration.
 * Zero `android.*` imports.
 */
class InterpretNumerologyProfileUseCase @Inject constructor(
    private val calculateProfileUseCase: CalculateNumerologyProfileUseCase
) {

    operator fun invoke(
        mode: NumerologyMode,
        primaryInput: NumerologyProfileInput? = null,
        secondaryInput: NumerologyProfileInput? = null,
        wordInput: String = "",
        guideNumber: NumerologyNumber? = null,
        referenceYear: Int,
        referenceMonth: Int,
        referenceDay: Int,
        yAsVowel: Boolean = true,
        reduceMastersInCycles: Boolean = true
    ): NumerologyReadingResult {
        return when (mode) {
            NumerologyMode.FULL_PROFILE,
            NumerologyMode.PERSONAL_WEATHER -> {
                val safePrimary = requireNotNull(primaryInput) {
                    "Primary profile input is required for $mode"
                }
                val calc = calculateProfileUseCase(
                    input = safePrimary,
                    referenceYear = referenceYear,
                    referenceMonth = referenceMonth,
                    referenceDay = referenceDay,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles
                )
                NumerologyReadingResult(
                    mode = mode,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles,
                    primaryProfile = calc,
                    synthesis = buildProfileSynthesis(calc, isWeatherOnly = mode == NumerologyMode.PERSONAL_WEATHER)
                )
            }

            NumerologyMode.COMPATIBILITY -> {
                val safePrimary = requireNotNull(primaryInput) {
                    "Primary profile input is required for COMPATIBILITY"
                }
                val safeSecondary = requireNotNull(secondaryInput) {
                    "Secondary profile input is required for COMPATIBILITY"
                }
                val calcA = calculateProfileUseCase(
                    input = safePrimary,
                    referenceYear = referenceYear,
                    referenceMonth = referenceMonth,
                    referenceDay = referenceDay,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles
                )
                val calcB = calculateProfileUseCase(
                    input = safeSecondary,
                    referenceYear = referenceYear,
                    referenceMonth = referenceMonth,
                    referenceDay = referenceDay,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles
                )
                val compat = buildCompatibility(calcA, calcB)
                val fluidity = when {
                    compat.harmonyScorePercent >= 78 -> FluidityLevel.FLOWING
                    compat.harmonyScorePercent >= 62 -> FluidityLevel.BALANCED
                    else -> FluidityLevel.CHALLENGING
                }
                NumerologyReadingResult(
                    mode = mode,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles,
                    primaryProfile = calcA,
                    secondaryProfile = calcB,
                    compatibility = compat,
                    synthesis = NumerologySynthesis(
                        fluidityLevel = fluidity,
                        centralAxisTone = toneToAxis(compat.lifePathHarmony),
                        innerOuterTone = toneToInnerOuter(compat.soulUrgeHarmony),
                        dominantHouse = calcA.inclusionGrid.maxByOrNull { it.count }?.takeIf { it.count > 0 }?.digit,
                        karmicLessons = calcA.karmicLessons,
                        karmicDebts = (calcA.karmicDebts + calcB.karmicDebts).distinct(),
                        activePinnacleIndex = calcA.activePinnacleIndex,
                        highlightKeyNumber = calcA.lifePath.number
                    )
                )
            }

            NumerologyMode.WORD_VIBRATION -> {
                val wordResult = calculateProfileUseCase.calculateWordVibration(
                    rawText = wordInput,
                    yAsVowel = yAsVowel,
                    guideNumber = guideNumber
                )
                val axisTone = evaluatePairAxis(wordResult.totalValue.number, guideNumber ?: wordResult.vowelsValue.number)
                val innerOuter = evaluateInnerOuter(wordResult.vowelsValue.number, wordResult.consonantsValue.number)
                val fluidity = when (axisTone) {
                    CentralAxisTone.SYNERGISTIC -> FluidityLevel.FLOWING
                    CentralAxisTone.COMPLEMENTARY -> FluidityLevel.BALANCED
                    CentralAxisTone.CREATIVE_TENSION -> FluidityLevel.CHALLENGING
                }
                val dominantDigit = wordResult.inclusionCounts.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key
                val debts = listOfNotNull(
                    wordResult.totalValue.karmicDebt,
                    wordResult.vowelsValue.karmicDebt,
                    wordResult.consonantsValue.karmicDebt
                ).distinct()

                NumerologyReadingResult(
                    mode = mode,
                    yAsVowel = yAsVowel,
                    reduceMastersInCycles = reduceMastersInCycles,
                    wordVibration = wordResult,
                    synthesis = NumerologySynthesis(
                        fluidityLevel = fluidity,
                        centralAxisTone = axisTone,
                        innerOuterTone = innerOuter,
                        dominantHouse = dominantDigit,
                        karmicLessons = (1..9).filter { (wordResult.inclusionCounts[it] ?: 0) == 0 },
                        karmicDebts = debts,
                        activePinnacleIndex = null,
                        highlightKeyNumber = guideNumber ?: wordResult.totalValue.number
                    )
                )
            }
        }
    }

    private fun buildProfileSynthesis(
        calc: NumerologyProfileCalculation,
        isWeatherOnly: Boolean
    ): NumerologySynthesis {
        val axisTone = evaluatePairAxis(calc.lifePath.number, calc.expression.number)
        val innerOuterTone = evaluateInnerOuter(calc.soulUrge.number, calc.personality.number)
        val dominantHouse = calc.inclusionGrid
            .filter { it.count > 0 }
            .maxByOrNull { it.count }
            ?.digit

        val score = when (axisTone) {
            CentralAxisTone.SYNERGISTIC -> 2
            CentralAxisTone.COMPLEMENTARY -> 1
            CentralAxisTone.CREATIVE_TENSION -> 0
        } + when (innerOuterTone) {
            InnerOuterTone.ALIGNED -> 2
            InnerOuterTone.COMPLEMENTARY -> 1
            InnerOuterTone.CONTRASTED -> 0
        }
        val fluidity = when {
            score >= 3 -> FluidityLevel.FLOWING
            score >= 2 -> FluidityLevel.BALANCED
            else -> FluidityLevel.CHALLENGING
        }

        return NumerologySynthesis(
            fluidityLevel = fluidity,
            centralAxisTone = axisTone,
            innerOuterTone = innerOuterTone,
            dominantHouse = dominantHouse,
            karmicLessons = calc.karmicLessons,
            karmicDebts = calc.karmicDebts,
            activePinnacleIndex = calc.activePinnacleIndex,
            highlightKeyNumber = if (isWeatherOnly) calc.personalYear.number else calc.lifePath.number
        )
    }

    private fun buildCompatibility(
        a: NumerologyProfileCalculation,
        b: NumerologyProfileCalculation
    ): NumerologyCompatibilitySummary {
        val lpTone = pairHarmony(a.lifePath.number, b.lifePath.number)
        val exTone = pairHarmony(a.expression.number, b.expression.number)
        val suTone = pairHarmony(a.soulUrge.number, b.soulUrge.number)

        fun tonePoints(tone: CompatibilityTone): Int = when (tone) {
            CompatibilityTone.HARMONIC -> 32
            CompatibilityTone.COMPLEMENTARY -> 24
            CompatibilityTone.DYNAMIC -> 17
        }

        val score = (tonePoints(lpTone) + tonePoints(exTone) + tonePoints(suTone) + 2)
            .coerceIn(50, 98)

        return NumerologyCompatibilitySummary(
            primaryProfile = a,
            secondaryProfile = b,
            harmonyScorePercent = score,
            lifePathPair = a.lifePath.number to b.lifePath.number,
            expressionPair = a.expression.number to b.expression.number,
            soulUrgePair = a.soulUrge.number to b.soulUrge.number,
            lifePathHarmony = lpTone,
            expressionHarmony = exTone,
            soulUrgeHarmony = suTone
        )
    }

    private fun pairHarmony(n1: NumerologyNumber, n2: NumerologyNumber): CompatibilityTone {
        val b1 = n1.baseValue
        val b2 = n2.baseValue
        if (b1 == b2) return CompatibilityTone.HARMONIC

        val mindTriad = setOf(1, 5, 7)
        val materialTriad = setOf(2, 4, 8)
        val creativeTriad = setOf(3, 6, 9)

        val sameTriad = (b1 in mindTriad && b2 in mindTriad) ||
            (b1 in materialTriad && b2 in materialTriad) ||
            (b1 in creativeTriad && b2 in creativeTriad)

        if (sameTriad) return CompatibilityTone.HARMONIC

        val complementaryPairs = setOf(
            1 to 2, 2 to 1,
            3 to 5, 5 to 3,
            4 to 6, 6 to 4,
            7 to 9, 9 to 7,
            2 to 6, 6 to 2,
            1 to 9, 9 to 1,
            4 to 8, 8 to 4
        )
        return if ((b1 to b2) in complementaryPairs) {
            CompatibilityTone.COMPLEMENTARY
        } else {
            CompatibilityTone.DYNAMIC
        }
    }

    private fun evaluatePairAxis(a: NumerologyNumber, b: NumerologyNumber): CentralAxisTone =
        when (pairHarmony(a, b)) {
            CompatibilityTone.HARMONIC -> CentralAxisTone.SYNERGISTIC
            CompatibilityTone.COMPLEMENTARY -> CentralAxisTone.COMPLEMENTARY
            CompatibilityTone.DYNAMIC -> CentralAxisTone.CREATIVE_TENSION
        }

    private fun evaluateInnerOuter(a: NumerologyNumber, b: NumerologyNumber): InnerOuterTone =
        when (pairHarmony(a, b)) {
            CompatibilityTone.HARMONIC -> InnerOuterTone.ALIGNED
            CompatibilityTone.COMPLEMENTARY -> InnerOuterTone.COMPLEMENTARY
            CompatibilityTone.DYNAMIC -> InnerOuterTone.CONTRASTED
        }

    private fun toneToAxis(tone: CompatibilityTone): CentralAxisTone = when (tone) {
        CompatibilityTone.HARMONIC -> CentralAxisTone.SYNERGISTIC
        CompatibilityTone.COMPLEMENTARY -> CentralAxisTone.COMPLEMENTARY
        CompatibilityTone.DYNAMIC -> CentralAxisTone.CREATIVE_TENSION
    }

    private fun toneToInnerOuter(tone: CompatibilityTone): InnerOuterTone = when (tone) {
        CompatibilityTone.HARMONIC -> InnerOuterTone.ALIGNED
        CompatibilityTone.COMPLEMENTARY -> InnerOuterTone.COMPLEMENTARY
        CompatibilityTone.DYNAMIC -> InnerOuterTone.CONTRASTED
    }
}
