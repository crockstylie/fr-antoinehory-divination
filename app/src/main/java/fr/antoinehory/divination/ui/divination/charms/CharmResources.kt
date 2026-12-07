package fr.antoinehory.divination.ui.divination.charms

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.charms.CharmElement
import fr.antoinehory.divination.domain.divination.charms.CharmInsight
import fr.antoinehory.divination.domain.divination.charms.CharmMatZone
import fr.antoinehory.divination.domain.divination.charms.CharmPolarity
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol

data class CharmResBundle(
    @param:DrawableRes val drawableRes: Int,
    @param:StringRes val nameRes: Int,
    @param:StringRes val themeRes: Int,
    @param:StringRes val keywordsRes: Int,
    @param:StringRes val uprightRes: Int,
    @param:StringRes val shadowRes: Int
)

private val CHARM_RES_BUNDLES: Map<CharmSymbol, CharmResBundle> = mapOf(
    CharmSymbol.SIGNIFIER_RING to CharmResBundle(
        R.drawable.ic_charm_signifier_ring,
        R.string.charm_signifier_ring_name,
        R.string.charm_signifier_ring_theme,
        R.string.charm_signifier_ring_keywords,
        R.string.charm_signifier_ring_upright,
        R.string.charm_signifier_ring_shadow
    ),
    CharmSymbol.KEY to CharmResBundle(
        R.drawable.ic_charm_key,
        R.string.charm_key_name,
        R.string.charm_key_theme,
        R.string.charm_key_keywords,
        R.string.charm_key_upright,
        R.string.charm_key_shadow
    ),
    CharmSymbol.ANCHOR to CharmResBundle(
        R.drawable.ic_charm_anchor,
        R.string.charm_anchor_name,
        R.string.charm_anchor_theme,
        R.string.charm_anchor_keywords,
        R.string.charm_anchor_upright,
        R.string.charm_anchor_shadow
    ),
    CharmSymbol.HEART to CharmResBundle(
        R.drawable.ic_charm_heart,
        R.string.charm_heart_name,
        R.string.charm_heart_theme,
        R.string.charm_heart_keywords,
        R.string.charm_heart_upright,
        R.string.charm_heart_shadow
    ),
    CharmSymbol.STAR to CharmResBundle(
        R.drawable.ic_charm_star,
        R.string.charm_star_name,
        R.string.charm_star_theme,
        R.string.charm_star_keywords,
        R.string.charm_star_upright,
        R.string.charm_star_shadow
    ),
    CharmSymbol.MOON to CharmResBundle(
        R.drawable.ic_charm_moon,
        R.string.charm_moon_name,
        R.string.charm_moon_theme,
        R.string.charm_moon_keywords,
        R.string.charm_moon_upright,
        R.string.charm_moon_shadow
    ),
    CharmSymbol.SUN to CharmResBundle(
        R.drawable.ic_charm_sun,
        R.string.charm_sun_name,
        R.string.charm_sun_theme,
        R.string.charm_sun_keywords,
        R.string.charm_sun_upright,
        R.string.charm_sun_shadow
    ),
    CharmSymbol.ARROW to CharmResBundle(
        R.drawable.ic_charm_arrow,
        R.string.charm_arrow_name,
        R.string.charm_arrow_theme,
        R.string.charm_arrow_keywords,
        R.string.charm_arrow_upright,
        R.string.charm_arrow_shadow
    ),
    CharmSymbol.OWL to CharmResBundle(
        R.drawable.ic_charm_owl,
        R.string.charm_owl_name,
        R.string.charm_owl_theme,
        R.string.charm_owl_keywords,
        R.string.charm_owl_upright,
        R.string.charm_owl_shadow
    ),
    CharmSymbol.BUTTERFLY to CharmResBundle(
        R.drawable.ic_charm_butterfly,
        R.string.charm_butterfly_name,
        R.string.charm_butterfly_theme,
        R.string.charm_butterfly_keywords,
        R.string.charm_butterfly_upright,
        R.string.charm_butterfly_shadow
    ),
    CharmSymbol.FEATHER to CharmResBundle(
        R.drawable.ic_charm_feather,
        R.string.charm_feather_name,
        R.string.charm_feather_theme,
        R.string.charm_feather_keywords,
        R.string.charm_feather_upright,
        R.string.charm_feather_shadow
    ),
    CharmSymbol.COIN to CharmResBundle(
        R.drawable.ic_charm_coin,
        R.string.charm_coin_name,
        R.string.charm_coin_theme,
        R.string.charm_coin_keywords,
        R.string.charm_coin_upright,
        R.string.charm_coin_shadow
    ),
    CharmSymbol.TREE to CharmResBundle(
        R.drawable.ic_charm_tree,
        R.string.charm_tree_name,
        R.string.charm_tree_theme,
        R.string.charm_tree_keywords,
        R.string.charm_tree_upright,
        R.string.charm_tree_shadow
    ),
    CharmSymbol.BIRD to CharmResBundle(
        R.drawable.ic_charm_bird,
        R.string.charm_bird_name,
        R.string.charm_bird_theme,
        R.string.charm_bird_keywords,
        R.string.charm_bird_upright,
        R.string.charm_bird_shadow
    ),
    CharmSymbol.BEAR to CharmResBundle(
        R.drawable.ic_charm_bear,
        R.string.charm_bear_name,
        R.string.charm_bear_theme,
        R.string.charm_bear_keywords,
        R.string.charm_bear_upright,
        R.string.charm_bear_shadow
    ),
    CharmSymbol.BEE to CharmResBundle(
        R.drawable.ic_charm_bee,
        R.string.charm_bee_name,
        R.string.charm_bee_theme,
        R.string.charm_bee_keywords,
        R.string.charm_bee_upright,
        R.string.charm_bee_shadow
    ),
    CharmSymbol.CAT to CharmResBundle(
        R.drawable.ic_charm_cat,
        R.string.charm_cat_name,
        R.string.charm_cat_theme,
        R.string.charm_cat_keywords,
        R.string.charm_cat_upright,
        R.string.charm_cat_shadow
    ),
    CharmSymbol.TURTLE to CharmResBundle(
        R.drawable.ic_charm_turtle,
        R.string.charm_turtle_name,
        R.string.charm_turtle_theme,
        R.string.charm_turtle_keywords,
        R.string.charm_turtle_upright,
        R.string.charm_turtle_shadow
    ),
    CharmSymbol.ACORN to CharmResBundle(
        R.drawable.ic_charm_acorn,
        R.string.charm_acorn_name,
        R.string.charm_acorn_theme,
        R.string.charm_acorn_keywords,
        R.string.charm_acorn_upright,
        R.string.charm_acorn_shadow
    ),
    CharmSymbol.WISHBONE to CharmResBundle(
        R.drawable.ic_charm_wishbone,
        R.string.charm_wishbone_name,
        R.string.charm_wishbone_theme,
        R.string.charm_wishbone_keywords,
        R.string.charm_wishbone_upright,
        R.string.charm_wishbone_shadow
    ),
    CharmSymbol.PHOENIX to CharmResBundle(
        R.drawable.ic_charm_phoenix,
        R.string.charm_phoenix_name,
        R.string.charm_phoenix_theme,
        R.string.charm_phoenix_keywords,
        R.string.charm_phoenix_upright,
        R.string.charm_phoenix_shadow
    ),
    CharmSymbol.FISH to CharmResBundle(
        R.drawable.ic_charm_fish,
        R.string.charm_fish_name,
        R.string.charm_fish_theme,
        R.string.charm_fish_keywords,
        R.string.charm_fish_upright,
        R.string.charm_fish_shadow
    ),
    CharmSymbol.SCISSORS to CharmResBundle(
        R.drawable.ic_charm_scissors,
        R.string.charm_scissors_name,
        R.string.charm_scissors_theme,
        R.string.charm_scissors_keywords,
        R.string.charm_scissors_upright,
        R.string.charm_scissors_shadow
    ),
    CharmSymbol.BROKEN_CHAIN to CharmResBundle(
        R.drawable.ic_charm_broken_chain,
        R.string.charm_broken_chain_name,
        R.string.charm_broken_chain_theme,
        R.string.charm_broken_chain_keywords,
        R.string.charm_broken_chain_upright,
        R.string.charm_broken_chain_shadow
    ),
    CharmSymbol.THORN to CharmResBundle(
        R.drawable.ic_charm_thorn,
        R.string.charm_thorn_name,
        R.string.charm_thorn_theme,
        R.string.charm_thorn_keywords,
        R.string.charm_thorn_upright,
        R.string.charm_thorn_shadow
    ),
    CharmSymbol.HOURGLASS to CharmResBundle(
        R.drawable.ic_charm_hourglass,
        R.string.charm_hourglass_name,
        R.string.charm_hourglass_theme,
        R.string.charm_hourglass_keywords,
        R.string.charm_hourglass_upright,
        R.string.charm_hourglass_shadow
    )
)

