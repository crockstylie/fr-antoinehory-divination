package fr.antoinehory.divination.domain.divination.astragalomancy

import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import javax.inject.Inject

/**
 * Rich Astragalomancy evaluation wrapping the transversal [DivinationReading] alongside
 * canonical table entries (Boura 35, Asia Minor 56, or Greek Alphabet 24), structural pattern,
 * tutelary deity, and augury grade.
 */
data class AstragalomancyEvaluation(
    val spread: AstragalSpreadType,
    val realisticPhysics: Boolean,
    val tokens: List<CastAstragalToken>,
    val sortedFaces: List<AstragalFace>,
    val sum: Int,
    val bouraEntry: BouraThrowEntry?,
    val asiaMinorEntry: AsiaMinorOracleEntry?,
    val greekLetter: GreekOracleLetter?,
    val deity: AstragalDeity,
    val grade: AstragalAuguryGrade,
    val structurePattern: AstragalStructurePattern,
    val recommendedDomain: AstragalDomainFocus?,
    val reading: DivinationReading<AstragalFace>
)

/**
 * Pure Kotlin Astragalomancy interpreter (`ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 * Performs O(1) lookup on sorted tuples, detects structural figures (Aphrodite, Quintet/Quad,
 * Full House, Double Pair, Chios/Koos dominance), and builds a transversal [DivinationReading].
 */
class InterpretAstragalomancyUseCase @Inject constructor() {

    operator fun invoke(outcome: AstragalCastOutcome): AstragalomancyEvaluation {
        val spread = outcome.spread
        val facesInOrder = outcome.facesInOrder
        val sortedFaces = outcome.sortedFaces
        val sum = sortedFaces.sumOf { it.value }
        val pattern = detectStructurePattern(sortedFaces)

        val drawnSymbols = outcome.tokens.map { token ->
            val slot = spread.slots.getOrElse(token.slotIndex) { spread.slots.last() }
            DrawnSymbol(
                symbol = token.face,
                slot = slot,
                isReversed = false,
                drawOrder = token.slotIndex,
                entropySnapshot = outcome.entropySnapshot,
                spatialX = token.x,
                spatialY = token.y,
                spatialAngleDeg = token.angleDeg
            )
        }

        val slotInterpretations = drawnSymbols.map { drawn ->
            SymbolSlotInterpretation(
                drawnSymbol = drawn,
                orientationContextKey = drawn.symbol.meaningResKey,
                modulatedRoleKey = drawn.slot.titleResKey
            )
        }

        return when (spread) {
            AstragalSpreadType.BOURA_4 -> {
                val entry = AstragalTables.lookupBoura(sortedFaces)
                val fluidity = gradeToFluidity(entry.grade)
                val dominantGroupKey = "BOURA_${entry.key}"
                val reading = DivinationReading(
                    system = DivinationSystem.ASTRAGALOMANCY,
                    spread = spread,
                    allowReversals = outcome.realisticPhysics,
                    drawnSymbols = drawnSymbols,
                    slotInterpretations = slotInterpretations,
                    synthesis = ReadingSynthesis(
                        archetypeTitleKey = entry.titleResKey,
                        dominantGroupKey = dominantGroupKey,
                        fluidityLevel = fluidity,
                        narrativeKey = entry.sentenceResKey,
                        synergyKey = pattern.labelResKey,
                        focusSymbolId = sortedFaces.first().id,
                        adviceSymbolId = sortedFaces.last().id
                    )
                )
                AstragalomancyEvaluation(
                    spread = spread,
                    realisticPhysics = outcome.realisticPhysics,
                    tokens = outcome.tokens,
                    sortedFaces = sortedFaces,
                    sum = sum,
                    bouraEntry = entry,
                    asiaMinorEntry = null,
                    greekLetter = null,
                    deity = entry.deity,
                    grade = entry.grade,
                    structurePattern = pattern,
                    recommendedDomain = null,
                    reading = reading
                )
            }

            AstragalSpreadType.ASIA_MINOR_5 -> {
                val entry = AstragalTables.lookupAsiaMinor(sortedFaces)
                val fluidity = gradeToFluidity(entry.grade)
                val dominantGroupKey = "ASIA_${entry.key}"
                val reading = DivinationReading(
                    system = DivinationSystem.ASTRAGALOMANCY,
                    spread = spread,
                    allowReversals = outcome.realisticPhysics,
                    drawnSymbols = drawnSymbols,
                    slotInterpretations = slotInterpretations,
                    synthesis = ReadingSynthesis(
                        archetypeTitleKey = entry.titleResKey,
                        dominantGroupKey = dominantGroupKey,
                        fluidityLevel = fluidity,
                        narrativeKey = entry.sentenceResKey,
                        synergyKey = pattern.labelResKey,
                        focusSymbolId = sortedFaces.first().id,
                        adviceSymbolId = sortedFaces.last().id
                    )
                )
                AstragalomancyEvaluation(
                    spread = spread,
                    realisticPhysics = outcome.realisticPhysics,
                    tokens = outcome.tokens,
                    sortedFaces = sortedFaces,
                    sum = sum,
                    bouraEntry = null,
                    asiaMinorEntry = entry,
                    greekLetter = null,
                    deity = entry.deity,
                    grade = entry.grade,
                    structurePattern = pattern,
                    recommendedDomain = entry.recommendedDomain,
                    reading = reading
                )
            }

            AstragalSpreadType.ALPHABET_24 -> {
                val letter = AstragalTables.lookupGreekLetter(facesInOrder)
                val bouraContext = AstragalTables.lookupBoura(sortedFaces)
                val fluidity = gradeToFluidity(letter.grade)
                val dominantGroupKey = "ALPHA_${letter.name}"
                val reading = DivinationReading(
                    system = DivinationSystem.ASTRAGALOMANCY,
                    spread = spread,
                    allowReversals = outcome.realisticPhysics,
                    drawnSymbols = drawnSymbols,
                    slotInterpretations = slotInterpretations,
                    synthesis = ReadingSynthesis(
                        archetypeTitleKey = letter.nameResKey,
                        dominantGroupKey = dominantGroupKey,
                        fluidityLevel = fluidity,
                        narrativeKey = letter.sentenceResKey,
                        synergyKey = pattern.labelResKey,
                        focusSymbolId = sortedFaces.first().id,
                        adviceSymbolId = sortedFaces.last().id
                    )
                )
                AstragalomancyEvaluation(
                    spread = spread,
                    realisticPhysics = outcome.realisticPhysics,
                    tokens = outcome.tokens,
                    sortedFaces = sortedFaces,
                    sum = sum,
                    bouraEntry = bouraContext,
                    asiaMinorEntry = null,
                    greekLetter = letter,
                    deity = bouraContext.deity,
                    grade = letter.grade,
                    structurePattern = pattern,
                    recommendedDomain = null,
                    reading = reading
                )
            }
        }
    }

