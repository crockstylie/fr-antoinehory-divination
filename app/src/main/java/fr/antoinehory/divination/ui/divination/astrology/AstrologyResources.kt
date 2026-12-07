package fr.antoinehory.divination.ui.divination.astrology

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.astrology.AspectTone
import fr.antoinehory.divination.domain.divination.astrology.AstroAspectType
import fr.antoinehory.divination.domain.divination.astrology.AstroConfigurationType
import fr.antoinehory.divination.domain.divination.astrology.AstroElement
import fr.antoinehory.divination.domain.divination.astrology.AstroModality
import fr.antoinehory.divination.domain.divination.astrology.AstroProfileInput
import fr.antoinehory.divination.domain.divination.astrology.AstrologyChartResult
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.LunarPhaseKey
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.divination.model.DivinationReading
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.DrawnSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.model.ReadingSynthesis
import fr.antoinehory.divination.domain.divination.model.SymbolSlotInterpretation
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold

val ZodiacSign.titleRes: Int
    @StringRes get() = when (this) {
        ZodiacSign.ARIES -> R.string.astro_sign_aries
        ZodiacSign.TAURUS -> R.string.astro_sign_taurus
        ZodiacSign.GEMINI -> R.string.astro_sign_gemini
        ZodiacSign.CANCER -> R.string.astro_sign_cancer
        ZodiacSign.LEO -> R.string.astro_sign_leo
        ZodiacSign.VIRGO -> R.string.astro_sign_virgo
        ZodiacSign.LIBRA -> R.string.astro_sign_libra
        ZodiacSign.SCORPIO -> R.string.astro_sign_scorpio
        ZodiacSign.SAGITTARIUS -> R.string.astro_sign_sagittarius
        ZodiacSign.CAPRICORN -> R.string.astro_sign_capricorn
        ZodiacSign.AQUARIUS -> R.string.astro_sign_aquarius
        ZodiacSign.PISCES -> R.string.astro_sign_pisces
    }

val ZodiacSign.subtitleRes: Int
    @StringRes get() = when (this) {
        ZodiacSign.ARIES -> R.string.astro_sign_aries_subtitle
        ZodiacSign.TAURUS -> R.string.astro_sign_taurus_subtitle
        ZodiacSign.GEMINI -> R.string.astro_sign_gemini_subtitle
        ZodiacSign.CANCER -> R.string.astro_sign_cancer_subtitle
        ZodiacSign.LEO -> R.string.astro_sign_leo_subtitle
        ZodiacSign.VIRGO -> R.string.astro_sign_virgo_subtitle
        ZodiacSign.LIBRA -> R.string.astro_sign_libra_subtitle
        ZodiacSign.SCORPIO -> R.string.astro_sign_scorpio_subtitle
        ZodiacSign.SAGITTARIUS -> R.string.astro_sign_sagittarius_subtitle
        ZodiacSign.CAPRICORN -> R.string.astro_sign_capricorn_subtitle
        ZodiacSign.AQUARIUS -> R.string.astro_sign_aquarius_subtitle
        ZodiacSign.PISCES -> R.string.astro_sign_pisces_subtitle
    }

val ZodiacSign.keywordsRes: Int
    @StringRes get() = when (this) {
        ZodiacSign.ARIES -> R.string.astro_sign_aries_keywords
        ZodiacSign.TAURUS -> R.string.astro_sign_taurus_keywords
        ZodiacSign.GEMINI -> R.string.astro_sign_gemini_keywords
        ZodiacSign.CANCER -> R.string.astro_sign_cancer_keywords
        ZodiacSign.LEO -> R.string.astro_sign_leo_keywords
        ZodiacSign.VIRGO -> R.string.astro_sign_virgo_keywords
        ZodiacSign.LIBRA -> R.string.astro_sign_libra_keywords
        ZodiacSign.SCORPIO -> R.string.astro_sign_scorpio_keywords
        ZodiacSign.SAGITTARIUS -> R.string.astro_sign_sagittarius_keywords
        ZodiacSign.CAPRICORN -> R.string.astro_sign_capricorn_keywords
        ZodiacSign.AQUARIUS -> R.string.astro_sign_aquarius_keywords
        ZodiacSign.PISCES -> R.string.astro_sign_pisces_keywords
    }

val ZodiacSign.meaningRes: Int
    @StringRes get() = when (this) {
        ZodiacSign.ARIES -> R.string.astro_sign_aries_meaning
        ZodiacSign.TAURUS -> R.string.astro_sign_taurus_meaning
        ZodiacSign.GEMINI -> R.string.astro_sign_gemini_meaning
        ZodiacSign.CANCER -> R.string.astro_sign_cancer_meaning
        ZodiacSign.LEO -> R.string.astro_sign_leo_meaning
        ZodiacSign.VIRGO -> R.string.astro_sign_virgo_meaning
        ZodiacSign.LIBRA -> R.string.astro_sign_libra_meaning
        ZodiacSign.SCORPIO -> R.string.astro_sign_scorpio_meaning
        ZodiacSign.SAGITTARIUS -> R.string.astro_sign_sagittarius_meaning
        ZodiacSign.CAPRICORN -> R.string.astro_sign_capricorn_meaning
        ZodiacSign.AQUARIUS -> R.string.astro_sign_aquarius_meaning
        ZodiacSign.PISCES -> R.string.astro_sign_pisces_meaning
    }

