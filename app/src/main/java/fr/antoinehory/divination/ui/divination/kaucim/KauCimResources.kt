package fr.antoinehory.divination.ui.divination.kaucim

import androidx.annotation.StringRes
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.kaucim.JiaobeiResult
import fr.antoinehory.divination.domain.divination.kaucim.KauCimEvaluation
import fr.antoinehory.divination.domain.divination.kaucim.KauCimFortuneGrade
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLot
import fr.antoinehory.divination.domain.divination.kaucim.KauCimLots
import fr.antoinehory.divination.domain.divination.kaucim.KauCimSpreadType
import fr.antoinehory.divination.domain.divination.kaucim.KauCimTopic

val KauCimSpreadType.kauCimTitleRes: Int
    @StringRes get() = when (this) {
        KauCimSpreadType.TEMPLE_RITUAL -> R.string.kau_cim_spread_ritual_title
        KauCimSpreadType.QUICK_DRAW -> R.string.kau_cim_spread_quick_title
    }

val KauCimSpreadType.kauCimLevelRes: Int
    @StringRes get() = when (this) {
        KauCimSpreadType.TEMPLE_RITUAL -> R.string.kau_cim_spread_ritual_level
        KauCimSpreadType.QUICK_DRAW -> R.string.kau_cim_spread_quick_level
    }

val KauCimSpreadType.kauCimDescRes: Int
    @StringRes get() = when (this) {
        KauCimSpreadType.TEMPLE_RITUAL -> R.string.kau_cim_spread_ritual_desc
        KauCimSpreadType.QUICK_DRAW -> R.string.kau_cim_spread_quick_desc
    }

val KauCimSpreadType.kauCimIntentionRes: Int
    @StringRes get() = when (this) {
        KauCimSpreadType.TEMPLE_RITUAL -> R.string.kau_cim_intention_ritual
        KauCimSpreadType.QUICK_DRAW -> R.string.kau_cim_intention_quick
    }

val KauCimFortuneGrade.labelRes: Int
    @StringRes get() = when (this) {
        KauCimFortuneGrade.SHANG_SHANG -> R.string.kau_cim_grade_shang_shang
        KauCimFortuneGrade.SHANG_JI -> R.string.kau_cim_grade_shang_ji
        KauCimFortuneGrade.ZHONG_JI -> R.string.kau_cim_grade_zhong_ji
        KauCimFortuneGrade.ZHONG_PING -> R.string.kau_cim_grade_zhong_ping
        KauCimFortuneGrade.XIA_XIA -> R.string.kau_cim_grade_xia_xia
    }

val KauCimFortuneGrade.tempoRes: Int
    @StringRes get() = when (this) {
        KauCimFortuneGrade.SHANG_SHANG -> R.string.kau_cim_tempo_shang_shang
        KauCimFortuneGrade.SHANG_JI -> R.string.kau_cim_tempo_shang_ji
        KauCimFortuneGrade.ZHONG_JI -> R.string.kau_cim_tempo_zhong_ji
        KauCimFortuneGrade.ZHONG_PING -> R.string.kau_cim_tempo_zhong_ping
        KauCimFortuneGrade.XIA_XIA -> R.string.kau_cim_tempo_xia_xia
    }

val KauCimFortuneGrade.adviceRes: Int
    @StringRes get() = when (this) {
        KauCimFortuneGrade.SHANG_SHANG -> R.string.kau_cim_advice_shang_shang
        KauCimFortuneGrade.SHANG_JI -> R.string.kau_cim_advice_shang_ji
        KauCimFortuneGrade.ZHONG_JI -> R.string.kau_cim_advice_zhong_ji
        KauCimFortuneGrade.ZHONG_PING -> R.string.kau_cim_advice_zhong_ping
        KauCimFortuneGrade.XIA_XIA -> R.string.kau_cim_advice_xia_xia
    }

val KauCimTopic.labelRes: Int
    @StringRes get() = when (this) {
        KauCimTopic.GENERAL -> R.string.kau_cim_topic_general
        KauCimTopic.CAREER -> R.string.kau_cim_topic_career
        KauCimTopic.LOVE -> R.string.kau_cim_topic_love
        KauCimTopic.FINANCE -> R.string.kau_cim_topic_finance
        KauCimTopic.HEALTH_TRAVEL -> R.string.kau_cim_topic_health_travel
    }

val JiaobeiResult.nameRes: Int
    @StringRes get() = when (this) {
        JiaobeiResult.SHENG_JIAO -> R.string.kau_cim_jiaobei_sheng_name
        JiaobeiResult.XIAO_JIAO -> R.string.kau_cim_jiaobei_xiao_name
        JiaobeiResult.YIN_JIAO -> R.string.kau_cim_jiaobei_yin_name
    }

val JiaobeiResult.descRes: Int
    @StringRes get() = when (this) {
        JiaobeiResult.SHENG_JIAO -> R.string.kau_cim_jiaobei_sheng_desc
        JiaobeiResult.XIAO_JIAO -> R.string.kau_cim_jiaobei_xiao_desc
        JiaobeiResult.YIN_JIAO -> R.string.kau_cim_jiaobei_yin_desc
    }

data class KauCimLotResBundle(
    @param:StringRes val titleRes: Int,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val poemRes: Int,
    @param:StringRes val careerRes: Int,
    @param:StringRes val loveRes: Int,
    @param:StringRes val financeRes: Int,
    @param:StringRes val healthTravelRes: Int
)

