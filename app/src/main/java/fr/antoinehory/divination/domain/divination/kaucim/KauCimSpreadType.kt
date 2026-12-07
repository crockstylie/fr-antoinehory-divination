package fr.antoinehory.divination.domain.divination.kaucim

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * The two consultation modes for Kau Cim (`KAU_CIM_TIRAGES_ET_SYNTHESE.md`).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class KauCimSpreadType(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val slots: List<SpreadSlot>,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String,
    val requiresJiaobeiConfirmation: Boolean
) : SpreadDefinition {
    TEMPLE_RITUAL(
        id = "KAU_CIM_TEMPLE_RITUAL",
        symbolCount = 1,
        layoutType = SpreadLayoutType.SINGLE,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "kau_cim_slot_stick_title",
                descriptionResKey = "kau_cim_slot_ritual_desc"
            )
        ),
        titleResKey = "kau_cim_spread_ritual_title",
        levelResKey = "kau_cim_spread_ritual_level",
        descriptionResKey = "kau_cim_spread_ritual_desc",
        intentionPromptResKey = "kau_cim_intention_ritual",
        requiresJiaobeiConfirmation = true
    ),
    QUICK_DRAW(
        id = "KAU_CIM_QUICK_DRAW",
        symbolCount = 1,
        layoutType = SpreadLayoutType.SINGLE,
        slots = listOf(
            SpreadSlot(
                index = 0,
                role = SlotCategory.OUTCOME_OR_SYNTHESIS,
                titleResKey = "kau_cim_slot_stick_title",
                descriptionResKey = "kau_cim_slot_quick_desc"
            )
        ),
        titleResKey = "kau_cim_spread_quick_title",
        levelResKey = "kau_cim_spread_quick_level",
        descriptionResKey = "kau_cim_spread_quick_desc",
        intentionPromptResKey = "kau_cim_intention_quick",
        requiresJiaobeiConfirmation = false
    );

    override val system: DivinationSystem get() = DivinationSystem.KAU_CIM

    companion object {
        fun fromId(id: String): KauCimSpreadType? = entries.firstOrNull { it.id == id }
    }
}
