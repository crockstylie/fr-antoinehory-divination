package fr.antoinehory.divination.ui.divination.yijing

import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastSpeed
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineValue
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingMutantRule
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.domain.divination.yijing.YiJingTrigram

data class YiJingHexagramResBundle(
    @param:StringRes val nameRes: Int,
    @param:StringRes val trigramsRes: Int,
    @param:StringRes val themeRes: Int,
    @param:StringRes val judgmentRes: Int,
    @param:StringRes val linesRes: Int
)

private val HEXAGRAM_RES_BUNDLES: List<YiJingHexagramResBundle> = listOf(
    YiJingHexagramResBundle(R.string.yijing_hex_01_name, R.string.yijing_hex_01_trigrams, R.string.yijing_hex_01_theme, R.string.yijing_hex_01_judgment, R.string.yijing_hex_01_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_02_name, R.string.yijing_hex_02_trigrams, R.string.yijing_hex_02_theme, R.string.yijing_hex_02_judgment, R.string.yijing_hex_02_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_03_name, R.string.yijing_hex_03_trigrams, R.string.yijing_hex_03_theme, R.string.yijing_hex_03_judgment, R.string.yijing_hex_03_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_04_name, R.string.yijing_hex_04_trigrams, R.string.yijing_hex_04_theme, R.string.yijing_hex_04_judgment, R.string.yijing_hex_04_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_05_name, R.string.yijing_hex_05_trigrams, R.string.yijing_hex_05_theme, R.string.yijing_hex_05_judgment, R.string.yijing_hex_05_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_06_name, R.string.yijing_hex_06_trigrams, R.string.yijing_hex_06_theme, R.string.yijing_hex_06_judgment, R.string.yijing_hex_06_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_07_name, R.string.yijing_hex_07_trigrams, R.string.yijing_hex_07_theme, R.string.yijing_hex_07_judgment, R.string.yijing_hex_07_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_08_name, R.string.yijing_hex_08_trigrams, R.string.yijing_hex_08_theme, R.string.yijing_hex_08_judgment, R.string.yijing_hex_08_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_09_name, R.string.yijing_hex_09_trigrams, R.string.yijing_hex_09_theme, R.string.yijing_hex_09_judgment, R.string.yijing_hex_09_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_10_name, R.string.yijing_hex_10_trigrams, R.string.yijing_hex_10_theme, R.string.yijing_hex_10_judgment, R.string.yijing_hex_10_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_11_name, R.string.yijing_hex_11_trigrams, R.string.yijing_hex_11_theme, R.string.yijing_hex_11_judgment, R.string.yijing_hex_11_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_12_name, R.string.yijing_hex_12_trigrams, R.string.yijing_hex_12_theme, R.string.yijing_hex_12_judgment, R.string.yijing_hex_12_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_13_name, R.string.yijing_hex_13_trigrams, R.string.yijing_hex_13_theme, R.string.yijing_hex_13_judgment, R.string.yijing_hex_13_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_14_name, R.string.yijing_hex_14_trigrams, R.string.yijing_hex_14_theme, R.string.yijing_hex_14_judgment, R.string.yijing_hex_14_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_15_name, R.string.yijing_hex_15_trigrams, R.string.yijing_hex_15_theme, R.string.yijing_hex_15_judgment, R.string.yijing_hex_15_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_16_name, R.string.yijing_hex_16_trigrams, R.string.yijing_hex_16_theme, R.string.yijing_hex_16_judgment, R.string.yijing_hex_16_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_17_name, R.string.yijing_hex_17_trigrams, R.string.yijing_hex_17_theme, R.string.yijing_hex_17_judgment, R.string.yijing_hex_17_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_18_name, R.string.yijing_hex_18_trigrams, R.string.yijing_hex_18_theme, R.string.yijing_hex_18_judgment, R.string.yijing_hex_18_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_19_name, R.string.yijing_hex_19_trigrams, R.string.yijing_hex_19_theme, R.string.yijing_hex_19_judgment, R.string.yijing_hex_19_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_20_name, R.string.yijing_hex_20_trigrams, R.string.yijing_hex_20_theme, R.string.yijing_hex_20_judgment, R.string.yijing_hex_20_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_21_name, R.string.yijing_hex_21_trigrams, R.string.yijing_hex_21_theme, R.string.yijing_hex_21_judgment, R.string.yijing_hex_21_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_22_name, R.string.yijing_hex_22_trigrams, R.string.yijing_hex_22_theme, R.string.yijing_hex_22_judgment, R.string.yijing_hex_22_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_23_name, R.string.yijing_hex_23_trigrams, R.string.yijing_hex_23_theme, R.string.yijing_hex_23_judgment, R.string.yijing_hex_23_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_24_name, R.string.yijing_hex_24_trigrams, R.string.yijing_hex_24_theme, R.string.yijing_hex_24_judgment, R.string.yijing_hex_24_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_25_name, R.string.yijing_hex_25_trigrams, R.string.yijing_hex_25_theme, R.string.yijing_hex_25_judgment, R.string.yijing_hex_25_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_26_name, R.string.yijing_hex_26_trigrams, R.string.yijing_hex_26_theme, R.string.yijing_hex_26_judgment, R.string.yijing_hex_26_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_27_name, R.string.yijing_hex_27_trigrams, R.string.yijing_hex_27_theme, R.string.yijing_hex_27_judgment, R.string.yijing_hex_27_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_28_name, R.string.yijing_hex_28_trigrams, R.string.yijing_hex_28_theme, R.string.yijing_hex_28_judgment, R.string.yijing_hex_28_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_29_name, R.string.yijing_hex_29_trigrams, R.string.yijing_hex_29_theme, R.string.yijing_hex_29_judgment, R.string.yijing_hex_29_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_30_name, R.string.yijing_hex_30_trigrams, R.string.yijing_hex_30_theme, R.string.yijing_hex_30_judgment, R.string.yijing_hex_30_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_31_name, R.string.yijing_hex_31_trigrams, R.string.yijing_hex_31_theme, R.string.yijing_hex_31_judgment, R.string.yijing_hex_31_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_32_name, R.string.yijing_hex_32_trigrams, R.string.yijing_hex_32_theme, R.string.yijing_hex_32_judgment, R.string.yijing_hex_32_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_33_name, R.string.yijing_hex_33_trigrams, R.string.yijing_hex_33_theme, R.string.yijing_hex_33_judgment, R.string.yijing_hex_33_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_34_name, R.string.yijing_hex_34_trigrams, R.string.yijing_hex_34_theme, R.string.yijing_hex_34_judgment, R.string.yijing_hex_34_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_35_name, R.string.yijing_hex_35_trigrams, R.string.yijing_hex_35_theme, R.string.yijing_hex_35_judgment, R.string.yijing_hex_35_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_36_name, R.string.yijing_hex_36_trigrams, R.string.yijing_hex_36_theme, R.string.yijing_hex_36_judgment, R.string.yijing_hex_36_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_37_name, R.string.yijing_hex_37_trigrams, R.string.yijing_hex_37_theme, R.string.yijing_hex_37_judgment, R.string.yijing_hex_37_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_38_name, R.string.yijing_hex_38_trigrams, R.string.yijing_hex_38_theme, R.string.yijing_hex_38_judgment, R.string.yijing_hex_38_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_39_name, R.string.yijing_hex_39_trigrams, R.string.yijing_hex_39_theme, R.string.yijing_hex_39_judgment, R.string.yijing_hex_39_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_40_name, R.string.yijing_hex_40_trigrams, R.string.yijing_hex_40_theme, R.string.yijing_hex_40_judgment, R.string.yijing_hex_40_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_41_name, R.string.yijing_hex_41_trigrams, R.string.yijing_hex_41_theme, R.string.yijing_hex_41_judgment, R.string.yijing_hex_41_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_42_name, R.string.yijing_hex_42_trigrams, R.string.yijing_hex_42_theme, R.string.yijing_hex_42_judgment, R.string.yijing_hex_42_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_43_name, R.string.yijing_hex_43_trigrams, R.string.yijing_hex_43_theme, R.string.yijing_hex_43_judgment, R.string.yijing_hex_43_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_44_name, R.string.yijing_hex_44_trigrams, R.string.yijing_hex_44_theme, R.string.yijing_hex_44_judgment, R.string.yijing_hex_44_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_45_name, R.string.yijing_hex_45_trigrams, R.string.yijing_hex_45_theme, R.string.yijing_hex_45_judgment, R.string.yijing_hex_45_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_46_name, R.string.yijing_hex_46_trigrams, R.string.yijing_hex_46_theme, R.string.yijing_hex_46_judgment, R.string.yijing_hex_46_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_47_name, R.string.yijing_hex_47_trigrams, R.string.yijing_hex_47_theme, R.string.yijing_hex_47_judgment, R.string.yijing_hex_47_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_48_name, R.string.yijing_hex_48_trigrams, R.string.yijing_hex_48_theme, R.string.yijing_hex_48_judgment, R.string.yijing_hex_48_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_49_name, R.string.yijing_hex_49_trigrams, R.string.yijing_hex_49_theme, R.string.yijing_hex_49_judgment, R.string.yijing_hex_49_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_50_name, R.string.yijing_hex_50_trigrams, R.string.yijing_hex_50_theme, R.string.yijing_hex_50_judgment, R.string.yijing_hex_50_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_51_name, R.string.yijing_hex_51_trigrams, R.string.yijing_hex_51_theme, R.string.yijing_hex_51_judgment, R.string.yijing_hex_51_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_52_name, R.string.yijing_hex_52_trigrams, R.string.yijing_hex_52_theme, R.string.yijing_hex_52_judgment, R.string.yijing_hex_52_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_53_name, R.string.yijing_hex_53_trigrams, R.string.yijing_hex_53_theme, R.string.yijing_hex_53_judgment, R.string.yijing_hex_53_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_54_name, R.string.yijing_hex_54_trigrams, R.string.yijing_hex_54_theme, R.string.yijing_hex_54_judgment, R.string.yijing_hex_54_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_55_name, R.string.yijing_hex_55_trigrams, R.string.yijing_hex_55_theme, R.string.yijing_hex_55_judgment, R.string.yijing_hex_55_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_56_name, R.string.yijing_hex_56_trigrams, R.string.yijing_hex_56_theme, R.string.yijing_hex_56_judgment, R.string.yijing_hex_56_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_57_name, R.string.yijing_hex_57_trigrams, R.string.yijing_hex_57_theme, R.string.yijing_hex_57_judgment, R.string.yijing_hex_57_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_58_name, R.string.yijing_hex_58_trigrams, R.string.yijing_hex_58_theme, R.string.yijing_hex_58_judgment, R.string.yijing_hex_58_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_59_name, R.string.yijing_hex_59_trigrams, R.string.yijing_hex_59_theme, R.string.yijing_hex_59_judgment, R.string.yijing_hex_59_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_60_name, R.string.yijing_hex_60_trigrams, R.string.yijing_hex_60_theme, R.string.yijing_hex_60_judgment, R.string.yijing_hex_60_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_61_name, R.string.yijing_hex_61_trigrams, R.string.yijing_hex_61_theme, R.string.yijing_hex_61_judgment, R.string.yijing_hex_61_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_62_name, R.string.yijing_hex_62_trigrams, R.string.yijing_hex_62_theme, R.string.yijing_hex_62_judgment, R.string.yijing_hex_62_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_63_name, R.string.yijing_hex_63_trigrams, R.string.yijing_hex_63_theme, R.string.yijing_hex_63_judgment, R.string.yijing_hex_63_lines),
    YiJingHexagramResBundle(R.string.yijing_hex_64_name, R.string.yijing_hex_64_trigrams, R.string.yijing_hex_64_theme, R.string.yijing_hex_64_judgment, R.string.yijing_hex_64_lines)
)

