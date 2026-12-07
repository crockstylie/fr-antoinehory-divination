package fr.antoinehory.divination.ui.divination.conchyomancy

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyElement
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyMatPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyEvaluation
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiAnswerPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol

val ConchyomancySpreadType.conchyTitleRes: Int
    @StringRes get() = when (this) {
        ConchyomancySpreadType.CONCHY_OBI_FOUR -> R.string.conchy_spread_obi_title
        ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> R.string.conchy_spread_cross_title
        ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> R.string.conchy_spread_odu_title
        ConchyomancySpreadType.CONCHY_SHELL_PICK -> R.string.conchy_spread_shells_title
    }

val ConchyomancySpreadType.conchyLevelRes: Int
    @StringRes get() = when (this) {
        ConchyomancySpreadType.CONCHY_OBI_FOUR -> R.string.conchy_spread_obi_level
        ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> R.string.conchy_spread_cross_level
        ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> R.string.conchy_spread_odu_level
        ConchyomancySpreadType.CONCHY_SHELL_PICK -> R.string.conchy_spread_shells_level
    }

val ConchyomancySpreadType.conchyDescRes: Int
    @StringRes get() = when (this) {
        ConchyomancySpreadType.CONCHY_OBI_FOUR -> R.string.conchy_spread_obi_desc
        ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> R.string.conchy_spread_cross_desc
        ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> R.string.conchy_spread_odu_desc
        ConchyomancySpreadType.CONCHY_SHELL_PICK -> R.string.conchy_spread_shells_desc
    }

val ConchyomancySpreadType.conchyIntentionRes: Int
    @StringRes get() = when (this) {
        ConchyomancySpreadType.CONCHY_OBI_FOUR -> R.string.conchy_intention_obi
        ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> R.string.conchy_intention_cross
        ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> R.string.conchy_intention_odu
        ConchyomancySpreadType.CONCHY_SHELL_PICK -> R.string.conchy_intention_shells
    }

@StringRes
fun conchySlotTitleRes(spread: ConchyomancySpreadType, slotIndex: Int): Int = when (spread) {
    ConchyomancySpreadType.CONCHY_OBI_FOUR ->
        if (slotIndex >= 4) R.string.conchy_slot_obi_confirm_title else R.string.conchy_slot_obi_title
    ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> when (slotIndex) {
        0, 1 -> R.string.conchy_slot_cross_top_title
        2, 3 -> R.string.conchy_slot_cross_bottom_title
        4, 5 -> R.string.conchy_slot_cross_left_title
        else -> R.string.conchy_slot_cross_right_title
    }
    ConchyomancySpreadType.CONCHY_ODU_SIXTEEN ->
        if (slotIndex >= 16) R.string.conchy_slot_odu_secondary_title else R.string.conchy_slot_odu_title
    ConchyomancySpreadType.CONCHY_SHELL_PICK -> when (slotIndex) {
        0 -> R.string.conchy_slot_shell_1_title
        1 -> R.string.conchy_slot_shell_2_title
        else -> R.string.conchy_slot_shell_3_title
    }
}

@StringRes
fun conchySlotDescRes(spread: ConchyomancySpreadType, slotIndex: Int): Int = when (spread) {
    ConchyomancySpreadType.CONCHY_OBI_FOUR ->
        if (slotIndex >= 4) R.string.conchy_slot_obi_confirm_desc else R.string.conchy_slot_obi_desc
    ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> when (slotIndex) {
        0, 1 -> R.string.conchy_slot_cross_top_desc
        2, 3 -> R.string.conchy_slot_cross_bottom_desc
        4, 5 -> R.string.conchy_slot_cross_left_desc
        else -> R.string.conchy_slot_cross_right_desc
    }
    ConchyomancySpreadType.CONCHY_ODU_SIXTEEN ->
        if (slotIndex >= 16) R.string.conchy_slot_odu_secondary_desc else R.string.conchy_slot_odu_desc
    ConchyomancySpreadType.CONCHY_SHELL_PICK -> when (slotIndex) {
        0 -> R.string.conchy_slot_shell_1_desc
        1 -> R.string.conchy_slot_shell_2_desc
        else -> R.string.conchy_slot_shell_3_desc
    }
}

