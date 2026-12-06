package fr.antoinehory.divination.domain.divination.tarot

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import javax.inject.Inject

/**
 * Tarot-specific numeric & archetypal metadata complementing [DivinationReading].
 * Pure Kotlin (zero `android.*` imports).
 */
data class TarotReadingDetails(
    val deckMode: TarotDeckMode,
    val threeLineVariant: TarotThreeLineVariant,
    val majorCount: Int,
    val minorCount: Int,
    val majorRatioPercent: Int,
    val resultantArcana: TarotMajorArcana,
    val isResultantResonating: Boolean,
    val isCalculatedCrossSynthesis: Boolean,
    val rankPatternKey: String?
)

/**
 * Combined Tarot evaluation returned by [InterpretTarotReadingUseCase].
 */
data class TarotReadingEvaluation(
    val reading: DivinationReading<TarotCard>,
    val details: TarotReadingDetails
)

/**
 * Pure Kotlin use case implementing Tarot de Marseille interpretation,
 * theosophical reduction (`1..22` with Justice=8, Force=11, Le Mat=22),
 * Major/Minor weighting, dominant element, pair synergies, and minor rank repetitions.
 */
class InterpretTarotReadingUseCase @Inject constructor() {

    private data class PairSynergyRule(
        val first: TarotMajorArcana,
        val second: TarotMajorArcana,
        val key: String
    )

    private val pairSynergies = listOf(
        PairSynergyRule(TarotMajorArcana.LE_BATELEUR, TarotMajorArcana.LE_MONDE, "TAROT_SYNERGY_BATELEUR_MONDE"),
        PairSynergyRule(TarotMajorArcana.LA_PAPESSE, TarotMajorArcana.LHERMITE, "TAROT_SYNERGY_PAPESSE_HERMITE"),
        PairSynergyRule(TarotMajorArcana.LA_JUSTICE, TarotMajorArcana.TEMPERANCE, "TAROT_SYNERGY_JUSTICE_TEMPERANCE"),
        PairSynergyRule(TarotMajorArcana.LA_MAISON_DIEU, TarotMajorArcana.LETOILE, "TAROT_SYNERGY_MAISONDIEU_ETOILE"),
        PairSynergyRule(TarotMajorArcana.LA_LUNE, TarotMajorArcana.LE_SOLEIL, "TAROT_SYNERGY_LUNE_SOLEIL"),
        PairSynergyRule(TarotMajorArcana.LA_ROUE_DE_FORTUNE, TarotMajorArcana.LE_CHARIOT, "TAROT_SYNERGY_ROUE_CHARIOT"),
        PairSynergyRule(TarotMajorArcana.LE_PENDU, TarotMajorArcana.ARCANE_XIII, "TAROT_SYNERGY_PENDU_XIII")
    )

    /**
     * Computes the theosophical reduction (`1..22`) of a list of [TarotCard] values.
     * Example: `44 -> 4 + 4 = 8 (LA_JUSTICE)`, `29 -> 11 (LA_FORCE)`, `22 -> LE_MAT`.
     */
    fun reduceToMajorArcana(cards: List<TarotCard>): TarotMajorArcana {
        require(cards.isNotEmpty()) { "Cannot compute theosophical reduction on empty cards." }
        var sum = cards.sumOf { it.theosophicalValue }
        while (sum > 22) {
            sum = digitSum(sum)
        }
        if (sum <= 0) sum = 22
        return requireNotNull(TarotMajorArcana.fromNumber(sum))
    }

    /**
     * Builds the 5th synthesis card automatically for the Marseille Cross spread in 22-Major mode
     * from the 4 drawn cards.
     */
    fun computeCrossSynthesisCard(
        drawnFirstFour: List<DrawnSymbol<TarotCard>>,
        spread: TarotSpreadType
    ): DrawnSymbol<TarotCard> {
        require(drawnFirstFour.size == 4) { "Cross synthesis requires exactly 4 drawn cards." }
        val synthesisArcana = reduceToMajorArcana(drawnFirstFour.map { it.symbol })
        val synthesisSlot = spread.slots[4]
        return DrawnSymbol(
            symbol = TarotCard.Major(synthesisArcana),
            slot = synthesisSlot,
            isReversed = false,
            drawOrder = 4,
            entropySnapshot = drawnFirstFour.last().entropySnapshot
        )
    }