val CharmSymbol.resBundle: CharmResBundle
    get() = CHARM_RES_BUNDLES.getValue(this)

@get:DrawableRes
val CharmSymbol.drawableRes: Int
    get() = resBundle.drawableRes

@get:StringRes
val CharmSymbol.nameRes: Int
    get() = resBundle.nameRes

@get:StringRes
val CharmSymbol.themeRes: Int
    get() = resBundle.themeRes

@get:StringRes
val CharmSymbol.keywordsRes: Int
    get() = resBundle.keywordsRes

@get:StringRes
val CharmSymbol.uprightRes: Int
    get() = resBundle.uprightRes

@get:StringRes
val CharmSymbol.shadowRes: Int
    get() = resBundle.shadowRes

@get:StringRes
val CharmElement.labelRes: Int
    get() = when (this) {
        CharmElement.FIRE -> R.string.oracle_element_fire
        CharmElement.EARTH -> R.string.oracle_element_earth
        CharmElement.AIR -> R.string.oracle_element_air
        CharmElement.WATER -> R.string.oracle_element_water
    }

@get:StringRes
val CharmPolarity.labelRes: Int
    get() = when (this) {
        CharmPolarity.CONSTRUCTIVE -> R.string.oracle_polarity_constructive
        CharmPolarity.CATALYST_CHALLENGE -> R.string.oracle_polarity_challenge
        CharmPolarity.PAUSE_MYSTERY -> R.string.oracle_polarity_mystery
    }