val CrossAxisRole.axisTitleRes: Int
    @StringRes get() = when (this) {
        CrossAxisRole.TOP_PROTECTION -> R.string.conchy_slot_cross_top_title
        CrossAxisRole.BOTTOM_ANCHOR -> R.string.conchy_slot_cross_bottom_title
        CrossAxisRole.LEFT_PAST -> R.string.conchy_slot_cross_left_title
        CrossAxisRole.RIGHT_FUTURE -> R.string.conchy_slot_cross_right_title
    }

val CrossAxisRole.axisDescRes: Int
    @StringRes get() = when (this) {
        CrossAxisRole.TOP_PROTECTION -> R.string.conchy_slot_cross_top_desc
        CrossAxisRole.BOTTOM_ANCHOR -> R.string.conchy_slot_cross_bottom_desc
        CrossAxisRole.LEFT_PAST -> R.string.conchy_slot_cross_left_desc
        CrossAxisRole.RIGHT_FUTURE -> R.string.conchy_slot_cross_right_desc
    }

val ObiFigure.obiNameRes: Int
    @StringRes get() = when (this) {
        ObiFigure.ALAFIA -> R.string.conchy_obi_alafia_name
        ObiFigure.ETAWA -> R.string.conchy_obi_etawa_name
        ObiFigure.EYEIFE -> R.string.conchy_obi_eyeife_name
        ObiFigure.OKANA -> R.string.conchy_obi_okana_name
        ObiFigure.OYEKUN -> R.string.conchy_obi_oyekun_name
    }

val ObiFigure.obiAnswerRes: Int
    @StringRes get() = when (this) {
        ObiFigure.ALAFIA -> R.string.conchy_obi_alafia_answer
        ObiFigure.ETAWA -> R.string.conchy_obi_etawa_answer
        ObiFigure.EYEIFE -> R.string.conchy_obi_eyeife_answer
        ObiFigure.OKANA -> R.string.conchy_obi_okana_answer
        ObiFigure.OYEKUN -> R.string.conchy_obi_oyekun_answer
    }

val ObiFigure.obiKeywordsRes: Int
    @StringRes get() = when (this) {
        ObiFigure.ALAFIA -> R.string.conchy_obi_alafia_keywords
        ObiFigure.ETAWA -> R.string.conchy_obi_etawa_keywords
        ObiFigure.EYEIFE -> R.string.conchy_obi_eyeife_keywords
        ObiFigure.OKANA -> R.string.conchy_obi_okana_keywords
        ObiFigure.OYEKUN -> R.string.conchy_obi_oyekun_keywords
    }

val ObiFigure.obiMeaningRes: Int
    @StringRes get() = when (this) {
        ObiFigure.ALAFIA -> R.string.conchy_obi_alafia_meaning
        ObiFigure.ETAWA -> R.string.conchy_obi_etawa_meaning
        ObiFigure.EYEIFE -> R.string.conchy_obi_eyeife_meaning
        ObiFigure.OKANA -> R.string.conchy_obi_okana_meaning
        ObiFigure.OYEKUN -> R.string.conchy_obi_oyekun_meaning
    }

val ObiFigure.obiShadowRes: Int
    @StringRes get() = when (this) {
        ObiFigure.ALAFIA -> R.string.conchy_obi_alafia_shadow
        ObiFigure.ETAWA -> R.string.conchy_obi_etawa_shadow
        ObiFigure.EYEIFE -> R.string.conchy_obi_eyeife_shadow
        ObiFigure.OKANA -> R.string.conchy_obi_okana_shadow
        ObiFigure.OYEKUN -> R.string.conchy_obi_oyekun_shadow
    }