    fun detectStructurePattern(sortedFaces: List<AstragalFace>): AstragalStructurePattern {
        if (sortedFaces.isEmpty()) return AstragalStructurePattern.BALANCED_MIDDLE
        val counts = sortedFaces.groupingBy { it }.eachCount()
        val distinctCount = counts.size
        val maxFreq = counts.values.maxOrNull() ?: 0

        return when {
            distinctCount == 4 -> AstragalStructurePattern.APHRODITE_ALL_DISTINCT
            maxFreq == sortedFaces.size -> AstragalStructurePattern.PURE_QUAD_OR_QUINTET
            sortedFaces.size == 5 && maxFreq == 4 -> AstragalStructurePattern.FOUR_OF_A_KIND
            sortedFaces.size == 5 && distinctCount == 2 && maxFreq == 3 -> AstragalStructurePattern.FULL_HOUSE
            sortedFaces.size == 4 && distinctCount == 2 && maxFreq == 2 -> AstragalStructurePattern.DOUBLE_PAIR
            (counts[AstragalFace.CHIOS_1] ?: 0) >= 2 &&
                (counts[AstragalFace.CHIOS_1] ?: 0) > (counts[AstragalFace.KOOS_6] ?: 0) ->
                AstragalStructurePattern.DOMINANT_CHIOS_1
            (counts[AstragalFace.KOOS_6] ?: 0) >= 2 &&
                (counts[AstragalFace.KOOS_6] ?: 0) >= (counts[AstragalFace.CHIOS_1] ?: 0) ->
                AstragalStructurePattern.DOMINANT_KOOS_6
            else -> AstragalStructurePattern.BALANCED_MIDDLE
        }
    }

    private fun gradeToFluidity(grade: AstragalAuguryGrade): FluidityLevel = when (grade) {
        AstragalAuguryGrade.AUSPICIOUS,
        AstragalAuguryGrade.FAVORABLE -> FluidityLevel.FLOWING
        AstragalAuguryGrade.BALANCED -> FluidityLevel.BALANCED
        AstragalAuguryGrade.CAUTION,
        AstragalAuguryGrade.UNFAVORABLE -> FluidityLevel.CHALLENGING
    }
}
