package fr.antoinehory.divination.ui.divination.runes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneAett
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType

@get:DrawableRes
val Rune.drawableRes: Int
    get() = when (this) {
        Rune.FEHU -> R.drawable.ic_rune_01_fehu
        Rune.URUZ -> R.drawable.ic_rune_02_uruz
        Rune.THURISAZ -> R.drawable.ic_rune_03_thurisaz
        Rune.ANSUZ -> R.drawable.ic_rune_04_ansuz
        Rune.RAIDHO -> R.drawable.ic_rune_05_raidho
        Rune.KENAZ -> R.drawable.ic_rune_06_kenaz
        Rune.GEBO -> R.drawable.ic_rune_07_gebo
        Rune.WUNJO -> R.drawable.ic_rune_08_wunjo
        Rune.HAGALAZ -> R.drawable.ic_rune_09_hagalaz
        Rune.NAUTHIZ -> R.drawable.ic_rune_10_nauthiz
        Rune.ISA -> R.drawable.ic_rune_11_isa
        Rune.JERA -> R.drawable.ic_rune_12_jera
        Rune.EIHWAZ -> R.drawable.ic_rune_13_eihwaz
        Rune.PERTHRO -> R.drawable.ic_rune_14_perthro
        Rune.ALGIZ -> R.drawable.ic_rune_15_algiz
        Rune.SOWILO -> R.drawable.ic_rune_16_sowilo
        Rune.TIWAZ -> R.drawable.ic_rune_17_tiwaz
        Rune.BERKANO -> R.drawable.ic_rune_18_berkano
        Rune.EHWAZ -> R.drawable.ic_rune_19_ehwaz
        Rune.MANNAZ -> R.drawable.ic_rune_20_mannaz
        Rune.LAGUZ -> R.drawable.ic_rune_21_laguz
        Rune.INGWAZ -> R.drawable.ic_rune_22_ingwaz
        Rune.DAGAZ -> R.drawable.ic_rune_23_dagaz
        Rune.OTHALA -> R.drawable.ic_rune_24_othala
    }

@get:StringRes
val Rune.nameRes: Int
    get() = when (this) {
        Rune.FEHU -> R.string.rune_fehu_name
        Rune.URUZ -> R.string.rune_uruz_name
        Rune.THURISAZ -> R.string.rune_thurisaz_name
        Rune.ANSUZ -> R.string.rune_ansuz_name
        Rune.RAIDHO -> R.string.rune_raidho_name
        Rune.KENAZ -> R.string.rune_kenaz_name
        Rune.GEBO -> R.string.rune_gebo_name
        Rune.WUNJO -> R.string.rune_wunjo_name
        Rune.HAGALAZ -> R.string.rune_hagalaz_name
        Rune.NAUTHIZ -> R.string.rune_nauthiz_name
        Rune.ISA -> R.string.rune_isa_name
        Rune.JERA -> R.string.rune_jera_name
        Rune.EIHWAZ -> R.string.rune_eihwaz_name
        Rune.PERTHRO -> R.string.rune_perthro_name
        Rune.ALGIZ -> R.string.rune_algiz_name
        Rune.SOWILO -> R.string.rune_sowilo_name
        Rune.TIWAZ -> R.string.rune_tiwaz_name
        Rune.BERKANO -> R.string.rune_berkano_name
        Rune.EHWAZ -> R.string.rune_ehwaz_name
        Rune.MANNAZ -> R.string.rune_mannaz_name
        Rune.LAGUZ -> R.string.rune_laguz_name
        Rune.INGWAZ -> R.string.rune_ingwaz_name
        Rune.DAGAZ -> R.string.rune_dagaz_name
        Rune.OTHALA -> R.string.rune_othala_name
    }

@get:StringRes
val Rune.literalRes: Int
    get() = when (this) {
        Rune.FEHU -> R.string.rune_fehu_literal
        Rune.URUZ -> R.string.rune_uruz_literal
        Rune.THURISAZ -> R.string.rune_thurisaz_literal
        Rune.ANSUZ -> R.string.rune_ansuz_literal
        Rune.RAIDHO -> R.string.rune_raidho_literal
        Rune.KENAZ -> R.string.rune_kenaz_literal
        Rune.GEBO -> R.string.rune_gebo_literal
        Rune.WUNJO -> R.string.rune_wunjo_literal
        Rune.HAGALAZ -> R.string.rune_hagalaz_literal
        Rune.NAUTHIZ -> R.string.rune_nauthiz_literal
        Rune.ISA -> R.string.rune_isa_literal
        Rune.JERA -> R.string.rune_jera_literal
        Rune.EIHWAZ -> R.string.rune_eihwaz_literal
        Rune.PERTHRO -> R.string.rune_perthro_literal
        Rune.ALGIZ -> R.string.rune_algiz_literal
        Rune.SOWILO -> R.string.rune_sowilo_literal
        Rune.TIWAZ -> R.string.rune_tiwaz_literal
        Rune.BERKANO -> R.string.rune_berkano_literal
        Rune.EHWAZ -> R.string.rune_ehwaz_literal
        Rune.MANNAZ -> R.string.rune_mannaz_literal
        Rune.LAGUZ -> R.string.rune_laguz_literal
        Rune.INGWAZ -> R.string.rune_ingwaz_literal
        Rune.DAGAZ -> R.string.rune_dagaz_literal
        Rune.OTHALA -> R.string.rune_othala_literal
    }