private val KAU_CIM_LOT_BUNDLES: List<KauCimLotResBundle> = listOf(
    KauCimLotResBundle(R.string.kau_cim_lot_001_title, R.string.kau_cim_lot_001_keywords, R.string.kau_cim_lot_001_poem, R.string.kau_cim_lot_001_career, R.string.kau_cim_lot_001_love, R.string.kau_cim_lot_001_finance, R.string.kau_cim_lot_001_health),
    KauCimLotResBundle(R.string.kau_cim_lot_002_title, R.string.kau_cim_lot_002_keywords, R.string.kau_cim_lot_002_poem, R.string.kau_cim_lot_002_career, R.string.kau_cim_lot_002_love, R.string.kau_cim_lot_002_finance, R.string.kau_cim_lot_002_health),
    KauCimLotResBundle(R.string.kau_cim_lot_003_title, R.string.kau_cim_lot_003_keywords, R.string.kau_cim_lot_003_poem, R.string.kau_cim_lot_003_career, R.string.kau_cim_lot_003_love, R.string.kau_cim_lot_003_finance, R.string.kau_cim_lot_003_health),
    KauCimLotResBundle(R.string.kau_cim_lot_004_title, R.string.kau_cim_lot_004_keywords, R.string.kau_cim_lot_004_poem, R.string.kau_cim_lot_004_career, R.string.kau_cim_lot_004_love, R.string.kau_cim_lot_004_finance, R.string.kau_cim_lot_004_health),
    KauCimLotResBundle(R.string.kau_cim_lot_005_title, R.string.kau_cim_lot_005_keywords, R.string.kau_cim_lot_005_poem, R.string.kau_cim_lot_005_career, R.string.kau_cim_lot_005_love, R.string.kau_cim_lot_005_finance, R.string.kau_cim_lot_005_health),
    KauCimLotResBundle(R.string.kau_cim_lot_006_title, R.string.kau_cim_lot_006_keywords, R.string.kau_cim_lot_006_poem, R.string.kau_cim_lot_006_career, R.string.kau_cim_lot_006_love, R.string.kau_cim_lot_006_finance, R.string.kau_cim_lot_006_health),
    KauCimLotResBundle(R.string.kau_cim_lot_007_title, R.string.kau_cim_lot_007_keywords, R.string.kau_cim_lot_007_poem, R.string.kau_cim_lot_007_career, R.string.kau_cim_lot_007_love, R.string.kau_cim_lot_007_finance, R.string.kau_cim_lot_007_health),
    KauCimLotResBundle(R.string.kau_cim_lot_008_title, R.string.kau_cim_lot_008_keywords, R.string.kau_cim_lot_008_poem, R.string.kau_cim_lot_008_career, R.string.kau_cim_lot_008_love, R.string.kau_cim_lot_008_finance, R.string.kau_cim_lot_008_health),
    KauCimLotResBundle(R.string.kau_cim_lot_009_title, R.string.kau_cim_lot_009_keywords, R.string.kau_cim_lot_009_poem, R.string.kau_cim_lot_009_career, R.string.kau_cim_lot_009_love, R.string.kau_cim_lot_009_finance, R.string.kau_cim_lot_009_health),
    KauCimLotResBundle(R.string.kau_cim_lot_010_title, R.string.kau_cim_lot_010_keywords, R.string.kau_cim_lot_010_poem, R.string.kau_cim_lot_010_career, R.string.kau_cim_lot_010_love, R.string.kau_cim_lot_010_finance, R.string.kau_cim_lot_010_health),
    KauCimLotResBundle(R.string.kau_cim_lot_011_title, R.string.kau_cim_lot_011_keywords, R.string.kau_cim_lot_011_poem, R.string.kau_cim_lot_011_career, R.string.kau_cim_lot_011_love, R.string.kau_cim_lot_011_finance, R.string.kau_cim_lot_011_health),
    KauCimLotResBundle(R.string.kau_cim_lot_012_title, R.string.kau_cim_lot_012_keywords, R.string.kau_cim_lot_012_poem, R.string.kau_cim_lot_012_career, R.string.kau_cim_lot_012_love, R.string.kau_cim_lot_012_finance, R.string.kau_cim_lot_012_health),
    KauCimLotResBundle(R.string.kau_cim_lot_013_title, R.string.kau_cim_lot_013_keywords, R.string.kau_cim_lot_013_poem, R.string.kau_cim_lot_013_career, R.string.kau_cim_lot_013_love, R.string.kau_cim_lot_013_finance, R.string.kau_cim_lot_013_health),
    KauCimLotResBundle(R.string.kau_cim_lot_014_title, R.string.kau_cim_lot_014_keywords, R.string.kau_cim_lot_014_poem, R.string.kau_cim_lot_014_career, R.string.kau_cim_lot_014_love, R.string.kau_cim_lot_014_finance, R.string.kau_cim_lot_014_health),
    KauCimLotResBundle(R.string.kau_cim_lot_015_title, R.string.kau_cim_lot_015_keywords, R.string.kau_cim_lot_015_poem, R.string.kau_cim_lot_015_career, R.string.kau_cim_lot_015_love, R.string.kau_cim_lot_015_finance, R.string.kau_cim_lot_015_health),
    KauCimLotResBundle(R.string.kau_cim_lot_016_title, R.string.kau_cim_lot_016_keywords, R.string.kau_cim_lot_016_poem, R.string.kau_cim_lot_016_career, R.string.kau_cim_lot_016_love, R.string.kau_cim_lot_016_finance, R.string.kau_cim_lot_016_health),
    KauCimLotResBundle(R.string.kau_cim_lot_017_title, R.string.kau_cim_lot_017_keywords, R.string.kau_cim_lot_017_poem, R.string.kau_cim_lot_017_career, R.string.kau_cim_lot_017_love, R.string.kau_cim_lot_017_finance, R.string.kau_cim_lot_017_health),
    KauCimLotResBundle(R.string.kau_cim_lot_018_title, R.string.kau_cim_lot_018_keywords, R.string.kau_cim_lot_018_poem, R.string.kau_cim_lot_018_career, R.string.kau_cim_lot_018_love, R.string.kau_cim_lot_018_finance, R.string.kau_cim_lot_018_health),
    KauCimLotResBundle(R.string.kau_cim_lot_019_title, R.string.kau_cim_lot_019_keywords, R.string.kau_cim_lot_019_poem, R.string.kau_cim_lot_019_career, R.string.kau_cim_lot_019_love, R.string.kau_cim_lot_019_finance, R.string.kau_cim_lot_019_health),
    KauCimLotResBundle(R.string.kau_cim_lot_020_title, R.string.kau_cim_lot_020_keywords, R.string.kau_cim_lot_020_poem, R.string.kau_cim_lot_020_career, R.string.kau_cim_lot_020_love, R.string.kau_cim_lot_020_finance, R.string.kau_cim_lot_020_health),
    KauCimLotResBundle(R.string.kau_cim_lot_021_title, R.string.kau_cim_lot_021_keywords, R.string.kau_cim_lot_021_poem, R.string.kau_cim_lot_021_career, R.string.kau_cim_lot_021_love, R.string.kau_cim_lot_021_finance, R.string.kau_cim_lot_021_health),
    KauCimLotResBundle(R.string.kau_cim_lot_022_title, R.string.kau_cim_lot_022_keywords, R.string.kau_cim_lot_022_poem, R.string.kau_cim_lot_022_career, R.string.kau_cim_lot_022_love, R.string.kau_cim_lot_022_finance, R.string.kau_cim_lot_022_health),
    KauCimLotResBundle(R.string.kau_cim_lot_023_title, R.string.kau_cim_lot_023_keywords, R.string.kau_cim_lot_023_poem, R.string.kau_cim_lot_023_career, R.string.kau_cim_lot_023_love, R.string.kau_cim_lot_023_finance, R.string.kau_cim_lot_023_health),
    KauCimLotResBundle(R.string.kau_cim_lot_024_title, R.string.kau_cim_lot_024_keywords, R.string.kau_cim_lot_024_poem, R.string.kau_cim_lot_024_career, R.string.kau_cim_lot_024_love, R.string.kau_cim_lot_024_finance, R.string.kau_cim_lot_024_health),
    KauCimLotResBundle(R.string.kau_cim_lot_025_title, R.string.kau_cim_lot_025_keywords, R.string.kau_cim_lot_025_poem, R.string.kau_cim_lot_025_career, R.string.kau_cim_lot_025_love, R.string.kau_cim_lot_025_finance, R.string.kau_cim_lot_025_health),
    KauCimLotResBundle(R.string.kau_cim_lot_026_title, R.string.kau_cim_lot_026_keywords, R.string.kau_cim_lot_026_poem, R.string.kau_cim_lot_026_career, R.string.kau_cim_lot_026_love, R.string.kau_cim_lot_026_finance, R.string.kau_cim_lot_026_health),
    KauCimLotResBundle(R.string.kau_cim_lot_027_title, R.string.kau_cim_lot_027_keywords, R.string.kau_cim_lot_027_poem, R.string.kau_cim_lot_027_career, R.string.kau_cim_lot_027_love, R.string.kau_cim_lot_027_finance, R.string.kau_cim_lot_027_health),
    KauCimLotResBundle(R.string.kau_cim_lot_028_title, R.string.kau_cim_lot_028_keywords, R.string.kau_cim_lot_028_poem, R.string.kau_cim_lot_028_career, R.string.kau_cim_lot_028_love, R.string.kau_cim_lot_028_finance, R.string.kau_cim_lot_028_health),
    KauCimLotResBundle(R.string.kau_cim_lot_029_title, R.string.kau_cim_lot_029_keywords, R.string.kau_cim_lot_029_poem, R.string.kau_cim_lot_029_career, R.string.kau_cim_lot_029_love, R.string.kau_cim_lot_029_finance, R.string.kau_cim_lot_029_health),
    KauCimLotResBundle(R.string.kau_cim_lot_030_title, R.string.kau_cim_lot_030_keywords, R.string.kau_cim_lot_030_poem, R.string.kau_cim_lot_030_career, R.string.kau_cim_lot_030_love, R.string.kau_cim_lot_030_finance, R.string.kau_cim_lot_030_health),
    KauCimLotResBundle(R.string.kau_cim_lot_031_title, R.string.kau_cim_lot_031_keywords, R.string.kau_cim_lot_031_poem, R.string.kau_cim_lot_031_career, R.string.kau_cim_lot_031_love, R.string.kau_cim_lot_031_finance, R.string.kau_cim_lot_031_health),
    KauCimLotResBundle(R.string.kau_cim_lot_032_title, R.string.kau_cim_lot_032_keywords, R.string.kau_cim_lot_032_poem, R.string.kau_cim_lot_032_career, R.string.kau_cim_lot_032_love, R.string.kau_cim_lot_032_finance, R.string.kau_cim_lot_032_health),
    KauCimLotResBundle(R.string.kau_cim_lot_033_title, R.string.kau_cim_lot_033_keywords, R.string.kau_cim_lot_033_poem, R.string.kau_cim_lot_033_career, R.string.kau_cim_lot_033_love, R.string.kau_cim_lot_033_finance, R.string.kau_cim_lot_033_health),
    KauCimLotResBundle(R.string.kau_cim_lot_034_title, R.string.kau_cim_lot_034_keywords, R.string.kau_cim_lot_034_poem, R.string.kau_cim_lot_034_career, R.string.kau_cim_lot_034_love, R.string.kau_cim_lot_034_finance, R.string.kau_cim_lot_034_health),
    KauCimLotResBundle(R.string.kau_cim_lot_035_title, R.string.kau_cim_lot_035_keywords, R.string.kau_cim_lot_035_poem, R.string.kau_cim_lot_035_career, R.string.kau_cim_lot_035_love, R.string.kau_cim_lot_035_finance, R.string.kau_cim_lot_035_health),
    KauCimLotResBundle(R.string.kau_cim_lot_036_title, R.string.kau_cim_lot_036_keywords, R.string.kau_cim_lot_036_poem, R.string.kau_cim_lot_036_career, R.string.kau_cim_lot_036_love, R.string.kau_cim_lot_036_finance, R.string.kau_cim_lot_036_health),
    KauCimLotResBundle(R.string.kau_cim_lot_037_title, R.string.kau_cim_lot_037_keywords, R.string.kau_cim_lot_037_poem, R.string.kau_cim_lot_037_career, R.string.kau_cim_lot_037_love, R.string.kau_cim_lot_037_finance, R.string.kau_cim_lot_037_health),
    KauCimLotResBundle(R.string.kau_cim_lot_038_title, R.string.kau_cim_lot_038_keywords, R.string.kau_cim_lot_038_poem, R.string.kau_cim_lot_038_career, R.string.kau_cim_lot_038_love, R.string.kau_cim_lot_038_finance, R.string.kau_cim_lot_038_health),
    KauCimLotResBundle(R.string.kau_cim_lot_039_title, R.string.kau_cim_lot_039_keywords, R.string.kau_cim_lot_039_poem, R.string.kau_cim_lot_039_career, R.string.kau_cim_lot_039_love, R.string.kau_cim_lot_039_finance, R.string.kau_cim_lot_039_health),
    KauCimLotResBundle(R.string.kau_cim_lot_040_title, R.string.kau_cim_lot_040_keywords, R.string.kau_cim_lot_040_poem, R.string.kau_cim_lot_040_career, R.string.kau_cim_lot_040_love, R.string.kau_cim_lot_040_finance, R.string.kau_cim_lot_040_health),
    KauCimLotResBundle(R.string.kau_cim_lot_041_title, R.string.kau_cim_lot_041_keywords, R.string.kau_cim_lot_041_poem, R.string.kau_cim_lot_041_career, R.string.kau_cim_lot_041_love, R.string.kau_cim_lot_041_finance, R.string.kau_cim_lot_041_health),
    KauCimLotResBundle(R.string.kau_cim_lot_042_title, R.string.kau_cim_lot_042_keywords, R.string.kau_cim_lot_042_poem, R.string.kau_cim_lot_042_career, R.string.kau_cim_lot_042_love, R.string.kau_cim_lot_042_finance, R.string.kau_cim_lot_042_health),
    KauCimLotResBundle(R.string.kau_cim_lot_043_title, R.string.kau_cim_lot_043_keywords, R.string.kau_cim_lot_043_poem, R.string.kau_cim_lot_043_career, R.string.kau_cim_lot_043_love, R.string.kau_cim_lot_043_finance, R.string.kau_cim_lot_043_health),
    KauCimLotResBundle(R.string.kau_cim_lot_044_title, R.string.kau_cim_lot_044_keywords, R.string.kau_cim_lot_044_poem, R.string.kau_cim_lot_044_career, R.string.kau_cim_lot_044_love, R.string.kau_cim_lot_044_finance, R.string.kau_cim_lot_044_health),
    KauCimLotResBundle(R.string.kau_cim_lot_045_title, R.string.kau_cim_lot_045_keywords, R.string.kau_cim_lot_045_poem, R.string.kau_cim_lot_045_career, R.string.kau_cim_lot_045_love, R.string.kau_cim_lot_045_finance, R.string.kau_cim_lot_045_health),
    KauCimLotResBundle(R.string.kau_cim_lot_046_title, R.string.kau_cim_lot_046_keywords, R.string.kau_cim_lot_046_poem, R.string.kau_cim_lot_046_career, R.string.kau_cim_lot_046_love, R.string.kau_cim_lot_046_finance, R.string.kau_cim_lot_046_health),
    KauCimLotResBundle(R.string.kau_cim_lot_047_title, R.string.kau_cim_lot_047_keywords, R.string.kau_cim_lot_047_poem, R.string.kau_cim_lot_047_career, R.string.kau_cim_lot_047_love, R.string.kau_cim_lot_047_finance, R.string.kau_cim_lot_047_health),
    KauCimLotResBundle(R.string.kau_cim_lot_048_title, R.string.kau_cim_lot_048_keywords, R.string.kau_cim_lot_048_poem, R.string.kau_cim_lot_048_career, R.string.kau_cim_lot_048_love, R.string.kau_cim_lot_048_finance, R.string.kau_cim_lot_048_health),
    KauCimLotResBundle(R.string.kau_cim_lot_049_title, R.string.kau_cim_lot_049_keywords, R.string.kau_cim_lot_049_poem, R.string.kau_cim_lot_049_career, R.string.kau_cim_lot_049_love, R.string.kau_cim_lot_049_finance, R.string.kau_cim_lot_049_health),
    KauCimLotResBundle(R.string.kau_cim_lot_050_title, R.string.kau_cim_lot_050_keywords, R.string.kau_cim_lot_050_poem, R.string.kau_cim_lot_050_career, R.string.kau_cim_lot_050_love, R.string.kau_cim_lot_050_finance, R.string.kau_cim_lot_050_health),
    KauCimLotResBundle(R.string.kau_cim_lot_051_title, R.string.kau_cim_lot_051_keywords, R.string.kau_cim_lot_051_poem, R.string.kau_cim_lot_051_career, R.string.kau_cim_lot_051_love, R.string.kau_cim_lot_051_finance, R.string.kau_cim_lot_051_health),
    KauCimLotResBundle(R.string.kau_cim_lot_052_title, R.string.kau_cim_lot_052_keywords, R.string.kau_cim_lot_052_poem, R.string.kau_cim_lot_052_career, R.string.kau_cim_lot_052_love, R.string.kau_cim_lot_052_finance, R.string.kau_cim_lot_052_health),
    KauCimLotResBundle(R.string.kau_cim_lot_053_title, R.string.kau_cim_lot_053_keywords, R.string.kau_cim_lot_053_poem, R.string.kau_cim_lot_053_career, R.string.kau_cim_lot_053_love, R.string.kau_cim_lot_053_finance, R.string.kau_cim_lot_053_health),
    KauCimLotResBundle(R.string.kau_cim_lot_054_title, R.string.kau_cim_lot_054_keywords, R.string.kau_cim_lot_054_poem, R.string.kau_cim_lot_054_career, R.string.kau_cim_lot_054_love, R.string.kau_cim_lot_054_finance, R.string.kau_cim_lot_054_health),
    KauCimLotResBundle(R.string.kau_cim_lot_055_title, R.string.kau_cim_lot_055_keywords, R.string.kau_cim_lot_055_poem, R.string.kau_cim_lot_055_career, R.string.kau_cim_lot_055_love, R.string.kau_cim_lot_055_finance, R.string.kau_cim_lot_055_health),
    KauCimLotResBundle(R.string.kau_cim_lot_056_title, R.string.kau_cim_lot_056_keywords, R.string.kau_cim_lot_056_poem, R.string.kau_cim_lot_056_career, R.string.kau_cim_lot_056_love, R.string.kau_cim_lot_056_finance, R.string.kau_cim_lot_056_health),
    KauCimLotResBundle(R.string.kau_cim_lot_057_title, R.string.kau_cim_lot_057_keywords, R.string.kau_cim_lot_057_poem, R.string.kau_cim_lot_057_career, R.string.kau_cim_lot_057_love, R.string.kau_cim_lot_057_finance, R.string.kau_cim_lot_057_health),
    KauCimLotResBundle(R.string.kau_cim_lot_058_title, R.string.kau_cim_lot_058_keywords, R.string.kau_cim_lot_058_poem, R.string.kau_cim_lot_058_career, R.string.kau_cim_lot_058_love, R.string.kau_cim_lot_058_finance, R.string.kau_cim_lot_058_health),
    KauCimLotResBundle(R.string.kau_cim_lot_059_title, R.string.kau_cim_lot_059_keywords, R.string.kau_cim_lot_059_poem, R.string.kau_cim_lot_059_career, R.string.kau_cim_lot_059_love, R.string.kau_cim_lot_059_finance, R.string.kau_cim_lot_059_health),
    KauCimLotResBundle(R.string.kau_cim_lot_060_title, R.string.kau_cim_lot_060_keywords, R.string.kau_cim_lot_060_poem, R.string.kau_cim_lot_060_career, R.string.kau_cim_lot_060_love, R.string.kau_cim_lot_060_finance, R.string.kau_cim_lot_060_health),
    KauCimLotResBundle(R.string.kau_cim_lot_061_title, R.string.kau_cim_lot_061_keywords, R.string.kau_cim_lot_061_poem, R.string.kau_cim_lot_061_career, R.string.kau_cim_lot_061_love, R.string.kau_cim_lot_061_finance, R.string.kau_cim_lot_061_health),
    KauCimLotResBundle(R.string.kau_cim_lot_062_title, R.string.kau_cim_lot_062_keywords, R.string.kau_cim_lot_062_poem, R.string.kau_cim_lot_062_career, R.string.kau_cim_lot_062_love, R.string.kau_cim_lot_062_finance, R.string.kau_cim_lot_062_health),
    KauCimLotResBundle(R.string.kau_cim_lot_063_title, R.string.kau_cim_lot_063_keywords, R.string.kau_cim_lot_063_poem, R.string.kau_cim_lot_063_career, R.string.kau_cim_lot_063_love, R.string.kau_cim_lot_063_finance, R.string.kau_cim_lot_063_health),
    KauCimLotResBundle(R.string.kau_cim_lot_064_title, R.string.kau_cim_lot_064_keywords, R.string.kau_cim_lot_064_poem, R.string.kau_cim_lot_064_career, R.string.kau_cim_lot_064_love, R.string.kau_cim_lot_064_finance, R.string.kau_cim_lot_064_health),
    KauCimLotResBundle(R.string.kau_cim_lot_065_title, R.string.kau_cim_lot_065_keywords, R.string.kau_cim_lot_065_poem, R.string.kau_cim_lot_065_career, R.string.kau_cim_lot_065_love, R.string.kau_cim_lot_065_finance, R.string.kau_cim_lot_065_health),
    KauCimLotResBundle(R.string.kau_cim_lot_066_title, R.string.kau_cim_lot_066_keywords, R.string.kau_cim_lot_066_poem, R.string.kau_cim_lot_066_career, R.string.kau_cim_lot_066_love, R.string.kau_cim_lot_066_finance, R.string.kau_cim_lot_066_health),
    KauCimLotResBundle(R.string.kau_cim_lot_067_title, R.string.kau_cim_lot_067_keywords, R.string.kau_cim_lot_067_poem, R.string.kau_cim_lot_067_career, R.string.kau_cim_lot_067_love, R.string.kau_cim_lot_067_finance, R.string.kau_cim_lot_067_health),
    KauCimLotResBundle(R.string.kau_cim_lot_068_title, R.string.kau_cim_lot_068_keywords, R.string.kau_cim_lot_068_poem, R.string.kau_cim_lot_068_career, R.string.kau_cim_lot_068_love, R.string.kau_cim_lot_068_finance, R.string.kau_cim_lot_068_health),
    KauCimLotResBundle(R.string.kau_cim_lot_069_title, R.string.kau_cim_lot_069_keywords, R.string.kau_cim_lot_069_poem, R.string.kau_cim_lot_069_career, R.string.kau_cim_lot_069_love, R.string.kau_cim_lot_069_finance, R.string.kau_cim_lot_069_health),
    KauCimLotResBundle(R.string.kau_cim_lot_070_title, R.string.kau_cim_lot_070_keywords, R.string.kau_cim_lot_070_poem, R.string.kau_cim_lot_070_career, R.string.kau_cim_lot_070_love, R.string.kau_cim_lot_070_finance, R.string.kau_cim_lot_070_health),
    KauCimLotResBundle(R.string.kau_cim_lot_071_title, R.string.kau_cim_lot_071_keywords, R.string.kau_cim_lot_071_poem, R.string.kau_cim_lot_071_career, R.string.kau_cim_lot_071_love, R.string.kau_cim_lot_071_finance, R.string.kau_cim_lot_071_health),
    KauCimLotResBundle(R.string.kau_cim_lot_072_title, R.string.kau_cim_lot_072_keywords, R.string.kau_cim_lot_072_poem, R.string.kau_cim_lot_072_career, R.string.kau_cim_lot_072_love, R.string.kau_cim_lot_072_finance, R.string.kau_cim_lot_072_health),
    KauCimLotResBundle(R.string.kau_cim_lot_073_title, R.string.kau_cim_lot_073_keywords, R.string.kau_cim_lot_073_poem, R.string.kau_cim_lot_073_career, R.string.kau_cim_lot_073_love, R.string.kau_cim_lot_073_finance, R.string.kau_cim_lot_073_health),
    KauCimLotResBundle(R.string.kau_cim_lot_074_title, R.string.kau_cim_lot_074_keywords, R.string.kau_cim_lot_074_poem, R.string.kau_cim_lot_074_career, R.string.kau_cim_lot_074_love, R.string.kau_cim_lot_074_finance, R.string.kau_cim_lot_074_health),
    KauCimLotResBundle(R.string.kau_cim_lot_075_title, R.string.kau_cim_lot_075_keywords, R.string.kau_cim_lot_075_poem, R.string.kau_cim_lot_075_career, R.string.kau_cim_lot_075_love, R.string.kau_cim_lot_075_finance, R.string.kau_cim_lot_075_health),
    KauCimLotResBundle(R.string.kau_cim_lot_076_title, R.string.kau_cim_lot_076_keywords, R.string.kau_cim_lot_076_poem, R.string.kau_cim_lot_076_career, R.string.kau_cim_lot_076_love, R.string.kau_cim_lot_076_finance, R.string.kau_cim_lot_076_health),
    KauCimLotResBundle(R.string.kau_cim_lot_077_title, R.string.kau_cim_lot_077_keywords, R.string.kau_cim_lot_077_poem, R.string.kau_cim_lot_077_career, R.string.kau_cim_lot_077_love, R.string.kau_cim_lot_077_finance, R.string.kau_cim_lot_077_health),
    KauCimLotResBundle(R.string.kau_cim_lot_078_title, R.string.kau_cim_lot_078_keywords, R.string.kau_cim_lot_078_poem, R.string.kau_cim_lot_078_career, R.string.kau_cim_lot_078_love, R.string.kau_cim_lot_078_finance, R.string.kau_cim_lot_078_health),
    KauCimLotResBundle(R.string.kau_cim_lot_079_title, R.string.kau_cim_lot_079_keywords, R.string.kau_cim_lot_079_poem, R.string.kau_cim_lot_079_career, R.string.kau_cim_lot_079_love, R.string.kau_cim_lot_079_finance, R.string.kau_cim_lot_079_health),
    KauCimLotResBundle(R.string.kau_cim_lot_080_title, R.string.kau_cim_lot_080_keywords, R.string.kau_cim_lot_080_poem, R.string.kau_cim_lot_080_career, R.string.kau_cim_lot_080_love, R.string.kau_cim_lot_080_finance, R.string.kau_cim_lot_080_health),
    KauCimLotResBundle(R.string.kau_cim_lot_081_title, R.string.kau_cim_lot_081_keywords, R.string.kau_cim_lot_081_poem, R.string.kau_cim_lot_081_career, R.string.kau_cim_lot_081_love, R.string.kau_cim_lot_081_finance, R.string.kau_cim_lot_081_health),
    KauCimLotResBundle(R.string.kau_cim_lot_082_title, R.string.kau_cim_lot_082_keywords, R.string.kau_cim_lot_082_poem, R.string.kau_cim_lot_082_career, R.string.kau_cim_lot_082_love, R.string.kau_cim_lot_082_finance, R.string.kau_cim_lot_082_health),
    KauCimLotResBundle(R.string.kau_cim_lot_083_title, R.string.kau_cim_lot_083_keywords, R.string.kau_cim_lot_083_poem, R.string.kau_cim_lot_083_career, R.string.kau_cim_lot_083_love, R.string.kau_cim_lot_083_finance, R.string.kau_cim_lot_083_health),
    KauCimLotResBundle(R.string.kau_cim_lot_084_title, R.string.kau_cim_lot_084_keywords, R.string.kau_cim_lot_084_poem, R.string.kau_cim_lot_084_career, R.string.kau_cim_lot_084_love, R.string.kau_cim_lot_084_finance, R.string.kau_cim_lot_084_health),
    KauCimLotResBundle(R.string.kau_cim_lot_085_title, R.string.kau_cim_lot_085_keywords, R.string.kau_cim_lot_085_poem, R.string.kau_cim_lot_085_career, R.string.kau_cim_lot_085_love, R.string.kau_cim_lot_085_finance, R.string.kau_cim_lot_085_health),
    KauCimLotResBundle(R.string.kau_cim_lot_086_title, R.string.kau_cim_lot_086_keywords, R.string.kau_cim_lot_086_poem, R.string.kau_cim_lot_086_career, R.string.kau_cim_lot_086_love, R.string.kau_cim_lot_086_finance, R.string.kau_cim_lot_086_health),
    KauCimLotResBundle(R.string.kau_cim_lot_087_title, R.string.kau_cim_lot_087_keywords, R.string.kau_cim_lot_087_poem, R.string.kau_cim_lot_087_career, R.string.kau_cim_lot_087_love, R.string.kau_cim_lot_087_finance, R.string.kau_cim_lot_087_health),
    KauCimLotResBundle(R.string.kau_cim_lot_088_title, R.string.kau_cim_lot_088_keywords, R.string.kau_cim_lot_088_poem, R.string.kau_cim_lot_088_career, R.string.kau_cim_lot_088_love, R.string.kau_cim_lot_088_finance, R.string.kau_cim_lot_088_health),
    KauCimLotResBundle(R.string.kau_cim_lot_089_title, R.string.kau_cim_lot_089_keywords, R.string.kau_cim_lot_089_poem, R.string.kau_cim_lot_089_career, R.string.kau_cim_lot_089_love, R.string.kau_cim_lot_089_finance, R.string.kau_cim_lot_089_health),
    KauCimLotResBundle(R.string.kau_cim_lot_090_title, R.string.kau_cim_lot_090_keywords, R.string.kau_cim_lot_090_poem, R.string.kau_cim_lot_090_career, R.string.kau_cim_lot_090_love, R.string.kau_cim_lot_090_finance, R.string.kau_cim_lot_090_health),
    KauCimLotResBundle(R.string.kau_cim_lot_091_title, R.string.kau_cim_lot_091_keywords, R.string.kau_cim_lot_091_poem, R.string.kau_cim_lot_091_career, R.string.kau_cim_lot_091_love, R.string.kau_cim_lot_091_finance, R.string.kau_cim_lot_091_health),
    KauCimLotResBundle(R.string.kau_cim_lot_092_title, R.string.kau_cim_lot_092_keywords, R.string.kau_cim_lot_092_poem, R.string.kau_cim_lot_092_career, R.string.kau_cim_lot_092_love, R.string.kau_cim_lot_092_finance, R.string.kau_cim_lot_092_health),
    KauCimLotResBundle(R.string.kau_cim_lot_093_title, R.string.kau_cim_lot_093_keywords, R.string.kau_cim_lot_093_poem, R.string.kau_cim_lot_093_career, R.string.kau_cim_lot_093_love, R.string.kau_cim_lot_093_finance, R.string.kau_cim_lot_093_health),
    KauCimLotResBundle(R.string.kau_cim_lot_094_title, R.string.kau_cim_lot_094_keywords, R.string.kau_cim_lot_094_poem, R.string.kau_cim_lot_094_career, R.string.kau_cim_lot_094_love, R.string.kau_cim_lot_094_finance, R.string.kau_cim_lot_094_health),
    KauCimLotResBundle(R.string.kau_cim_lot_095_title, R.string.kau_cim_lot_095_keywords, R.string.kau_cim_lot_095_poem, R.string.kau_cim_lot_095_career, R.string.kau_cim_lot_095_love, R.string.kau_cim_lot_095_finance, R.string.kau_cim_lot_095_health),
    KauCimLotResBundle(R.string.kau_cim_lot_096_title, R.string.kau_cim_lot_096_keywords, R.string.kau_cim_lot_096_poem, R.string.kau_cim_lot_096_career, R.string.kau_cim_lot_096_love, R.string.kau_cim_lot_096_finance, R.string.kau_cim_lot_096_health),
    KauCimLotResBundle(R.string.kau_cim_lot_097_title, R.string.kau_cim_lot_097_keywords, R.string.kau_cim_lot_097_poem, R.string.kau_cim_lot_097_career, R.string.kau_cim_lot_097_love, R.string.kau_cim_lot_097_finance, R.string.kau_cim_lot_097_health),
    KauCimLotResBundle(R.string.kau_cim_lot_098_title, R.string.kau_cim_lot_098_keywords, R.string.kau_cim_lot_098_poem, R.string.kau_cim_lot_098_career, R.string.kau_cim_lot_098_love, R.string.kau_cim_lot_098_finance, R.string.kau_cim_lot_098_health),
    KauCimLotResBundle(R.string.kau_cim_lot_099_title, R.string.kau_cim_lot_099_keywords, R.string.kau_cim_lot_099_poem, R.string.kau_cim_lot_099_career, R.string.kau_cim_lot_099_love, R.string.kau_cim_lot_099_finance, R.string.kau_cim_lot_099_health),
    KauCimLotResBundle(R.string.kau_cim_lot_100_title, R.string.kau_cim_lot_100_keywords, R.string.kau_cim_lot_100_poem, R.string.kau_cim_lot_100_career, R.string.kau_cim_lot_100_love, R.string.kau_cim_lot_100_finance, R.string.kau_cim_lot_100_health)
)