val ZodiacSign.shadowRes: Int
    @StringRes get() = when (this) {
        ZodiacSign.ARIES -> R.string.astro_sign_aries_shadow
        ZodiacSign.TAURUS -> R.string.astro_sign_taurus_shadow
        ZodiacSign.GEMINI -> R.string.astro_sign_gemini_shadow
        ZodiacSign.CANCER -> R.string.astro_sign_cancer_shadow
        ZodiacSign.LEO -> R.string.astro_sign_leo_shadow
        ZodiacSign.VIRGO -> R.string.astro_sign_virgo_shadow
        ZodiacSign.LIBRA -> R.string.astro_sign_libra_shadow
        ZodiacSign.SCORPIO -> R.string.astro_sign_scorpio_shadow
        ZodiacSign.SAGITTARIUS -> R.string.astro_sign_sagittarius_shadow
        ZodiacSign.CAPRICORN -> R.string.astro_sign_capricorn_shadow
        ZodiacSign.AQUARIUS -> R.string.astro_sign_aquarius_shadow
        ZodiacSign.PISCES -> R.string.astro_sign_pisces_shadow
    }

val ZodiacSign.drawableRes: Int
    @DrawableRes get() = when (this) {
        ZodiacSign.ARIES -> R.drawable.ic_astro_sign_aries
        ZodiacSign.TAURUS -> R.drawable.ic_astro_sign_taurus
        ZodiacSign.GEMINI -> R.drawable.ic_astro_sign_gemini
        ZodiacSign.CANCER -> R.drawable.ic_astro_sign_cancer
        ZodiacSign.LEO -> R.drawable.ic_astro_sign_leo
        ZodiacSign.VIRGO -> R.drawable.ic_astro_sign_virgo
        ZodiacSign.LIBRA -> R.drawable.ic_astro_sign_libra
        ZodiacSign.SCORPIO -> R.drawable.ic_astro_sign_scorpio
        ZodiacSign.SAGITTARIUS -> R.drawable.ic_astro_sign_sagittarius
        ZodiacSign.CAPRICORN -> R.drawable.ic_astro_sign_capricorn
        ZodiacSign.AQUARIUS -> R.drawable.ic_astro_sign_aquarius
        ZodiacSign.PISCES -> R.drawable.ic_astro_sign_pisces
    }

val CelestialBody.titleRes: Int
    @StringRes get() = when (this) {
        CelestialBody.SUN -> R.string.astro_body_sun
        CelestialBody.MOON -> R.string.astro_body_moon
        CelestialBody.MERCURY -> R.string.astro_body_mercury
        CelestialBody.VENUS -> R.string.astro_body_venus
        CelestialBody.MARS -> R.string.astro_body_mars
        CelestialBody.JUPITER -> R.string.astro_body_jupiter
        CelestialBody.SATURN -> R.string.astro_body_saturn
        CelestialBody.URANUS -> R.string.astro_body_uranus
        CelestialBody.NEPTUNE -> R.string.astro_body_neptune
        CelestialBody.PLUTO -> R.string.astro_body_pluto
        CelestialBody.NORTH_NODE -> R.string.astro_body_north_node
        CelestialBody.SOUTH_NODE -> R.string.astro_body_south_node
        CelestialBody.CHIRON -> R.string.astro_body_chiron
        CelestialBody.LILITH -> R.string.astro_body_lilith
        CelestialBody.ASC -> R.string.astro_body_asc
        CelestialBody.MC -> R.string.astro_body_mc
    }

val CelestialBody.subtitleRes: Int
    @StringRes get() = when (this) {
        CelestialBody.SUN -> R.string.astro_body_sun_subtitle
        CelestialBody.MOON -> R.string.astro_body_moon_subtitle
        CelestialBody.MERCURY -> R.string.astro_body_mercury_subtitle
        CelestialBody.VENUS -> R.string.astro_body_venus_subtitle
        CelestialBody.MARS -> R.string.astro_body_mars_subtitle
        CelestialBody.JUPITER -> R.string.astro_body_jupiter_subtitle
        CelestialBody.SATURN -> R.string.astro_body_saturn_subtitle
        CelestialBody.URANUS -> R.string.astro_body_uranus_subtitle
        CelestialBody.NEPTUNE -> R.string.astro_body_neptune_subtitle
        CelestialBody.PLUTO -> R.string.astro_body_pluto_subtitle
        CelestialBody.NORTH_NODE -> R.string.astro_body_north_node_subtitle
        CelestialBody.SOUTH_NODE -> R.string.astro_body_south_node_subtitle
        CelestialBody.CHIRON -> R.string.astro_body_chiron_subtitle
        CelestialBody.LILITH -> R.string.astro_body_lilith_subtitle
        CelestialBody.ASC -> R.string.astro_body_asc
        CelestialBody.MC -> R.string.astro_body_mc
    }