val OduSign.oduNameRes: Int
    @StringRes get() = when (this) {
        OduSign.OPIRA -> R.string.conchy_odu_00_name
        OduSign.OKANRAN -> R.string.conchy_odu_01_name
        OduSign.EJIOKO -> R.string.conchy_odu_02_name
        OduSign.OGUNDA -> R.string.conchy_odu_03_name
        OduSign.IROSUN -> R.string.conchy_odu_04_name
        OduSign.OSHE -> R.string.conchy_odu_05_name
        OduSign.OBARA -> R.string.conchy_odu_06_name
        OduSign.ODI -> R.string.conchy_odu_07_name
        OduSign.EJIONLE -> R.string.conchy_odu_08_name
        OduSign.OSA -> R.string.conchy_odu_09_name
        OduSign.OFUN -> R.string.conchy_odu_10_name
        OduSign.OWONRIN -> R.string.conchy_odu_11_name
        OduSign.EJILA_SEBORA -> R.string.conchy_odu_12_name
        OduSign.METANLA -> R.string.conchy_odu_13_name
        OduSign.MERINLA -> R.string.conchy_odu_14_name
        OduSign.MARUNLA -> R.string.conchy_odu_15_name
        OduSign.MERINDINLOGUN -> R.string.conchy_odu_16_name
    }

val OduSign.oduArchetypeRes: Int
    @StringRes get() = when (this) {
        OduSign.OPIRA -> R.string.conchy_odu_00_archetype
        OduSign.OKANRAN -> R.string.conchy_odu_01_archetype
        OduSign.EJIOKO -> R.string.conchy_odu_02_archetype
        OduSign.OGUNDA -> R.string.conchy_odu_03_archetype
        OduSign.IROSUN -> R.string.conchy_odu_04_archetype
        OduSign.OSHE -> R.string.conchy_odu_05_archetype
        OduSign.OBARA -> R.string.conchy_odu_06_archetype
        OduSign.ODI -> R.string.conchy_odu_07_archetype
        OduSign.EJIONLE -> R.string.conchy_odu_08_archetype
        OduSign.OSA -> R.string.conchy_odu_09_archetype
        OduSign.OFUN -> R.string.conchy_odu_10_archetype
        OduSign.OWONRIN -> R.string.conchy_odu_11_archetype
        OduSign.EJILA_SEBORA -> R.string.conchy_odu_12_archetype
        OduSign.METANLA -> R.string.conchy_odu_13_archetype
        OduSign.MERINLA -> R.string.conchy_odu_14_archetype
        OduSign.MARUNLA -> R.string.conchy_odu_15_archetype
        OduSign.MERINDINLOGUN -> R.string.conchy_odu_16_archetype
    }

val OduSign.oduKeywordsRes: Int
    @StringRes get() = when (this) {
        OduSign.OPIRA -> R.string.conchy_odu_00_keywords
        OduSign.OKANRAN -> R.string.conchy_odu_01_keywords
        OduSign.EJIOKO -> R.string.conchy_odu_02_keywords
        OduSign.OGUNDA -> R.string.conchy_odu_03_keywords
        OduSign.IROSUN -> R.string.conchy_odu_04_keywords
        OduSign.OSHE -> R.string.conchy_odu_05_keywords
        OduSign.OBARA -> R.string.conchy_odu_06_keywords
        OduSign.ODI -> R.string.conchy_odu_07_keywords
        OduSign.EJIONLE -> R.string.conchy_odu_08_keywords
        OduSign.OSA -> R.string.conchy_odu_09_keywords
        OduSign.OFUN -> R.string.conchy_odu_10_keywords
        OduSign.OWONRIN -> R.string.conchy_odu_11_keywords
        OduSign.EJILA_SEBORA -> R.string.conchy_odu_12_keywords
        OduSign.METANLA -> R.string.conchy_odu_13_keywords
        OduSign.MERINLA -> R.string.conchy_odu_14_keywords
        OduSign.MARUNLA -> R.string.conchy_odu_15_keywords
        OduSign.MERINDINLOGUN -> R.string.conchy_odu_16_keywords
    }