@get:StringRes
val Rune.keywordsRes: Int
    get() = when (this) {
        Rune.FEHU -> R.string.rune_fehu_keywords
        Rune.URUZ -> R.string.rune_uruz_keywords
        Rune.THURISAZ -> R.string.rune_thurisaz_keywords
        Rune.ANSUZ -> R.string.rune_ansuz_keywords
        Rune.RAIDHO -> R.string.rune_raidho_keywords
        Rune.KENAZ -> R.string.rune_kenaz_keywords
        Rune.GEBO -> R.string.rune_gebo_keywords
        Rune.WUNJO -> R.string.rune_wunjo_keywords
        Rune.HAGALAZ -> R.string.rune_hagalaz_keywords
        Rune.NAUTHIZ -> R.string.rune_nauthiz_keywords
        Rune.ISA -> R.string.rune_isa_keywords
        Rune.JERA -> R.string.rune_jera_keywords
        Rune.EIHWAZ -> R.string.rune_eihwaz_keywords
        Rune.PERTHRO -> R.string.rune_perthro_keywords
        Rune.ALGIZ -> R.string.rune_algiz_keywords
        Rune.SOWILO -> R.string.rune_sowilo_keywords
        Rune.TIWAZ -> R.string.rune_tiwaz_keywords
        Rune.BERKANO -> R.string.rune_berkano_keywords
        Rune.EHWAZ -> R.string.rune_ehwaz_keywords
        Rune.MANNAZ -> R.string.rune_mannaz_keywords
        Rune.LAGUZ -> R.string.rune_laguz_keywords
        Rune.INGWAZ -> R.string.rune_ingwaz_keywords
        Rune.DAGAZ -> R.string.rune_dagaz_keywords
        Rune.OTHALA -> R.string.rune_othala_keywords
    }

@get:StringRes
val Rune.uprightRes: Int
    get() = when (this) {
        Rune.FEHU -> R.string.rune_fehu_upright
        Rune.URUZ -> R.string.rune_uruz_upright
        Rune.THURISAZ -> R.string.rune_thurisaz_upright
        Rune.ANSUZ -> R.string.rune_ansuz_upright
        Rune.RAIDHO -> R.string.rune_raidho_upright
        Rune.KENAZ -> R.string.rune_kenaz_upright
        Rune.GEBO -> R.string.rune_gebo_upright
        Rune.WUNJO -> R.string.rune_wunjo_upright
        Rune.HAGALAZ -> R.string.rune_hagalaz_upright
        Rune.NAUTHIZ -> R.string.rune_nauthiz_upright
        Rune.ISA -> R.string.rune_isa_upright
        Rune.JERA -> R.string.rune_jera_upright
        Rune.EIHWAZ -> R.string.rune_eihwaz_upright
        Rune.PERTHRO -> R.string.rune_perthro_upright
        Rune.ALGIZ -> R.string.rune_algiz_upright
        Rune.SOWILO -> R.string.rune_sowilo_upright
        Rune.TIWAZ -> R.string.rune_tiwaz_upright
        Rune.BERKANO -> R.string.rune_berkano_upright
        Rune.EHWAZ -> R.string.rune_ehwaz_upright
        Rune.MANNAZ -> R.string.rune_mannaz_upright
        Rune.LAGUZ -> R.string.rune_laguz_upright
        Rune.INGWAZ -> R.string.rune_ingwaz_upright
        Rune.DAGAZ -> R.string.rune_dagaz_upright
        Rune.OTHALA -> R.string.rune_othala_upright
    }