@get:StringRes
val CharmSpreadType.titleRes: Int
    get() = when (this) {
        CharmSpreadType.SELF_CONCENTRIC -> R.string.charm_spread_self_title
        CharmSpreadType.TIMELINE_BANDS -> R.string.charm_spread_timeline_title
        CharmSpreadType.LIFE_QUADRANTS -> R.string.charm_spread_quadrants_title
        CharmSpreadType.ZODIAC_WHEEL_12 -> R.string.charm_spread_zodiac_title
        CharmSpreadType.BAG_THREE -> R.string.charm_spread_bag_3_title
        CharmSpreadType.BAG_FIVE -> R.string.charm_spread_bag_5_title
        CharmSpreadType.BAG_SEVEN -> R.string.charm_spread_bag_7_title
    }

@get:StringRes
val CharmSpreadType.levelRes: Int
    get() = when (this) {
        CharmSpreadType.SELF_CONCENTRIC -> R.string.charm_spread_self_level
        CharmSpreadType.TIMELINE_BANDS -> R.string.charm_spread_timeline_level
        CharmSpreadType.LIFE_QUADRANTS -> R.string.charm_spread_quadrants_level
        CharmSpreadType.ZODIAC_WHEEL_12 -> R.string.charm_spread_zodiac_level
        CharmSpreadType.BAG_THREE -> R.string.charm_spread_bag_3_level
        CharmSpreadType.BAG_FIVE -> R.string.charm_spread_bag_5_level
        CharmSpreadType.BAG_SEVEN -> R.string.charm_spread_bag_7_level
    }

@get:StringRes
val CharmSpreadType.descRes: Int
    get() = when (this) {
        CharmSpreadType.SELF_CONCENTRIC -> R.string.charm_spread_self_desc
        CharmSpreadType.TIMELINE_BANDS -> R.string.charm_spread_timeline_desc
        CharmSpreadType.LIFE_QUADRANTS -> R.string.charm_spread_quadrants_desc
        CharmSpreadType.ZODIAC_WHEEL_12 -> R.string.charm_spread_zodiac_desc
        CharmSpreadType.BAG_THREE -> R.string.charm_spread_bag_3_desc
        CharmSpreadType.BAG_FIVE -> R.string.charm_spread_bag_5_desc
        CharmSpreadType.BAG_SEVEN -> R.string.charm_spread_bag_7_desc
    }

@get:StringRes
val CharmSpreadType.intentionRes: Int
    get() = when (this) {
        CharmSpreadType.SELF_CONCENTRIC -> R.string.charm_intention_self
        CharmSpreadType.TIMELINE_BANDS -> R.string.charm_intention_timeline
        CharmSpreadType.LIFE_QUADRANTS -> R.string.charm_intention_quadrants
        CharmSpreadType.ZODIAC_WHEEL_12 -> R.string.charm_intention_zodiac
        CharmSpreadType.BAG_THREE -> R.string.charm_intention_bag_3
        CharmSpreadType.BAG_FIVE -> R.string.charm_intention_bag_5
        CharmSpreadType.BAG_SEVEN -> R.string.charm_intention_bag_7
    }

