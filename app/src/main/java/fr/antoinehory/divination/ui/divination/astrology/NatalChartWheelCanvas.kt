package fr.antoinehory.divination.ui.divination.astrology

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astrology.AspectTone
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
 * Interactive 360° Western Tropical Natal / Bi-Wheel chart rendered via cached Compose DrawScope.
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
    val wheelDesc = stringResource(id = R.string.a11y_astro_wheel_desc)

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

    val currentSelectedBody by rememberUpdatedState(selectedBodyFilter)

    val zodiacGlyphLayouts = remember(textMeasurer) {
        ZodiacSign.entries.map { sign ->
            sign to textMeasurer.measure(
                text = sign.glyph,
                style = TextStyle(
                    color = sign.element.color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }

    val houseNumberLayouts = remember(textMeasurer, chart.housesAvailable, chart.houses) {
        if (!chart.housesAvailable || chart.houses.size != 12) {
            emptyList()
        } else {
            chart.houses.map { cusp ->
                val isAngle = cusp.houseNumber in listOf(1, 4, 7, 10)
                cusp.houseNumber to textMeasurer.measure(
                    text = cusp.houseNumber.toString(),
                    style = TextStyle(
                        color = if (isAngle) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                        fontWeight = if (isAngle) FontWeight.Bold else FontWeight.Medium
                    )
                )
            }
        }
    }

    val angleTagLayouts = remember(textMeasurer) {
        listOf("AC", "MC").associateWith { label ->
            textMeasurer.measure(
                text = label,
                style = TextStyle(
                    color = OrakniumGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }

    val natalBodyLayouts = remember(textMeasurer, placedNatal) {
        placedNatal.associate { placed ->
            val label = if (placed.position.isRetrograde) {
                "${placed.position.body.glyph}ᴿ"
            } else {
                placed.position.body.glyph
            }
            val style = TextStyle(
                color = OrakniumGold,
                fontSize = 13.sp,
                fontWeight = if (placed.position.body.isMainPlanet) FontWeight.Bold else FontWeight.Medium
            )
            val selectedStyle = style.copy(color = OrakniumTextPrimary)
            placed.position.body to (
                textMeasurer.measure(text = label, style = style) to
                    textMeasurer.measure(text = label, style = selectedStyle)
                )
        }
    }

    val secondaryBodyLayouts = remember(textMeasurer, placedSecondary) {
        placedSecondary.associate { placed ->
            val label = if (placed.position.isRetrograde) {
                "${placed.position.body.glyph}ᴿ"
            } else {
                placed.position.body.glyph
            }
            val style = TextStyle(
                color = OrakniumCyan,
                fontSize = 13.sp,
                fontWeight = if (placed.position.body.isMainPlanet) FontWeight.Bold else FontWeight.Medium
            )
            val selectedStyle = style.copy(color = OrakniumTextPrimary)
            placed.position.body to (
                textMeasurer.measure(text = label, style = style) to
                    textMeasurer.measure(text = label, style = selectedStyle)
                )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = wheelDesc }
    ) {
        key(chart) {
            Box(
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
                            for (i in 0 until allCandidates.size) {
                                val (placed, r) = allCandidates[i]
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
                    .drawWithCache {
                        val radius = minOf(size.width, size.height) * 0.47f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        val outerZodiacR = radius * 0.98f
                        val innerZodiacR = radius * 0.79f
                        val aspectCircleR = if (hasBiWheel) radius * 0.40f else radius * 0.44f
                        val natalPlanetR = if (hasBiWheel) radius * 0.54f else radius * 0.61f
                        val secondaryPlanetR = radius * 0.70f

                        val aspectCircleStroke = Stroke(width = 1.4f)
                        val outerZodiacStroke = Stroke(width = 2f)
                        val innerZodiacStroke = Stroke(width = 1.5f)
                        val selectedGlyphStroke = Stroke(width = 1.6f)
                        val dashedHouseEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        val dashedAspectEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))

                        val ringMidR = (outerZodiacR + innerZodiacR) / 2f
                        val arcSize = Size(outerZodiacR * 2f, outerZodiacR * 2f)
                        val arcTopLeft = Offset(center.x - outerZodiacR, center.y - outerZodiacR)

                        val cachedZodiacGeometry = zodiacGlyphLayouts.map { (sign, layout) ->
                            val startAngle = (180.0 - (sign.startDegree - refLon)).toFloat()
                            val borderPtOuter = lonToPoint(sign.startDegree, refLon, center, outerZodiacR)
                            val borderPtInner = lonToPoint(sign.startDegree, refLon, center, innerZodiacR)
                            val t10Inner = lonToPoint(sign.startDegree + 10.0, refLon, center, innerZodiacR)
                            val t10Outer = lonToPoint(sign.startDegree + 10.0, refLon, center, innerZodiacR + (outerZodiacR - innerZodiacR) * 0.18f)
                            val t20Inner = lonToPoint(sign.startDegree + 20.0, refLon, center, innerZodiacR)
                            val t20Outer = lonToPoint(sign.startDegree + 20.0, refLon, center, innerZodiacR + (outerZodiacR - innerZodiacR) * 0.18f)
                            val glyphPt = lonToPoint(sign.startDegree + 15.0, refLon, center, ringMidR)
                            ZodiacSectorRenderItem(
                                color = sign.element.color.copy(alpha = 0.14f),
                                startAngle = startAngle,
                                borderInner = borderPtInner,
                                borderOuter = borderPtOuter,
                                tick10Start = t10Inner,
                                tick10End = t10Outer,
                                tick20Start = t20Inner,
                                tick20End = t20Outer,
                                glyphLayout = layout,
                                glyphTopLeft = Offset(
                                    glyphPt.x - layout.size.width / 2f,
                                    glyphPt.y - layout.size.height / 2f
                                )
                            )
                        }

                        val cachedHouses = if (chart.housesAvailable && chart.houses.size == 12) {
                            val labelR = if (hasBiWheel) {
                                innerZodiacR + (innerZodiacR - aspectCircleR) * 0.12f
                            } else {
                                innerZodiacR - (innerZodiacR - aspectCircleR) * 0.13f
                            }
                            chart.houses.mapIndexed { idx, cusp ->
                                val isAngle = cusp.houseNumber in listOf(1, 4, 7, 10)
                                val p1 = lonToPoint(cusp.longitudeDeg, refLon, center, aspectCircleR)
                                val p2 = lonToPoint(cusp.longitudeDeg, refLon, center, innerZodiacR)
                                val nextLon = chart.houses[(idx + 1) % 12].longitudeDeg
                                val span = AstroEphemerisEngine.normalizeDeg(nextLon - cusp.longitudeDeg)
                                val midLon = AstroEphemerisEngine.normalizeDeg(cusp.longitudeDeg + span / 2.0)
                                val labelPt = lonToPoint(midLon, refLon, center, labelR)
                                val layout = houseNumberLayouts[idx].second
                                HouseCuspRenderItem(
                                    isAngle = isAngle,
                                    start = p1,
                                    end = p2,
                                    labelLayout = layout,
                                    labelTopLeft = Offset(
                                        labelPt.x - layout.size.width / 2f,
                                        labelPt.y - layout.size.height / 2f
                                    )
                                )
                            }
                        } else {
                            emptyList()
                        }

                        val angleMarkers = if (chart.housesAvailable && chart.houses.size == 12) {
                            listOf(chart.houses[0] to "AC", chart.houses[9] to "MC").mapNotNull { (cusp, label) ->
                                val layout = angleTagLayouts[label] ?: return@mapNotNull null
                                val pt = lonToPoint(cusp.longitudeDeg, refLon, center, innerZodiacR - 12f)
                                layout to Offset(pt.x - layout.size.width / 2f, pt.y - layout.size.height / 2f)
                            }
                        } else {
                            emptyList()
                        }

                        val chordRadius = aspectCircleR * 0.96f
                        val cachedAspects = chart.aspects.mapNotNull { aspect ->
                            val lon1 = resolveBodyLon(
                                aspect.body1,
                                preferSecondary = aspect.isTransitToNatal || aspect.isSynastry,
                                natalLonMap = natalAngleByBody,
                                secondaryLonMap = secondaryAngleByBody,
                                ascLon = chart.ascendantDeg,
                                mcLon = chart.mcDeg
                            ) ?: return@mapNotNull null
                            val lon2 = resolveBodyLon(
                                aspect.body2,
                                preferSecondary = false,
                                natalLonMap = natalAngleByBody,
                                secondaryLonMap = secondaryAngleByBody,
                                ascLon = chart.ascendantDeg,
                                mcLon = chart.mcDeg
                            ) ?: return@mapNotNull null
                            val baseColor = when (aspect.aspectType.tone) {
                                AspectTone.NEUTRAL -> OrakniumGold
                                AspectTone.HARMONIC -> OrakniumCyan
                                AspectTone.DYNAMIC -> Color(0xFFFF6B6B)
                            }
                            AspectRenderItem(
                                body1 = aspect.body1,
                                body2 = aspect.body2,
                                start = lonToPoint(lon1, refLon, center, chordRadius),
                                end = lonToPoint(lon2, refLon, center, chordRadius),
                                baseColor = baseColor,
                                isExact = aspect.isExact,
                                isMajor = aspect.aspectType.isMajor
                            )
                        }

                        val cachedNatalBodies = buildBodyRenderItems(
                            placedBodies = placedNatal,
                            layouts = natalBodyLayouts,
                            tickRadius = innerZodiacR,
                            glyphRadius = natalPlanetR,
                            refLon = refLon,
                            center = center
                        )
                        val cachedSecondaryBodies = buildBodyRenderItems(
                            placedBodies = placedSecondary,
                            layouts = secondaryBodyLayouts,
                            tickRadius = innerZodiacR,
                            glyphRadius = secondaryPlanetR,
                            refLon = refLon,
                            center = center
                        )

                        onDrawBehind {
                            val activeFilter = currentSelectedBody

                            // Background sphere
                            drawCircle(
                                color = OrakniumBackground,
                                radius = outerZodiacR,
                                center = center
                            )

                            // 1. 12 Zodiac Sign Sectors
                            for (i in 0 until cachedZodiacGeometry.size) {
                                val sector = cachedZodiacGeometry[i]
                                drawArc(
                                    color = sector.color,
                                    startAngle = sector.startAngle,
                                    sweepAngle = -30f,
                                    useCenter = true,
                                    topLeft = arcTopLeft,
                                    size = arcSize
                                )
                                drawLine(
                                    color = OrakniumGold.copy(alpha = 0.45f),
                                    start = sector.borderInner,
                                    end = sector.borderOuter,
                                    strokeWidth = 1.4f
                                )
                                drawLine(
                                    color = OrakniumTextSecondary.copy(alpha = 0.32f),
                                    start = sector.tick10Start,
                                    end = sector.tick10End,
                                    strokeWidth = 1f
                                )
                                drawLine(
                                    color = OrakniumTextSecondary.copy(alpha = 0.32f),
                                    start = sector.tick20Start,
                                    end = sector.tick20End,
                                    strokeWidth = 1f
                                )
                                drawText(
                                    textLayoutResult = sector.glyphLayout,
                                    topLeft = sector.glyphTopLeft
                                )
                            }
                            drawCircle(color = OrakniumBackground, radius = innerZodiacR, center = center)
                            drawCircle(
                                color = OrakniumGold.copy(alpha = 0.55f),
                                radius = outerZodiacR,
                                center = center,
                                style = outerZodiacStroke
                            )
                            drawCircle(
                                color = OrakniumGold.copy(alpha = 0.45f),
                                radius = innerZodiacR,
                                center = center,
                                style = innerZodiacStroke
                            )

                            // 2. House Cusps & Angles
                            for (i in 0 until cachedHouses.size) {
                                val house = cachedHouses[i]
                                drawLine(
                                    color = if (house.isAngle) {
                                        OrakniumGold.copy(alpha = 0.85f)
                                    } else {
                                        OrakniumTextSecondary.copy(alpha = 0.30f)
                                    },
                                    start = house.start,
                                    end = house.end,
                                    strokeWidth = if (house.isAngle) 2.2f else 1f,
                                    pathEffect = if (house.isAngle) null else dashedHouseEffect
                                )
                                drawText(
                                    textLayoutResult = house.labelLayout,
                                    topLeft = house.labelTopLeft
                                )
                            }
                            for (i in 0 until angleMarkers.size) {
                                val (layout, topLeft) = angleMarkers[i]
                                drawText(textLayoutResult = layout, topLeft = topLeft)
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
                                style = aspectCircleStroke
                            )

                            // 3. Aspect Chords
                            for (i in 0 until cachedAspects.size) {
                                val aspect = cachedAspects[i]
                                val highlighted = activeFilter == null ||
                                    aspect.body1 == activeFilter ||
                                    aspect.body2 == activeFilter
                                if (!highlighted) continue
                                val alpha = when {
                                    activeFilter != null -> 0.92f
                                    aspect.isExact -> 0.78f
                                    else -> 0.42f
                                }
                                drawLine(
                                    color = aspect.baseColor.copy(alpha = alpha),
                                    start = aspect.start,
                                    end = aspect.end,
                                    strokeWidth = if (aspect.isExact) 2.2f else 1.3f,
                                    pathEffect = if (!aspect.isMajor) dashedAspectEffect else null
                                )
                            }

                            // 4. Planets (Inner Natal)
                            drawCachedBodies(
                                items = cachedNatalBodies,
                                baseColor = OrakniumGold,
                                selectedBody = activeFilter,
                                selectedGlyphStroke = selectedGlyphStroke
                            )

                            // 5. Outer Planets (Transits / Partner)
                            if (hasBiWheel) {
                                drawCachedBodies(
                                    items = cachedSecondaryBodies,
                                    baseColor = OrakniumCyan,
                                    selectedBody = activeFilter,
                                    selectedGlyphStroke = selectedGlyphStroke
                                )
                            }
                        }
                    }
            )
        }
    }
}

private data class ZodiacSectorRenderItem(
    val color: Color,
    val startAngle: Float,
    val borderInner: Offset,
    val borderOuter: Offset,
    val tick10Start: Offset,
    val tick10End: Offset,
    val tick20Start: Offset,
    val tick20End: Offset,
    val glyphLayout: TextLayoutResult,
    val glyphTopLeft: Offset
)

private data class HouseCuspRenderItem(
    val isAngle: Boolean,
    val start: Offset,
    val end: Offset,
    val labelLayout: TextLayoutResult,
    val labelTopLeft: Offset
)

private data class AspectRenderItem(
    val body1: CelestialBody,
    val body2: CelestialBody,
    val start: Offset,
    val end: Offset,
    val baseColor: Color,
    val isExact: Boolean,
    val isMajor: Boolean
)

private data class BodyRenderItem(
    val body: CelestialBody,
    val tickInner: Offset,
    val tickOuter: Offset,
    val glyphCenter: Offset,
    val normalLayout: TextLayoutResult,
    val selectedLayout: TextLayoutResult,
    val layoutTopLeft: Offset
)

private fun resolveBodyLon(
    body: CelestialBody,
    preferSecondary: Boolean,
    natalLonMap: Map<CelestialBody, Double>,
    secondaryLonMap: Map<CelestialBody, Double>,
    ascLon: Double?,
    mcLon: Double?
): Double? {
    if (preferSecondary) {
        secondaryLonMap[body]?.let { return it }
    }
    return when (body) {
        CelestialBody.ASC -> ascLon
        CelestialBody.MC -> mcLon
        else -> natalLonMap[body]
    }
}

private fun buildBodyRenderItems(
    placedBodies: List<PlacedBodyGlyph>,
    layouts: Map<CelestialBody, Pair<TextLayoutResult, TextLayoutResult>>,
    tickRadius: Float,
    glyphRadius: Float,
    refLon: Double,
    center: Offset
): List<BodyRenderItem> = placedBodies.mapNotNull { placed ->
    val pos = placed.position
    val pair = layouts[pos.body] ?: return@mapNotNull null
    val glyphCenter = lonToPoint(placed.displayLonDeg, refLon, center, glyphRadius)
    BodyRenderItem(
        body = pos.body,
        tickInner = lonToPoint(pos.longitudeDeg, refLon, center, tickRadius - 7f),
        tickOuter = lonToPoint(pos.longitudeDeg, refLon, center, tickRadius),
        glyphCenter = glyphCenter,
        normalLayout = pair.first,
        selectedLayout = pair.second,
        layoutTopLeft = Offset(
            glyphCenter.x - pair.first.size.width / 2f,
            glyphCenter.y - pair.first.size.height / 2f
        )
    )
}

private fun DrawScope.drawCachedBodies(
    items: List<BodyRenderItem>,
    baseColor: Color,
    selectedBody: CelestialBody?,
    selectedGlyphStroke: Stroke
) {
    for (i in 0 until items.size) {
        val item = items[i]
        val isSelected = selectedBody == item.body
        val color = if (isSelected) OrakniumTextPrimary else baseColor

        drawLine(
            color = color.copy(alpha = 0.85f),
            start = item.tickInner,
            end = item.tickOuter,
            strokeWidth = if (isSelected) 2.5f else 1.5f
        )

        if (isSelected) {
            drawCircle(
                color = baseColor.copy(alpha = 0.25f),
                radius = 15f,
                center = item.glyphCenter
            )
            drawCircle(
                color = baseColor,
                radius = 15f,
                center = item.glyphCenter,
                style = selectedGlyphStroke
            )
        }

        drawText(
            textLayoutResult = if (isSelected) item.selectedLayout else item.normalLayout,
            topLeft = item.layoutTopLeft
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
