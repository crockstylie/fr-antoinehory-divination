package fr.antoinehory.divination.ui.divination.lithomancy

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyElement
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyInsight
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancySpreadType
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStoneSet
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyYesNoVerdict
import fr.antoinehory.divination.domain.divination.spatial.MatZone

data class LithomancyStoneResBundle(
    @param:StringRes val nameRes: Int,
    @param:StringRes val themeRes: Int,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val uprightRes: Int,
    @param:StringRes val shadowRes: Int
)

private val STONE_RES_BUNDLES: Map<LithomancyStone, LithomancyStoneResBundle> = mapOf(
    LithomancyStone.SUN_TIGER_EYE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_sun_tiger_eye_name,
        R.string.lithomancy_stone_sun_tiger_eye_theme,
        R.string.lithomancy_stone_sun_tiger_eye_keywords,
        R.string.lithomancy_stone_sun_tiger_eye_upright,
        R.string.lithomancy_stone_sun_tiger_eye_shadow
    ),
    LithomancyStone.MOON_WHITE_QUARTZ to LithomancyStoneResBundle(
        R.string.lithomancy_stone_moon_white_quartz_name,
        R.string.lithomancy_stone_moon_white_quartz_theme,
        R.string.lithomancy_stone_moon_white_quartz_keywords,
        R.string.lithomancy_stone_moon_white_quartz_upright,
        R.string.lithomancy_stone_moon_white_quartz_shadow
    ),
    LithomancyStone.MERCURY_AGATE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_mercury_agate_name,
        R.string.lithomancy_stone_mercury_agate_theme,
        R.string.lithomancy_stone_mercury_agate_keywords,
        R.string.lithomancy_stone_mercury_agate_upright,
        R.string.lithomancy_stone_mercury_agate_shadow
    ),
    LithomancyStone.VENUS_AVENTURINE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_venus_aventurine_name,
        R.string.lithomancy_stone_venus_aventurine_theme,
        R.string.lithomancy_stone_venus_aventurine_keywords,
        R.string.lithomancy_stone_venus_aventurine_upright,
        R.string.lithomancy_stone_venus_aventurine_shadow
    ),
    LithomancyStone.MARS_RED_JASPER to LithomancyStoneResBundle(
        R.string.lithomancy_stone_mars_red_jasper_name,
        R.string.lithomancy_stone_mars_red_jasper_theme,
        R.string.lithomancy_stone_mars_red_jasper_keywords,
        R.string.lithomancy_stone_mars_red_jasper_upright,
        R.string.lithomancy_stone_mars_red_jasper_shadow
    ),
    LithomancyStone.JUPITER_AMETHYST to LithomancyStoneResBundle(
        R.string.lithomancy_stone_jupiter_amethyst_name,
        R.string.lithomancy_stone_jupiter_amethyst_theme,
        R.string.lithomancy_stone_jupiter_amethyst_keywords,
        R.string.lithomancy_stone_jupiter_amethyst_upright,
        R.string.lithomancy_stone_jupiter_amethyst_shadow
    ),
    LithomancyStone.SATURN_OBSIDIAN to LithomancyStoneResBundle(
        R.string.lithomancy_stone_saturn_obsidian_name,
        R.string.lithomancy_stone_saturn_obsidian_theme,
        R.string.lithomancy_stone_saturn_obsidian_keywords,
        R.string.lithomancy_stone_saturn_obsidian_upright,
        R.string.lithomancy_stone_saturn_obsidian_shadow
    ),
    LithomancyStone.LIFE_CARNELIAN to LithomancyStoneResBundle(
        R.string.lithomancy_stone_life_carnelian_name,
        R.string.lithomancy_stone_life_carnelian_theme,
        R.string.lithomancy_stone_life_carnelian_keywords,
        R.string.lithomancy_stone_life_carnelian_upright,
        R.string.lithomancy_stone_life_carnelian_shadow
    ),
    LithomancyStone.HOME_MOSS_AGATE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_home_moss_agate_name,
        R.string.lithomancy_stone_home_moss_agate_theme,
        R.string.lithomancy_stone_home_moss_agate_keywords,
        R.string.lithomancy_stone_home_moss_agate_upright,
        R.string.lithomancy_stone_home_moss_agate_shadow
    ),
    LithomancyStone.LOVE_ROSE_QUARTZ to LithomancyStoneResBundle(
        R.string.lithomancy_stone_love_rose_quartz_name,
        R.string.lithomancy_stone_love_rose_quartz_theme,
        R.string.lithomancy_stone_love_rose_quartz_keywords,
        R.string.lithomancy_stone_love_rose_quartz_upright,
        R.string.lithomancy_stone_love_rose_quartz_shadow
    ),
    LithomancyStone.NEWS_UNAKITE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_news_unakite_name,
        R.string.lithomancy_stone_news_unakite_theme,
        R.string.lithomancy_stone_news_unakite_keywords,
        R.string.lithomancy_stone_news_unakite_upright,
        R.string.lithomancy_stone_news_unakite_shadow
    ),
    LithomancyStone.LUCK_CITRINE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_luck_citrine_name,
        R.string.lithomancy_stone_luck_citrine_theme,
        R.string.lithomancy_stone_luck_citrine_keywords,
        R.string.lithomancy_stone_luck_citrine_upright,
        R.string.lithomancy_stone_luck_citrine_shadow
    ),
    LithomancyStone.MAGIC_LABRADORITE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_magic_labradorite_name,
        R.string.lithomancy_stone_magic_labradorite_theme,
        R.string.lithomancy_stone_magic_labradorite_keywords,
        R.string.lithomancy_stone_magic_labradorite_upright,
        R.string.lithomancy_stone_magic_labradorite_shadow
    ),
    LithomancyStone.TOURMALINE_BLACK to LithomancyStoneResBundle(
        R.string.lithomancy_stone_tourmaline_black_name,
        R.string.lithomancy_stone_tourmaline_black_theme,
        R.string.lithomancy_stone_tourmaline_black_keywords,
        R.string.lithomancy_stone_tourmaline_black_upright,
        R.string.lithomancy_stone_tourmaline_black_shadow
    ),
    LithomancyStone.LAPIS_LAZULI to LithomancyStoneResBundle(
        R.string.lithomancy_stone_lapis_lazuli_name,
        R.string.lithomancy_stone_lapis_lazuli_theme,
        R.string.lithomancy_stone_lapis_lazuli_keywords,
        R.string.lithomancy_stone_lapis_lazuli_upright,
        R.string.lithomancy_stone_lapis_lazuli_shadow
    ),
    LithomancyStone.SELENITE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_selenite_name,
        R.string.lithomancy_stone_selenite_theme,
        R.string.lithomancy_stone_selenite_keywords,
        R.string.lithomancy_stone_selenite_upright,
        R.string.lithomancy_stone_selenite_shadow
    ),
    LithomancyStone.TURQUOISE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_turquoise_name,
        R.string.lithomancy_stone_turquoise_theme,
        R.string.lithomancy_stone_turquoise_keywords,
        R.string.lithomancy_stone_turquoise_upright,
        R.string.lithomancy_stone_turquoise_shadow
    ),
    LithomancyStone.FLUORITE to LithomancyStoneResBundle(
        R.string.lithomancy_stone_fluorite_name,
        R.string.lithomancy_stone_fluorite_theme,
        R.string.lithomancy_stone_fluorite_keywords,
        R.string.lithomancy_stone_fluorite_upright,
        R.string.lithomancy_stone_fluorite_shadow
    )
)

