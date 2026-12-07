package fr.antoinehory.divination.domain.divination.astragalomancy

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The 3 antique Astragalomancy sanctuary methods (`ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md`).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class AstragalSpreadType(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val slots: List<SpreadSlot>,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    BOURA_4(
        id = "ASTRAGAL_BOURA_4",
        symbolCount = 4,
        layoutType = SpreadLayoutType.QUAD_4,
        slots = List(4) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.PAST_OR_ROOT
                    1 -> SlotCategory.CONTEXT_OR_PRESENT
                    2 -> SlotCategory.RESOURCE_OR_ADVICE
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "astragal_slot_bone_title",
                descriptionResKey = "astragal_slot_boura_desc"
            )
        },
        titleResKey = "astragal_spread_boura_title",
        levelResKey = "astragal_spread_boura_level",
        descriptionResKey = "astragal_spread_boura_desc",
        intentionPromptResKey = "astragal_intention_boura"
    ),
    ASIA_MINOR_5(
        id = "ASTRAGAL_ASIA_MINOR_5",
        symbolCount = 5,
        layoutType = SpreadLayoutType.CROSS_5,
        slots = List(5) { index ->
            SpreadSlot(
                index = index,
                role = when (index) {
                    0 -> SlotCategory.CONTEXT_OR_PRESENT
                    1 -> SlotCategory.PAST_OR_ROOT
                    2 -> SlotCategory.OBSTACLE_OR_CAUTION
                    3 -> SlotCategory.RESOURCE_OR_ADVICE
                    else -> SlotCategory.OUTCOME_OR_SYNTHESIS
                },
                titleResKey = "astragal_slot_bone_title",
                descriptionResKey = "astragal_slot_asia_desc"
            )
        },
        titleResKey = "astragal_spread_asia_title",
        levelResKey = "astragal_spread_asia_level",
        descriptionResKey = "astragal_spread_asia_desc",
        intentionPromptResKey = "astragal_intention_asia"
    ),
    ALPHABET_24(
        id = "ASTRAGAL_ALPHABET_24",
        symbolCount = 4,
        layoutType = SpreadLayoutType.SINGLE,
        slots = List(4) { index ->
            SpreadSlot(
                index = index,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "astragal_slot_bone_title",
                descriptionResKey = "astragal_slot_alpha_desc"
            )
        },
        titleResKey = "astragal_spread_alpha_title",
        levelResKey = "astragal_spread_alpha_level",
        descriptionResKey = "astragal_spread_alpha_desc",
        intentionPromptResKey = "astragal_intention_alpha"
    );

    override val system: DivinationSystem get() = DivinationSystem.ASTRAGALOMANCY

    companion object {
        fun fromId(id: String): AstragalSpreadType? = entries.firstOrNull { it.id == id }
    }
}