val OduSign.oduMessageRes: Int
    @StringRes get() = when (this) {
        OduSign.OPIRA -> R.string.conchy_odu_00_message
        OduSign.OKANRAN -> R.string.conchy_odu_01_message
        OduSign.EJIOKO -> R.string.conchy_odu_02_message
        OduSign.OGUNDA -> R.string.conchy_odu_03_message
        OduSign.IROSUN -> R.string.conchy_odu_04_message
        OduSign.OSHE -> R.string.conchy_odu_05_message
        OduSign.OBARA -> R.string.conchy_odu_06_message
        OduSign.ODI -> R.string.conchy_odu_07_message
        OduSign.EJIONLE -> R.string.conchy_odu_08_message
        OduSign.OSA -> R.string.conchy_odu_09_message
        OduSign.OFUN -> R.string.conchy_odu_10_message
        OduSign.OWONRIN -> R.string.conchy_odu_11_message
        OduSign.EJILA_SEBORA -> R.string.conchy_odu_12_message
        OduSign.METANLA -> R.string.conchy_odu_13_message
        OduSign.MERINLA -> R.string.conchy_odu_14_message
        OduSign.MARUNLA -> R.string.conchy_odu_15_message
        OduSign.MERINDINLOGUN -> R.string.conchy_odu_16_message
    }

val OduSign.oduShadowRes: Int
    @StringRes get() = when (this) {
        OduSign.OPIRA -> R.string.conchy_odu_00_shadow
        OduSign.OKANRAN -> R.string.conchy_odu_01_shadow
        OduSign.EJIOKO -> R.string.conchy_odu_02_shadow
        OduSign.OGUNDA -> R.string.conchy_odu_03_shadow
        OduSign.IROSUN -> R.string.conchy_odu_04_shadow
        OduSign.OSHE -> R.string.conchy_odu_05_shadow
        OduSign.OBARA -> R.string.conchy_odu_06_shadow
        OduSign.ODI -> R.string.conchy_odu_07_shadow
        OduSign.EJIONLE -> R.string.conchy_odu_08_shadow
        OduSign.OSA -> R.string.conchy_odu_09_shadow
        OduSign.OFUN -> R.string.conchy_odu_10_shadow
        OduSign.OWONRIN -> R.string.conchy_odu_11_shadow
        OduSign.EJILA_SEBORA -> R.string.conchy_odu_12_shadow
        OduSign.METANLA -> R.string.conchy_odu_13_shadow
        OduSign.MERINLA -> R.string.conchy_odu_14_shadow
        OduSign.MARUNLA -> R.string.conchy_odu_15_shadow
        OduSign.MERINDINLOGUN -> R.string.conchy_odu_16_shadow
    }

val ShellSymbol.shellDrawableRes: Int
    @DrawableRes get() = when (this) {
        ShellSymbol.COWRIE -> R.drawable.ic_shell_cowrie
        ShellSymbol.SCALLOP -> R.drawable.ic_shell_scallop
        ShellSymbol.CONCH -> R.drawable.ic_shell_conch
        ShellSymbol.ABALONE -> R.drawable.ic_shell_abalone
        ShellSymbol.SPIRAL -> R.drawable.ic_shell_spiral
        ShellSymbol.BIVALVE -> R.drawable.ic_shell_bivalve
    }

val ShellSymbol.shellNameRes: Int
    @StringRes get() = when (this) {
        ShellSymbol.COWRIE -> R.string.conchy_shell_cowrie_name
        ShellSymbol.SCALLOP -> R.string.conchy_shell_scallop_name
        ShellSymbol.CONCH -> R.string.conchy_shell_conch_name
        ShellSymbol.ABALONE -> R.string.conchy_shell_abalone_name
        ShellSymbol.SPIRAL -> R.string.conchy_shell_spiral_name
        ShellSymbol.BIVALVE -> R.string.conchy_shell_bivalve_name
    }

val ShellSymbol.shellThemeRes: Int
    @StringRes get() = when (this) {
        ShellSymbol.COWRIE -> R.string.conchy_shell_cowrie_theme
        ShellSymbol.SCALLOP -> R.string.conchy_shell_scallop_theme
        ShellSymbol.CONCH -> R.string.conchy_shell_conch_theme
        ShellSymbol.ABALONE -> R.string.conchy_shell_abalone_theme
        ShellSymbol.SPIRAL -> R.string.conchy_shell_spiral_theme
        ShellSymbol.BIVALVE -> R.string.conchy_shell_bivalve_theme
    }

