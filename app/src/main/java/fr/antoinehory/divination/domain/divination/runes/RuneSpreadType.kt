package fr.antoinehory.divination.domain.divination.runes

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The four Elder Futhark spreads (1, 3, 5, and 7 runes) modeled after progressive runic divination.
 * Pure Kotlin (zero `android.*` imports).
 */
enum class RuneSpreadType(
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
        titleResKey = "rune_spread_daily_title",
        levelResKey = "rune_spread_daily_level",
        descriptionResKey = "rune_spread_daily_desc",
        intentionPromptResKey = "rune_intention_daily",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "rune_slot_daily_guidance_title",
                descriptionResKey = "rune_slot_daily_guidance_desc"
            )
        )
    ),

    NORNS_THREE(
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        titleResKey = "rune_spread_norns_title",
        levelResKey = "rune_spread_norns_level",
        descriptionResKey = "rune_spread_norns_desc",
        intentionPromptResKey = "rune_intention_norns",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.PAST_OR_ROOT,
                titleResKey = "rune_slot_norns_past_title",
                descriptionResKey = "rune_slot_norns_past_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "rune_slot_norns_present_title",
                descriptionResKey = "rune_slot_norns_present_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "rune_slot_norns_future_title",
                descriptionResKey = "rune_slot_norns_future_desc"
            )
        )
    ),

    CROSS_FIVE(
        symbolCount = 5,
        layoutType = SpreadLayoutType.CROSS_5,
        titleResKey = "rune_spread_cross_title",
        levelResKey = "rune_spread_cross_level",
        descriptionResKey = "rune_spread_cross_desc",
        intentionPromptResKey = "rune_intention_cross",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "rune_slot_cross_context_title",
                descriptionResKey = "rune_slot_cross_context_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.OBSTACLE_OR_CAUTION,
                titleResKey = "rune_slot_cross_obstacle_title",
                descriptionResKey = "rune_slot_cross_obstacle_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "rune_slot_cross_resource_title",
                descriptionResKey = "rune_slot_cross_resource_desc"
            ),
            SpreadSlot(
                index = 3,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "rune_slot_cross_path_title",
                descriptionResKey = "rune_slot_cross_path_desc"
            ),
            SpreadSlot(
                index = 4,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "rune_slot_cross_evolution_title",
                descriptionResKey = "rune_slot_cross_evolution_desc"
            )
        )
    ),

    ODIN_SEVEN(
        symbolCount = 7,
        layoutType = SpreadLayoutType.ODIN_6_PLUS_1,
        titleResKey = "rune_spread_odin_title",
        levelResKey = "rune_spread_odin_level",
        descriptionResKey = "rune_spread_odin_desc",
        intentionPromptResKey = "rune_intention_odin",
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "rune_slot_odin_visible_title",
                descriptionResKey = "rune_slot_odin_visible_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "rune_slot_odin_hidden_title",
                descriptionResKey = "rune_slot_odin_hidden_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.PAST_OR_ROOT,
                titleResKey = "rune_slot_odin_root_internal_title",
                descriptionResKey = "rune_slot_odin_root_internal_desc"
            ),
            SpreadSlot(
                index = 3,
                role = SlotCategory.PAST_OR_ROOT,
                titleResKey = "rune_slot_odin_root_external_title",
                descriptionResKey = "rune_slot_odin_root_external_desc"
            ),
            SpreadSlot(
                index = 4,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "rune_slot_odin_opportunity_title",
                descriptionResKey = "rune_slot_odin_opportunity_desc"
            ),
            SpreadSlot(
                index = 5,
                role = SlotCategory.OBSTACLE_OR_CAUTION,
                titleResKey = "rune_slot_odin_caution_title",
                descriptionResKey = "rune_slot_odin_caution_desc"
            ),
            SpreadSlot(
                index = 6,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "rune_slot_odin_synthesis_title",
                descriptionResKey = "rune_slot_odin_synthesis_desc"
            )
        )
    );

    override val id: String
        get() = name

    override val system: DivinationSystem
        get() = DivinationSystem.RUNES

    companion object {
        fun fromId(id: String): RuneSpreadType? = entries.firstOrNull { it.id == id }
    }
}