val LithomancyStone.resBundle: LithomancyStoneResBundle
    get() = STONE_RES_BUNDLES.getValue(this)

@get:StringRes
val LithomancyStone.nameRes: Int
    get() = resBundle.nameRes

@get:StringRes
val LithomancyStone.themeRes: Int
    get() = resBundle.themeRes

@get:StringRes
val LithomancyStone.keywordsRes: Int
    get() = resBundle.keywordsRes

@get:StringRes
val LithomancyStone.uprightRes: Int
    get() = resBundle.uprightRes

@get:StringRes
val LithomancyStone.shadowRes: Int
    get() = resBundle.shadowRes

@get:StringRes
val LithomancyElement.labelRes: Int
    get() = when (this) {
        LithomancyElement.FIRE -> R.string.oracle_element_fire
        LithomancyElement.EARTH -> R.string.oracle_element_earth
        LithomancyElement.AIR -> R.string.oracle_element_air
        LithomancyElement.WATER -> R.string.oracle_element_water
    }

@get:StringRes
val LithomancyStoneSet.labelRes: Int
    get() = when (this) {
        LithomancyStoneSet.CLASSIC_13 -> R.string.lithomancy_stone_set_classic_label
        LithomancyStoneSet.EXTENDED_18 -> R.string.lithomancy_stone_set_extended_label
    }

@get:StringRes
val LithomancySpreadType.titleRes: Int
    get() = when (this) {
        LithomancySpreadType.CAST_MAT -> R.string.lithomancy_spread_cast_mat_title
        LithomancySpreadType.BAG_THREE -> R.string.lithomancy_spread_bag_three_title
        LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_spread_daily_title
        LithomancySpreadType.YES_NO -> R.string.lithomancy_spread_yes_no_title
    }