val ShellSymbol.shellKeywordsRes: Int
    @StringRes get() = when (this) {
        ShellSymbol.COWRIE -> R.string.conchy_shell_cowrie_keywords
        ShellSymbol.SCALLOP -> R.string.conchy_shell_scallop_keywords
        ShellSymbol.CONCH -> R.string.conchy_shell_conch_keywords
        ShellSymbol.ABALONE -> R.string.conchy_shell_abalone_keywords
        ShellSymbol.SPIRAL -> R.string.conchy_shell_spiral_keywords
        ShellSymbol.BIVALVE -> R.string.conchy_shell_bivalve_keywords
    }

val ShellSymbol.shellUprightRes: Int
    @StringRes get() = when (this) {
        ShellSymbol.COWRIE -> R.string.conchy_shell_cowrie_upright
        ShellSymbol.SCALLOP -> R.string.conchy_shell_scallop_upright
        ShellSymbol.CONCH -> R.string.conchy_shell_conch_upright
        ShellSymbol.ABALONE -> R.string.conchy_shell_abalone_upright
        ShellSymbol.SPIRAL -> R.string.conchy_shell_spiral_upright
        ShellSymbol.BIVALVE -> R.string.conchy_shell_bivalve_upright
    }

val ShellSymbol.shellShadowRes: Int
    @StringRes get() = when (this) {
        ShellSymbol.COWRIE -> R.string.conchy_shell_cowrie_shadow
        ShellSymbol.SCALLOP -> R.string.conchy_shell_scallop_shadow
        ShellSymbol.CONCH -> R.string.conchy_shell_conch_shadow
        ShellSymbol.ABALONE -> R.string.conchy_shell_abalone_shadow
        ShellSymbol.SPIRAL -> R.string.conchy_shell_spiral_shadow
        ShellSymbol.BIVALVE -> R.string.conchy_shell_bivalve_shadow
    }

val ConchyMatPolarity.labelRes: Int
    @StringRes get() = when (this) {
        ConchyMatPolarity.IRE -> R.string.conchy_polarity_ire
        ConchyMatPolarity.BALANCED -> R.string.conchy_polarity_balanced
        ConchyMatPolarity.OSOGBO -> R.string.conchy_polarity_osogbo
    }

val ConchyElement.labelRes: Int
    @StringRes get() = when (this) {
        ConchyElement.WATER -> R.string.oracle_element_water
        ConchyElement.EARTH -> R.string.oracle_element_earth
        ConchyElement.FIRE -> R.string.oracle_element_fire
        ConchyElement.AIR -> R.string.oracle_element_air
    }

val ObiAnswerPolarity.obiLabelRes: Int
    @StringRes get() = when (this) {
        ObiAnswerPolarity.YES_BRIGHT -> R.string.conchy_obi_alafia_answer
        ObiAnswerPolarity.YES_NUANCED -> R.string.conchy_obi_etawa_answer
        ObiAnswerPolarity.YES_FIRM -> R.string.conchy_obi_eyeife_answer
        ObiAnswerPolarity.NO_WARNING -> R.string.conchy_obi_okana_answer
        ObiAnswerPolarity.NO_SILENCE -> R.string.conchy_obi_oyekun_answer
    }