@get:StringRes
val Rune.reversedRes: Int
    get() = when (this) {
        Rune.FEHU -> R.string.rune_fehu_reversed
        Rune.URUZ -> R.string.rune_uruz_reversed
        Rune.THURISAZ -> R.string.rune_thurisaz_reversed
        Rune.ANSUZ -> R.string.rune_ansuz_reversed
        Rune.RAIDHO -> R.string.rune_raidho_reversed
        Rune.KENAZ -> R.string.rune_kenaz_reversed
        Rune.GEBO -> R.string.rune_gebo_reversed
        Rune.WUNJO -> R.string.rune_wunjo_reversed
        Rune.HAGALAZ -> R.string.rune_hagalaz_reversed
        Rune.NAUTHIZ -> R.string.rune_nauthiz_reversed
        Rune.ISA -> R.string.rune_isa_reversed
        Rune.JERA -> R.string.rune_jera_reversed
        Rune.EIHWAZ -> R.string.rune_eihwaz_reversed
        Rune.PERTHRO -> R.string.rune_perthro_reversed
        Rune.ALGIZ -> R.string.rune_algiz_reversed
        Rune.SOWILO -> R.string.rune_sowilo_reversed
        Rune.TIWAZ -> R.string.rune_tiwaz_reversed
        Rune.BERKANO -> R.string.rune_berkano_reversed
        Rune.EHWAZ -> R.string.rune_ehwaz_reversed
        Rune.MANNAZ -> R.string.rune_mannaz_reversed
        Rune.LAGUZ -> R.string.rune_laguz_reversed
        Rune.INGWAZ -> R.string.rune_ingwaz_reversed
        Rune.DAGAZ -> R.string.rune_dagaz_reversed
        Rune.OTHALA -> R.string.rune_othala_reversed
    }

@get:StringRes
val RuneSpreadType.titleRes: Int
    get() = when (this) {
        RuneSpreadType.DAILY_ONE -> R.string.rune_spread_daily_title
        RuneSpreadType.NORNS_THREE -> R.string.rune_spread_norns_title
        RuneSpreadType.CROSS_FIVE -> R.string.rune_spread_cross_title
        RuneSpreadType.ODIN_SEVEN -> R.string.rune_spread_odin_title
    }

@get:StringRes
val RuneSpreadType.levelRes: Int
    get() = when (this) {
        RuneSpreadType.DAILY_ONE -> R.string.rune_spread_daily_level
        RuneSpreadType.NORNS_THREE -> R.string.rune_spread_norns_level
        RuneSpreadType.CROSS_FIVE -> R.string.rune_spread_cross_level
        RuneSpreadType.ODIN_SEVEN -> R.string.rune_spread_odin_level
    }

@get:StringRes
val RuneSpreadType.descriptionRes: Int
    get() = when (this) {
        RuneSpreadType.DAILY_ONE -> R.string.rune_spread_daily_desc
        RuneSpreadType.NORNS_THREE -> R.string.rune_spread_norns_desc
        RuneSpreadType.CROSS_FIVE -> R.string.rune_spread_cross_desc
        RuneSpreadType.ODIN_SEVEN -> R.string.rune_spread_odin_desc
    }

@get:StringRes
val RuneSpreadType.intentionRes: Int
    get() = runeIntentionRes(intentionPromptResKey)

@StringRes
fun runeIntentionRes(key: String): Int = when (key) {
    "rune_intention_daily" -> R.string.rune_intention_daily
    "rune_intention_norns" -> R.string.rune_intention_norns
    "rune_intention_cross" -> R.string.rune_intention_cross
    "rune_intention_odin" -> R.string.rune_intention_odin
    else -> R.string.rune_intention_daily
}

@StringRes
fun spreadSlotTitleRes(key: String): Int = when (key) {
    "rune_slot_daily_guidance_title" -> R.string.rune_slot_daily_guidance_title
    "rune_slot_norns_past_title" -> R.string.rune_slot_norns_past_title
    "rune_slot_norns_present_title" -> R.string.rune_slot_norns_present_title
    "rune_slot_norns_future_title" -> R.string.rune_slot_norns_future_title
    "rune_slot_cross_context_title" -> R.string.rune_slot_cross_context_title
    "rune_slot_cross_obstacle_title" -> R.string.rune_slot_cross_obstacle_title
    "rune_slot_cross_resource_title" -> R.string.rune_slot_cross_resource_title
    "rune_slot_cross_path_title" -> R.string.rune_slot_cross_path_title
    "rune_slot_cross_evolution_title" -> R.string.rune_slot_cross_evolution_title
    "rune_slot_odin_visible_title" -> R.string.rune_slot_odin_visible_title
    "rune_slot_odin_hidden_title" -> R.string.rune_slot_odin_hidden_title
    "rune_slot_odin_root_internal_title" -> R.string.rune_slot_odin_root_internal_title
    "rune_slot_odin_root_external_title" -> R.string.rune_slot_odin_root_external_title
    "rune_slot_odin_opportunity_title" -> R.string.rune_slot_odin_opportunity_title
    "rune_slot_odin_caution_title" -> R.string.rune_slot_odin_caution_title
    "rune_slot_odin_synthesis_title" -> R.string.rune_slot_odin_synthesis_title
    else -> R.string.rune_slot_daily_guidance_title
}

