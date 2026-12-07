package fr.antoinehory.divination.ui.divination.astrology

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.domain.divination.astrology.AspectTone
import fr.antoinehory.divination.domain.divination.astrology.AstroAspect
import fr.antoinehory.divination.domain.divination.astrology.AstroEphemerisEngine
import fr.antoinehory.divination.domain.divination.astrology.AstrologyChartResult
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.astrology.HouseCusp
import fr.antoinehory.divination.domain.divination.astrology.PlanetPosition
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class PlacedBodyGlyph(
    val position: PlanetPosition,
    val displayLonDeg: Double,
    val isOuterRing: Boolean
)

/**
 * Interactive 360° Western Tropical Natal / Bi-Wheel chart rendered via Compose Canvas.
 * - Ascendant locked at 9 o'clock (counter-clockwise zodiac) when birth time is known.
 * - Anti-collision angular separation for tight planetary conjunctions.
 * - Tap any planet glyph to filter its aspect chords.
 */
@Composable
fun NatalChartWheelCanvas(
    chart: AstrologyChartResult,
    selectedBodyFilter: CelestialBody?,
    onSelectBody: (CelestialBody?) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val hasBiWheel = chart.secondaryPositions.isNotEmpty()
    val refLon = if (chart.housesAvailable && chart.ascendantDeg != null) chart.ascendantDeg else 0.0

    val placedNatal = remember(chart.natalPositions) {
        separateCollidingBodies(chart.natalPositions, isOuterRing = false)
    }
    val placedSecondary = remember(chart.secondaryPositions) {
        separateCollidingBodies(chart.secondaryPositions, isOuterRing = true)
    }

    val natalAngleByBody = remember(placedNatal) {
        placedNatal.associate { it.position.body to it.position.longitudeDeg }
    }
    val secondaryAngleByBody = remember(placedSecondary) {
        placedSecondary.associate { it.position.body to it.position.longitudeDeg }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(placedNatal, placedSecondary, refLon, selectedBodyFilter) {
                    detectTapGestures { offset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val center = Offset(w / 2f, h / 2f)
                        val radius = minOf(w, h) * 0.47f
                        val innerRingR = if (hasBiWheel) radius * 0.54f else radius * 0.61f
                        val outerRingR = radius * 0.70f
                        val hitRadius = radius * 0.085f

                        val allCandidates = buildList {
                            placedNatal.forEach { add(it to innerRingR) }
                            placedSecondary.forEach { add(it to outerRingR) }
                        }

                        var nearestBody: CelestialBody? = null
                        var bestDist = Float.MAX_VALUE
                        allCandidates.forEach { (placed, r) ->
                            val pt = lonToPoint(placed.displayLonDeg, refLon, center, r)
                            val d = hypot(offset.x - pt.x, offset.y - pt.y)
                            if (d <= hitRadius && d < bestDist) {
                                bestDist = d
                                nearestBody = placed.position.body
                            }
                        }
                        if (nearestBody != null) {
                            onSelectBody(if (selectedBodyFilter == nearestBody) null else nearestBody)
                        } else if (selectedBodyFilter != null) {
                            onSelectBody(null)
                        }
                    }
                }
        ) {
            val radius = minOf(size.width, size.height) * 0.47f
            val center = Offset(size.width / 2f, size.height / 2f)

            val outerZodiacR = radius * 0.98f
            val innerZodiacR = radius * 0.79f
            val aspectCircleR = if (hasBiWheel) radius * 0.40f else radius * 0.44f
            val natalPlanetR = if (hasBiWheel) radius * 0.54f else radius * 0.61f
            val secondaryPlanetR = radius * 0.70f

            // Background sphere
            drawCircle(
                color = OrakniumBackground,
                radius = outerZodiacR,
                center = center
            )

            // 1. 12 Zodiac Sign Sectors
            drawZodiacRing(
                center = center,
                outerR = outerZodiacR,
                innerR = innerZodiacR,
                refLon = refLon,
                textMeasurer = textMeasurer
            )

            // 2. House Cusps & Angles
            if (chart.housesAvailable && chart.houses.size == 12) {
                drawHouseCusps(
                    center = center,
                    innerR = aspectCircleR,
                    outerR = innerZodiacR,
                    houses = chart.houses,
                    refLon = refLon,
                    hasBiWheel = hasBiWheel,
                    textMeasurer = textMeasurer
                )
            }

            // Inner Aspect Circle
            drawCircle(
                color = OrakniumSurfaceElevated.copy(alpha = 0.65f),
                radius = aspectCircleR,
                center = center
            )
            drawCircle(
                color = OrakniumGold.copy(alpha = 0.32f),
                radius = aspectCircleR,
                center = center,
                style = Stroke(width = 1.4f)
            )

            // 3. Aspect Chords
            drawAspectChords(
                center = center,
                radius = aspectCircleR * 0.96f,
                aspects = chart.aspects,
                natalLonMap = natalAngleByBody,
                secondaryLonMap = secondaryAngleByBody,
                ascLon = chart.ascendantDeg,
                mcLon = chart.mcDeg,
                refLon = refLon,
                selectedBodyFilter = selectedBodyFilter
            )

            // 4. Planets (Inner Natal)
            drawPlacedBodies(
                center = center,
                tickRadius = innerZodiacR,
                glyphRadius = natalPlanetR,
                placedBodies = placedNatal,
                refLon = refLon,
                baseColor = OrakniumGold,
                selectedBody = selectedBodyFilter,
                textMeasurer = textMeasurer
            )

            // 5. Outer Planets (Transits / Partner)
            if (hasBiWheel) {
                drawPlacedBodies(
                    center = center,
                    tickRadius = innerZodiacR,
                    glyphRadius = secondaryPlanetR,
                    placedBodies = placedSecondary,
                    refLon = refLon,
                    baseColor = OrakniumCyan,
                    selectedBody = selectedBodyFilter,
                    textMeasurer = textMeasurer
                )
            }
        }
    }
}

