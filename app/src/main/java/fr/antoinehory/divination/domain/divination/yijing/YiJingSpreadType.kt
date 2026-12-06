package fr.antoinehory.divination.domain.divination.yijing

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * Yi Jing consultation methods modeled as [SpreadDefinition] templates (6 lines bottom-to-top).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class YiJingSpreadType(
    val method: YiJingMethod,
    override val id: String,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    THREE_COINS(
        method = YiJingMethod.THREE_COINS,
        id = "THREE_COINS",
        titleResKey = "yijing_method_coins_title",
        levelResKey = "yijing_method_coins_level",
        descriptionResKey = "yijing_method_coins_desc",
        intentionPromptResKey = "yijing_intention_coins"
    ),
    YARROW_STALKS(
        method = YiJingMethod.YARROW_STALKS,
        id = "YARROW_STALKS",
        titleResKey = "yijing_method_yarrow_title",
        levelResKey = "yijing_method_yarrow_level",
        descriptionResKey = "yijing_method_yarrow_desc",
        intentionPromptResKey = "yijing_intention_yarrow"
    );

    override val system: DivinationSystem = DivinationSystem.YIJING
    override val symbolCount: Int = 6
    override val layoutType: SpreadLayoutType = SpreadLayoutType.LINE_3

    override val slots: List<SpreadSlot> = listOf(
        SpreadSlot(
            index = 0,
            role = SlotCategory.PAST_OR_ROOT,
            titleResKey = "yijing_slot_line_1_title",
            descriptionResKey = "yijing_slot_line_1_desc"
        ),
        SpreadSlot(
            index = 1,
            role = SlotCategory.CONTEXT_OR_PRESENT,
            titleResKey = "yijing_slot_line_2_title",
            descriptionResKey = "yijing_slot_line_2_desc"
        ),
        SpreadSlot(
            index = 2,
            role = SlotCategory.OBSTACLE_OR_CAUTION,
            titleResKey = "yijing_slot_line_3_title",
            descriptionResKey = "yijing_slot_line_3_desc"
        ),
        SpreadSlot(
            index = 3,
            role = SlotCategory.RESOURCE_OR_ADVICE,
            titleResKey = "yijing_slot_line_4_title",
            descriptionResKey = "yijing_slot_line_4_desc"
        ),
        SpreadSlot(
            index = 4,
            role = SlotCategory.RESOURCE_OR_ADVICE,
            titleResKey = "yijing_slot_line_5_title",
            descriptionResKey = "yijing_slot_line_5_desc"
        ),
        SpreadSlot(
            index = 5,
            role = SlotCategory.OUTCOME_OR_SYNTHESIS,
            titleResKey = "yijing_slot_line_6_title",
            descriptionResKey = "yijing_slot_line_6_desc"
        )
    )

    companion object {
        fun fromId(id: String): YiJingSpreadType? = entries.firstOrNull { it.id == id }

        fun fromMethod(method: YiJingMethod): YiJingSpreadType =
            entries.first { it.method == method }
    }
}
