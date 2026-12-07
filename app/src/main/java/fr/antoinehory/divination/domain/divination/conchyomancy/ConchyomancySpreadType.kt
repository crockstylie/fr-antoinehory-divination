package fr.antoinehory.divination.domain.divination.conchyomancy

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The 4 consultation methods for Conchyomancie (`CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class ConchyomancySpreadType(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val slots: List<SpreadSlot>,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    CONCHY_OBI_FOUR(
        id = "CONCHY_OBI_FOUR",
        symbolCount = 4,
        layoutType = SpreadLayoutType.BINARY_TWO,
        slots = List(4) { index ->
            SpreadSlot(
                index = index,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "conchy_slot_obi_title",
                descriptionResKey = "conchy_slot_obi_desc"
            )
        },
        titleResKey = "conchy_spread_obi_title",
        levelResKey = "conchy_spread_obi_level",
        descriptionResKey = "conchy_spread_obi_desc",
        intentionPromptResKey = "conchy_intention_obi"
    ),
    CONCHY_CROSS_EIGHT(
        id = "CONCHY_CROSS_EIGHT",
        symbolCount = 8,
        layoutType = SpreadLayoutType.CROSS_5,
        slots = List(8) { index ->
            val role = when (index) {
                0, 1 -> SlotCategory.RESOURCE_OR_ADVICE
                2, 3 -> SlotCategory.OBSTACLE_OR_CAUTION
                4, 5 -> SlotCategory.PAST_OR_ROOT
                else -> SlotCategory.OUTCOME_OR_SYNTHESIS
            }
            val (titleKey, descKey) = when (index) {
                0, 1 -> "conchy_slot_cross_top_title" to "conchy_slot_cross_top_desc"
                2, 3 -> "conchy_slot_cross_bottom_title" to "conchy_slot_cross_bottom_desc"
                4, 5 -> "conchy_slot_cross_left_title" to "conchy_slot_cross_left_desc"
                else -> "conchy_slot_cross_right_title" to "conchy_slot_cross_right_desc"
            }
            SpreadSlot(
                index = index,
                role = role,
                titleResKey = titleKey,
                descriptionResKey = descKey
            )
        },
        titleResKey = "conchy_spread_cross_title",
        levelResKey = "conchy_spread_cross_level",
        descriptionResKey = "conchy_spread_cross_desc",
        intentionPromptResKey = "conchy_intention_cross"
    ),
    CONCHY_ODU_SIXTEEN(
        id = "CONCHY_ODU_SIXTEEN",
        symbolCount = 16,
        layoutType = SpreadLayoutType.SPATIAL_MAT,
        slots = List(16) { index ->
            SpreadSlot(
                index = index,
                role = if (index < 8) SlotCategory.CONTEXT_OR_PRESENT else SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "conchy_slot_odu_title",
                descriptionResKey = "conchy_slot_odu_desc"
            )
        },
        titleResKey = "conchy_spread_odu_title",
        levelResKey = "conchy_spread_odu_level",
        descriptionResKey = "conchy_spread_odu_desc",
        intentionPromptResKey = "conchy_intention_odu"
    ),
    CONCHY_SHELL_PICK(
        id = "CONCHY_SHELL_PICK",
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.PAST_OR_ROOT,
                titleResKey = "conchy_slot_shell_1_title",
                descriptionResKey = "conchy_slot_shell_1_desc"
            ),
            SpreadSlot(
                index = 1,
                role = SlotCategory.CONTEXT_OR_PRESENT,
                titleResKey = "conchy_slot_shell_2_title",
                descriptionResKey = "conchy_slot_shell_2_desc"
            ),
            SpreadSlot(
                index = 2,
                role = SlotCategory.RESOURCE_OR_ADVICE,
                titleResKey = "conchy_slot_shell_3_title",
                descriptionResKey = "conchy_slot_shell_3_desc"
            )
        ),
        titleResKey = "conchy_spread_shells_title",
        levelResKey = "conchy_spread_shells_level",
        descriptionResKey = "conchy_spread_shells_desc",
        intentionPromptResKey = "conchy_intention_shells"
    );

    override val system: DivinationSystem get() = DivinationSystem.CONCHYOMANCY

    val isInstantCast: Boolean
        get() = this != CONCHY_SHELL_PICK

    companion object {
        fun fromId(id: String): ConchyomancySpreadType? = entries.firstOrNull { it.id == id }
    }
}
