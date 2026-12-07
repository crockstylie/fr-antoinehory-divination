package fr.antoinehory.divination.domain.divination.lithomancy

import fr.antoinehory.divination.domain.divination.model.OracleSymbol

/**
 * Grouping of lithomancy stones:
 * - [PLANETARY]: 7 classic planetary stones (Doreen Valiente)
 * - [THEMATIC]: 6 classic thematic stones (Doreen Valiente)
 * - [EXTENDED]: 5 contemporary crystal stones (18-stone extended set)
 */
enum class LithomancyGroup {
    PLANETARY,
    THEMATIC,
    EXTENDED
}

/**
 * Elemental classification mapped onto the four classical elements for radar/dominant analysis.
 */
enum class LithomancyElement {
    FIRE,
    EARTH,
    AIR,
    WATER
}

/**
 * Color family symbolic grouping (Red/Orange, Green/Rose, Blue/Violet, Black/Brown/Gold).
 */
enum class LithomancyColorFamily {
    RED_ORANGE,
    GREEN_ROSE,
    BLUE_VIOLET,
    BLACK_BROWN_GOLD
}

/**
 * Selectable lithomancy stone set size (13 classic Doreen Valiente or 18 extended crystals).
 */
enum class LithomancyStoneSet(val stoneCount: Int) {
    CLASSIC_13(13),
    EXTENDED_18(18)
}

/**
 * Complete catalog of the 18 Lithomancy stones (13 traditional Doreen Valiente + 5 contemporary).
 * Pure Kotlin (zero `android.*` imports).
 */