private fun DrawScope.drawZodiacRing(
    center: Offset,
    outerR: Float,
    innerR: Float,
    refLon: Double,
    textMeasurer: TextMeasurer
) {
    val ringMidR = (outerR + innerR) / 2f
    val arcSize = Size(outerR * 2f, outerR * 2f)
    val arcTopLeft = Offset(center.x - outerR, center.y - outerR)

    ZodiacSign.entries.forEach { sign ->
        val startAngle = (180.0 - (sign.startDegree - refLon)).toFloat()
        drawArc(
            color = sign.element.color.copy(alpha = 0.14f),
            startAngle = startAngle,
            sweepAngle = -30f,
            useCenter = true,
            topLeft = arcTopLeft,
            size = arcSize
        )

        // Boundary tick line
        val borderPtOuter = lonToPoint(sign.startDegree, refLon, center, outerR)
        val borderPtInner = lonToPoint(sign.startDegree, refLon, center, innerR)
        drawLine(
            color = OrakniumGold.copy(alpha = 0.45f),
            start = borderPtInner,
            end = borderPtOuter,
            strokeWidth = 1.4f
        )

        // 10° sub-ticks
        for (sub in listOf(10.0, 20.0)) {
            val lon = sign.startDegree + sub
            val t1 = lonToPoint(lon, refLon, center, innerR)
            val t2 = lonToPoint(lon, refLon, center, innerR + (outerR - innerR) * 0.18f)
            drawLine(
                color = OrakniumTextSecondary.copy(alpha = 0.32f),
                start = t1,
                end = t2,
                strokeWidth = 1f
            )
        }

        // Sign glyph at center of 30° sector
        val midLon = sign.startDegree + 15.0
        val glyphPt = lonToPoint(midLon, refLon, center, ringMidR)
        val layout = textMeasurer.measure(
            text = sign.glyph,
            style = TextStyle(
                color = sign.element.color,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(
                glyphPt.x - layout.size.width / 2f,
                glyphPt.y - layout.size.height / 2f
            )
        )
    }

    // Inner mask to carve ring cleanly
    drawCircle(
        color = OrakniumBackground,
        radius = innerR,
        center = center
    )
    drawCircle(
        color = OrakniumGold.copy(alpha = 0.55f),
        radius = outerR,
        center = center,
        style = Stroke(width = 2f)
    )
    drawCircle(
        color = OrakniumGold.copy(alpha = 0.45f),
        radius = innerR,
        center = center,
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawHouseCusps(
    center: Offset,
    innerR: Float,
    outerR: Float,
    houses: List<HouseCusp>,
    refLon: Double,
    hasBiWheel: Boolean,
    textMeasurer: TextMeasurer
) {
    val labelR = if (hasBiWheel) innerR + (outerR - innerR) * 0.12f else outerR - (outerR - innerR) * 0.13f

    houses.forEachIndexed { idx, cusp ->
        val isAngle = cusp.houseNumber in listOf(1, 4, 7, 10)
        val p1 = lonToPoint(cusp.longitudeDeg, refLon, center, innerR)
        val p2 = lonToPoint(cusp.longitudeDeg, refLon, center, outerR)
        drawLine(
            color = if (isAngle) OrakniumGold.copy(alpha = 0.85f) else OrakniumTextSecondary.copy(alpha = 0.30f),
            start = p1,
            end = p2,
            strokeWidth = if (isAngle) 2.2f else 1f,
            pathEffect = if (isAngle) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        val nextLon = houses[(idx + 1) % 12].longitudeDeg
        val span = AstroEphemerisEngine.normalizeDeg(nextLon - cusp.longitudeDeg)
        val midLon = AstroEphemerisEngine.normalizeDeg(cusp.longitudeDeg + span / 2.0)
        val labelPt = lonToPoint(midLon, refLon, center, labelR)
        val layout = textMeasurer.measure(
            text = cusp.houseNumber.toString(),
            style = TextStyle(
                color = if (isAngle) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.72f),
                fontSize = 10.sp,
                fontWeight = if (isAngle) FontWeight.Bold else FontWeight.Medium
            )
        )
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(
                labelPt.x - layout.size.width / 2f,
                labelPt.y - layout.size.height / 2f
            )
        )
    }

    // Highlight AC / MC labels
    listOf(houses[0] to "AC", houses[9] to "MC").forEach { (cusp, label) ->
        val pt = lonToPoint(cusp.longitudeDeg, refLon, center, outerR - 12f)
        val layout = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = OrakniumGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(pt.x - layout.size.width / 2f, pt.y - layout.size.height / 2f)
        )
    }
}

private fun DrawScope.drawAspectChords(
    center: Offset,
    radius: Float,
    aspects: List<AstroAspect>,
    natalLonMap: Map<CelestialBody, Double>,
    secondaryLonMap: Map<CelestialBody, Double>,
    ascLon: Double?,
    mcLon: Double?,
    refLon: Double,
    selectedBodyFilter: CelestialBody?
) {
    fun resolveLon(body: CelestialBody, preferSecondary: Boolean): Double? {
        if (preferSecondary) {
            secondaryLonMap[body]?.let { return it }
        }
        return when (body) {
            CelestialBody.ASC -> ascLon
            CelestialBody.MC -> mcLon
            else -> natalLonMap[body]
        }
    }

    aspects.forEach { aspect ->
        val highlighted = selectedBodyFilter == null ||
            aspect.body1 == selectedBodyFilter ||
            aspect.body2 == selectedBodyFilter
        if (!highlighted) return@forEach

        val lon1 = resolveLon(aspect.body1, preferSecondary = aspect.isTransitToNatal || aspect.isSynastry)
            ?: return@forEach
        val lon2 = resolveLon(aspect.body2, preferSecondary = false) ?: return@forEach

        val p1 = lonToPoint(lon1, refLon, center, radius)
        val p2 = lonToPoint(lon2, refLon, center, radius)

        val baseColor = when (aspect.aspectType.tone) {
            AspectTone.NEUTRAL -> OrakniumGold
            AspectTone.HARMONIC -> OrakniumCyan
            AspectTone.DYNAMIC -> Color(0xFFFF6B6B)
        }
        val alpha = if (selectedBodyFilter != null) {
            0.92f
        } else if (aspect.isExact) {
            0.78f
        } else {
            0.42f
        }
        val stroke = if (aspect.isExact) 2.2f else 1.3f

        drawLine(
            color = baseColor.copy(alpha = alpha),
            start = p1,
            end = p2,
            strokeWidth = stroke,
            pathEffect = if (!aspect.aspectType.isMajor) PathEffect.dashPathEffect(floatArrayOf(5f, 5f)) else null
        )
    }
}

private fun DrawScope.drawPlacedBodies(
    center: Offset,
    tickRadius: Float,
    glyphRadius: Float,
    placedBodies: List<PlacedBodyGlyph>,
    refLon: Double,
    baseColor: Color,
    selectedBody: CelestialBody?,
    textMeasurer: TextMeasurer
) {
    placedBodies.forEach { placed ->
        val pos = placed.position
        val isSelected = selectedBody == pos.body
        val color = if (isSelected) OrakniumTextPrimary else baseColor

        // Exact astronomical tick on zodiac rim
        val tickOuter = lonToPoint(pos.longitudeDeg, refLon, center, tickRadius)
        val tickInner = lonToPoint(pos.longitudeDeg, refLon, center, tickRadius - 7f)
        drawLine(
            color = color.copy(alpha = 0.85f),
            start = tickInner,
            end = tickOuter,
            strokeWidth = if (isSelected) 2.5f else 1.5f
        )

        val glyphCenter = lonToPoint(placed.displayLonDeg, refLon, center, glyphRadius)
        if (isSelected) {
            drawCircle(
                color = baseColor.copy(alpha = 0.25f),
                radius = 15f,
                center = glyphCenter
            )
            drawCircle(
                color = baseColor,
                radius = 15f,
                center = glyphCenter,
                style = Stroke(width = 1.6f)
            )
        }

        val label = if (pos.isRetrograde) "${pos.body.glyph}ᴿ" else pos.body.glyph
        val layout = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = color,
                fontSize = 13.sp,
                fontWeight = if (pos.body.isMainPlanet) FontWeight.Bold else FontWeight.Medium
            )
        )
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(
                glyphCenter.x - layout.size.width / 2f,
                glyphCenter.y - layout.size.height / 2f
            )
        )
    }
}

