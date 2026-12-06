package fr.antoinehory.divination.domain.divination.model

/**
 * Overall energetic fluidity balance computed from a completed reading.
 */
enum class FluidityLevel {
    FLOWING,
    BALANCED,
    CHALLENGING
}

/**
 * Contextualized pure-domain interpretation keys for a single drawn symbol in its slot.
 */
data class SymbolSlotInterpretation<out T : OracleSymbol>(
    val drawnSymbol: DrawnSymbol<T>,
    val orientationContextKey: String,
    val modulatedRoleKey: String
)

/**
 * Transversal pure-domain synthesis of a complete reading.
 * UI resolves the keys via `StringProvider` into localized prose.
 */
data class ReadingSynthesis(
    val archetypeTitleKey: String,
    val dominantGroupKey: String,
    val fluidityLevel: FluidityLevel,
    val narrativeKey: String,
    val synergyKey: String?,
    val focusSymbolId: String,
    val adviceSymbolId: String
)

/**
 * Complete evaluated divination reading produced by a system-specific interpreter.
 */
data class DivinationReading<out T : OracleSymbol>(
    val system: DivinationSystem,
    val spread: SpreadDefinition,
    val allowReversals: Boolean,
    val drawnSymbols: List<DrawnSymbol<T>>,
    val slotInterpretations: List<SymbolSlotInterpretation<T>>,
    val synthesis: ReadingSynthesis
)
