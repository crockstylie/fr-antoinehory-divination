package fr.antoinehory.divination.domain.divination.tarot

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The five Tarot de Marseille spreads (1, 3, 5, 10, and 12 cards).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class TarotSpreadType(
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String,
    override val slots: List<SpreadSlot>
) : SpreadDefinition {

    DAILY_ONE(
        symbolCount = 1,
        layoutType = SpreadLayoutType.SINGLE,
        titleResKey = "tarot_spread_daily_title",
        levelResKey = "tarot_spread_daily_level",
        descriptionResKey = "tarot_spread_daily_desc",
        intentionPromptResKey = "tarot_intention_daily",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "tarot_slot_daily_title",
                descriptionResKey = "tarot_slot_daily_desc"
            )
        )
    ),

    THREE_LINE(
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        titleResKey = "tarot_spread_three_title",
        levelResKey = "tarot_spread_three_level",
        descriptionResKey = "tarot_spread_three_desc",
        intentionPromptResKey = "tarot_intention_three_chrono",
        slots = chronologicalThreeSlots()
    ),

    CROSS_FIVE(
        symbolCount = 5,
        layoutType = SpreadLayoutType.CROSS_5,
        titleResKey = "tarot_spread_cross_title",
        levelResKey = "tarot_spread_cross_level",
        descriptionResKey = "tarot_spread_cross_desc",
        intentionPromptResKey = "tarot_intention_cross",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "tarot_slot_cross_pro_title",
                descriptionResKey = "tarot_slot_cross_pro_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.OBSTACLE_OR_CAUTION,
                titleResKey = "tarot_slot_cross_con_title",
                descriptionResKey = "tarot_slot_cross_con_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "tarot_slot_cross_judge_title",
                descriptionResKey = "tarot_slot_cross_judge_desc"
            ),
            SpreadSlot(
                index = 3,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "tarot_slot_cross_outcome_title",
                descriptionResKey = "tarot_slot_cross_outcome_desc"
            ),
            SpreadSlot(
                index = 4,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "tarot_slot_cross_synthesis_title",
                descriptionResKey = "tarot_slot_cross_synthesis_desc"
            )
        )
    ),

    CELTIC_CROSS_10(
        symbolCount = 10,
        layoutType = SpreadLayoutType.CELTIC_CROSS_10,
        titleResKey = "tarot_spread_celtic_title",
        levelResKey = "tarot_spread_celtic_level",
        descriptionResKey = "tarot_spread_celtic_desc",
        intentionPromptResKey = "tarot_intention_celtic",
        slots = listOf(
            SpreadSlot(0, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_celtic_1_title", "tarot_slot_celtic_1_desc"),
            SpreadSlot(1, SlotCategory.OBSTACLE_OR_CAUTION, "tarot_slot_celtic_2_title", "tarot_slot_celtic_2_desc"),
            SpreadSlot(2, SlotCategory.PAST_OR_ROOT, "tarot_slot_celtic_3_title", "tarot_slot_celtic_3_desc"),
            SpreadSlot(3, SlotCategory.PAST_OR_ROOT, "tarot_slot_celtic_4_title", "tarot_slot_celtic_4_desc"),
            SpreadSlot(4, SlotCategory.RESOURCE_OR_ADVICE, "tarot_slot_celtic_5_title", "tarot_slot_celtic_5_desc"),
            SpreadSlot(5, SlotCategory.OUTCOME_OR_SYNTHESIS, "tarot_slot_celtic_6_title", "tarot_slot_celtic_6_desc"),
            SpreadSlot(6, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_celtic_7_title", "tarot_slot_celtic_7_desc"),
            SpreadSlot(7, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_celtic_8_title", "tarot_slot_celtic_8_desc"),
            SpreadSlot(8, SlotCategory.OBSTACLE_OR_CAUTION, "tarot_slot_celtic_9_title", "tarot_slot_celtic_9_desc"),
            SpreadSlot(9, SlotCategory.OUTCOME_OR_SYNTHESIS, "tarot_slot_celtic_10_title", "tarot_slot_celtic_10_desc")
        )
    ),

    ASTRO_WHEEL_12(
        symbolCount = 12,
        layoutType = SpreadLayoutType.ASTRO_WHEEL_12,
        titleResKey = "tarot_spread_astro_title",
        levelResKey = "tarot_spread_astro_level",
        descriptionResKey = "tarot_spread_astro_desc",
        intentionPromptResKey = "tarot_intention_astro",
        slots = listOf(
            SpreadSlot(0, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_astro_1_title", "tarot_slot_astro_1_desc"),
            SpreadSlot(1, SlotCategory.RESOURCE_OR_ADVICE, "tarot_slot_astro_2_title", "tarot_slot_astro_2_desc"),
            SpreadSlot(2, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_astro_3_title", "tarot_slot_astro_3_desc"),
            SpreadSlot(3, SlotCategory.PAST_OR_ROOT, "tarot_slot_astro_4_title", "tarot_slot_astro_4_desc"),
            SpreadSlot(4, SlotCategory.RESOURCE_OR_ADVICE, "tarot_slot_astro_5_title", "tarot_slot_astro_5_desc"),
            SpreadSlot(5, SlotCategory.OBSTACLE_OR_CAUTION, "tarot_slot_astro_6_title", "tarot_slot_astro_6_desc"),
            SpreadSlot(6, SlotCategory.CONTEXT_OR_PRESENT, "tarot_slot_astro_7_title", "tarot_slot_astro_7_desc"),
            SpreadSlot(7, SlotCategory.OBSTACLE_OR_CAUTION, "tarot_slot_astro_8_title", "tarot_slot_astro_8_desc"),
            SpreadSlot(8, SlotCategory.RESOURCE_OR_ADVICE, "tarot_slot_astro_9_title", "tarot_slot_astro_9_desc"),
            SpreadSlot(9, SlotCategory.OUTCOME_OR_SYNTHESIS, "tarot_slot_astro_10_title", "tarot_slot_astro_10_desc"),
            SpreadSlot(10, SlotCategory.RESOURCE_OR_ADVICE, "tarot_slot_astro_11_title", "tarot_slot_astro_11_desc"),
            SpreadSlot(11, SlotCategory.OBSTACLE_OR_CAUTION, "tarot_slot_astro_12_title", "tarot_slot_astro_12_desc")
        )
    );

    override val id: String
        get() = name

    override val system: DivinationSystem
        get() = DivinationSystem.TAROT

    fun slotsFor(threeLineVariant: TarotThreeLineVariant): List<SpreadSlot> = when (this) {
        THREE_LINE -> when (threeLineVariant) {
            TarotThreeLineVariant.CHRONOLOGICAL -> chronologicalThreeSlots()
            TarotThreeLineVariant.ANALYTICAL -> analyticalThreeSlots()
        }
        else -> slots
    }

    fun intentionPromptResKeyFor(threeLineVariant: TarotThreeLineVariant): String = when (this) {
        THREE_LINE -> when (threeLineVariant) {
            TarotThreeLineVariant.CHRONOLOGICAL -> "tarot_intention_three_chrono"
            TarotThreeLineVariant.ANALYTICAL -> "tarot_intention_three_analytical"
        }
        else -> intentionPromptResKey
    }

    /**
     * In the traditional Marseille Cross spread with the 22 Major Arcana,
     * the player draws 4 cards and the 5th synthesis card is computed by theosophical reduction.
     */
    fun manualDrawCount(deckMode: TarotDeckMode): Int =
        if (this == CROSS_FIVE && deckMode == TarotDeckMode.MAJOR_22) 4 else symbolCount

    companion object {
        fun fromId(id: String): TarotSpreadType? = entries.firstOrNull { it.id == id }
    }
}

private fun chronologicalThreeSlots(): List<SpreadSlot> = listOf(
    SpreadSlot(
        index = 0,
        role = SlotCategory.PAST_OR_ROOT,
        titleResKey = "tarot_slot_three_past_title",
        descriptionResKey = "tarot_slot_three_past_desc"
    ),
    SpreadSlot(
        index = 1,
        role = SlotCategory.CONTEXT_OR_PRESENT,
        titleResKey = "tarot_slot_three_present_title",
        descriptionResKey = "tarot_slot_three_present_desc"
    ),
    SpreadSlot(
        index = 2,
        role = SlotCategory.OUTCOME_OR_SYNTHESIS,
        titleResKey = "tarot_slot_three_future_title",
        descriptionResKey = "tarot_slot_three_future_desc"
    )
)

private fun analyticalThreeSlots(): List<SpreadSlot> = listOf(
    SpreadSlot(
        index = 0,
        role = SlotCategory.CONTEXT_OR_PRESENT,
        titleResKey = "tarot_slot_three_situation_title",
        descriptionResKey = "tarot_slot_three_situation_desc"
    ),
    SpreadSlot(
        index = 1,
        role = SlotCategory.OBSTACLE_OR_CAUTION,
        titleResKey = "tarot_slot_three_obstacle_title",
        descriptionResKey = "tarot_slot_three_obstacle_desc"
    ),
    SpreadSlot(
        index = 2,
        role = SlotCategory.RESOURCE_OR_ADVICE,
        titleResKey = "tarot_slot_three_advice_title",
        descriptionResKey = "tarot_slot_three_advice_desc"
    )
)