val CelestialBody.keywordsRes: Int
    @StringRes get() = when (this) {
        CelestialBody.SUN -> R.string.astro_body_sun_keywords
        CelestialBody.MOON -> R.string.astro_body_moon_keywords
        CelestialBody.MERCURY -> R.string.astro_body_mercury_keywords
        CelestialBody.VENUS -> R.string.astro_body_venus_keywords
        CelestialBody.MARS -> R.string.astro_body_mars_keywords
        CelestialBody.JUPITER -> R.string.astro_body_jupiter_keywords
        CelestialBody.SATURN -> R.string.astro_body_saturn_keywords
        CelestialBody.URANUS -> R.string.astro_body_uranus_keywords
        CelestialBody.NEPTUNE -> R.string.astro_body_neptune_keywords
        CelestialBody.PLUTO -> R.string.astro_body_pluto_keywords
        CelestialBody.NORTH_NODE -> R.string.astro_body_north_node_keywords
        CelestialBody.SOUTH_NODE -> R.string.astro_body_south_node_keywords
        CelestialBody.CHIRON -> R.string.astro_body_chiron_keywords
        CelestialBody.LILITH -> R.string.astro_body_lilith_keywords
        CelestialBody.ASC -> R.string.astro_body_asc
        CelestialBody.MC -> R.string.astro_body_mc
    }

val CelestialBody.meaningRes: Int
    @StringRes get() = when (this) {
        CelestialBody.SUN -> R.string.astro_body_sun_meaning
        CelestialBody.MOON -> R.string.astro_body_moon_meaning
        CelestialBody.MERCURY -> R.string.astro_body_mercury_meaning
        CelestialBody.VENUS -> R.string.astro_body_venus_meaning
        CelestialBody.MARS -> R.string.astro_body_mars_meaning
        CelestialBody.JUPITER -> R.string.astro_body_jupiter_meaning
        CelestialBody.SATURN -> R.string.astro_body_saturn_meaning
        CelestialBody.URANUS -> R.string.astro_body_uranus_meaning
        CelestialBody.NEPTUNE -> R.string.astro_body_neptune_meaning
        CelestialBody.PLUTO -> R.string.astro_body_pluto_meaning
        CelestialBody.NORTH_NODE -> R.string.astro_body_north_node_meaning
        CelestialBody.SOUTH_NODE -> R.string.astro_body_south_node_meaning
        CelestialBody.CHIRON -> R.string.astro_body_chiron_meaning
        CelestialBody.LILITH -> R.string.astro_body_lilith_meaning
        CelestialBody.ASC -> R.string.astro_house_1_meaning
        CelestialBody.MC -> R.string.astro_house_10_meaning
    }

val CelestialBody.retroRes: Int?
    @StringRes get() = when (this) {
        CelestialBody.MERCURY -> R.string.astro_body_mercury_retro
        CelestialBody.VENUS -> R.string.astro_body_venus_retro
        CelestialBody.MARS -> R.string.astro_body_mars_retro
        CelestialBody.JUPITER -> R.string.astro_body_jupiter_retro
        CelestialBody.SATURN -> R.string.astro_body_saturn_retro
        CelestialBody.URANUS -> R.string.astro_body_uranus_retro
        CelestialBody.NEPTUNE -> R.string.astro_body_neptune_retro
        CelestialBody.PLUTO -> R.string.astro_body_pluto_retro
        CelestialBody.NORTH_NODE -> R.string.astro_body_north_node_retro
        CelestialBody.SOUTH_NODE -> R.string.astro_body_south_node_retro
        CelestialBody.CHIRON -> R.string.astro_body_chiron_retro
        else -> null
    }

val CelestialBody.drawableRes: Int
    @DrawableRes get() = when (this) {
        CelestialBody.SUN -> R.drawable.ic_astro_planet_sun
        CelestialBody.MOON -> R.drawable.ic_astro_planet_moon
        CelestialBody.MERCURY -> R.drawable.ic_astro_planet_mercury
        CelestialBody.VENUS -> R.drawable.ic_astro_planet_venus
        CelestialBody.MARS -> R.drawable.ic_astro_planet_mars
        CelestialBody.JUPITER -> R.drawable.ic_astro_planet_jupiter
        CelestialBody.SATURN -> R.drawable.ic_astro_planet_saturn
        CelestialBody.URANUS -> R.drawable.ic_astro_planet_uranus
        CelestialBody.NEPTUNE -> R.drawable.ic_astro_planet_neptune
        CelestialBody.PLUTO -> R.drawable.ic_astro_planet_pluto
        CelestialBody.NORTH_NODE -> R.drawable.ic_astro_planet_north_node
        CelestialBody.SOUTH_NODE -> R.drawable.ic_astro_planet_south_node
        CelestialBody.CHIRON -> R.drawable.ic_astro_planet_chiron
        CelestialBody.LILITH -> R.drawable.ic_astro_planet_lilith
        CelestialBody.ASC, CelestialBody.MC -> R.drawable.ic_astro_menu
    }