val YiJingHexagram.resBundle: YiJingHexagramResBundle
    get() = HEXAGRAM_RES_BUNDLES[(number - 1).coerceIn(0, 63)]

@get:StringRes
val YiJingHexagram.nameRes: Int
    get() = resBundle.nameRes

@get:StringRes
val YiJingHexagram.trigramsRes: Int
    get() = resBundle.trigramsRes

@get:StringRes
val YiJingHexagram.themeRes: Int
    get() = resBundle.themeRes

@get:StringRes
val YiJingHexagram.judgmentRes: Int
    get() = resBundle.judgmentRes

@get:StringRes
val YiJingHexagram.linesRes: Int
    get() = resBundle.linesRes

@get:StringRes
val YiJingTrigram.nameRes: Int
    get() = when (this) {
        YiJingTrigram.QIAN -> R.string.yijing_trigram_qian_name
        YiJingTrigram.KUN -> R.string.yijing_trigram_kun_name
        YiJingTrigram.ZHEN -> R.string.yijing_trigram_zhen_name
        YiJingTrigram.KAN -> R.string.yijing_trigram_kan_name
        YiJingTrigram.GEN -> R.string.yijing_trigram_gen_name
        YiJingTrigram.XUN -> R.string.yijing_trigram_xun_name
        YiJingTrigram.LI -> R.string.yijing_trigram_li_name
        YiJingTrigram.DUI -> R.string.yijing_trigram_dui_name
    }

