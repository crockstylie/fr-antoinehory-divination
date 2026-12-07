package fr.antoinehory.divination.domain.divination.astrology

import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.model.OracleSymbol
import fr.antoinehory.divination.domain.divination.model.SlotCategory
import fr.antoinehory.divination.domain.divination.model.SpreadDefinition
import fr.antoinehory.divination.domain.divination.model.SpreadLayoutType
import fr.antoinehory.divination.domain.divination.model.SpreadSlot

/**
 * Pure Kotlin domain models for Western Tropical Astrology (Lot D5).
 * Zero `android.*` imports.
 */
enum class AstroElement {
    FIRE,
    EARTH,
    AIR,
    WATER
}

enum class AstroModality {
    CARDINAL,
    FIXED,
    MUTABLE
}

enum class AstroBodyCategory {
    LUMINARY,
    PERSONAL,
    SOCIAL,
    TRANSPERSONAL,
    NODE_POINT,
    ANGLE
}

enum class CelestialBody(
    override val id: String,
    override val order: Int,
    val glyph: String,
    val bodyCategory: AstroBodyCategory,
    val weight: Float,
    val canRetrograde: Boolean,
    val isMainPlanet: Boolean
) : OracleSymbol {
    SUN("SUN", 1, "☉", AstroBodyCategory.LUMINARY, 3.0f, false, true),
    MOON("MOON", 2, "☽", AstroBodyCategory.LUMINARY, 3.0f, false, true),
    MERCURY("MERCURY", 3, "☿", AstroBodyCategory.PERSONAL, 2.0f, true, true),
    VENUS("VENUS", 4, "♀", AstroBodyCategory.PERSONAL, 2.0f, true, true),
    MARS("MARS", 5, "♂", AstroBodyCategory.PERSONAL, 2.0f, true, true),
    JUPITER("JUPITER", 6, "♃", AstroBodyCategory.SOCIAL, 1.5f, true, true),
    SATURN("SATURN", 7, "♄", AstroBodyCategory.SOCIAL, 1.5f, true, true),
    URANUS("URANUS", 8, "♅", AstroBodyCategory.TRANSPERSONAL, 1.0f, true, true),
    NEPTUNE("NEPTUNE", 9, "♆", AstroBodyCategory.TRANSPERSONAL, 1.0f, true, true),
    PLUTO("PLUTO", 10, "♇", AstroBodyCategory.TRANSPERSONAL, 1.0f, true, true),
    NORTH_NODE("NORTH_NODE", 11, "☊", AstroBodyCategory.NODE_POINT, 0.5f, true, false),
    SOUTH_NODE("SOUTH_NODE", 12, "☋", AstroBodyCategory.NODE_POINT, 0.5f, true, false),
    CHIRON("CHIRON", 13, "⚷", AstroBodyCategory.NODE_POINT, 0.5f, true, false),
    LILITH("LILITH", 14, "⚸", AstroBodyCategory.NODE_POINT, 0.5f, false, false),
    ASC("ASC", 15, "AC", AstroBodyCategory.ANGLE, 3.0f, false, false),
    MC("MC", 16, "MC", AstroBodyCategory.ANGLE, 1.5f, false, false);

    override val canBeReversed: Boolean get() = canRetrograde
    override val groupKey: String get() = bodyCategory.name

    companion object {
        val CHART_BODIES: List<CelestialBody> = listOf(
            SUN, MOON, MERCURY, VENUS, MARS, JUPITER, SATURN, URANUS, NEPTUNE, PLUTO,
            NORTH_NODE, SOUTH_NODE, CHIRON, LILITH
        )

        val DICE_BODIES: List<CelestialBody> = listOf(
            SUN, MOON, MERCURY, VENUS, MARS, JUPITER, SATURN, URANUS, NEPTUNE, PLUTO,
            NORTH_NODE, CHIRON
        )

        fun fromId(id: String): CelestialBody? = entries.firstOrNull { it.id == id }
    }
}

