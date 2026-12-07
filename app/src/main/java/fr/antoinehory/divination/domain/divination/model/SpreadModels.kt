package fr.antoinehory.divination.domain.divination.model

/**
 * Semantic role category of a slot in a spread, used by interpretation engines
 * to modulate a symbol's meaning regardless of the specific divination system.
 */
enum class SlotCategory {
    CONTEXT_OR_PRESENT,
    PAST_OR_ROOT,
    OBSTACLE_OR_CAUTION,
    RESOURCE_OR_ADVICE,
    OUTCOME_OR_SYNTHESIS
}

/**
 * Geometric board layout hint for rendering a spread across screen sizes.
 */
enum class SpreadLayoutType {
    SINGLE,
    LINE_3,
    QUAD_4,
    CROSS_5,
    ODIN_6_PLUS_1,
    CELTIC_CROSS_10,
    ASTRO_WHEEL_12,
    SPATIAL_MAT,
    TIMELINE_BANDS,
    LIFE_QUADRANTS,
    BINARY_TWO
}

/**
 * Single positional slot within a [SpreadDefinition].
 */
data class SpreadSlot(
    val index: Int,
    val role: SlotCategory,
    val titleResKey: String,
    val descriptionResKey: String
)

/**
 * Contract describing a spread template (1, 3, 5, 7 runes or future Tarot spreads).
 */
interface SpreadDefinition {
    val id: String
    val system: DivinationSystem
    val symbolCount: Int
    val layoutType: SpreadLayoutType
    val slots: List<SpreadSlot>
    val titleResKey: String
    val levelResKey: String
    val descriptionResKey: String
    val intentionPromptResKey: String
}