@StringRes
fun conchyArchetypeRes(key: String): Int = when (key) {
    "CONCHY_ARCHETYPE_OBI_ALAFIA" -> R.string.conchy_archetype_obi_alafia
    "CONCHY_ARCHETYPE_OBI_ETAWA" -> R.string.conchy_archetype_obi_etawa
    "CONCHY_ARCHETYPE_OBI_EYEIFE" -> R.string.conchy_archetype_obi_eyeife
    "CONCHY_ARCHETYPE_OBI_OKANA" -> R.string.conchy_archetype_obi_okana
    "CONCHY_ARCHETYPE_OBI_OYEKUN" -> R.string.conchy_archetype_obi_oyekun

    "CONCHY_ARCHETYPE_CROSS_IRE" -> R.string.conchy_archetype_cross_ire
    "CONCHY_ARCHETYPE_CROSS_BALANCED" -> R.string.conchy_archetype_cross_balanced
    "CONCHY_ARCHETYPE_CROSS_OSOGBO" -> R.string.conchy_archetype_cross_osogbo

    "CONCHY_ARCHETYPE_ODU_OPIRA" -> R.string.conchy_archetype_odu_opira
    "CONCHY_ARCHETYPE_ODU_OKANRAN" -> R.string.conchy_archetype_odu_okanran
    "CONCHY_ARCHETYPE_ODU_EJIOKO" -> R.string.conchy_archetype_odu_ejioko
    "CONCHY_ARCHETYPE_ODU_OGUNDA" -> R.string.conchy_archetype_odu_ogunda
    "CONCHY_ARCHETYPE_ODU_IROSUN" -> R.string.conchy_archetype_odu_irosun
    "CONCHY_ARCHETYPE_ODU_OSHE" -> R.string.conchy_archetype_odu_oshe
    "CONCHY_ARCHETYPE_ODU_OBARA" -> R.string.conchy_archetype_odu_obara
    "CONCHY_ARCHETYPE_ODU_ODI" -> R.string.conchy_archetype_odu_odi
    "CONCHY_ARCHETYPE_ODU_EJIONLE" -> R.string.conchy_archetype_odu_ejionle
    "CONCHY_ARCHETYPE_ODU_OSA" -> R.string.conchy_archetype_odu_osa
    "CONCHY_ARCHETYPE_ODU_OFUN" -> R.string.conchy_archetype_odu_ofun
    "CONCHY_ARCHETYPE_ODU_OWONRIN" -> R.string.conchy_archetype_odu_owonrin
    "CONCHY_ARCHETYPE_ODU_EJILA_SEBORA" -> R.string.conchy_archetype_odu_ejila_sebora
    "CONCHY_ARCHETYPE_ODU_METANLA" -> R.string.conchy_archetype_odu_metanla
    "CONCHY_ARCHETYPE_ODU_MERINLA" -> R.string.conchy_archetype_odu_merinla
    "CONCHY_ARCHETYPE_ODU_MARUNLA" -> R.string.conchy_archetype_odu_marunla
    "CONCHY_ARCHETYPE_ODU_MERINDINLOGUN" -> R.string.conchy_archetype_odu_merindinlogun

    "CONCHY_ARCHETYPE_SHELL_WATER" -> R.string.conchy_archetype_shell_water
    "CONCHY_ARCHETYPE_SHELL_EARTH" -> R.string.conchy_archetype_shell_earth
    "CONCHY_ARCHETYPE_SHELL_FIRE" -> R.string.conchy_archetype_shell_fire
    "CONCHY_ARCHETYPE_SHELL_AIR" -> R.string.conchy_archetype_shell_air
    else -> R.string.conchy_archetype_cross_balanced
}