@get:StringRes
val LithomancySpreadType.levelRes: Int
    get() = when (this) {
        LithomancySpreadType.CAST_MAT -> R.string.lithomancy_spread_cast_mat_level
        LithomancySpreadType.BAG_THREE -> R.string.lithomancy_spread_bag_three_level
        LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_spread_daily_level
        LithomancySpreadType.YES_NO -> R.string.lithomancy_spread_yes_no_level
    }

@get:StringRes
val LithomancySpreadType.descRes: Int
    get() = when (this) {
        LithomancySpreadType.CAST_MAT -> R.string.lithomancy_spread_cast_mat_desc
        LithomancySpreadType.BAG_THREE -> R.string.lithomancy_spread_bag_three_desc
        LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_spread_daily_desc
        LithomancySpreadType.YES_NO -> R.string.lithomancy_spread_yes_no_desc
    }

@get:StringRes
val LithomancySpreadType.intentionRes: Int
    get() = when (this) {
        LithomancySpreadType.CAST_MAT -> R.string.lithomancy_intention_cast_mat
        LithomancySpreadType.BAG_THREE -> R.string.lithomancy_intention_bag_three
        LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_intention_daily
        LithomancySpreadType.YES_NO -> R.string.lithomancy_intention_yes_no
    }

@StringRes
fun lithomancySlotTitleRes(spread: LithomancySpreadType, slotIndex: Int): Int = when (spread) {
    LithomancySpreadType.CAST_MAT -> R.string.lithomancy_slot_mat_stone
    LithomancySpreadType.BAG_THREE -> when (slotIndex) {
        0 -> R.string.lithomancy_slot_bag_1_title
        1 -> R.string.lithomancy_slot_bag_2_title
        else -> R.string.lithomancy_slot_bag_3_title
    }
    LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_slot_daily_title
    LithomancySpreadType.YES_NO -> if (slotIndex == 0) {
        R.string.lithomancy_slot_yesno_sun_title
    } else {
        R.string.lithomancy_slot_yesno_saturn_title
    }
}

@StringRes
fun lithomancySlotDescRes(spread: LithomancySpreadType, slotIndex: Int): Int = when (spread) {
    LithomancySpreadType.CAST_MAT -> R.string.lithomancy_slot_mat_stone_desc
    LithomancySpreadType.BAG_THREE -> when (slotIndex) {
        0 -> R.string.lithomancy_slot_bag_1_desc
        1 -> R.string.lithomancy_slot_bag_2_desc
        else -> R.string.lithomancy_slot_bag_3_desc
    }
    LithomancySpreadType.DAILY_ONE -> R.string.lithomancy_slot_daily_desc
    LithomancySpreadType.YES_NO -> if (slotIndex == 0) {
        R.string.lithomancy_slot_yesno_sun_desc
    } else {
        R.string.lithomancy_slot_yesno_saturn_desc
    }
}

@get:StringRes
val MatZone.labelRes: Int
    get() = when (this) {
        MatZone.HEART -> R.string.lithomancy_zone_heart
        MatZone.ACTIVE -> R.string.lithomancy_zone_active
        MatZone.PERIPHERY -> R.string.lithomancy_zone_periphery
        MatZone.OUTSIDE -> R.string.lithomancy_zone_outside
    }

@get:StringRes
val MatZone.descRes: Int
    get() = when (this) {
        MatZone.HEART -> R.string.lithomancy_zone_heart_desc
        MatZone.ACTIVE -> R.string.lithomancy_zone_active_desc
        MatZone.PERIPHERY -> R.string.lithomancy_zone_periphery_desc
        MatZone.OUTSIDE -> R.string.lithomancy_zone_outside_desc
    }

@get:StringRes
val LithomancyYesNoVerdict.labelRes: Int
    get() = when (this) {
        LithomancyYesNoVerdict.YES -> R.string.lithomancy_yesno_verdict_yes
        LithomancyYesNoVerdict.NUANCED -> R.string.lithomancy_yesno_verdict_nuanced
        LithomancyYesNoVerdict.NO -> R.string.lithomancy_yesno_verdict_no
    }

@StringRes
fun lithomancyArchetypeRes(key: String): Int = when (key) {
    "LITHOMANCY_ARCHETYPE_FIRE" -> R.string.lithomancy_archetype_fire
    "LITHOMANCY_ARCHETYPE_EARTH" -> R.string.lithomancy_archetype_earth
    "LITHOMANCY_ARCHETYPE_AIR" -> R.string.lithomancy_archetype_air
    "LITHOMANCY_ARCHETYPE_WATER" -> R.string.lithomancy_archetype_water
    "LITHOMANCY_ARCHETYPE_YESNO_YES" -> R.string.lithomancy_archetype_yesno_yes
    "LITHOMANCY_ARCHETYPE_YESNO_NUANCED" -> R.string.lithomancy_archetype_yesno_nuanced
    "LITHOMANCY_ARCHETYPE_YESNO_NO" -> R.string.lithomancy_archetype_yesno_no
    else -> R.string.lithomancy_archetype_earth
}