fun astroHouseTitleRes(house: Int): Int = when (house) {
    1 -> R.string.astro_house_1_title
    2 -> R.string.astro_house_2_title
    3 -> R.string.astro_house_3_title
    4 -> R.string.astro_house_4_title
    5 -> R.string.astro_house_5_title
    6 -> R.string.astro_house_6_title
    7 -> R.string.astro_house_7_title
    8 -> R.string.astro_house_8_title
    9 -> R.string.astro_house_9_title
    10 -> R.string.astro_house_10_title
    11 -> R.string.astro_house_11_title
    12 -> R.string.astro_house_12_title
    else -> R.string.astro_house_1_title
}

fun astroHouseSubtitleRes(house: Int): Int = when (house) {
    1 -> R.string.astro_house_1_subtitle
    2 -> R.string.astro_house_2_subtitle
    3 -> R.string.astro_house_3_subtitle
    4 -> R.string.astro_house_4_subtitle
    5 -> R.string.astro_house_5_subtitle
    6 -> R.string.astro_house_6_subtitle
    7 -> R.string.astro_house_7_subtitle
    8 -> R.string.astro_house_8_subtitle
    9 -> R.string.astro_house_9_subtitle
    10 -> R.string.astro_house_10_subtitle
    11 -> R.string.astro_house_11_subtitle
    12 -> R.string.astro_house_12_subtitle
    else -> R.string.astro_house_1_subtitle
}

fun astroHouseKeywordsRes(house: Int): Int = when (house) {
    1 -> R.string.astro_house_1_keywords
    2 -> R.string.astro_house_2_keywords
    3 -> R.string.astro_house_3_keywords
    4 -> R.string.astro_house_4_keywords
    5 -> R.string.astro_house_5_keywords
    6 -> R.string.astro_house_6_keywords
    7 -> R.string.astro_house_7_keywords
    8 -> R.string.astro_house_8_keywords
    9 -> R.string.astro_house_9_keywords
    10 -> R.string.astro_house_10_keywords
    11 -> R.string.astro_house_11_keywords
    12 -> R.string.astro_house_12_keywords
    else -> R.string.astro_house_1_keywords
}

fun astroHouseMeaningRes(house: Int): Int = when (house) {
    1 -> R.string.astro_house_1_meaning
    2 -> R.string.astro_house_2_meaning
    3 -> R.string.astro_house_3_meaning
    4 -> R.string.astro_house_4_meaning
    5 -> R.string.astro_house_5_meaning
    6 -> R.string.astro_house_6_meaning
    7 -> R.string.astro_house_7_meaning
    8 -> R.string.astro_house_8_meaning
    9 -> R.string.astro_house_9_meaning
    10 -> R.string.astro_house_10_meaning
    11 -> R.string.astro_house_11_meaning
    12 -> R.string.astro_house_12_meaning
    else -> R.string.astro_house_1_meaning
}

val AstroAspectType.titleRes: Int
    @StringRes get() = when (this) {
        AstroAspectType.CONJUNCTION -> R.string.astro_aspect_conjunction
        AstroAspectType.SEXTILE -> R.string.astro_aspect_sextile
        AstroAspectType.SQUARE -> R.string.astro_aspect_square
        AstroAspectType.TRINE -> R.string.astro_aspect_trine
        AstroAspectType.OPPOSITION -> R.string.astro_aspect_opposition
        AstroAspectType.SEMI_SEXTILE -> R.string.astro_aspect_semi_sextile
        AstroAspectType.SEMI_SQUARE -> R.string.astro_aspect_semi_square
        AstroAspectType.QUINTILE -> R.string.astro_aspect_quintile
        AstroAspectType.SESQUI_SQUARE -> R.string.astro_aspect_sesqui_square
        AstroAspectType.BIQUINTILE -> R.string.astro_aspect_biquintile
        AstroAspectType.QUINCUNX -> R.string.astro_aspect_quincunx
    }