@StringRes
fun conchyNarrativeRes(key: String): Int = when (key) {
    "CONCHY_NARRATIVE_OBI_CONFIRMED_YES_BRIGHT" -> R.string.conchy_narrative_obi_confirmed_yes_bright
    "CONCHY_NARRATIVE_OBI_CONFIRMED_YES_NUANCED" -> R.string.conchy_narrative_obi_confirmed_yes_nuanced
    "CONCHY_NARRATIVE_OBI_CONFIRMED_YES_FIRM" -> R.string.conchy_narrative_obi_confirmed_yes_firm
    "CONCHY_NARRATIVE_OBI_CONFIRMED_NO_WARNING" -> R.string.conchy_narrative_obi_confirmed_no_warning
    "CONCHY_NARRATIVE_OBI_CONFIRMED_NO_SILENCE" -> R.string.conchy_narrative_obi_confirmed_no_silence
    "CONCHY_NARRATIVE_OBI_NEEDS_CONFIRM_ALAFIA" -> R.string.conchy_narrative_obi_needs_confirm_alafia
    "CONCHY_NARRATIVE_OBI_NEEDS_CONFIRM_ETAWA" -> R.string.conchy_narrative_obi_needs_confirm_etawa
    "CONCHY_NARRATIVE_OBI_EYEIFE" -> R.string.conchy_narrative_obi_eyeife
    "CONCHY_NARRATIVE_OBI_OKANA" -> R.string.conchy_narrative_obi_okana
    "CONCHY_NARRATIVE_OBI_OYEKUN" -> R.string.conchy_narrative_obi_oyekun

    "CONCHY_NARRATIVE_CROSS_IRE" -> R.string.conchy_narrative_cross_ire
    "CONCHY_NARRATIVE_CROSS_BALANCED" -> R.string.conchy_narrative_cross_balanced
    "CONCHY_NARRATIVE_CROSS_OSOGBO" -> R.string.conchy_narrative_cross_osogbo

    "CONCHY_NARRATIVE_ODU_DOUBLE_IRE" -> R.string.conchy_narrative_odu_double_ire
    "CONCHY_NARRATIVE_ODU_DOUBLE_BALANCED" -> R.string.conchy_narrative_odu_double_balanced
    "CONCHY_NARRATIVE_ODU_DOUBLE_OSOGBO" -> R.string.conchy_narrative_odu_double_osogbo
    "CONCHY_NARRATIVE_ODU_IRE_CLUSTER" -> R.string.conchy_narrative_odu_ire_cluster
    "CONCHY_NARRATIVE_ODU_OSOGBO_CLUSTER" -> R.string.conchy_narrative_odu_osogbo_cluster
    "CONCHY_NARRATIVE_ODU_IRE" -> R.string.conchy_narrative_odu_ire
    "CONCHY_NARRATIVE_ODU_BALANCED" -> R.string.conchy_narrative_odu_balanced
    "CONCHY_NARRATIVE_ODU_OSOGBO" -> R.string.conchy_narrative_odu_osogbo

    "CONCHY_NARRATIVE_SHELLS" -> R.string.conchy_narrative_shells
    else -> R.string.conchy_narrative_odu_balanced
}

@StringRes
fun conchyAdviceRes(key: String): Int = when (key) {
    "CONCHY_ADVICE_OBI_YES_BRIGHT" -> R.string.conchy_advice_obi_yes_bright
    "CONCHY_ADVICE_OBI_YES_NUANCED" -> R.string.conchy_advice_obi_yes_nuanced
    "CONCHY_ADVICE_OBI_YES_FIRM" -> R.string.conchy_advice_obi_yes_firm
    "CONCHY_ADVICE_OBI_NO_WARNING" -> R.string.conchy_advice_obi_no_warning
    "CONCHY_ADVICE_OBI_NO_SILENCE" -> R.string.conchy_advice_obi_no_silence

    "CONCHY_ADVICE_IRE" -> R.string.conchy_advice_ire
    "CONCHY_ADVICE_BALANCED" -> R.string.conchy_advice_balanced
    "CONCHY_ADVICE_OSOGBO" -> R.string.conchy_advice_osogbo

    "CONCHY_ADVICE_SHELL_COWRIE" -> R.string.conchy_advice_shell_cowrie
    "CONCHY_ADVICE_SHELL_SCALLOP" -> R.string.conchy_advice_shell_scallop
    "CONCHY_ADVICE_SHELL_CONCH" -> R.string.conchy_advice_shell_conch
    "CONCHY_ADVICE_SHELL_ABALONE" -> R.string.conchy_advice_shell_abalone
    "CONCHY_ADVICE_SHELL_SPIRAL" -> R.string.conchy_advice_shell_spiral
    "CONCHY_ADVICE_SHELL_BIVALVE" -> R.string.conchy_advice_shell_bivalve
    else -> R.string.conchy_advice_balanced
}

/**
 * Compact persisted `LaunchLog.result` format parsed by [ComputeAdvancedStatsUseCase] and
 * [GameHistoryDisplay]:
 * - `CONCHY_OBI_FOUR:OBI=ALAFIA[,CONFIRM=EYEIFE],OPEN=4,CLOSED=0,POL=IRE`
 * - `CONCHY_CROSS_EIGHT:OPEN=5,CLOSED=3,POL=IRE`
 * - `CONCHY_ODU_SIXTEEN:ODU=EJIONLE[,ODU2=OSHE],OPEN=8,CLOSED=8,POL=IRE`
 * - `CONCHY_SHELL_PICK:SHELL_COWRIE,SHELL_SCALLOP,SHELL_ABALONE,POL=IRE`
 */