@StringRes
fun charmSlotTitleRes(spread: CharmSpreadType, slotIndex: Int): Int = when (spread) {
    CharmSpreadType.BAG_THREE -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_1_title
        1 -> R.string.charm_slot_bag_2_title
        else -> R.string.charm_slot_bag_3_title
    }
    CharmSpreadType.BAG_FIVE -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_5_1_title
        1 -> R.string.charm_slot_bag_5_2_title
        2 -> R.string.charm_slot_bag_5_3_title
        3 -> R.string.charm_slot_bag_5_4_title
        else -> R.string.charm_slot_bag_5_5_title
    }
    CharmSpreadType.BAG_SEVEN -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_7_1_title
        1 -> R.string.charm_slot_bag_7_2_title
        2 -> R.string.charm_slot_bag_7_3_title
        3 -> R.string.charm_slot_bag_7_4_title
        4 -> R.string.charm_slot_bag_7_5_title
        5 -> R.string.charm_slot_bag_7_6_title
        else -> R.string.charm_slot_bag_7_7_title
    }
    else -> R.string.charm_slot_mat
}

@StringRes
fun charmSlotDescRes(spread: CharmSpreadType, slotIndex: Int): Int = when (spread) {
    CharmSpreadType.BAG_THREE -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_1_desc
        1 -> R.string.charm_slot_bag_2_desc
        else -> R.string.charm_slot_bag_3_desc
    }
    CharmSpreadType.BAG_FIVE -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_5_1_desc
        1 -> R.string.charm_slot_bag_5_2_desc
        2 -> R.string.charm_slot_bag_5_3_desc
        3 -> R.string.charm_slot_bag_5_4_desc
        else -> R.string.charm_slot_bag_5_5_desc
    }
    CharmSpreadType.BAG_SEVEN -> when (slotIndex) {
        0 -> R.string.charm_slot_bag_7_1_desc
        1 -> R.string.charm_slot_bag_7_2_desc
        2 -> R.string.charm_slot_bag_7_3_desc
        3 -> R.string.charm_slot_bag_7_4_desc
        4 -> R.string.charm_slot_bag_7_5_desc
        5 -> R.string.charm_slot_bag_7_6_desc
        else -> R.string.charm_slot_bag_7_7_desc
    }
    else -> R.string.charm_slot_mat_desc
}

@get:StringRes
val CharmMatZone.labelRes: Int
    get() = when (this) {
        CharmMatZone.SELF_HEART -> R.string.charm_zone_self_heart
        CharmMatZone.SELF_ACTIVE -> R.string.charm_zone_self_active
        CharmMatZone.SELF_PERIPHERY -> R.string.charm_zone_self_periphery
        CharmMatZone.TIMELINE_PAST -> R.string.charm_zone_timeline_past
        CharmMatZone.TIMELINE_PRESENT -> R.string.charm_zone_timeline_present
        CharmMatZone.TIMELINE_FUTURE -> R.string.charm_zone_timeline_future
        CharmMatZone.QUADRANT_CENTER -> R.string.charm_zone_quadrant_center
        CharmMatZone.QUADRANT_HEART -> R.string.charm_zone_quadrant_heart
        CharmMatZone.QUADRANT_WORK -> R.string.charm_zone_quadrant_work
        CharmMatZone.QUADRANT_ENERGY -> R.string.charm_zone_quadrant_energy
        CharmMatZone.QUADRANT_SPIRIT -> R.string.charm_zone_quadrant_spirit
        CharmMatZone.HOUSE_1 -> R.string.charm_zone_house_1
        CharmMatZone.HOUSE_2 -> R.string.charm_zone_house_2
        CharmMatZone.HOUSE_3 -> R.string.charm_zone_house_3
        CharmMatZone.HOUSE_4 -> R.string.charm_zone_house_4
        CharmMatZone.HOUSE_5 -> R.string.charm_zone_house_5
        CharmMatZone.HOUSE_6 -> R.string.charm_zone_house_6
        CharmMatZone.HOUSE_7 -> R.string.charm_zone_house_7
        CharmMatZone.HOUSE_8 -> R.string.charm_zone_house_8
        CharmMatZone.HOUSE_9 -> R.string.charm_zone_house_9
        CharmMatZone.HOUSE_10 -> R.string.charm_zone_house_10
        CharmMatZone.HOUSE_11 -> R.string.charm_zone_house_11
        CharmMatZone.HOUSE_12 -> R.string.charm_zone_house_12
        CharmMatZone.OUTSIDE -> R.string.charm_zone_outside
    }