@StringRes
fun lithomancyNarrativeRes(key: String): Int = when (key) {
    "LITHOMANCY_NARRATIVE_HEART_CONCENTRATION" -> R.string.lithomancy_narrative_heart_concentration
    "LITHOMANCY_NARRATIVE_OUTER_DISPERSAL" -> R.string.lithomancy_narrative_outer_dispersal
    "LITHOMANCY_NARRATIVE_CLUSTER_SYNERGY" -> R.string.lithomancy_narrative_cluster_synergy
    "LITHOMANCY_NARRATIVE_FLOWING" -> R.string.lithomancy_narrative_flowing
    "LITHOMANCY_NARRATIVE_CHALLENGING" -> R.string.lithomancy_narrative_challenging
    "LITHOMANCY_NARRATIVE_BALANCED" -> R.string.lithomancy_narrative_balanced
    "LITHOMANCY_NARRATIVE_DAILY" -> R.string.lithomancy_narrative_daily
    "LITHOMANCY_NARRATIVE_BAG_FLOWING" -> R.string.lithomancy_narrative_bag_flowing
    "LITHOMANCY_NARRATIVE_BAG_CHALLENGING" -> R.string.lithomancy_narrative_bag_challenging
    "LITHOMANCY_NARRATIVE_BAG_BALANCED" -> R.string.lithomancy_narrative_bag_balanced
    "LITHOMANCY_NARRATIVE_YES" -> R.string.lithomancy_narrative_yes
    "LITHOMANCY_NARRATIVE_NUANCED" -> R.string.lithomancy_narrative_nuanced
    "LITHOMANCY_NARRATIVE_NO" -> R.string.lithomancy_narrative_no
    else -> R.string.lithomancy_narrative_balanced
}

@Composable
fun LithomancyInsight.localizedText(): String = when (this) {
    is LithomancyInsight.TightCluster -> stringResource(
        id = R.string.lithomancy_insight_cluster_fmt,
        distance,
        stringResource(id = first.nameRes),
        stringResource(id = second.nameRes)
    )
    is LithomancyInsight.NewsWithNeighbor -> stringResource(
        id = if (isPositiveNeighbor) {
            R.string.lithomancy_insight_news_positive_fmt
        } else {
            R.string.lithomancy_insight_news_challenging_fmt
        },
        stringResource(id = neighbor.nameRes)
    )
    is LithomancyInsight.JupiterPlacement -> stringResource(
        id = if (zone == MatZone.OUTSIDE) {
            R.string.lithomancy_insight_jupiter_outside
        } else {
            R.string.lithomancy_insight_jupiter_heart
        }
    )
    is LithomancyInsight.SaturnPlacement -> stringResource(
        id = if (zone == MatZone.OUTSIDE) {
            R.string.lithomancy_insight_saturn_outside
        } else {
            R.string.lithomancy_insight_saturn_heart
        }
    )
}

/**
 * Encodes a completed Lithomancy consultation for `launch_logs`:
 * e.g. `"LITHOMANCY_CAST_MAT:SUN_TIGER_EYE,JUPITER_AMETHYST,..."`
 * or `"LITHOMANCY_YES_NO:SUN_TIGER_EYE,SATURN_OBSIDIAN:YES"`.
 */
fun formatLithomancyLaunchLogResult(
    spread: LithomancySpreadType,
    stoneIds: List<String>,
    verdict: LithomancyYesNoVerdict? = null
): String {
    val stonesSegment = stoneIds.joinToString(",")
    return if (verdict != null) {
        "${spread.id}:$stonesSegment:${verdict.name}"
    } else {
        "${spread.id}:$stonesSegment"
    }
}

data class ParsedLithomancyLaunchLog(
    val spread: LithomancySpreadType?,
    val stones: List<LithomancyStone>,
    val verdict: LithomancyYesNoVerdict?
)

fun parseLithomancyLaunchLogResult(raw: String): ParsedLithomancyLaunchLog {
    val parts = raw.split(':')
    if (parts.size < 2) {
        return ParsedLithomancyLaunchLog(null, emptyList(), null)
    }
    val spread = LithomancySpreadType.fromId(parts[0].trim())
    val stones = parts[1].split(',')
        .mapNotNull { token -> LithomancyStone.fromId(token.trim()) }
    val verdict = parts.getOrNull(2)?.trim()?.let { v ->
        LithomancyYesNoVerdict.entries.firstOrNull { it.name == v }
    }
    return ParsedLithomancyLaunchLog(
        spread = spread,
        stones = stones,
        verdict = verdict
    )
}