@StringRes
fun spreadSlotDescriptionRes(key: String): Int = when (key) {
    "rune_slot_daily_guidance_desc" -> R.string.rune_slot_daily_guidance_desc
    "rune_slot_norns_past_desc" -> R.string.rune_slot_norns_past_desc
    "rune_slot_norns_present_desc" -> R.string.rune_slot_norns_present_desc
    "rune_slot_norns_future_desc" -> R.string.rune_slot_norns_future_desc
    "rune_slot_cross_context_desc" -> R.string.rune_slot_cross_context_desc
    "rune_slot_cross_obstacle_desc" -> R.string.rune_slot_cross_obstacle_desc
    "rune_slot_cross_resource_desc" -> R.string.rune_slot_cross_resource_desc
    "rune_slot_cross_path_desc" -> R.string.rune_slot_cross_path_desc
    "rune_slot_cross_evolution_desc" -> R.string.rune_slot_cross_evolution_desc
    "rune_slot_odin_visible_desc" -> R.string.rune_slot_odin_visible_desc
    "rune_slot_odin_hidden_desc" -> R.string.rune_slot_odin_hidden_desc
    "rune_slot_odin_root_internal_desc" -> R.string.rune_slot_odin_root_internal_desc
    "rune_slot_odin_root_external_desc" -> R.string.rune_slot_odin_root_external_desc
    "rune_slot_odin_opportunity_desc" -> R.string.rune_slot_odin_opportunity_desc
    "rune_slot_odin_caution_desc" -> R.string.rune_slot_odin_caution_desc
    "rune_slot_odin_synthesis_desc" -> R.string.rune_slot_odin_synthesis_desc
    else -> R.string.rune_slot_daily_guidance_desc
}

@StringRes
fun runeModulatorRes(key: String): Int = when (key) {
    "MOD_CONTEXT_UPRIGHT" -> R.string.rune_mod_context_upright
    "MOD_CONTEXT_REVERSED" -> R.string.rune_mod_context_reversed
    "MOD_PAST_UPRIGHT" -> R.string.rune_mod_past_upright
    "MOD_PAST_REVERSED" -> R.string.rune_mod_past_reversed
    "MOD_OBSTACLE_CONSTRUCTIVE_UPRIGHT" -> R.string.rune_mod_obstacle_constructive_upright
    "MOD_OBSTACLE_CHALLENGE_OR_REVERSED" -> R.string.rune_mod_obstacle_challenge_or_reversed
    "MOD_RESOURCE_CONSTRUCTIVE_UPRIGHT" -> R.string.rune_mod_resource_constructive_upright
    "MOD_RESOURCE_CHALLENGE_OR_REVERSED" -> R.string.rune_mod_resource_challenge_or_reversed
    "MOD_OUTCOME_UPRIGHT" -> R.string.rune_mod_outcome_upright
    "MOD_OUTCOME_REVERSED" -> R.string.rune_mod_outcome_reversed
    else -> R.string.rune_mod_context_upright
}

@StringRes
fun runeArchetypeRes(key: String): Int = when (key) {
    "ARCHETYPE_FREYR_FLOWING" -> R.string.rune_archetype_freyr_flowing
    "ARCHETYPE_FREYR_BALANCED" -> R.string.rune_archetype_freyr_balanced
    "ARCHETYPE_FREYR_CHALLENGING" -> R.string.rune_archetype_freyr_challenging
    "ARCHETYPE_HEIMDALL_FLOWING" -> R.string.rune_archetype_heimdall_flowing
    "ARCHETYPE_HEIMDALL_BALANCED" -> R.string.rune_archetype_heimdall_balanced
    "ARCHETYPE_HEIMDALL_CHALLENGING" -> R.string.rune_archetype_heimdall_challenging
    "ARCHETYPE_TYR_FLOWING" -> R.string.rune_archetype_tyr_flowing
    "ARCHETYPE_TYR_BALANCED" -> R.string.rune_archetype_tyr_balanced
    "ARCHETYPE_TYR_CHALLENGING" -> R.string.rune_archetype_tyr_challenging
    "ARCHETYPE_BALANCED_FLOWING" -> R.string.rune_archetype_balanced_flowing
    "ARCHETYPE_BALANCED_BALANCED" -> R.string.rune_archetype_balanced_balanced
    "ARCHETYPE_BALANCED_CHALLENGING" -> R.string.rune_archetype_balanced_challenging
    else -> R.string.rune_archetype_balanced_balanced
}