@get:StringRes
val YiJingTrigram.imageRes: Int
    get() = when (this) {
        YiJingTrigram.QIAN -> R.string.yijing_trigram_qian_image
        YiJingTrigram.KUN -> R.string.yijing_trigram_kun_image
        YiJingTrigram.ZHEN -> R.string.yijing_trigram_zhen_image
        YiJingTrigram.KAN -> R.string.yijing_trigram_kan_image
        YiJingTrigram.GEN -> R.string.yijing_trigram_gen_image
        YiJingTrigram.XUN -> R.string.yijing_trigram_xun_image
        YiJingTrigram.LI -> R.string.yijing_trigram_li_image
        YiJingTrigram.DUI -> R.string.yijing_trigram_dui_image
    }

@get:StringRes
val YiJingTrigram.qualityRes: Int
    get() = when (this) {
        YiJingTrigram.QIAN -> R.string.yijing_trigram_qian_quality
        YiJingTrigram.KUN -> R.string.yijing_trigram_kun_quality
        YiJingTrigram.ZHEN -> R.string.yijing_trigram_zhen_quality
        YiJingTrigram.KAN -> R.string.yijing_trigram_kan_quality
        YiJingTrigram.GEN -> R.string.yijing_trigram_gen_quality
        YiJingTrigram.XUN -> R.string.yijing_trigram_xun_quality
        YiJingTrigram.LI -> R.string.yijing_trigram_li_quality
        YiJingTrigram.DUI -> R.string.yijing_trigram_dui_quality
    }