val AstroAspectType.subtitleRes: Int
    @StringRes get() = when (this) {
        AstroAspectType.CONJUNCTION -> R.string.astro_aspect_conjunction_subtitle
        AstroAspectType.SEXTILE -> R.string.astro_aspect_sextile_subtitle
        AstroAspectType.SQUARE -> R.string.astro_aspect_square_subtitle
        AstroAspectType.TRINE -> R.string.astro_aspect_trine_subtitle
        AstroAspectType.OPPOSITION -> R.string.astro_aspect_opposition_subtitle
        AstroAspectType.SEMI_SEXTILE -> R.string.astro_aspect_semi_sextile_subtitle
        AstroAspectType.SEMI_SQUARE -> R.string.astro_aspect_semi_square_subtitle
        AstroAspectType.QUINTILE -> R.string.astro_aspect_quintile_subtitle
        AstroAspectType.SESQUI_SQUARE -> R.string.astro_aspect_sesqui_square_subtitle
        AstroAspectType.BIQUINTILE -> R.string.astro_aspect_biquintile_subtitle
        AstroAspectType.QUINCUNX -> R.string.astro_aspect_quincunx_subtitle
    }

val AstroAspectType.keywordsRes: Int
    @StringRes get() = when (this) {
        AstroAspectType.CONJUNCTION -> R.string.astro_aspect_conjunction_keywords
        AstroAspectType.SEXTILE -> R.string.astro_aspect_sextile_keywords
        AstroAspectType.SQUARE -> R.string.astro_aspect_square_keywords
        AstroAspectType.TRINE -> R.string.astro_aspect_trine_keywords
        AstroAspectType.OPPOSITION -> R.string.astro_aspect_opposition_keywords
        AstroAspectType.SEMI_SEXTILE -> R.string.astro_aspect_semi_sextile_keywords
        AstroAspectType.SEMI_SQUARE -> R.string.astro_aspect_semi_square_keywords
        AstroAspectType.QUINTILE -> R.string.astro_aspect_quintile_keywords
        AstroAspectType.SESQUI_SQUARE -> R.string.astro_aspect_sesqui_square_keywords
        AstroAspectType.BIQUINTILE -> R.string.astro_aspect_biquintile_keywords
        AstroAspectType.QUINCUNX -> R.string.astro_aspect_quincunx_keywords
    }

val AstroAspectType.meaningRes: Int
    @StringRes get() = when (this) {
        AstroAspectType.CONJUNCTION -> R.string.astro_aspect_conjunction_meaning
        AstroAspectType.SEXTILE -> R.string.astro_aspect_sextile_meaning
        AstroAspectType.SQUARE -> R.string.astro_aspect_square_meaning
        AstroAspectType.TRINE -> R.string.astro_aspect_trine_meaning
        AstroAspectType.OPPOSITION -> R.string.astro_aspect_opposition_meaning
        AstroAspectType.SEMI_SEXTILE -> R.string.astro_aspect_semi_sextile_meaning
        AstroAspectType.SEMI_SQUARE -> R.string.astro_aspect_semi_square_meaning
        AstroAspectType.QUINTILE -> R.string.astro_aspect_quintile_meaning
        AstroAspectType.SESQUI_SQUARE -> R.string.astro_aspect_sesqui_square_meaning
        AstroAspectType.BIQUINTILE -> R.string.astro_aspect_biquintile_meaning
        AstroAspectType.QUINCUNX -> R.string.astro_aspect_quincunx_meaning
    }

val AstroAspectType.accentColor: Color
    get() = when (tone) {
        AspectTone.NEUTRAL -> OrakniumGold
        AspectTone.HARMONIC -> OrakniumCyan
        AspectTone.DYNAMIC -> Color(0xFFFF6B6B)
    }

val AstrologyMode.modeTitleRes: Int
    @StringRes get() = when (this) {
        AstrologyMode.NATAL_CHART -> R.string.astro_mode_natal_title
        AstrologyMode.DAILY_TRANSITS -> R.string.astro_mode_transits_title
        AstrologyMode.SYNASTRY -> R.string.astro_mode_synastry_title
        AstrologyMode.ASTRO_DICE -> R.string.astro_mode_dice_title
    }

val AstrologyMode.modeLevelRes: Int
    @StringRes get() = when (this) {
        AstrologyMode.NATAL_CHART -> R.string.astro_mode_natal_level
        AstrologyMode.DAILY_TRANSITS -> R.string.astro_mode_transits_level
        AstrologyMode.SYNASTRY -> R.string.astro_mode_synastry_level
        AstrologyMode.ASTRO_DICE -> R.string.astro_mode_dice_level
    }

val AstrologyMode.modeDescRes: Int
    @StringRes get() = when (this) {
        AstrologyMode.NATAL_CHART -> R.string.astro_mode_natal_desc
        AstrologyMode.DAILY_TRANSITS -> R.string.astro_mode_transits_desc
        AstrologyMode.SYNASTRY -> R.string.astro_mode_synastry_desc
        AstrologyMode.ASTRO_DICE -> R.string.astro_mode_dice_desc
    }

val AstrologyMode.intentionRes: Int
    @StringRes get() = when (this) {
        AstrologyMode.NATAL_CHART -> R.string.astro_intention_natal
        AstrologyMode.DAILY_TRANSITS -> R.string.astro_intention_transits
        AstrologyMode.SYNASTRY -> R.string.astro_intention_synastry
        AstrologyMode.ASTRO_DICE -> R.string.astro_intention_dice
    }

