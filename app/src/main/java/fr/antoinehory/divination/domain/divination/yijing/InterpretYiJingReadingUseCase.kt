package fr.antoinehory.divination.domain.divination.yijing

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import javax.inject.Inject

/**
 * Classical reading rule determined by the exact count of mutant lines (`6` or `9`).
 */
enum class YiJingMutantRule {
    STABLE_INITIAL,
    ONE_MUTANT,
    TWO_MUTANTS,
    THREE_MUTANTS,
    FOUR_MUTANTS,
    FIVE_MUTANTS,
    SIX_MUTANTS_QIAN,
    SIX_MUTANTS_KUN,
    SIX_MUTANTS_OTHER
}

/**
 * Complete Yi Jing reading evaluation complementing [DivinationReading].
 * Pure Kotlin (zero `android.*` imports).
 */
data class YiJingReadingEvaluation(
    val reading: DivinationReading<YiJingLineSymbol>,
    val method: YiJingMethod,
    val lines: List<YiJingLineValue>,
    val initialHexagram: YiJingHexagram,
    val mutatedHexagram: YiJingHexagram?,
    val nuclearHexagram: YiJingHexagram,
    val oppositeHexagram: YiJingHexagram,
    val mutantLineNumbers: List<Int>,
    val focusLineNumbers: List<Int>,
    val mutantRule: YiJingMutantRule,
    val yangCount: Int,
    val yinCount: Int
)

/**
 * Pure Kotlin use case evaluating a completed 6-line Yi Jing reading:
 * - Resolves initial, mutated (perspective), nuclear (`2-3-4 / 3-4-5`), and opposite hexagrams.
 * - Applies classical mutant-line rules (`0..6` changing lines, including special Qian/Kun cases).
 * - Produces the 3-block synthesis (Current Climate, Tipping Point, Perspective & Counsel).
 */
class InterpretYiJingReadingUseCase @Inject constructor() {

    operator fun invoke(
        method: YiJingMethod,
        drawnLines: List<DrawnSymbol<YiJingLineSymbol>>
    ): YiJingReadingEvaluation {
        require(drawnLines.size == 6) {
            "Yi Jing reading requires exactly 6 lines, got ${drawnLines.size}."
        }

        val ordered = drawnLines.sortedBy { it.slot.index }
        val lineValues = ordered.map { it.symbol.value }

        val initialHexagram = YiJingHexagram.fromSixLines(lineValues.map { it.isYang })
        val mutantLineNumbers = lineValues.mapIndexedNotNull { index, value ->
            if (value.isMutant) index + 1 else null
        }
        val stableLineNumbers = lineValues.mapIndexedNotNull { index, value ->
            if (!value.isMutant) index + 1 else null
        }

        val mutatedHexagram = if (mutantLineNumbers.isNotEmpty()) {
            YiJingHexagram.fromSixLines(lineValues.map { it.transformedIsYang })
        } else {
            null
        }
        val nuclearHexagram = requireNotNull(YiJingHexagram.fromNumber(initialHexagram.nuclearHexagramNumber))
        val oppositeHexagram = requireNotNull(YiJingHexagram.fromNumber(initialHexagram.oppositeHexagramNumber))

        val mutantRule = resolveMutantRule(
            mutantCount = mutantLineNumbers.size,
            initialHexagramNumber = initialHexagram.number
        )
        val focusLineNumbers = when (mutantRule) {
            YiJingMutantRule.STABLE_INITIAL -> emptyList()
            YiJingMutantRule.ONE_MUTANT -> mutantLineNumbers
            YiJingMutantRule.TWO_MUTANTS -> listOf(mutantLineNumbers.last(), mutantLineNumbers.first())
            YiJingMutantRule.THREE_MUTANTS -> listOf(mutantLineNumbers[1])
            YiJingMutantRule.FOUR_MUTANTS -> stableLineNumbers
            YiJingMutantRule.FIVE_MUTANTS -> stableLineNumbers
            YiJingMutantRule.SIX_MUTANTS_QIAN,
            YiJingMutantRule.SIX_MUTANTS_KUN,
            YiJingMutantRule.SIX_MUTANTS_OTHER -> emptyList()
        }

        val fluidityLevel = when (mutantLineNumbers.size) {
            0, 1 -> FluidityLevel.FLOWING
            2, 3 -> FluidityLevel.BALANCED
            else -> FluidityLevel.CHALLENGING
        }

        val yangCount = lineValues.count { it.isYang }
        val yinCount = 6 - yangCount

        val slotInterpretations = ordered.map { drawn ->
            val value = drawn.symbol.value
            val orientationKey = when (value) {
                YiJingLineValue.OLD_YIN -> "YIJING_LINE_OLD_YIN_CTX"
                YiJingLineValue.YOUNG_YANG -> "YIJING_LINE_YOUNG_YANG_CTX"
                YiJingLineValue.YOUNG_YIN -> "YIJING_LINE_YOUNG_YIN_CTX"
                YiJingLineValue.OLD_YANG -> "YIJING_LINE_OLD_YANG_CTX"
            }
            val roleKey = if ((drawn.slot.index + 1) in focusLineNumbers) {
                "YIJING_SLOT_FOCUS_LINE"
            } else {
                "YIJING_SLOT_CONTEXT_LINE"
            }
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = orientationKey,
                modulatedRoleKey = roleKey
            )
        }

