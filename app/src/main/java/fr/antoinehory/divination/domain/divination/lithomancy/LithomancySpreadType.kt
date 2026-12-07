package fr.antoinehory.divination.domain.divination.lithomancy

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The 4 consultation methods for Lithomancy (`LITHOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class LithomancySpreadType(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val slots: List<SpreadSlot>,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    CAST_MAT(
        id = "LITHOMANCY_CAST_MAT",
        symbolCount = 13,
        layoutType = SpreadLayoutType.SPATIAL_MAT,
        slots = List(18) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.CONTEXT_OR_PRESENT
                    1, 2 -> SlotCategory.RESOURCE_OR_ADVICE
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "lithomancy_slot_mat_stone",
                descriptionResKey = "lithomancy_slot_mat_stone_desc"
            )
        },
        titleResKey = "lithomancy_spread_cast_mat_title",
        levelResKey = "lithomancy_spread_cast_mat_level",
        descriptionResKey = "lithomancy_spread_cast_mat_desc",
        intentionPromptResKey = "lithomancy_intention_cast_mat"
    ),
    BAG_THREE(
        id = "LITHOMANCY_BAG_THREE",
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "lithomancy_slot_bag_1_title",
                descriptionResKey = "lithomancy_slot_bag_1_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.OBSTACLE_OR_CAUTION,
                titleResKey = "lithomancy_slot_bag_2_title",
                descriptionResKey = "lithomancy_slot_bag_2_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "lithomancy_slot_bag_3_title",
                descriptionResKey = "lithomancy_slot_bag_3_desc"
            )
        ),
        titleResKey = "lithomancy_spread_bag_three_title",
        levelResKey = "lithomancy_spread_bag_three_level",
        descriptionResKey = "lithomancy_spread_bag_three_desc",
        intentionPromptResKey = "lithomancy_intention_bag_three"
    ),
    DAILY_ONE(
        id = "LITHOMANCY_DAILY_ONE",
        symbolCount = 1,
        layoutType = SpreadLayoutType.SINGLE,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "lithomancy_slot_daily_title",
                descriptionResKey = "lithomancy_slot_daily_desc"
            )
        ),
        titleResKey = "lithomancy_spread_daily_title",
        levelResKey = "lithomancy_spread_daily_level",
        descriptionResKey = "lithomancy_spread_daily_desc",
        intentionPromptResKey = "lithomancy_intention_daily"
    ),
    YES_NO(
        id = "LITHOMANCY_YES_NO",
        symbolCount = 2,
        layoutType = SpreadLayoutType.BINARY_TWO,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "lithomancy_slot_yesno_sun_title",
                descriptionResKey = "lithomancy_slot_yesno_sun_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.OBSTACLE_OR_CAUTION,
                titleResKey = "lithomancy_slot_yesno_saturn_title",
                descriptionResKey = "lithomancy_slot_yesno_saturn_desc"
            )
        ),
        titleResKey = "lithomancy_spread_yes_no_title",
        levelResKey = "lithomancy_spread_yes_no_level",
        descriptionResKey = "lithomancy_spread_yes_no_desc",
        intentionPromptResKey = "lithomancy_intention_yes_no"
    );

    override val system: DivinationSystem get() = DivinationSystem.LITHOMANCY

    val isSpatialCast: Boolean
        get() = this == CAST_MAT || this == YES_NO

    fun effectiveStoneCount(stoneSet: LithomancyStoneSet): Int = when (this) {
        CAST_MAT -> stoneSet.stoneCount
        else -> symbolCount
    }

    companion object {
        fun fromId(id: String): LithomancySpreadType? = entries.firstOrNull { it.id == id }
    }
}