val HouseSystem.labelRes: Int
    @StringRes get() = when (this) {
        HouseSystem.PLACIDUS -> R.string.astro_house_placidus
        HouseSystem.WHOLE_SIGN -> R.string.astro_house_whole_sign
        HouseSystem.EQUAL -> R.string.astro_house_equal
        HouseSystem.PORPHYRY -> R.string.astro_house_porphyry
    }

val AstroElement.labelRes: Int
    @StringRes get() = when (this) {
        AstroElement.FIRE -> R.string.astro_element_fire
        AstroElement.EARTH -> R.string.astro_element_earth
        AstroElement.AIR -> R.string.astro_element_air
        AstroElement.WATER -> R.string.astro_element_water
    }

val AstroElement.color: Color
    get() = when (this) {
        AstroElement.FIRE -> Color(0xFFFF8F43)
        AstroElement.EARTH -> Color(0xFF4CD17B)
        AstroElement.AIR -> OrakniumCyan
        AstroElement.WATER -> Color(0xFF9E7BFF)
    }

val AstroModality.labelRes: Int
    @StringRes get() = when (this) {
        AstroModality.CARDINAL -> R.string.astro_modality_cardinal
        AstroModality.FIXED -> R.string.astro_modality_fixed
        AstroModality.MUTABLE -> R.string.astro_modality_mutable
    }

val LunarPhaseKey.labelRes: Int
    @StringRes get() = when (this) {
        LunarPhaseKey.NEW_MOON -> R.string.astro_lunar_new_moon
        LunarPhaseKey.WAXING_CRESCENT -> R.string.astro_lunar_waxing_crescent
        LunarPhaseKey.FIRST_QUARTER -> R.string.astro_lunar_first_quarter
        LunarPhaseKey.WAXING_GIBBOUS -> R.string.astro_lunar_waxing_gibbous
        LunarPhaseKey.FULL_MOON -> R.string.astro_lunar_full_moon
        LunarPhaseKey.WANING_GIBBOUS -> R.string.astro_lunar_waning_gibbous
        LunarPhaseKey.LAST_QUARTER -> R.string.astro_lunar_last_quarter
        LunarPhaseKey.WANING_CRESCENT -> R.string.astro_lunar_waning_crescent
    }

val AstroConfigurationType.labelRes: Int
    @StringRes get() = when (this) {
        AstroConfigurationType.GRAND_TRINE -> R.string.astro_config_grand_trine
        AstroConfigurationType.T_SQUARE -> R.string.astro_config_t_square
        AstroConfigurationType.STELLIUM -> R.string.astro_config_stellium
        AstroConfigurationType.YOD -> R.string.astro_config_yod
    }

fun UserProfileEntity.toAstroProfileInput(): AstroProfileInput {
    val dateParts = birthDateIso.split("-").mapNotNull { it.toIntOrNull() }
    val year = dateParts.getOrNull(0) ?: 1990
    val month = (dateParts.getOrNull(1) ?: 1).coerceIn(1, 12)
    val day = (dateParts.getOrNull(2) ?: 1).coerceIn(1, 31)

    val timeParts = birthTimeIso?.split(":")?.mapNotNull { it.toIntOrNull() }
    val hour = timeParts?.getOrNull(0)?.coerceIn(0, 23)
    val minute = timeParts?.getOrNull(1)?.coerceIn(0, 59)

    return AstroProfileInput(
        profileId = id,
        displayName = displayName,
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        latitude = latitude,
        longitude = longitude,
        timeZoneId = timeZoneId,
        cityName = cityName
    )
}

fun formatAstroLaunchLogResult(result: AstrologyChartResult): String = buildString {
    append(result.mode.id)
    append(":SUN=").append(result.synthesis.sunSign.id)
    append(",MOON=").append(result.synthesis.moonSign.id)
    result.synthesis.ascendantSign?.let { asc ->
        append(",ASC=").append(asc.id)
    }
    append(",HS=").append(result.effectiveHouseSystem.id)
    result.astroDiceOutcome?.let { dice ->
        append(",DICE=").append(dice.planet.id).append('/').append(dice.sign.id).append('/').append(dice.houseNumber)
    }
    append(",ELEM=").append(result.synthesis.dominantElement.name)
    append(",MOD=").append(result.synthesis.dominantModality.name)
    append(",HARM=").append(result.synthesis.harmonicAspectCount)
    append(",DYN=").append(result.synthesis.dynamicAspectCount)
}

data class ParsedAstroLaunchLog(
    val mode: AstrologyMode?,
    val sunSign: ZodiacSign?,
    val moonSign: ZodiacSign?,
    val ascSign: ZodiacSign?,
    val houseSystem: HouseSystem?,
    val dominantElement: AstroElement?,
    val dominantModality: AstroModality?,
    val dicePlanet: CelestialBody?,
    val diceSign: ZodiacSign?,
    val diceHouse: Int?,
    val harmonicCount: Int,
    val dynamicCount: Int
)