    operator fun invoke(
        spread: TarotSpreadType,
        deckMode: TarotDeckMode,
        threeLineVariant: TarotThreeLineVariant,
        allowReversals: Boolean,
        drawnCards: List<DrawnSymbol<TarotCard>>
    ): TarotReadingEvaluation {
        require(drawnCards.size == spread.symbolCount) {
            "Expected ${spread.symbolCount} drawn cards for ${spread.id}, got ${drawnCards.size}."
        }

        val slotInterpretations = drawnCards.map { interpretSingleSlot(it) }
        val majorCount = drawnCards.count { it.symbol.isMajor }
        val minorCount = drawnCards.size - majorCount
        val majorRatioPct = ((majorCount.toFloat() / drawnCards.size.toFloat()) * 100f).toInt()

        val dominantElementKey = computeDominantElementKey(drawnCards)
        val fluidityLevel = computeFluidity(drawnCards)
        val synergyKey = detectPairSynergy(drawnCards)
        val rankPatternKey = detectMinorRankPattern(drawnCards)

        // Resultant card across the spread (on Majors if present, otherwise on all cards)
        val cardsForResultant = drawnCards
            .map { it.symbol }
            .let { all ->
                val majors = all.filter { it.isMajor }
                if (majors.isNotEmpty()) majors else all
            }
        val isCalculatedCrossSynthesis = spread == TarotSpreadType.CROSS_FIVE && deckMode == TarotDeckMode.MAJOR_22
        val resultantArcana = if (isCalculatedCrossSynthesis) {
            val fifthCard = drawnCards.last().symbol as? TarotCard.Major
            fifthCard?.arcana ?: reduceToMajorArcana(cardsForResultant)
        } else {
            reduceToMajorArcana(cardsForResultant)
        }

        val drawnMajors = drawnCards.mapNotNull { (it.symbol as? TarotCard.Major)?.arcana }.toSet()
        val isResultantResonating = if (isCalculatedCrossSynthesis) {
            drawnCards.dropLast(1).any { (it.symbol as? TarotCard.Major)?.arcana == resultantArcana }
        } else {
            resultantArcana in drawnMajors
        }

        val focusCard = drawnCards.firstOrNull { it.slot.role == SlotCategory.OBSTACLE_OR_CAUTION }
            ?: drawnCards.firstOrNull { it.slot.role == SlotCategory.CONTEXT_OR_PRESENT }
            ?: drawnCards.first()

        val adviceCard = drawnCards.lastOrNull { it.slot.role == SlotCategory.OUTCOME_OR_SYNTHESIS }
            ?: drawnCards.firstOrNull { it.slot.role == SlotCategory.RESOURCE_OR_ADVICE }
            ?: drawnCards.last()

        val stakeTier = when {
            drawnCards.size == 1 -> if (majorCount == 1) "DEEP" else "CONCRETE"
            majorRatioPct >= 60 -> "DEEP"
            majorCount == 0 || majorRatioPct <= 35 -> "CONCRETE"
            else -> "BALANCED_STAKE"
        }

        val synthesis = ReadingSynthesis(
            archetypeTitleKey = "TAROT_ARCHETYPE_${dominantElementKey}_${fluidityLevel.name}",
            dominantGroupKey = dominantElementKey,
            fluidityLevel = fluidityLevel,
            narrativeKey = "TAROT_NARRATIVE_${stakeTier}_${fluidityLevel.name}",
            synergyKey = synergyKey,
            focusSymbolId = focusCard.symbol.id,
            adviceSymbolId = adviceCard.symbol.id
        )

        val reading = DivinationReading(
            system = DivinationSystem.TAROT,
            spread = spread,
            allowReversals = allowReversals,
            drawnSymbols = drawnCards,
            slotInterpretations = slotInterpretations,
            synthesis = synthesis
        )

        val details = TarotReadingDetails(
            deckMode = deckMode,
            threeLineVariant = threeLineVariant,
            majorCount = majorCount,
            minorCount = minorCount,
            majorRatioPercent = majorRatioPct,
            resultantArcana = resultantArcana,
            isResultantResonating = isResultantResonating,
            isCalculatedCrossSynthesis = isCalculatedCrossSynthesis,
            rankPatternKey = rankPatternKey
        )

        return TarotReadingEvaluation(reading = reading, details = details)
    }