@get:StringRes
val YiJingMethod.titleRes: Int
    get() = when (this) {
        YiJingMethod.THREE_COINS -> R.string.yijing_method_coins_title
        YiJingMethod.YARROW_STALKS -> R.string.yijing_method_yarrow_title
    }

@get:StringRes
val YiJingMethod.levelRes: Int
    get() = when (this) {
        YiJingMethod.THREE_COINS -> R.string.yijing_method_coins_level
        YiJingMethod.YARROW_STALKS -> R.string.yijing_method_yarrow_level
    }

@get:StringRes
val YiJingMethod.descRes: Int
    get() = when (this) {
        YiJingMethod.THREE_COINS -> R.string.yijing_method_coins_desc
        YiJingMethod.YARROW_STALKS -> R.string.yijing_method_yarrow_desc
    }

@get:StringRes
val YiJingSpreadType.titleRes: Int
    get() = method.titleRes

@get:StringRes
val YiJingSpreadType.levelRes: Int
    get() = method.levelRes

@get:StringRes
val YiJingSpreadType.descRes: Int
    get() = method.descRes

@get:StringRes
val YiJingSpreadType.intentionRes: Int
    get() = when (this) {
        YiJingSpreadType.THREE_COINS -> R.string.yijing_intention_coins
        YiJingSpreadType.YARROW_STALKS -> R.string.yijing_intention_yarrow
    }

@get:StringRes
val YiJingCastSpeed.titleRes: Int
    get() = when (this) {
        YiJingCastSpeed.STEP_BY_STEP -> R.string.yijing_speed_step
        YiJingCastSpeed.LIGHTNING -> R.string.yijing_speed_lightning
    }

@get:StringRes
val YiJingCastSpeed.descRes: Int
    get() = when (this) {
        YiJingCastSpeed.STEP_BY_STEP -> R.string.yijing_speed_step_desc
        YiJingCastSpeed.LIGHTNING -> R.string.yijing_speed_lightning_desc
    }

@get:StringRes
val YiJingLineValue.labelRes: Int
    get() = when (this) {
        YiJingLineValue.OLD_YIN -> R.string.yijing_line_6_label
        YiJingLineValue.YOUNG_YANG -> R.string.yijing_line_7_label
        YiJingLineValue.YOUNG_YIN -> R.string.yijing_line_8_label
        YiJingLineValue.OLD_YANG -> R.string.yijing_line_9_label
    }

@StringRes
fun yiJingSlotTitleRes(index: Int): Int = when (index) {
    0 -> R.string.yijing_slot_line_1_title
    1 -> R.string.yijing_slot_line_2_title
    2 -> R.string.yijing_slot_line_3_title
    3 -> R.string.yijing_slot_line_4_title
    4 -> R.string.yijing_slot_line_5_title
    else -> R.string.yijing_slot_line_6_title
}

@StringRes
fun yiJingSlotDescriptionRes(index: Int): Int = when (index) {
    0 -> R.string.yijing_slot_line_1_desc
    1 -> R.string.yijing_slot_line_2_desc
    2 -> R.string.yijing_slot_line_3_desc
    3 -> R.string.yijing_slot_line_4_desc
    4 -> R.string.yijing_slot_line_5_desc
    else -> R.string.yijing_slot_line_6_desc
}