val KauCimLot.resBundle: KauCimLotResBundle
    get() = KAU_CIM_LOT_BUNDLES[(number - 1).coerceIn(0, KAU_CIM_LOT_BUNDLES.lastIndex)]

fun formatKauCimLaunchLogResult(evaluation: KauCimEvaluation): String = buildString {
    append(evaluation.spread.id)
    append(":LOT=").append(evaluation.lot.number)
    append(",GRADE=").append(evaluation.grade.name)
    append(",TOPIC=").append(evaluation.topic.name)
    append(",JIAOBEI=").append(evaluation.jiaobeiThrows.joinToString("-") { it.name })
    append(",REJECTED=").append(evaluation.rejectedLotsCount)
}

data class ParsedKauCimLaunchLog(
    val spread: KauCimSpreadType?,
    val lot: KauCimLot?,
    val grade: KauCimFortuneGrade?,
    val topic: KauCimTopic?,
    val jiaobeiThrows: List<JiaobeiResult>,
    val rejectedLotsCount: Int
)

fun parseKauCimLaunchLogResult(raw: String): ParsedKauCimLaunchLog {
    val parts = raw.split(':')
    val spread = KauCimSpreadType.fromId(parts.getOrNull(0)?.trim().orEmpty())
    val payload = parts.getOrNull(1)?.trim().orEmpty()
    val tokens = payload.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    var lot: KauCimLot? = null
    var grade: KauCimFortuneGrade? = null
    var topic: KauCimTopic? = null
    val jiaobeiThrows = mutableListOf<JiaobeiResult>()
    var rejected = 0

    tokens.forEach { token ->
        when {
            token.startsWith("LOT=") -> {
                lot = token.removePrefix("LOT=").toIntOrNull()?.let { KauCimLots.fromNumber(it) }
            }
            token.startsWith("GRADE=") -> {
                grade = KauCimFortuneGrade.fromId(token.removePrefix("GRADE="))
            }
            token.startsWith("TOPIC=") -> {
                topic = KauCimTopic.fromId(token.removePrefix("TOPIC="))
            }
            token.startsWith("JIAOBEI=") -> {
                val rawThrows = token.removePrefix("JIAOBEI=")
                if (rawThrows.isNotBlank()) {
                    rawThrows.split('-').forEach { j ->
                        JiaobeiResult.fromId(j.trim())?.let { jiaobeiThrows.add(it) }
                    }
                }
            }
            token.startsWith("REJECTED=") -> {
                rejected = token.removePrefix("REJECTED=").toIntOrNull() ?: 0
            }
        }
    }

    return ParsedKauCimLaunchLog(
        spread = spread,
        lot = lot,
        grade = grade ?: lot?.grade,
        topic = topic,
        jiaobeiThrows = jiaobeiThrows,
        rejectedLotsCount = rejected
    )
}