    private fun interpretSingleSlot(drawn: DrawnSymbol<TarotCard>): SymbolSlotInterpretation<TarotCard> {
        val orientationContextKey = if (drawn.isReversed) "ORIENTATION_REVERSED" else "ORIENTATION_UPRIGHT"
        val polarity = drawn.symbol.polarity
        val modulatedRoleKey = when (drawn.slot.role) {
            SlotCategory.CONTEXT_OR_PRESENT ->
                if (drawn.isReversed) "MOD_CONTEXT_REVERSED" else "MOD_CONTEXT_UPRIGHT"
            SlotCategory.PAST_OR_ROOT ->
                if (drawn.isReversed) "MOD_PAST_REVERSED" else "MOD_PAST_UPRIGHT"
            SlotCategory.OBSTACLE_OR_CAUTION ->
                if (!drawn.isReversed && polarity == TarotPolarity.CONSTRUCTIVE) {
                    "MOD_OBSTACLE_CONSTRUCTIVE_UPRIGHT"
                } else {
                    "MOD_OBSTACLE_CHALLENGE_OR_REVERSED"
                }
            SlotCategory.RESOURCE_OR_ADVICE ->
                if (!drawn.isReversed && polarity == TarotPolarity.CONSTRUCTIVE) {
                    "MOD_RESOURCE_CONSTRUCTIVE_UPRIGHT"
                } else {
                    "MOD_RESOURCE_CHALLENGE_OR_REVERSED"
                }
            SlotCategory.OUTCOME_OR_SYNTHESIS ->
                if (drawn.isReversed) "MOD_OUTCOME_REVERSED" else "MOD_OUTCOME_UPRIGHT"
        }
        return SymbolSlotInterpretation(
            drawnSymbol = drawn,
            orientationContextKey = orientationContextKey,
            modulatedRoleKey = modulatedRoleKey
        )
    }

    private fun computeDominantElementKey(drawnCards: List<DrawnSymbol<TarotCard>>): String {
        val counts = TarotElement.entries.associateWith { element ->
            drawnCards.count { it.symbol.element == element }
        }
        val maxCount = counts.values.maxOrNull() ?: 0
        val leaders = counts.filterValues { it == maxCount }.keys
        return if (leaders.size == 1 && maxCount > 0) {
            leaders.first().name
        } else {
            "BALANCED"
        }
    }

    private fun computeFluidity(drawnCards: List<DrawnSymbol<TarotCard>>): FluidityLevel {
        val totalScore = drawnCards.sumOf { drawn ->
            if (drawn.isReversed) {
                -2L
            } else {
                when (drawn.symbol.polarity) {
                    TarotPolarity.CONSTRUCTIVE -> 2L
                    TarotPolarity.PAUSE_MYSTERY -> 0L
                    TarotPolarity.CATALYST_CHALLENGE -> -1L
                }
            }
        }
        val avg = totalScore.toDouble() / drawnCards.size.toDouble()
        return when {
            avg >= 0.75 -> FluidityLevel.FLOWING
            avg <= -0.5 -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }
    }

    private fun detectPairSynergy(drawnCards: List<DrawnSymbol<TarotCard>>): String? {
        if (drawnCards.size < 2) return null
        val majorSet = drawnCards.mapNotNull { (it.symbol as? TarotCard.Major)?.arcana }.toSet()
        return pairSynergies.firstOrNull { rule ->
            rule.first in majorSet && rule.second in majorSet
        }?.key
    }

    private fun detectMinorRankPattern(drawnCards: List<DrawnSymbol<TarotCard>>): String? {
        val minors = drawnCards.mapNotNull { it.symbol as? TarotCard.Minor }
        if (minors.size < 2) return null
        val acesCount = minors.count { it.rank == TarotRank.AS }
        if (acesCount >= 2) return "TAROT_PATTERN_MULTIPLE_ACES"
        val courtCount = minors.count { it.rank.isCourt }
        if (courtCount >= 2) return "TAROT_PATTERN_MULTIPLE_COURTS"
        val sameRank = minors.groupBy { it.rank }.values.any { it.size >= 2 }
        if (sameRank) return "TAROT_PATTERN_MIRROR_RANKS"
        return null
    }

    private fun digitSum(value: Int): Int {
        var remaining = value
        var sum = 0
        while (remaining > 0) {
            sum += remaining % 10
            remaining /= 10
        }
        return sum
    }
}