@StringRes
fun yiJingNarrativeRes(key: String): Int = when (key) {
    "YIJING_NARRATIVE_YANG_DOMINANT" -> R.string.yijing_narrative_yang_dominant
    "YIJING_NARRATIVE_YIN_DOMINANT" -> R.string.yijing_narrative_yin_dominant
    "YIJING_NARRATIVE_STILLNESS" -> R.string.yijing_narrative_stillness
    "YIJING_NARRATIVE_MAJOR_MUTATION" -> R.string.yijing_narrative_major_mutation
    else -> R.string.yijing_narrative_balanced_flow
}

@StringRes
fun yiJingMutantRuleRes(rule: YiJingMutantRule): Int = when (rule) {
    YiJingMutantRule.STABLE_INITIAL -> R.string.yijing_rule_0
    YiJingMutantRule.ONE_MUTANT -> R.string.yijing_rule_1_fmt
    YiJingMutantRule.TWO_MUTANTS -> R.string.yijing_rule_2_fmt
    YiJingMutantRule.THREE_MUTANTS -> R.string.yijing_rule_3_fmt
    YiJingMutantRule.FOUR_MUTANTS -> R.string.yijing_rule_4_fmt
    YiJingMutantRule.FIVE_MUTANTS -> R.string.yijing_rule_5_fmt
    YiJingMutantRule.SIX_MUTANTS_QIAN -> R.string.yijing_rule_6_qian
    YiJingMutantRule.SIX_MUTANTS_KUN -> R.string.yijing_rule_6_kun
    YiJingMutantRule.SIX_MUTANTS_OTHER -> R.string.yijing_rule_6_other
}

/**
 * Extracts a single localized line commentary (1..6) from a hexagram's compact `lines` string
 * (`"1. ... 2. ... 3. ... 4. ... 5. ... 6. ..."`).
 */
fun extractHexagramLineSummary(allLinesText: String, lineNumber: Int): String {
    val startToken = "$lineNumber. "
    val startIdx = allLinesText.indexOf(startToken)
    if (startIdx == -1) return allLinesText
    val contentStart = startIdx + startToken.length
    val nextToken = "${lineNumber + 1}. "
    val nextIdx = if (lineNumber < 6) allLinesText.indexOf(nextToken, startIndex = contentStart) else -1
    return if (nextIdx != -1) {
        allLinesText.substring(contentStart, nextIdx).trim()
    } else {
        allLinesText.substring(contentStart).trim()
    }
}

/**
 * Encodes a completed Yi Jing reading for [fr.antoinehory.divination.data.database.entity.LaunchLogEntity],
 * e.g. `"THREE_COINS:HEX_11->HEX_26:787987"`.
 */
fun formatYiJingLaunchLogResult(
    method: YiJingMethod,
    initialHexagram: YiJingHexagram,
    mutatedHexagram: YiJingHexagram?,
    lines: List<YiJingLineValue>
): String {
    val targetHexId = (mutatedHexagram ?: initialHexagram).id
    val digits = lines.joinToString("") { it.numericValue.toString() }
    return "${method.name}:${initialHexagram.id}->$targetHexId:$digits"
}

data class ParsedYiJingLaunchLog(
    val method: YiJingMethod?,
    val initialHexagram: YiJingHexagram?,
    val mutatedHexagram: YiJingHexagram?,
    val lines: List<YiJingLineValue>
)

fun parseYiJingLaunchLogResult(raw: String): ParsedYiJingLaunchLog {
    val parts = raw.split(':')
    if (parts.size < 3) {
        return ParsedYiJingLaunchLog(null, null, null, emptyList())
    }
    val method = YiJingMethod.entries.firstOrNull { it.name == parts[0] }
    val hexParts = parts[1].split("->")
    val initialHex = hexParts.getOrNull(0)?.let { YiJingHexagram.fromId(it) }
    val mutatedHex = hexParts.getOrNull(1)?.let { YiJingHexagram.fromId(it) }
        ?.takeIf { it.id != initialHex?.id }
    val lines = parts[2].mapNotNull { ch ->
        ch.digitToIntOrNull()?.let { YiJingLineValue.fromNumeric(it) }
    }
    return ParsedYiJingLaunchLog(
        method = method,
        initialHexagram = initialHex,
        mutatedHexagram = mutatedHex,
        lines = lines
    )
}