enum class ZodiacSign(
    val index: Int,
    override val id: String,
    val glyph: String,
    val element: AstroElement,
    val modality: AstroModality,
    val traditionalRuler: CelestialBody,
    val modernRuler: CelestialBody
) : OracleSymbol {
    ARIES(0, "ARIES", "♈", AstroElement.FIRE, AstroModality.CARDINAL, CelestialBody.MARS, CelestialBody.MARS),
    TAURUS(1, "TAURUS", "♉", AstroElement.EARTH, AstroModality.FIXED, CelestialBody.VENUS, CelestialBody.VENUS),
    GEMINI(2, "GEMINI", "♊", AstroElement.AIR, AstroModality.MUTABLE, CelestialBody.MERCURY, CelestialBody.MERCURY),
    CANCER(3, "CANCER", "♋", AstroElement.WATER, AstroModality.CARDINAL, CelestialBody.MOON, CelestialBody.MOON),
    LEO(4, "LEO", "♌", AstroElement.FIRE, AstroModality.FIXED, CelestialBody.SUN, CelestialBody.SUN),
    VIRGO(5, "VIRGO", "♍", AstroElement.EARTH, AstroModality.MUTABLE, CelestialBody.MERCURY, CelestialBody.MERCURY),
    LIBRA(6, "LIBRA", "♎", AstroElement.AIR, AstroModality.CARDINAL, CelestialBody.VENUS, CelestialBody.VENUS),
    SCORPIO(7, "SCORPIO", "♏", AstroElement.WATER, AstroModality.FIXED, CelestialBody.MARS, CelestialBody.PLUTO),
    SAGITTARIUS(8, "SAGITTARIUS", "♐", AstroElement.FIRE, AstroModality.MUTABLE, CelestialBody.JUPITER, CelestialBody.JUPITER),
    CAPRICORN(9, "CAPRICORN", "♑", AstroElement.EARTH, AstroModality.CARDINAL, CelestialBody.SATURN, CelestialBody.SATURN),
    AQUARIUS(10, "AQUARIUS", "♒", AstroElement.AIR, AstroModality.FIXED, CelestialBody.SATURN, CelestialBody.URANUS),
    PISCES(11, "PISCES", "♓", AstroElement.WATER, AstroModality.MUTABLE, CelestialBody.JUPITER, CelestialBody.NEPTUNE);

    override val order: Int get() = index + 1
    override val canBeReversed: Boolean get() = false
    override val groupKey: String get() = element.name
    val startDegree: Double get() = index * 30.0

    companion object {
        fun fromLongitude(longitudeDeg: Double): ZodiacSign {
            val normalized = ((longitudeDeg % 360.0) + 360.0) % 360.0
            val idx = (normalized / 30.0).toInt().coerceIn(0, 11)
            return entries[idx]
        }

        fun fromId(id: String): ZodiacSign? = entries.firstOrNull { it.id == id }
    }
}

enum class HouseSystem(val id: String) {
    PLACIDUS("PLACIDUS"),
    WHOLE_SIGN("WHOLE_SIGN"),
    EQUAL("EQUAL"),
    PORPHYRY("PORPHYRY");

    companion object {
        fun fromId(id: String): HouseSystem = entries.firstOrNull { it.id == id } ?: PLACIDUS
    }
}

enum class AspectTone {
    NEUTRAL,
    HARMONIC,
    DYNAMIC
}

enum class AstroAspectType(
    val id: String,
    val glyph: String,
    val angleDeg: Double,
    val defaultOrbDeg: Double,
    val transitOrbDeg: Double,
    val isMajor: Boolean,
    val tone: AspectTone
) {
    CONJUNCTION("CONJUNCTION", "☌", 0.0, 8.0, 3.0, true, AspectTone.NEUTRAL),
    SEXTILE("SEXTILE", "⚹", 60.0, 5.0, 2.0, true, AspectTone.HARMONIC),
    SQUARE("SQUARE", "□", 90.0, 7.0, 2.5, true, AspectTone.DYNAMIC),
    TRINE("TRINE", "△", 120.0, 7.0, 2.5, true, AspectTone.HARMONIC),
    OPPOSITION("OPPOSITION", "☍", 180.0, 8.0, 3.0, true, AspectTone.DYNAMIC),
    SEMI_SEXTILE("SEMI_SEXTILE", "⚺", 30.0, 2.0, 1.0, false, AspectTone.HARMONIC),
    SEMI_SQUARE("SEMI_SQUARE", "∠", 45.0, 2.0, 1.0, false, AspectTone.DYNAMIC),
    QUINTILE("QUINTILE", "Q", 72.0, 2.0, 1.0, false, AspectTone.HARMONIC),
    SESQUI_SQUARE("SESQUI_SQUARE", "⚼", 135.0, 2.0, 1.0, false, AspectTone.DYNAMIC),
    BIQUINTILE("BIQUINTILE", "bQ", 144.0, 2.0, 1.0, false, AspectTone.HARMONIC),
    QUINCUNX("QUINCUNX", "⚻", 150.0, 3.0, 1.5, false, AspectTone.DYNAMIC);

    companion object {
        fun fromId(id: String): AstroAspectType? = entries.firstOrNull { it.id == id }
    }
}

