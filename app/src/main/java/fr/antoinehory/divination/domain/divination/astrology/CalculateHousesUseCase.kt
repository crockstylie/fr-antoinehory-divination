package fr.antoinehory.divination.domain.divination.astrology

import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class HouseCalculationResult(
    val cusps: List<HouseCusp>,
    val ascendantDeg: Double?,
    val mcDeg: Double?,
    val requestedSystem: HouseSystem,
    val effectiveSystem: HouseSystem,
    val polarFallbackApplied: Boolean,
    val housesAvailable: Boolean
)

/**
 * Pure Kotlin astrological house domification engine (Placidus with Polar Porphyry fallback,
 * Whole Sign, Equal, and Porphyry). Zero `android.*` imports.
 */
class CalculateHousesUseCase @Inject constructor() {

    operator fun invoke(
        jdUtc: Double,
        jdTT: Double,
        latitudeDeg: Double,
        longitudeDeg: Double,
        hasBirthTime: Boolean,
        requestedSystem: HouseSystem
    ): HouseCalculationResult {
        if (!hasBirthTime) {
            return HouseCalculationResult(
                cusps = emptyList(),
                ascendantDeg = null,
                mcDeg = null,
                requestedSystem = requestedSystem,
                effectiveSystem = requestedSystem,
                polarFallbackApplied = false,
                housesAvailable = false
            )
        }

        val ramcDeg = AstroEphemerisEngine.localSiderealTimeDeg(jdUtc, jdTT, longitudeDeg)
        val (_, trueEpsDeg) = AstroEphemerisEngine.nutationAndObliquityDeg(jdTT)

        val ramcRad = ramcDeg * DEG_TO_RAD
        val epsRad = trueEpsDeg * DEG_TO_RAD
        val safeLat = latitudeDeg.coerceIn(-89.5, 89.5)
        val latRad = safeLat * DEG_TO_RAD

        val mcDeg = AstroEphemerisEngine.normalizeDeg(
            atan2(sin(ramcRad), cos(ramcRad) * cos(epsRad)) * RAD_TO_DEG
        )

        val ascY = cos(ramcRad)
        val ascX = -(sin(ramcRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        val ascDeg = AstroEphemerisEngine.normalizeDeg(atan2(ascY, ascX) * RAD_TO_DEG)

        val isPolar = abs(latitudeDeg) >= POLAR_CIRCLE_LAT_DEG
        val polarFallback = requestedSystem == HouseSystem.PLACIDUS && isPolar
        val effectiveSystem = if (polarFallback) HouseSystem.PORPHYRY else requestedSystem

        val cuspLongitudes: List<Double> = when (effectiveSystem) {
            HouseSystem.WHOLE_SIGN -> buildWholeSignCusps(ascDeg)
            HouseSystem.EQUAL -> buildEqualCusps(ascDeg)
            HouseSystem.PORPHYRY -> buildPorphyryCusps(ascDeg, mcDeg)
            HouseSystem.PLACIDUS -> buildPlacidusCusps(ramcDeg, epsRad, latRad, ascDeg, mcDeg)
        }

        val cusps = cuspLongitudes.mapIndexed { index, lon ->
            val normalized = AstroEphemerisEngine.normalizeDeg(lon)
            HouseCusp(
                houseNumber = index + 1,
                longitudeDeg = normalized,
                sign = ZodiacSign.fromLongitude(normalized),
                degreeInSign = normalized % 30.0
            )
        }

        return HouseCalculationResult(
            cusps = cusps,
            ascendantDeg = ascDeg,
            mcDeg = mcDeg,
            requestedSystem = requestedSystem,
            effectiveSystem = effectiveSystem,
            polarFallbackApplied = polarFallback,
            housesAvailable = true
        )
    }

    /** Assigns an ecliptic longitude (`0..360°`) to house `1..12` given the ordered [cusps]. */
    fun findHouseForLongitude(longitudeDeg: Double, cusps: List<HouseCusp>): Int? {
        if (cusps.size != 12) return null
        val lon = AstroEphemerisEngine.normalizeDeg(longitudeDeg)
        for (i in 0 until 12) {
            val start = cusps[i].longitudeDeg
            val end = cusps[(i + 1) % 12].longitudeDeg
            val inHouse = if (start <= end) {
                lon >= start && lon < end
            } else {
                lon >= start || lon < end
            }
            if (inHouse) return i + 1
        }
        return 1
    }

    private fun buildWholeSignCusps(ascDeg: Double): List<Double> {
        val ascSignStart = ZodiacSign.fromLongitude(ascDeg).startDegree
        return (0 until 12).map { i -> AstroEphemerisEngine.normalizeDeg(ascSignStart + i * 30.0) }
    }

    private fun buildEqualCusps(ascDeg: Double): List<Double> {
        return (0 until 12).map { i -> AstroEphemerisEngine.normalizeDeg(ascDeg + i * 30.0) }
    }

    private fun buildPorphyryCusps(ascDeg: Double, mcDeg: Double): List<Double> {
        val icDeg = AstroEphemerisEngine.normalizeDeg(mcDeg + 180.0)
        val dscDeg = AstroEphemerisEngine.normalizeDeg(ascDeg + 180.0)

        val arcAscToIc = AstroEphemerisEngine.normalizeDeg(icDeg - ascDeg)
        val arcMcToAsc = AstroEphemerisEngine.normalizeDeg(ascDeg - mcDeg)

        val c1 = ascDeg
        val c2 = AstroEphemerisEngine.normalizeDeg(ascDeg + arcAscToIc / 3.0)
        val c3 = AstroEphemerisEngine.normalizeDeg(ascDeg + 2.0 * arcAscToIc / 3.0)
        val c4 = icDeg
        val c5 = AstroEphemerisEngine.normalizeDeg(mcDeg + arcMcToAsc / 3.0 + 180.0)
        val c6 = AstroEphemerisEngine.normalizeDeg(mcDeg + 2.0 * arcMcToAsc / 3.0 + 180.0)
        val c7 = dscDeg
        val c8 = AstroEphemerisEngine.normalizeDeg(c2 + 180.0)
        val c9 = AstroEphemerisEngine.normalizeDeg(c3 + 180.0)
        val c10 = mcDeg
        val c11 = AstroEphemerisEngine.normalizeDeg(mcDeg + arcMcToAsc / 3.0)
        val c12 = AstroEphemerisEngine.normalizeDeg(mcDeg + 2.0 * arcMcToAsc / 3.0)

        return listOf(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10, c11, c12)
    }

    private fun buildPlacidusCusps(
        ramcDeg: Double,
        epsRad: Double,
        latRad: Double,
        ascDeg: Double,
        mcDeg: Double
    ): List<Double> {
        val c1 = ascDeg
        val c10 = mcDeg
        val c4 = AstroEphemerisEngine.normalizeDeg(mcDeg + 180.0)
        val c7 = AstroEphemerisEngine.normalizeDeg(ascDeg + 180.0)

        val c11 = solvePlacidusCusp(ramcDeg, epsRad, latRad, factor = 1.0 / 3.0)
        val c12 = solvePlacidusCusp(ramcDeg, epsRad, latRad, factor = 2.0 / 3.0)
        val c9 = solvePlacidusCusp(ramcDeg, epsRad, latRad, factor = -1.0 / 3.0)
        val c8 = solvePlacidusCusp(ramcDeg, epsRad, latRad, factor = -2.0 / 3.0)

        val c2 = AstroEphemerisEngine.normalizeDeg(c8 + 180.0)
        val c3 = AstroEphemerisEngine.normalizeDeg(c9 + 180.0)
        val c5 = AstroEphemerisEngine.normalizeDeg(c11 + 180.0)
        val c6 = AstroEphemerisEngine.normalizeDeg(c12 + 180.0)

        return listOf(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10, c11, c12)
    }

    private fun solvePlacidusCusp(
        ramcDeg: Double,
        epsRad: Double,
        latRad: Double,
        factor: Double
    ): Double {
        var raDeg = AstroEphemerisEngine.normalizeDeg(ramcDeg + factor * 90.0)
        val tanLat = tan(latRad)
        val tanEps = tan(epsRad)

        repeat(25) {
            val sinRa = sin(raDeg * DEG_TO_RAD)
            val tanDecl = tanEps * sinRa
            val adArg = (tanLat * tanDecl).coerceIn(-0.999999, 0.999999)
            val adDeg = asin(adArg) * RAD_TO_DEG
            val nextRa = AstroEphemerisEngine.normalizeDeg(ramcDeg + factor * (90.0 + adDeg))
            val diff = abs(AstroEphemerisEngine.signedAngleDiff(nextRa, raDeg))
            raDeg = nextRa
            if (diff < 1e-6) return@repeat
        }

        val raRad = raDeg * DEG_TO_RAD
        return AstroEphemerisEngine.normalizeDeg(
            atan2(sin(raRad), cos(raRad) * cos(epsRad)) * RAD_TO_DEG
        )
    }

    companion object {
        private const val DEG_TO_RAD = PI / 180.0
        private const val RAD_TO_DEG = 180.0 / PI
        const val POLAR_CIRCLE_LAT_DEG = 66.5
    }
}