fun parseAstroLaunchLogResult(raw: String): ParsedAstroLaunchLog {
    val parts = raw.split(':')
    val mode = AstrologyMode.fromId(parts.getOrNull(0)?.trim().orEmpty())
    val tokens = parts.getOrNull(1)?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

    var sun: ZodiacSign? = null
    var moon: ZodiacSign? = null
    var asc: ZodiacSign? = null
    var hs: HouseSystem? = null
    var elem: AstroElement? = null
    var mod: AstroModality? = null
    var dicePlanet: CelestialBody? = null
    var diceSign: ZodiacSign? = null
    var diceHouse: Int? = null
    var harm = 0
    var dyn = 0

    tokens.forEach { t ->
        when {
            t.startsWith("SUN=") -> sun = ZodiacSign.fromId(t.removePrefix("SUN="))
            t.startsWith("MOON=") -> moon = ZodiacSign.fromId(t.removePrefix("MOON="))
            t.startsWith("ASC=") -> asc = ZodiacSign.fromId(t.removePrefix("ASC="))
            t.startsWith("HS=") -> hs = HouseSystem.fromId(t.removePrefix("HS="))
            t.startsWith("ELEM=") -> elem = runCatching { AstroElement.valueOf(t.removePrefix("ELEM=")) }.getOrNull()
            t.startsWith("MOD=") -> mod = runCatching { AstroModality.valueOf(t.removePrefix("MOD=")) }.getOrNull()
            t.startsWith("HARM=") -> harm = t.removePrefix("HARM=").toIntOrNull() ?: 0
            t.startsWith("DYN=") -> dyn = t.removePrefix("DYN=").toIntOrNull() ?: 0
            t.startsWith("DICE=") -> {
                val dp = t.removePrefix("DICE=").split('/')
                dicePlanet = dp.getOrNull(0)?.let { CelestialBody.fromId(it) }
                diceSign = dp.getOrNull(1)?.let { ZodiacSign.fromId(it) }
                diceHouse = dp.getOrNull(2)?.toIntOrNull()
            }
        }
    }

    return ParsedAstroLaunchLog(
        mode = mode,
        sunSign = sun,
        moonSign = moon,
        ascSign = asc,
        houseSystem = hs,
        dominantElement = elem,
        dominantModality = mod,
        dicePlanet = dicePlanet,
        diceSign = diceSign,
        diceHouse = diceHouse,
        harmonicCount = harm,
        dynamicCount = dyn
    )
}

data class AstroReplayPayload(
    val primaryProfile: AstroProfileInput,
    val secondaryProfile: AstroProfileInput?,
    val houseSystem: HouseSystem,
    val includeMinorAspects: Boolean,
    val includeSecondaryPoints: Boolean,
    val referenceEpochMillis: Long,
    val dicePlanet: CelestialBody? = null,
    val diceSign: ZodiacSign? = null,
    val diceHouse: Int? = null
)

object AstroReadingCodec {

    private fun sanitize(text: String): String =
        text.replace("|", " ").replace(";", " ").replace("=", " ").trim()

    fun encodeZoneMeta(
        primary: AstroProfileInput,
        secondary: AstroProfileInput?,
        houseSystem: HouseSystem,
        includeMinorAspects: Boolean,
        includeSecondaryPoints: Boolean,
        referenceEpochMillis: Long,
        result: AstrologyChartResult
    ): String {
        val parts = mutableListOf(
            "pName=${sanitize(primary.displayName)}",
            "pY=${primary.year}",
            "pM=${primary.month}",
            "pD=${primary.day}",
            "pH=${primary.hour ?: -1}",
            "pMin=${primary.minute ?: -1}",
            "pLat=${primary.latitude}",
            "pLon=${primary.longitude}",
            "pTz=${primary.timeZoneId}",
            "hs=${houseSystem.id}",
            "min=${if (includeMinorAspects) 1 else 0}",
            "sec=${if (includeSecondaryPoints) 1 else 0}",
            "ref=$referenceEpochMillis"
        )
        if (secondary != null) {
            parts += listOf(
                "sName=${sanitize(secondary.displayName)}",
                "sY=${secondary.year}",
                "sM=${secondary.month}",
                "sD=${secondary.day}",
                "sH=${secondary.hour ?: -1}",
                "sMin=${secondary.minute ?: -1}",
                "sLat=${secondary.latitude}",
                "sLon=${secondary.longitude}",
                "sTz=${secondary.timeZoneId}"
            )
        }
        result.astroDiceOutcome?.let { dice ->
            parts += listOf(
                "dP=${dice.planet.id}",
                "dS=${dice.sign.id}",
                "dH=${dice.houseNumber}"
            )
        }
        return parts.joinToString("|")
    }