@StringRes
fun runeNarrativeRes(key: String): Int = when (key) {
    "NARRATIVE_FREYR_FLOWING" -> R.string.rune_narrative_freyr_flowing
    "NARRATIVE_FREYR_BALANCED" -> R.string.rune_narrative_freyr_balanced
    "NARRATIVE_FREYR_CHALLENGING" -> R.string.rune_narrative_freyr_challenging
    "NARRATIVE_HEIMDALL_FLOWING" -> R.string.rune_narrative_heimdall_flowing
    "NARRATIVE_HEIMDALL_BALANCED" -> R.string.rune_narrative_heimdall_balanced
    "NARRATIVE_HEIMDALL_CHALLENGING" -> R.string.rune_narrative_heimdall_challenging
    "NARRATIVE_TYR_FLOWING" -> R.string.rune_narrative_tyr_flowing
    "NARRATIVE_TYR_BALANCED" -> R.string.rune_narrative_tyr_balanced
    "NARRATIVE_TYR_CHALLENGING" -> R.string.rune_narrative_tyr_challenging
    "NARRATIVE_BALANCED_FLOWING" -> R.string.rune_narrative_balanced_flowing
    "NARRATIVE_BALANCED_BALANCED" -> R.string.rune_narrative_balanced_balanced
    "NARRATIVE_BALANCED_CHALLENGING" -> R.string.rune_narrative_balanced_challenging
    else -> R.string.rune_narrative_balanced_balanced
}

@StringRes
fun runeSynergyRes(key: String?): Int? = when (key) {
    "SYNERGY_FEHU_JERA" -> R.string.rune_synergy_fehu_jera
    "SYNERGY_ISA_RAIDHO" -> R.string.rune_synergy_isa_raidho
    "SYNERGY_HAGALAZ_DAGAZ" -> R.string.rune_synergy_hagalaz_dagaz
    "SYNERGY_ANSUZ_KENAZ" -> R.string.rune_synergy_ansuz_kenaz
    "SYNERGY_GEBO_EHWAZ" -> R.string.rune_synergy_gebo_ehwaz
    "SYNERGY_THURISAZ_ALGIZ" -> R.string.rune_synergy_thurisaz_algiz
    "SYNERGY_SOWILO_TIWAZ" -> R.string.rune_synergy_sowilo_tiwaz
    "SYNERGY_LAGUZ_PERTHRO" -> R.string.rune_synergy_laguz_perthro
    "SYNERGY_BERKANO_INGUZ" -> R.string.rune_synergy_berkano_inguz
    "SYNERGY_NAUTHIZ_EIHWAZ" -> R.string.rune_synergy_nauthiz_eihwaz
    else -> null
}

@StringRes
fun runeAettLabelRes(groupKey: String): Int = when (groupKey) {
    RuneAett.FREYR.name -> R.string.runes_aett_freyr
    RuneAett.HEIMDALL.name -> R.string.runes_aett_heimdall
    RuneAett.TYR.name -> R.string.runes_aett_tyr
    else -> R.string.runes_aett_balanced
}

@StringRes
fun fluidityLabelRes(level: FluidityLevel): Int = when (level) {
    FluidityLevel.FLOWING -> R.string.runes_fluidity_flowing
    FluidityLevel.BALANCED -> R.string.runes_fluidity_balanced
    FluidityLevel.CHALLENGING -> R.string.runes_fluidity_challenging
}

fun formatRuneLaunchLogResult(spreadId: String, drawn: List<Pair<Rune, Boolean>>): String {
    val tokens = drawn.joinToString(",") { (rune, reversed) ->
        "${rune.id}${if (reversed) "-" else "+"}"
    }
    return "$spreadId:$tokens"
}

fun parseRuneLaunchLogResult(raw: String): Pair<RuneSpreadType?, List<Pair<Rune, Boolean>>> {
    val spreadPart = raw.substringBefore(':', missingDelimiterValue = "")
    val spread = RuneSpreadType.fromId(spreadPart)
    val runesPart = raw.substringAfter(':', missingDelimiterValue = "")
    val runes = runesPart.split(',')
        .mapNotNull { token ->
            val trimmed = token.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            val reversed = trimmed.endsWith("-")
            val id = trimmed.removeSuffix("+").removeSuffix("-")
            val rune = Rune.fromId(id) ?: return@mapNotNull null
            rune to reversed
        }
    return spread to runes
}