private fun lonToPoint(lonDeg: Double, refLonDeg: Double, center: Offset, radius: Float): Offset {
    val screenRad = (180.0 - (lonDeg - refLonDeg)) * (PI / 180.0)
    return Offset(
        x = center.x + (radius * cos(screenRad)).toFloat(),
        y = center.y + (radius * sin(screenRad)).toFloat()
    )
}

private fun separateCollidingBodies(
    positions: List<PlanetPosition>,
    isOuterRing: Boolean
): List<PlacedBodyGlyph> {
    if (positions.isEmpty()) return emptyList()
    val sorted = positions.sortedBy { it.longitudeDeg }
    val displayLons = sorted.map { it.longitudeDeg }.toDoubleArray()
    val minSeparation = 10.5

    repeat(5) {
        for (i in sorted.indices) {
            val nextIdx = (i + 1) % sorted.size
            val diff = AstroEphemerisEngine.signedAngleDiff(displayLons[nextIdx], displayLons[i])
            if (diff in 0.0..<minSeparation) {
                val push = (minSeparation - diff) / 2.0
                displayLons[i] = AstroEphemerisEngine.normalizeDeg(displayLons[i] - push)
                displayLons[nextIdx] = AstroEphemerisEngine.normalizeDeg(displayLons[nextIdx] + push)
            }
        }
    }

    return sorted.mapIndexed { idx, pos ->
        PlacedBodyGlyph(
            position = pos,
            displayLonDeg = displayLons[idx],
            isOuterRing = isOuterRing
        )
    }
}