    fun decodeZoneMeta(zone: String?): AstroReplayPayload? {
        if (zone.isNullOrBlank()) return null
        val map = zone.split('|').mapNotNull { entry ->
            val idx = entry.indexOf('=')
            if (idx <= 0) null else entry.substring(0, idx) to entry.substring(idx + 1)
        }.toMap()

        val pName = map["pName"] ?: return null
        val pY = map["pY"]?.toIntOrNull() ?: return null
        val pM = map["pM"]?.toIntOrNull() ?: return null
        val pD = map["pD"]?.toIntOrNull() ?: return null
        val pH = map["pH"]?.toIntOrNull()?.takeIf { it >= 0 }
        val pMin = map["pMin"]?.toIntOrNull()?.takeIf { it >= 0 }
        val pLat = map["pLat"]?.toDoubleOrNull() ?: 0.0
        val pLon = map["pLon"]?.toDoubleOrNull() ?: 0.0
        val pTz = map["pTz"] ?: "UTC"

        val primary = AstroProfileInput(
            displayName = pName,
            year = pY,
            month = pM,
            day = pD,
            hour = pH,
            minute = pMin,
            latitude = pLat,
            longitude = pLon,
            timeZoneId = pTz
        )

        val secondary = map["sName"]?.let { sName ->
            AstroProfileInput(
                displayName = sName,
                year = map["sY"]?.toIntOrNull() ?: pY,
                month = map["sM"]?.toIntOrNull() ?: pM,
                day = map["sD"]?.toIntOrNull() ?: pD,
                hour = map["sH"]?.toIntOrNull()?.takeIf { it >= 0 },
                minute = map["sMin"]?.toIntOrNull()?.takeIf { it >= 0 },
                latitude = map["sLat"]?.toDoubleOrNull() ?: pLat,
                longitude = map["sLon"]?.toDoubleOrNull() ?: pLon,
                timeZoneId = map["sTz"] ?: pTz
            )
        }

        return AstroReplayPayload(
            primaryProfile = primary,
            secondaryProfile = secondary,
            houseSystem = HouseSystem.fromId(map["hs"] ?: "PLACIDUS"),
            includeMinorAspects = map["min"] == "1",
            includeSecondaryPoints = map["sec"] != "0",
            referenceEpochMillis = map["ref"]?.toLongOrNull() ?: System.currentTimeMillis(),
            dicePlanet = map["dP"]?.let { CelestialBody.fromId(it) },
            diceSign = map["dS"]?.let { ZodiacSign.fromId(it) },
            diceHouse = map["dH"]?.toIntOrNull()
        )
    }

    fun buildPersistableReading(
        result: AstrologyChartResult,
        primary: AstroProfileInput,
        secondary: AstroProfileInput?,
        houseSystem: HouseSystem,
        includeMinorAspects: Boolean,
        includeSecondaryPoints: Boolean,
        referenceEpochMillis: Long,
        entropySnapshot: EntropySnapshot
    ): DivinationReading<ZodiacSign> {
        val zoneMeta = encodeZoneMeta(
            primary = primary,
            secondary = secondary,
            houseSystem = houseSystem,
            includeMinorAspects = includeMinorAspects,
            includeSecondaryPoints = includeSecondaryPoints,
            referenceEpochMillis = referenceEpochMillis,
            result = result
        )
        val slot = result.mode.slots.first()
        val symbol = result.astroDiceOutcome?.sign ?: result.synthesis.sunSign
        val drawn = DrawnSymbol(
            symbol = symbol,
            slot = slot,
            isReversed = false,
            drawOrder = 0,
            entropySnapshot = entropySnapshot,
            spatialZone = zoneMeta
        )
        val fluidity = when {
            result.synthesis.harmonicAspectCount > result.synthesis.dynamicAspectCount + 2 -> FluidityLevel.FLOWING
            result.synthesis.dynamicAspectCount > result.synthesis.harmonicAspectCount + 2 -> FluidityLevel.CHALLENGING
            else -> FluidityLevel.BALANCED
        }
        return DivinationReading(
            system = DivinationSystem.ASTROLOGY,
            spread = result.mode,
            allowReversals = includeMinorAspects,
            drawnSymbols = listOf(drawn),
            slotInterpretations = listOf(
                SymbolSlotInterpretation(
                    drawnSymbol = drawn,
                    orientationContextKey = result.effectiveHouseSystem.id,
                    modulatedRoleKey = result.synthesis.dominantModality.name
                )
            ),
            synthesis = ReadingSynthesis(
                archetypeTitleKey = result.synthesis.sunSign.id,
                dominantGroupKey = result.synthesis.dominantElement.name,
                fluidityLevel = fluidity,
                narrativeKey = result.synthesis.moonSign.id,
                synergyKey = result.synthesis.ascendantSign?.id,
                focusSymbolId = symbol.id,
                adviceSymbolId = result.synthesis.dominantPlanet.id
            )
        )
    }
}
