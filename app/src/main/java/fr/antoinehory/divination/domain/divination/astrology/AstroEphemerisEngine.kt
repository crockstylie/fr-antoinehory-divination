package fr.antoinehory.divination.domain.divination.astrology

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin offline astronomical ephemeris engine based on Jean Meeus (*Astronomical Algorithms*)
 * and JPL Standish (3000 BC – 3000 AD) planetary elements with outer-planet perturbation terms.
 *
 * Computes apparent tropical geocentric longitudes (`0..360°`), daily angular speed, retrograde
 * status, Moon phase, True Lunar Node, Mean Black Moon Lilith, Chiron, Nutation, True Obliquity,
 * and Local Sidereal Time (`RAMC`) without network access or GPL dependencies.
 */
object AstroEphemerisEngine {

    private const val J2000_JD = 2451545.0
    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI
    private const val LIGHT_TIME_DAYS_PER_AU = 0.0057755183

    fun normalizeDeg(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0.0) m + 360.0 else m
    }

    /** Signed shortest angular difference in `[-180, +180]`. */
    fun signedAngleDiff(aDeg: Double, bDeg: Double): Double {
        var diff = normalizeDeg(aDeg - bDeg)
        if (diff > 180.0) diff -= 360.0
        return diff
    }

    /** Unsigned angular separation in `[0, 180]`. */
    fun angularDistance(aDeg: Double, bDeg: Double): Double = abs(signedAngleDiff(aDeg, bDeg))

    /**
     * Converts a local calendar date/time in an IANA [timeZoneId] to UTC Julian Day (`JD_UT`).
     * If [hour] or [minute] is null (unknown birth time), uses 12:00 UT directly as standard.
     */
    fun toJulianDayUtc(
        year: Int,
        month: Int,
        day: Int,
        hour: Int?,
        minute: Int?,
        timeZoneId: String
    ): Double {
        if (hour == null || minute == null) {
            return gregorianToJulianDay(year, month, day, 12, 0, 0.0)
        }
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneOffset.UTC)
        val local = LocalDateTime.of(year, month, day, hour.coerceIn(0, 23), minute.coerceIn(0, 59), 0)
        val utc = local.atZone(zone).withZoneSameInstant(ZoneOffset.UTC)
        return gregorianToJulianDay(
            utc.year,
            utc.monthValue,
            utc.dayOfMonth,
            utc.hour,
            utc.minute,
            utc.second.toDouble()
        )
    }

    fun instantToJulianDayUtc(epochMillis: Long): Double {
        val utc = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)
        return gregorianToJulianDay(
            utc.year,
            utc.monthValue,
            utc.dayOfMonth,
            utc.hour,
            utc.minute,
            utc.second + utc.nano / 1_000_000_000.0
        )
    }

    /** Meeus Chapter 7: Julian Day for Gregorian calendar. */
    fun gregorianToJulianDay(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 0,
        minute: Int = 0,
        second: Double = 0.0
    ): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val dayFraction = (hour + minute / 60.0 + second / 3600.0) / 24.0
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + dayFraction + b - 1524.5
    }

    /** Espenak & Meeus polynomial approximation for Delta-T (`TT - UT` in seconds). */
    fun deltaTSeconds(jdUtc: Double): Double {
        val year = 2000.0 + (jdUtc - J2000_JD) / 365.25
        return when {
            year < 1900.0 -> {
                val t = (year - 1860.0) / 100.0
                7.62 + 57.37 * t - 251.75 * t * t + 168.068 * t * t * t
            }
            year < 1950.0 -> {
                val t = year - 1900.0
                -2.79 + 1.494119 * t - 0.0598939 * t * t + 0.0061966 * t * t * t - 0.000197 * t * t * t * t
            }
            year < 2005.0 -> {
                val t = year - 2000.0
                63.86 + 0.3345 * t - 0.060374 * t * t + 0.0017275 * t * t * t + 0.000651814 * t * t * t * t
            }
            year < 2050.0 -> {
                val t = year - 2000.0
                62.92 + 0.32217 * t + 0.005589 * t * t
            }
            else -> {
                val t = (year - 1820.0) / 100.0
                -20.0 + 32.0 * t * t - 0.5628 * (2150.0 - year)
            }
        }
    }

    fun julianDayTT(jdUtc: Double): Double = jdUtc + deltaTSeconds(jdUtc) / 86400.0

    /** Nutation in longitude (deltaPsi) and obliquity (deltaEps) in degrees (Meeus Ch. 22). */
    fun nutationAndObliquityDeg(jdTT: Double): Pair<Double, Double> {
        val t = (jdTT - J2000_JD) / 36525.0
        val t2 = t * t
        val t3 = t2 * t

        val d = (297.85036 + 445267.111480 * t - 0.0019142 * t2 + t3 / 189474.0) * DEG_TO_RAD
        val m = (357.52772 + 35999.050340 * t - 0.0001603 * t2 - t3 / 300000.0) * DEG_TO_RAD
        val mp = (134.96298 + 477198.867398 * t + 0.0086972 * t2 + t3 / 56250.0) * DEG_TO_RAD
        val f = (93.27191 + 483202.017538 * t - 0.0036825 * t2 + t3 / 327270.0) * DEG_TO_RAD
        val omega = (125.04452 - 1934.136261 * t + 0.0020708 * t2 + t3 / 450000.0) * DEG_TO_RAD

        // Top terms from Meeus Table 22.A (in 0.0001")
        val dPsiArcSec = (
            (-171996.0 - 174.2 * t) * sin(omega) +
                (-13187.0 - 1.6 * t) * sin(-2.0 * d + 2.0 * f + 2.0 * omega) +
                (-2274.0 - 0.2 * t) * sin(2.0 * f + 2.0 * omega) +
                (2062.0 + 0.2 * t) * sin(2.0 * omega) +
                (1426.0 - 3.4 * t) * sin(m) +
                (712.0 + 0.1 * t) * sin(mp) +
                (-517.0 + 1.2 * t) * sin(-2.0 * d + m + 2.0 * f + 2.0 * omega) +
                (-386.0 - 0.4 * t) * sin(2.0 * f + omega) -
                301.0 * sin(mp + 2.0 * f + 2.0 * omega) +
                (217.0 - 0.5 * t) * sin(-2.0 * d - m + 2.0 * f + 2.0 * omega) -
                158.0 * sin(-2.0 * d + mp) +
                (129.0 + 0.1 * t) * sin(-2.0 * d + 2.0 * f + omega) +
                123.0 * sin(-mp + 2.0 * f + 2.0 * omega) +
                63.0 * sin(2.0 * d) +
                (63.0 + 0.1 * t) * sin(mp + omega)
            ) * 0.0001

        val dEpsArcSec = (
            (92025.0 + 8.9 * t) * cos(omega) +
                (5736.0 - 3.1 * t) * cos(-2.0 * d + 2.0 * f + 2.0 * omega) +
                (977.0 - 0.5 * t) * cos(2.0 * f + 2.0 * omega) +
                (-895.0 + 0.5 * t) * cos(2.0 * omega) +
                (54.0 - 0.1 * t) * cos(m) -
                7.0 * cos(mp) +
                (224.0 - 0.6 * t) * cos(-2.0 * d + m + 2.0 * f + 2.0 * omega) +
                200.0 * cos(2.0 * f + omega) +
                (129.0 - 0.1 * t) * cos(mp + 2.0 * f + 2.0 * omega) +
                (-95.0 + 0.3 * t) * cos(-2.0 * d - m + 2.0 * f + 2.0 * omega)
            ) * 0.0001

        val eps0ArcSec = 23.0 * 3600.0 + 26.0 * 60.0 + 21.448 - 46.8150 * t - 0.00059 * t2 + 0.001813 * t3
        val trueEpsDeg = (eps0ArcSec + dEpsArcSec) / 3600.0
        val dPsiDeg = dPsiArcSec / 3600.0
        return dPsiDeg to trueEpsDeg
    }

    /**
     * Local Apparent Sidereal Time in degrees (`RAMC`, `0..360`).
     * East longitude is positive.
     */
    fun localSiderealTimeDeg(jdUtc: Double, jdTT: Double, eastLongitudeDeg: Double): Double {
        val tUt = (jdUtc - J2000_JD) / 36525.0
        val gmst = 280.46061837 +
            360.98564736629 * (jdUtc - J2000_JD) +
            0.000387933 * tUt * tUt -
            (tUt * tUt * tUt) / 38710000.0
        val (dPsiDeg, trueEpsDeg) = nutationAndObliquityDeg(jdTT)
        val gast = gmst + dPsiDeg * cos(trueEpsDeg * DEG_TO_RAD)
        return normalizeDeg(gast + eastLongitudeDeg)
    }

    /** Apparent geocentric ecliptic longitude of the Sun in degrees (Meeus Ch. 25). */
    fun sunApparentLongitude(jdTT: Double): Double {
        val t = (jdTT - J2000_JD) / 36525.0
        val t2 = t * t
        val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t2)
        val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t2) * DEG_TO_RAD
        val c = (1.914602 - 0.004817 * t - 0.000014 * t2) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2.0 * m) +
            0.000289 * sin(3.0 * m)
        val trueLon = l0 + c
        val omega = (125.04 - 1934.136 * t) * DEG_TO_RAD
        return normalizeDeg(trueLon - 0.00569 - 0.00478 * sin(omega))
    }

    /** Apparent geocentric ecliptic longitude of the Moon in degrees (Meeus Ch. 47). */
    fun moonApparentLongitude(jdTT: Double): Double {
        val t = (jdTT - J2000_JD) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t

        val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0) * DEG_TO_RAD
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0) * DEG_TO_RAD
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0) * DEG_TO_RAD
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0) * DEG_TO_RAD
        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        val e2 = e * e

        val a1 = normalizeDeg(119.75 + 131.849 * t) * DEG_TO_RAD
        val a2 = normalizeDeg(53.09 + 479264.290 * t) * DEG_TO_RAD

        // Periodic terms from Meeus Table 47.A (all terms >= 100 * 10^-6 deg = 0.36")
        var sumL = 0.0
        sumL += 6288774.0 * sin(mp)
        sumL += 1274027.0 * sin(2.0 * d - mp)
        sumL += 658314.0 * sin(2.0 * d)
        sumL += 213618.0 * sin(2.0 * mp)
        sumL += -185116.0 * e * sin(m)
        sumL += -114332.0 * sin(2.0 * f)
        sumL += 58793.0 * sin(2.0 * d - 2.0 * mp)
        sumL += 57066.0 * e * sin(2.0 * d - m - mp)
        sumL += 53322.0 * sin(2.0 * d + mp)
        sumL += 45758.0 * e * sin(2.0 * d - m)
        sumL += -40923.0 * e * sin(m - mp)
        sumL += -34720.0 * sin(d)
        sumL += -30383.0 * e * sin(m + mp)
        sumL += 15327.0 * sin(2.0 * d - 2.0 * f)
        sumL += -12528.0 * sin(mp + 2.0 * f)
        sumL += 10980.0 * sin(mp - 2.0 * f)
        sumL += 10675.0 * sin(4.0 * d - mp)
        sumL += 10034.0 * sin(3.0 * mp)
        sumL += 8548.0 * sin(4.0 * d - 2.0 * mp)
        sumL += -7888.0 * e * sin(2.0 * d + m - mp)
        sumL += -6766.0 * e * sin(2.0 * d + m)
        sumL += -5163.0 * sin(d - mp)
        sumL += 4987.0 * e * sin(d + m)
        sumL += 4036.0 * e * sin(2.0 * d - m + mp)
        sumL += 3994.0 * sin(2.0 * d + 2.0 * mp)
        sumL += 3861.0 * sin(4.0 * d)
        sumL += 3665.0 * sin(2.0 * d - 3.0 * mp)
        sumL += -2689.0 * e * sin(m - 2.0 * mp)
        sumL += -2602.0 * sin(2.0 * d - mp + 2.0 * f)
        sumL += 2390.0 * e * sin(2.0 * d - m - 2.0 * mp)
        sumL += -2348.0 * sin(d + mp)
        sumL += 2236.0 * e2 * sin(2.0 * d - 2.0 * m)
        sumL += -2120.0 * e * sin(m + 2.0 * mp)
        sumL += -2069.0 * e2 * sin(2.0 * m)
        sumL += 2048.0 * e2 * sin(2.0 * d - 2.0 * m - mp)
        sumL += -1773.0 * sin(2.0 * d + mp - 2.0 * f)
        sumL += -1595.0 * sin(2.0 * d + 2.0 * f)
        sumL += 1215.0 * e * sin(4.0 * d - m - mp)
        sumL += -1110.0 * sin(2.0 * mp + 2.0 * f)
        sumL += -892.0 * sin(3.0 * d - mp)
        sumL += -810.0 * e * sin(2.0 * d + m + mp)
        sumL += 759.0 * e * sin(4.0 * d - m - 2.0 * mp)
        sumL += -713.0 * e2 * sin(2.0 * m - mp)
        sumL += -700.0 * e2 * sin(2.0 * d + 2.0 * m - mp)
        sumL += 691.0 * e * sin(2.0 * d + m - 2.0 * mp)
        sumL += 596.0 * e * sin(2.0 * d - m - 2.0 * f)
        sumL += 549.0 * sin(4.0 * d + mp)
        sumL += 537.0 * sin(4.0 * mp)
        sumL += 520.0 * e * sin(4.0 * d - m)
        sumL += -487.0 * sin(d - 2.0 * mp)
        sumL += -399.0 * e * sin(2.0 * d + m - 2.0 * f)
        sumL += -381.0 * sin(2.0 * mp - 2.0 * f)
        sumL += 351.0 * e * sin(d + m + mp)
        sumL += -340.0 * sin(3.0 * d - 2.0 * mp)
        sumL += 330.0 * sin(4.0 * d - 3.0 * mp)
        sumL += 327.0 * e * sin(2.0 * d - m + 2.0 * mp)
        sumL += -323.0 * e2 * sin(2.0 * m + mp)
        sumL += 299.0 * e * sin(d + m - mp)
        sumL += 294.0 * sin(2.0 * d + 3.0 * mp)

        // Venus, Jupiter, and Earth-oblateness perturbations
        sumL += 3958.0 * sin(a1) + 1962.0 * sin(lp * DEG_TO_RAD - f) + 318.0 * sin(a2)

        val (dPsiDeg, _) = nutationAndObliquityDeg(jdTT)
        return normalizeDeg(lp + sumL / 1_000_000.0 + dPsiDeg)
    }

    /** True Lunar North Node apparent longitude (Meeus Ch. 47). */
    fun trueNorthNodeLongitude(jdTT: Double): Double {
        val t = (jdTT - J2000_JD) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t
        val meanNode = 125.0445479 - 1934.1362891 * t + 0.0020754 * t2 + t3 / 467441.0 - t4 / 60616000.0
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2) * DEG_TO_RAD
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t) * DEG_TO_RAD
        val mp = normalizeDeg(134.9633964 + 477198.8675055 * t) * DEG_TO_RAD
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t) * DEG_TO_RAD
        val correction = -1.4979 * sin(2.0 * (d - f)) -
            0.1500 * sin(m) -
            0.1226 * sin(2.0 * d) +
            0.1176 * sin(2.0 * f) -
            0.0801 * sin(2.0 * (mp - f))
        val (dPsiDeg, _) = nutationAndObliquityDeg(jdTT)
        return normalizeDeg(meanNode + correction + dPsiDeg)
    }

    /** Mean Black Moon Lilith (Lunar Apogee = Mean Perigee + 180°, Meeus Ch. 47). */
    fun meanLilithLongitude(jdTT: Double): Double {
        val t = (jdTT - J2000_JD) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t
        val meanPerigee = 83.3532465 + 4069.0137287 * t - 0.0103200 * t2 - t3 / 80053.0 + t4 / 18999000.0
        val (dPsiDeg, _) = nutationAndObliquityDeg(jdTT)
        return normalizeDeg(meanPerigee + 180.0 + dPsiDeg)
    }

    private data class KeplerElements(
        val a0: Double, val aDot: Double,
        val e0: Double, val eDot: Double,
        val i0: Double, val iDot: Double,
        val l0: Double, val lDot: Double,
        val wBar0: Double, val wBarDot: Double,
        val node0: Double, val nodeDot: Double,
        val b: Double = 0.0, val c: Double = 0.0, val s: Double = 0.0, val f: Double = 0.0
    )

    private val planetElements: Map<CelestialBody, KeplerElements> = mapOf(
        CelestialBody.MERCURY to KeplerElements(
            0.38709843, 0.0,
            0.20563661, 0.00002123,
            7.00559432, -0.00590158,
            252.25166724, 149472.67486623,
            77.45771895, 0.15940013,
            48.33961819, -0.12214182
        ),
        CelestialBody.VENUS to KeplerElements(
            0.72332102, -0.00000026,
            0.00676399, -0.00005107,
            3.39777545, 0.00043494,
            181.97970850, 58517.81560260,
            131.76755713, 0.05679648,
            76.67261496, -0.27274174
        ),
        CelestialBody.MARS to KeplerElements(
            1.52371243, 0.00000097,
            0.09336511, 0.00009149,
            1.85181869, -0.00724757,
            -4.56813164, 19140.29934243,
            -23.91744784, 0.45223625,
            49.71320984, -0.26852431
        ),
        CelestialBody.JUPITER to KeplerElements(
            5.20248019, -0.00002864,
            0.04853590, 0.00018026,
            1.29861416, -0.00322699,
            34.33479152, 3034.90371757,
            14.27495244, 0.18199196,
            100.29282654, 0.13024619,
            b = -0.00012452, c = 0.06064060, s = -0.35635438, f = 38.35125000
        ),
        CelestialBody.SATURN to KeplerElements(
            9.54149883, -0.00003065,
            0.05550825, -0.00032044,
            2.49424102, 0.00451969,
            50.07571329, 1222.11494724,
            92.86136063, 0.54179478,
            113.63998702, -0.25015002,
            b = 0.00025899, c = -0.13434469, s = 0.87320147, f = 38.35125000
        ),
        CelestialBody.URANUS to KeplerElements(
            19.18797948, -0.00020455,
            0.04685740, -0.00001550,
            0.77298127, -0.00180155,
            314.20276625, 428.49512595,
            172.43404441, 0.09266985,
            73.96250215, 0.05739699,
            b = 0.00058331, c = -0.97731848, s = 0.17689245, f = 7.67025000
        ),
        CelestialBody.NEPTUNE to KeplerElements(
            30.06952752, 0.00006447,
            0.00895439, 0.00000818,
            1.77005520, 0.00022400,
            304.22289287, 218.46515314,
            46.68158724, 0.01009938,
            131.78635853, -0.00606302,
            b = -0.00041348, c = 0.68346318, s = -0.10162547, f = 7.67025000
        )
    )

    private val earthElements = KeplerElements(
        1.00000018, -0.00000003,
        0.01673163, -0.00003661,
        -0.00054346, -0.01337178,
        100.46691572, 35999.37306329,
        102.93005885, 0.31795260,
        -5.11260389, -0.24123856
    )

    private val chironElements = KeplerElements(
        a0 = 13.6485, aDot = 0.0,
        e0 = 0.37906, eDot = 0.0,
        i0 = 6.9325, iDot = 0.0,
        l0 = 218.506, lDot = 713.943, // M0 = 29.740 + wBar0 (188.766)
        wBar0 = 188.766, wBarDot = 0.0, // node 209.335 + w 339.431 - 360 = 188.766
        node0 = 209.335, nodeDot = 0.0
    )

    private fun heliocentricEclipticJ2000(el: KeplerElements, jdTT: Double): Triple<Double, Double, Double> {
        val t = (jdTT - J2000_JD) / 36525.0
        val a = el.a0 + el.aDot * t
        val e = el.e0 + el.eDot * t
        val iDeg = el.i0 + el.iDot * t
        val lDeg = el.l0 + el.lDot * t
        val wBarDeg = el.wBar0 + el.wBarDot * t
        val nodeDeg = el.node0 + el.nodeDot * t

        val omegaDeg = wBarDeg - nodeDeg
        var mDeg = lDeg - wBarDeg + el.b * t * t +
            el.c * cos(el.f * t * DEG_TO_RAD) +
            el.s * sin(el.f * t * DEG_TO_RAD)
        mDeg = normalizeDeg(mDeg)
        if (mDeg > 180.0) mDeg -= 360.0

        val mRad = mDeg * DEG_TO_RAD
        var eccentricRad = mRad + e * sin(mRad)
        repeat(8) {
            val dM = mRad - (eccentricRad - e * sin(eccentricRad))
            val dE = dM / (1.0 - e * cos(eccentricRad))
            eccentricRad += dE
            if (abs(dE) < 1e-11) return@repeat
        }
        val xp = a * (cos(eccentricRad) - e)
        val yp = a * sqrt(1.0 - e * e) * sin(eccentricRad)

        val w = omegaDeg * DEG_TO_RAD
        val o = nodeDeg * DEG_TO_RAD
        val inc = iDeg * DEG_TO_RAD

        val cosW = cos(w)
        val sinW = sin(w)
        val cosO = cos(o)
        val sinO = sin(o)
        val cosI = cos(inc)
        val sinI = sin(inc)

        val x = (cosW * cosO - sinW * sinO * cosI) * xp + (-sinW * cosO - cosW * sinO * cosI) * yp
        val y = (cosW * sinO + sinW * cosO * cosI) * xp + (-sinW * sinO + cosW * cosO * cosI) * yp
        val z = (sinW * sinI) * xp + (cosW * sinI) * yp
        return Triple(x, y, z)
    }

    /** Meeus Chapter 37 trigonometric series for Pluto (1885–2099, J2000 ecliptic). */
    private fun plutoHeliocentricJ2000(jdTT: Double): Triple<Double, Double, Double> {
        val t = (jdTT - J2000_JD) / 36525.0
        val j = (34.35 + 3034.9057 * t) * DEG_TO_RAD
        val s = (50.08 + 1222.1138 * t) * DEG_TO_RAD
        val p = (238.96 + 144.9600 * t) * DEG_TO_RAD

        data class PlutoArg(val j: Int, val s: Int, val p: Int, val lA: Double, val lB: Double, val bA: Double, val bB: Double, val rA: Double, val rB: Double)
        val terms = arrayOf(
            PlutoArg(0, 0, 1, -19799805.0, 19850055.0, -5452852.0, -14974862.0, 66865439.0, 68951812.0),
            PlutoArg(0, 0, 2, 897144.0, -4954829.0, 3527812.0, 1672790.0, -11827535.0, -332538.0),
            PlutoArg(0, 0, 3, 611149.0, 1211027.0, -1050748.0, 327647.0, 1593179.0, -1438890.0),
            PlutoArg(0, 0, 4, -341243.0, -189585.0, 178690.0, -292153.0, -18444.0, 483220.0),
            PlutoArg(0, 0, 5, 129287.0, -34992.0, 18650.0, 100340.0, -65977.0, -85431.0),
            PlutoArg(0, 0, 6, -38164.0, 30893.0, -30697.0, -25823.0, 31174.0, -6032.0),
            PlutoArg(0, 1, -1, 20442.0, -9987.0, 4878.0, 11248.0, -5794.0, 22161.0),
            PlutoArg(0, 1, 0, -4063.0, -5071.0, 226.0, -64.0, 4601.0, 4032.0),
            PlutoArg(0, 1, 1, -6016.0, -3336.0, 2030.0, -836.0, -1729.0, 234.0),
            PlutoArg(0, 1, 2, -3956.0, 3039.0, 69.0, -604.0, -415.0, 702.0),
            PlutoArg(0, 1, 3, -667.0, 3572.0, -247.0, -567.0, 239.0, 723.0),
            PlutoArg(0, 2, -2, 1276.0, 501.0, -57.0, 1.0, 67.0, -67.0),
            PlutoArg(0, 2, -1, 1152.0, -917.0, -122.0, 175.0, 1034.0, -451.0),
            PlutoArg(0, 2, 0, 630.0, -1277.0, -49.0, -164.0, -129.0, 504.0),
            PlutoArg(1, -1, 0, 2571.0, -459.0, -197.0, 199.0, 480.0, -231.0),
            PlutoArg(1, -1, 1, 899.0, -1449.0, -25.0, 217.0, 2.0, -441.0),
            PlutoArg(1, 0, -3, -1016.0, 1043.0, 589.0, -248.0, -3359.0, 265.0),
            PlutoArg(1, 0, -2, -2343.0, -1012.0, -269.0, 711.0, 7856.0, -7832.0),
            PlutoArg(1, 0, -1, 7042.0, 788.0, 185.0, 193.0, 36.0, 45763.0),
            PlutoArg(1, 0, 0, 1199.0, -338.0, 315.0, 807.0, 8663.0, 8547.0),
            PlutoArg(1, 0, 1, 418.0, -67.0, -130.0, -43.0, -836.0, -102.0)
        )

        var sumL = 0.0
        var sumB = 0.0
        var sumR = 0.0
        for (term in terms) {
            val alpha = term.j * j + term.s * s + term.p * p
            val sinA = sin(alpha)
            val cosA = cos(alpha)
            sumL += term.lA * sinA + term.lB * cosA
            sumB += term.bA * sinA + term.bB * cosA
            sumR += term.rA * sinA + term.rB * cosA
        }

        val lDeg = 238.958116 + 144.9600 * t + sumL / 1_000_000.0
        val bDeg = -3.908239 + sumB / 1_000_000.0
        val rAu = 40.7241346 + sumR / 10_000_000.0

        val lRad = lDeg * DEG_TO_RAD
        val bRad = bDeg * DEG_TO_RAD
        val rCosB = rAu * cos(bRad)
        return Triple(rCosB * cos(lRad), rCosB * sin(lRad), rAu * sin(bRad))
    }

    private fun geocentricApparentLongitudeFromHelio(
        jdTT: Double,
        bodyHelioAtTime: (Double) -> Triple<Double, Double, Double>
    ): Double {
        val (xe, ye, ze) = heliocentricEclipticJ2000(earthElements, jdTT)
        val (xp0, yp0, zp0) = bodyHelioAtTime(jdTT)
        val dist0 = sqrt((xp0 - xe) * (xp0 - xe) + (yp0 - ye) * (yp0 - ye) + (zp0 - ze) * (zp0 - ze))
        val tau = LIGHT_TIME_DAYS_PER_AU * dist0
        val (xp, yp, _) = bodyHelioAtTime(jdTT - tau)
        val dx = xp - xe
        val dy = yp - ye
        val lonJ2000 = normalizeDeg(atan2(dy, dx) * RAD_TO_DEG)

        // Precess ecliptic longitude from J2000.0 to mean ecliptic of date, then add nutation
        val t = (jdTT - J2000_JD) / 36525.0
        val precessionDeg = 1.396971278 * t + 0.0003086 * t * t
        val (dPsiDeg, _) = nutationAndObliquityDeg(jdTT)
        return normalizeDeg(lonJ2000 + precessionDeg + dPsiDeg)
    }

    /** Computes apparent geocentric ecliptic longitude (`0..360°`) for any supported [CelestialBody]. */
    fun bodyLongitudeDeg(body: CelestialBody, jdTT: Double): Double {
        return when (body) {
            CelestialBody.SUN -> sunApparentLongitude(jdTT)
            CelestialBody.MOON -> moonApparentLongitude(jdTT)
            CelestialBody.NORTH_NODE -> trueNorthNodeLongitude(jdTT)
            CelestialBody.SOUTH_NODE -> normalizeDeg(trueNorthNodeLongitude(jdTT) + 180.0)
            CelestialBody.LILITH -> meanLilithLongitude(jdTT)
            CelestialBody.PLUTO -> geocentricApparentLongitudeFromHelio(jdTT, ::plutoHeliocentricJ2000)
            CelestialBody.CHIRON -> geocentricApparentLongitudeFromHelio(jdTT) { t ->
                heliocentricEclipticJ2000(chironElements, t)
            }
            CelestialBody.ASC, CelestialBody.MC -> 0.0
            else -> {
                val el = planetElements[body] ?: return 0.0
                geocentricApparentLongitudeFromHelio(jdTT) { t ->
                    heliocentricEclipticJ2000(el, t)
                }
            }
        }
    }

    /** Computes apparent daily ecliptic speed in degrees/day using central finite difference. */
    fun bodyDailySpeedDeg(body: CelestialBody, jdTT: Double): Double {
        if (body == CelestialBody.ASC || body == CelestialBody.MC) return 0.0
        val h = 0.25 // 6-hour half-step (12h span)
        val lonPlus = bodyLongitudeDeg(body, jdTT + h)
        val lonMinus = bodyLongitudeDeg(body, jdTT - h)
        return signedAngleDiff(lonPlus, lonMinus) / (2.0 * h)
    }

    /** Computes the Lunar Phase relative to Sun-Moon elongation. */
    fun computeLunarPhase(sunLonDeg: Double, moonLonDeg: Double): LunarPhaseInfo {
        val phaseAngle = normalizeDeg(moonLonDeg - sunLonDeg)
        val illumination = ((1.0 - cos(phaseAngle * DEG_TO_RAD)) * 50.0).toInt().coerceIn(0, 100)
        val key = when {
            phaseAngle < 22.5 || phaseAngle >= 337.5 -> LunarPhaseKey.NEW_MOON
            phaseAngle < 67.5 -> LunarPhaseKey.WAXING_CRESCENT
            phaseAngle < 112.5 -> LunarPhaseKey.FIRST_QUARTER
            phaseAngle < 157.5 -> LunarPhaseKey.WAXING_GIBBOUS
            phaseAngle < 202.5 -> LunarPhaseKey.FULL_MOON
            phaseAngle < 247.5 -> LunarPhaseKey.WANING_GIBBOUS
            phaseAngle < 292.5 -> LunarPhaseKey.LAST_QUARTER
            else -> LunarPhaseKey.WANING_CRESCENT
        }
        return LunarPhaseInfo(
            phaseAngleDeg = phaseAngle,
            phaseKey = key,
            illuminationPercent = illumination,
            moonSign = ZodiacSign.fromLongitude(moonLonDeg)
        )
    }
}