@StringRes
fun charmArchetypeRes(key: String): Int = when (key) {
    "CHARM_ARCHETYPE_FIRE" -> R.string.charm_archetype_fire
    "CHARM_ARCHETYPE_EARTH" -> R.string.charm_archetype_earth
    "CHARM_ARCHETYPE_AIR" -> R.string.charm_archetype_air
    "CHARM_ARCHETYPE_WATER" -> R.string.charm_archetype_water
    else -> R.string.charm_archetype_fire
}

@StringRes
fun charmNarrativeRes(key: String): Int = when (key) {
    "CHARM_NARRATIVE_OUTSIDE_DISPERSION" -> R.string.charm_narrative_outside_dispersion
    "CHARM_NARRATIVE_OVERLAP_SYNERGY" -> R.string.charm_narrative_overlap_synergy
    "CHARM_NARRATIVE_DIRECTIONAL_FLOW" -> R.string.charm_narrative_directional_flow
    "CHARM_NARRATIVE_CHALLENGING_SHIFT" -> R.string.charm_narrative_challenging_shift
    "CHARM_NARRATIVE_FLOWING" -> R.string.charm_narrative_flowing
    "CHARM_NARRATIVE_CHALLENGING" -> R.string.charm_narrative_challenging
    "CHARM_NARRATIVE_BALANCED" -> R.string.charm_narrative_balanced
    "CHARM_NARRATIVE_BAG_FLOWING" -> R.string.charm_narrative_bag_flowing
    "CHARM_NARRATIVE_BAG_CHALLENGING" -> R.string.charm_narrative_bag_challenging
    "CHARM_NARRATIVE_BAG_BALANCED" -> R.string.charm_narrative_bag_balanced
    else -> R.string.charm_narrative_balanced
}

@Composable
fun CharmInsight.localizedText(): String = when (this) {
    is CharmInsight.OverlapDominance -> stringResource(
        id = if (isTopFaceDown) {
            R.string.charm_insight_overlap_facedown_fmt
        } else {
            R.string.charm_insight_overlap_fmt
        },
        stringResource(id = topCharm.nameRes),
        stringResource(id = bottomCharm.nameRes)
    )
    is CharmInsight.DirectionalPointer -> stringResource(
        id = R.string.charm_insight_directional_fmt,
        stringResource(id = sourceCharm.nameRes),
        stringResource(id = targetCharm.nameRes),
        stringResource(id = targetZone.labelRes)
    )
    is CharmInsight.TightCluster -> stringResource(
        id = R.string.charm_insight_cluster_fmt,
        clusterSize,
        distance,
        stringResource(id = first.nameRes),
        stringResource(id = second.nameRes)
    )
}

/**
 * Encodes a completed Charm Casting consultation for `launch_logs`:
 * e.g. `"CHARM_SELF_CONCENTRIC:SIGNIFIER_RING+,KEY-,HEART+,..."`.
 */
fun formatCharmLaunchLogResult(
    spread: CharmSpreadType,
    charms: List<Pair<CharmSymbol, Boolean>>
): String {
    val encodedCharms = charms.joinToString(",") { (charm, isFaceDown) ->
        "${charm.id}${if (isFaceDown) "-" else "+"}"
    }
    return "${spread.id}:$encodedCharms"
}

data class ParsedCharmLaunchLog(
    val spread: CharmSpreadType?,
    val charms: List<Pair<CharmSymbol, Boolean>>
)

fun parseCharmLaunchLogResult(raw: String): ParsedCharmLaunchLog {
    val parts = raw.split(':')
    if (parts.size < 2) {
        return ParsedCharmLaunchLog(null, emptyList())
    }
    val spread = CharmSpreadType.fromId(parts[0].trim())
    val charms = parts[1].split(',').mapNotNull { rawToken ->
        val token = rawToken.trim()
        if (token.isEmpty()) return@mapNotNull null
        val isFaceDown = token.endsWith("-")
        val id = token.removeSuffix("+").removeSuffix("-")
        CharmSymbol.fromId(id)?.let { it to isFaceDown }
    }
    return ParsedCharmLaunchLog(spread = spread, charms = charms)
}