        val spread = YiJingSpreadType.fromMethod(method)
        val narrativeKey = when {
            yangCount >= 5 -> "YIJING_NARRATIVE_YANG_DOMINANT"
            yinCount >= 5 -> "YIJING_NARRATIVE_YIN_DOMINANT"
            mutantLineNumbers.isEmpty() -> "YIJING_NARRATIVE_STILLNESS"
            mutantLineNumbers.size >= 4 -> "YIJING_NARRATIVE_MAJOR_MUTATION"
            else -> "YIJING_NARRATIVE_BALANCED_FLOW"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = initialHexagram.id,
            dominantGroupKey = initialHexagram.id,
            fluidityLevel = fluidityLevel,
            narrativeKey = narrativeKey,
            synergyKey = mutantRule.name,
            focusSymbolId = nuclearHexagram.id,
            adviceSymbolId = (mutatedHexagram ?: initialHexagram).id
        )

        val reading = DivinationReading(
            system = DivinationSystem.YIJING,
            spread = spread,
            allowReversals = true,
            drawnSymbols = ordered,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        return YiJingReadingEvaluation(
            reading = reading,
            method = method,
            lines = lineValues,
            initialHexagram = initialHexagram,
            mutatedHexagram = mutatedHexagram,
            nuclearHexagram = nuclearHexagram,
            oppositeHexagram = oppositeHexagram,
            mutantLineNumbers = mutantLineNumbers,
            focusLineNumbers = focusLineNumbers,
            mutantRule = mutantRule,
            yangCount = yangCount,
            yinCount = yinCount
        )
    }

    private fun resolveMutantRule(
        mutantCount: Int,
        initialHexagramNumber: Int
    ): YiJingMutantRule = when (mutantCount) {
        0 -> YiJingMutantRule.STABLE_INITIAL
        1 -> YiJingMutantRule.ONE_MUTANT
        2 -> YiJingMutantRule.TWO_MUTANTS
        3 -> YiJingMutantRule.THREE_MUTANTS
        4 -> YiJingMutantRule.FOUR_MUTANTS
        5 -> YiJingMutantRule.FIVE_MUTANTS
        else -> when (initialHexagramNumber) {
            1 -> YiJingMutantRule.SIX_MUTANTS_QIAN
            2 -> YiJingMutantRule.SIX_MUTANTS_KUN
            else -> YiJingMutantRule.SIX_MUTANTS_OTHER
        }
    }
}