fun formatConchyLaunchLogResult(evaluation: ConchyomancyEvaluation): String = when (evaluation.spread) {
    ConchyomancySpreadType.CONCHY_OBI_FOUR -> buildString {
        append(evaluation.spread.id)
        append(":OBI=")
        append(evaluation.obiPrimary?.name ?: ObiFigure.OYEKUN.name)
        evaluation.obiConfirmation?.let { confirm ->
            append(",CONFIRM=").append(confirm.name)
        }
        append(",OPEN=").append(evaluation.openCount)
        append(",CLOSED=").append(evaluation.closedCount)
        append(",POL=").append(evaluation.polarity.name)
    }
    ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> buildString {
        append(evaluation.spread.id)
        append(":OPEN=").append(evaluation.openCount)
        append(",CLOSED=").append(evaluation.closedCount)
        append(",POL=").append(evaluation.polarity.name)
    }
    ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> buildString {
        append(evaluation.spread.id)
        append(":ODU=").append(evaluation.oduPrimary?.name ?: OduSign.OPIRA.name)
        evaluation.oduSecondary?.let { secondary ->
            append(",ODU2=").append(secondary.name)
        }
        append(",OPEN=").append(evaluation.openCount)
        append(",CLOSED=").append(evaluation.closedCount)
        append(",POL=").append(evaluation.polarity.name)
    }
    ConchyomancySpreadType.CONCHY_SHELL_PICK -> buildString {
        append(evaluation.spread.id)
        append(":")
        val ids = evaluation.reading.drawnSymbols.map { it.symbol.id }
        append(ids.joinToString(","))
        append(",POL=").append(evaluation.polarity.name)
    }
}

data class ParsedConchyLaunchLog(
    val spread: ConchyomancySpreadType?,
    val obiPrimary: ObiFigure?,
    val obiConfirmation: ObiFigure?,
    val oduPrimary: OduSign?,
    val oduSecondary: OduSign?,
    val shells: List<ShellSymbol>,
    val openCount: Int?,
    val closedCount: Int?,
    val polarity: ConchyMatPolarity?
)

fun parseConchyLaunchLogResult(raw: String): ParsedConchyLaunchLog {
    val parts = raw.split(':')
    val spread = ConchyomancySpreadType.fromId(parts.getOrNull(0)?.trim().orEmpty())
    val payload = parts.getOrNull(1)?.trim().orEmpty()
    val tokens = payload.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    var obiPrimary: ObiFigure? = null
    var obiConfirmation: ObiFigure? = null
    var oduPrimary: OduSign? = null
    var oduSecondary: OduSign? = null
    var openCount: Int? = null
    var closedCount: Int? = null
    var polarity: ConchyMatPolarity? = null
    val shells = mutableListOf<ShellSymbol>()

    tokens.forEach { token ->
        when {
            token.startsWith("OBI=") -> obiPrimary = ObiFigure.fromId(token.removePrefix("OBI="))
            token.startsWith("CONFIRM=") -> obiConfirmation = ObiFigure.fromId(token.removePrefix("CONFIRM="))
            token.startsWith("ODU=") -> oduPrimary = OduSign.fromId(token.removePrefix("ODU="))
            token.startsWith("ODU2=") -> oduSecondary = OduSign.fromId(token.removePrefix("ODU2="))
            token.startsWith("OPEN=") -> openCount = token.removePrefix("OPEN=").toIntOrNull()
            token.startsWith("CLOSED=") -> closedCount = token.removePrefix("CLOSED=").toIntOrNull()
            token.startsWith("POL=") -> {
                polarity = ConchyMatPolarity.entries.firstOrNull { it.name == token.removePrefix("POL=") }
            }
            else -> ShellSymbol.fromId(token)?.let { shells.add(it) }
        }
    }

    return ParsedConchyLaunchLog(
        spread = spread,
        obiPrimary = obiPrimary,
        obiConfirmation = obiConfirmation,
        oduPrimary = oduPrimary,
        oduSecondary = oduSecondary,
        shells = shells,
        openCount = openCount,
        closedCount = closedCount,
        polarity = polarity
    )
}