enum class LithomancyStone(
    override val order: Int,
    val group: LithomancyGroup,
    val primaryElement: LithomancyElement,
    val secondaryElement: LithomancyElement?,
    val colorFamily: LithomancyColorFamily,
    val primaryHexArgb: Long,
    val secondaryHexArgb: Long,
    val specularHexArgb: Long,
    val polygonSeed: Int
) : OracleSymbol {
    // 7 Planetary Stones
    SUN_TIGER_EYE(
        order = 1,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.FIRE,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.RED_ORANGE,
        primaryHexArgb = 0xFFD99532L,
        secondaryHexArgb = 0xFF6B4112L,
        specularHexArgb = 0xFFFFDF8EL,
        polygonSeed = 101
    ),
    MOON_WHITE_QUARTZ(
        order = 2,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.WATER,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFFE6E4EFL,
        secondaryHexArgb = 0xFF9EA6BDL,
        specularHexArgb = 0xFFFFFFFFL,
        polygonSeed = 202
    ),
    MERCURY_AGATE(
        order = 3,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF7B9AB5L,
        secondaryHexArgb = 0xFF44596EL,
        specularHexArgb = 0xFFCFE6F7L,
        polygonSeed = 303
    ),
    VENUS_AVENTURINE(
        order = 4,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.EARTH,
        secondaryElement = LithomancyElement.WATER,
        colorFamily = LithomancyColorFamily.GREEN_ROSE,
        primaryHexArgb = 0xFF4AA878L,
        secondaryHexArgb = 0xFF215B41L,
        specularHexArgb = 0xFFA6ECC2L,
        polygonSeed = 404
    ),
    MARS_RED_JASPER(
        order = 5,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.FIRE,
        secondaryElement = LithomancyElement.EARTH,
        colorFamily = LithomancyColorFamily.RED_ORANGE,
        primaryHexArgb = 0xFFBF4438L,
        secondaryHexArgb = 0xFF691E19L,
        specularHexArgb = 0xFFF28B7EL,
        polygonSeed = 505
    ),
    JUPITER_AMETHYST(
        order = 6,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = LithomancyElement.WATER,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF9560CBL,
        secondaryHexArgb = 0xFF472770L,
        specularHexArgb = 0xFFDFB8FFL,
        polygonSeed = 606
    ),
    SATURN_OBSIDIAN(
        order = 7,
        group = LithomancyGroup.PLANETARY,
        primaryElement = LithomancyElement.EARTH,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLACK_BROWN_GOLD,
        primaryHexArgb = 0xFF2E3342L,
        secondaryHexArgb = 0xFF12141CL,
        specularHexArgb = 0xFF8390B0L,
        polygonSeed = 707
    ),

    // 6 Thematic Stones
    LIFE_CARNELIAN(
        order = 8,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.FIRE,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.RED_ORANGE,
        primaryHexArgb = 0xFFE56E33L,
        secondaryHexArgb = 0xFF873011L,
        specularHexArgb = 0xFFFFB482L,
        polygonSeed = 808
    ),
    HOME_MOSS_AGATE(
        order = 9,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.EARTH,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.GREEN_ROSE,
        primaryHexArgb = 0xFF3E836EL,
        secondaryHexArgb = 0xFF1E443AL,
        specularHexArgb = 0xFF90D4BBL,
        polygonSeed = 909
    ),
    LOVE_ROSE_QUARTZ(
        order = 10,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.WATER,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.GREEN_ROSE,
        primaryHexArgb = 0xFFE88CAAL,
        secondaryHexArgb = 0xFF8F4562L,
        specularHexArgb = 0xFFFFD0E0L,
        polygonSeed = 1010
    ),
    NEWS_UNAKITE(
        order = 11,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = LithomancyElement.EARTH,
        colorFamily = LithomancyColorFamily.GREEN_ROSE,
        primaryHexArgb = 0xFF7B9E6BL,
        secondaryHexArgb = 0xFFA66658L,
        specularHexArgb = 0xFFCEE0B2L,
        polygonSeed = 1111
    ),
    LUCK_CITRINE(
        order = 12,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.FIRE,
        secondaryElement = LithomancyElement.EARTH,
        colorFamily = LithomancyColorFamily.BLACK_BROWN_GOLD,
        primaryHexArgb = 0xFFE7BE4FL,
        secondaryHexArgb = 0xFF8C6B1FL,
        specularHexArgb = 0xFFFFF0A8L,
        polygonSeed = 1212
    ),
    MAGIC_LABRADORITE(
        order = 13,
        group = LithomancyGroup.THEMATIC,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = LithomancyElement.WATER,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF498FA6L,
        secondaryHexArgb = 0xFF283A52L,
        specularHexArgb = 0xFF7BF2E5L,
        polygonSeed = 1313
    ),

    // 5 Contemporary Extended Stones
    TOURMALINE_BLACK(
        order = 14,
        group = LithomancyGroup.EXTENDED,
        primaryElement = LithomancyElement.EARTH,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLACK_BROWN_GOLD,
        primaryHexArgb = 0xFF393E4CL,
        secondaryHexArgb = 0xFF171A22L,
        specularHexArgb = 0xFF8D98B2L,
        polygonSeed = 1414
    ),
    LAPIS_LAZULI(
        order = 15,
        group = LithomancyGroup.EXTENDED,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF3160B8L,
        secondaryHexArgb = 0xFF192E63L,
        specularHexArgb = 0xFFEAC86AL,
        polygonSeed = 1515
    ),
    SELENITE(
        order = 16,
        group = LithomancyGroup.EXTENDED,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = LithomancyElement.WATER,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFFF0F4FAL,
        secondaryHexArgb = 0xFFB8C6DBL,
        specularHexArgb = 0xFFFFFFFFL,
        polygonSeed = 1616
    ),
    TURQUOISE(
        order = 17,
        group = LithomancyGroup.EXTENDED,
        primaryElement = LithomancyElement.WATER,
        secondaryElement = LithomancyElement.AIR,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF33B9BBL,
        secondaryHexArgb = 0xFF1B5F6AL,
        specularHexArgb = 0xFFA2FAFAL,
        polygonSeed = 1717
    ),
    FLUORITE(
        order = 18,
        group = LithomancyGroup.EXTENDED,
        primaryElement = LithomancyElement.AIR,
        secondaryElement = null,
        colorFamily = LithomancyColorFamily.BLUE_VIOLET,
        primaryHexArgb = 0xFF7D6AD4L,
        secondaryHexArgb = 0xFF33737CL,
        specularHexArgb = 0xFFC5B8FFL,
        polygonSeed = 1818
    );

    override val id: String get() = name
    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = group.name

    /**
     * Elemental contributions normalized to sum to 1.0f (`1.0` single, or `0.6 / 0.4` compound).
     */
    fun elementWeights(): Map<LithomancyElement, Float> =
        if (secondaryElement == null) {
            mapOf(primaryElement to 1.0f)
        } else {
            mapOf(primaryElement to 0.6f, secondaryElement to 0.4f)
        }

    companion object {
        val CLASSIC_STONES: List<LithomancyStone> = entries.filter { it.group != LithomancyGroup.EXTENDED }
        val ALL_STONES: List<LithomancyStone> = entries

        fun stonesForSet(set: LithomancyStoneSet): List<LithomancyStone> = when (set) {
            LithomancyStoneSet.CLASSIC_13 -> CLASSIC_STONES
            LithomancyStoneSet.EXTENDED_18 -> ALL_STONES
        }

        fun fromId(id: String): LithomancyStone? = entries.firstOrNull { it.name == id }
    }
}