enum class AstrologyMode(
    override val id: String,
    override val symbolCount: Int,
    override val layoutType: SpreadLayoutType,
    override val titleResKey: String,
    override val levelResKey: String,
    override val descriptionResKey: String,
    override val intentionPromptResKey: String
) : SpreadDefinition {
    NATAL_CHART(
        id = "NATAL_CHART",
        symbolCount = 1,
        layoutType = SpreadLayoutType.ASTRO_WHEEL_12,
        titleResKey = "astro_mode_natal_title",
        levelResKey = "astro_mode_natal_level",
        descriptionResKey = "astro_mode_natal_desc",
        intentionPromptResKey = "astro_intention_natal"
    ),
    DAILY_TRANSITS(
        id = "DAILY_TRANSITS",
        symbolCount = 2,
        layoutType = SpreadLayoutType.ASTRO_WHEEL_12,
        titleResKey = "astro_mode_transits_title",
        levelResKey = "astro_mode_transits_level",
        descriptionResKey = "astro_mode_transits_desc",
        intentionPromptResKey = "astro_intention_transits"
    ),
    SYNASTRY(
        id = "SYNASTRY",
        symbolCount = 2,
        layoutType = SpreadLayoutType.ASTRO_WHEEL_12,
        titleResKey = "astro_mode_synastry_title",
        levelResKey = "astro_mode_synastry_level",
        descriptionResKey = "astro_mode_synastry_desc",
        intentionPromptResKey = "astro_intention_synastry"
    ),
    ASTRO_DICE(
        id = "ASTRO_DICE",
        symbolCount = 3,
        layoutType = SpreadLayoutType.LINE_3,
        titleResKey = "astro_mode_dice_title",
        levelResKey = "astro_mode_dice_level",
        descriptionResKey = "astro_mode_dice_desc",
        intentionPromptResKey = "astro_intention_dice"
    );

    override val system: DivinationSystem get() = DivinationSystem.ASTROLOGY
    override val slots: List<SpreadSlot> = listOf(
        SpreadSlot(
            index = 0,
            role = SlotCategory.CONTEXT_OR_PRESENT,
            titleResKey = titleResKey,
            descriptionResKey = descriptionResKey
        )
    )

    companion object {
        fun fromId(id: String): AstrologyMode? = entries.firstOrNull { it.id == id }
    }
}

data class AstroProfileInput(
    val profileId: Long = 0L,
    val displayName: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int?,
    val minute: Int?,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val cityName: String = ""
) {
    val hasBirthTime: Boolean get() = hour != null && minute != null
}

data class PlanetPosition(
    val body: CelestialBody,
    val longitudeDeg: Double,
    val sign: ZodiacSign,
    val degreeInSign: Double,
    val degreeInt: Int,
    val minuteInt: Int,
    val houseNumber: Int?,
    val isRetrograde: Boolean,
    val speedDegPerDay: Double
)

data class HouseCusp(
    val houseNumber: Int,
    val longitudeDeg: Double,
    val sign: ZodiacSign,
    val degreeInSign: Double
)

data class AstroAspect(
    val body1: CelestialBody,
    val body2: CelestialBody,
    val aspectType: AstroAspectType,
    val orbDeg: Double,
    val isApplying: Boolean,
    val isExact: Boolean = orbDeg < 1.5,
    val isTransitToNatal: Boolean = false,
    val isSynastry: Boolean = false
)

enum class AstroConfigurationType {
    GRAND_TRINE,
    T_SQUARE,
    STELLIUM,
    YOD
}

data class DetectedAstroConfiguration(
    val type: AstroConfigurationType,
    val bodies: List<CelestialBody>,
    val detailTextKey: String
)

enum class LunarPhaseKey {
    NEW_MOON,
    WAXING_CRESCENT,
    FIRST_QUARTER,
    WAXING_GIBBOUS,
    FULL_MOON,
    WANING_GIBBOUS,
    LAST_QUARTER,
    WANING_CRESCENT
}

data class LunarPhaseInfo(
    val phaseAngleDeg: Double,
    val phaseKey: LunarPhaseKey,
    val illuminationPercent: Int,
    val moonSign: ZodiacSign
)

data class AstroDiceOutcome(
    val planet: CelestialBody,
    val sign: ZodiacSign,
    val houseNumber: Int,
    val seedHex: String
)

data class AstrologySynthesis(
    val elementPercentages: Map<AstroElement, Float>,
    val modalityPercentages: Map<AstroModality, Float>,
    val dominantElement: AstroElement,
    val dominantModality: AstroModality,
    val excessElements: List<AstroElement>,
    val lackingElements: List<AstroElement>,
    val sunSign: ZodiacSign,
    val moonSign: ZodiacSign,
    val ascendantSign: ZodiacSign?,
    val ascendantRuler: CelestialBody?,
    val ascendantRulerPosition: PlanetPosition?,
    val dominantPlanet: CelestialBody,
    val configurations: List<DetectedAstroConfiguration>,
    val hemisphereNorthPercent: Float?,
    val hemisphereEastPercent: Float?,
    val harmonicAspectCount: Int,
    val dynamicAspectCount: Int,
    val neutralAspectCount: Int,
    val lunarPhase: LunarPhaseInfo,
    val synastryHarmonyPercent: Int? = null
)

data class AstrologyChartResult(
    val mode: AstrologyMode,
    val primaryProfileName: String,
    val secondaryProfileName: String? = null,
    val natalPositions: List<PlanetPosition>,
    val secondaryPositions: List<PlanetPosition> = emptyList(),
    val houses: List<HouseCusp>,
    val requestedHouseSystem: HouseSystem,
    val effectiveHouseSystem: HouseSystem,
    val polarFallbackApplied: Boolean,
    val housesAvailable: Boolean,
    val ascendantDeg: Double?,
    val mcDeg: Double?,
    val aspects: List<AstroAspect>,
    val synthesis: AstrologySynthesis,
    val astroDiceOutcome: AstroDiceOutcome? = null,
    val seedHex: String? = null
)
