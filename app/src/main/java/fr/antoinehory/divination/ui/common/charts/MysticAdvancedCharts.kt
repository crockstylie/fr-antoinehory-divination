package fr.antoinehory.divination.ui.common.charts

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.stats.HistogramData
import fr.antoinehory.divination.domain.stats.HorizontalBarItem
import fr.antoinehory.divination.domain.stats.RadarChartData
import fr.antoinehory.divination.domain.stats.StackedBarData
import fr.antoinehory.divination.domain.stats.TrendSeriesData
import fr.antoinehory.divination.ui.theme.OrakniumChartPalette
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumDarkGold
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * 60 fps Polygonal Radar Chart supporting 3..12 axes, concentric web rings,
 * optional secondary comparison series, tap-to-inspect vertex tooltip, and TalkBack summary.
 */
@Composable
fun MysticRadarChart(
    data: RadarChartData,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold,
    secondaryColor: Color = OrakniumCyan
) {
    if (data.axes.size < 3) return

    var selectedAxisIndex by remember(data) { mutableIntStateOf(-1) }
    val density = LocalDensity.current
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val a11yPrefix = stringResource(id = R.string.a11y_chart_radar_prefix)
    val a11yEmpty = stringResource(id = R.string.a11y_chart_empty)
    val a11yDesc = remember(data, a11yPrefix, a11yEmpty, platformLocale) {
        ChartAccessibilityFormatter.formatRadarChartDescription(
            prefix = a11yPrefix,
            emptyLabel = a11yEmpty,
            data = data,
            locale = platformLocale
        )
    }

    val labelTextPaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextSecondary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }
    val webRingStroke = remember(density) { Stroke(width = with(density) { 1.dp.toPx() }) }
    val polygonStroke = remember(density) { Stroke(width = with(density) { 2.dp.toPx() }) }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }
    val secondaryStroke = remember(density, dashEffect) {
        Stroke(width = with(density) { 1.8.dp.toPx() }, pathEffect = dashEffect)
    }

    val primaryPath = remember { Path() }
    val secondaryPath = remember { Path() }
    val webPaths = remember { List(4) { Path() } }
    val maxVal = data.maxValue.coerceAtLeast(1f)
    val hasSecondary = remember(data) { data.axes.any { it.secondaryValue != null } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = a11yDesc },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .pointerInput(data) {
                    detectTapGestures { tapOffset ->
                        val count = data.axes.size
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)
                        var bestIdx = -1
                        var bestDist = Float.MAX_VALUE
                        for (i in 0 until count) {
                            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                            val ratio = (data.axes[i].value / maxVal).coerceIn(0f, 1f)
                            val px = cx + (radius * ratio * cos(angle)).toFloat()
                            val py = cy + (radius * ratio * sin(angle)).toFloat()
                            val dist = hypot(tapOffset.x - px, tapOffset.y - py)
                            if (dist < bestDist) {
                                bestDist = dist
                                bestIdx = i
                            }
                        }
                        selectedAxisIndex = if (bestIdx >= 0 && bestDist <= 72f) bestIdx else -1
                    }
                }
                .drawWithCache {
                    val count = data.axes.size
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val centerOffset = Offset(cx, cy)
                    val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)
                    val labelRadius = radius + 22.dp.toPx()
                    val labelBaselineAdjust = 4.dp.toPx()
                    val spokeColor = OrakniumGold.copy(alpha = 0.16f)
                    val outerRingColor = OrakniumGold.copy(alpha = 0.28f)
                    val innerRingColor = OrakniumGold.copy(alpha = 0.13f)

                    for (level in 1..4) {
                        val levelRadius = radius * (level / 4f)
                        val wp = webPaths[level - 1]
                        wp.rewind()
                        for (i in 0 until count) {
                            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                            val x = cx + (levelRadius * cos(angle)).toFloat()
                            val y = cy + (levelRadius * sin(angle)).toFloat()
                            if (i == 0) wp.moveTo(x, y) else wp.lineTo(x, y)
                        }
                        wp.close()
                    }

                    val spokeEnds = Array(count) { i ->
                        val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        Offset(cx + radius * cosA, cy + radius * sinA)
                    }
                    val labelOffsets = Array(count) { i ->
                        val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                        val cosA = cos(angle).toFloat()
                        val sinA = sin(angle).toFloat()
                        Offset(cx + labelRadius * cosA, cy + labelRadius * sinA + labelBaselineAdjust)
                    }

                    if (hasSecondary) {
                        secondaryPath.rewind()
                        for (i in 0 until count) {
                            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                            val ratio = ((data.axes[i].secondaryValue ?: 0f) / maxVal).coerceIn(0f, 1f)
                            val x = cx + (radius * ratio * cos(angle)).toFloat()
                            val y = cy + (radius * ratio * sin(angle)).toFloat()
                            if (i == 0) secondaryPath.moveTo(x, y) else secondaryPath.lineTo(x, y)
                        }
                        secondaryPath.close()
                    }

                    primaryPath.rewind()
                    val vertexOffsets = Array(count) { i ->
                        val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                        val ratio = (data.axes[i].value / maxVal).coerceIn(0f, 1f)
                        val x = cx + (radius * ratio * cos(angle)).toFloat()
                        val y = cy + (radius * ratio * sin(angle)).toFloat()
                        if (i == 0) primaryPath.moveTo(x, y) else primaryPath.lineTo(x, y)
                        Offset(x, y)
                    }
                    primaryPath.close()

                    val primaryFillBrush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.38f),
                            accentColor.copy(alpha = 0.14f)
                        ),
                        center = centerOffset,
                        radius = radius
                    )
                    val secondaryFillColor = secondaryColor.copy(alpha = 0.14f)
                    val secondaryStrokeColor = secondaryColor.copy(alpha = 0.85f)
                    val selectedVertexRadius = 5.5.dp.toPx()
                    val defaultVertexRadius = 3.8.dp.toPx()

                    onDrawBehind {
                        for (level in 1..4) {
                            drawPath(
                                path = webPaths[level - 1],
                                color = if (level == 4) outerRingColor else innerRingColor,
                                style = webRingStroke
                            )
                        }

                        for (i in 0 until count) {
                            drawLine(
                                color = spokeColor,
                                start = centerOffset,
                                end = spokeEnds[i],
                                strokeWidth = webRingStroke.width
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                data.axes[i].label,
                                labelOffsets[i].x,
                                labelOffsets[i].y,
                                labelTextPaint
                            )
                        }

                        if (hasSecondary) {
                            drawPath(path = secondaryPath, color = secondaryFillColor)
                            drawPath(
                                path = secondaryPath,
                                color = secondaryStrokeColor,
                                style = secondaryStroke
                            )
                        }

                        drawPath(path = primaryPath, brush = primaryFillBrush)
                        drawPath(path = primaryPath, color = accentColor, style = polygonStroke)

                        for (i in 0 until count) {
                            val isSelected = i == selectedAxisIndex
                            drawCircle(
                                color = if (isSelected) OrakniumTextPrimary else accentColor,
                                radius = if (isSelected) selectedVertexRadius else defaultVertexRadius,
                                center = vertexOffsets[i]
                            )
                        }
                    }
                }
        )

        if (selectedAxisIndex in data.axes.indices) {
            val selected = data.axes[selectedAxisIndex]
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            ) {
                Text(
                    text = "${selected.label}: ${formatNumericValue(selected.value, platformLocale)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * 60 fps Smooth Trend Line Chart with cubic Bézier interpolation, area gradient,
 * optional reference dashed line, tap-to-inspect point marker, and TalkBack summary.
 */
@Composable
fun MysticTrendLineChart(
    data: TrendSeriesData,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumCyan,
    valueFormatter: (Float) -> String = { formatNumericValue(it) }
) {
    if (data.points.isEmpty()) return

    var selectedIndex by remember(data) { mutableIntStateOf(-1) }
    val density = LocalDensity.current
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val a11yPrefix = stringResource(id = R.string.a11y_chart_trend_prefix)
    val a11yEmpty = stringResource(id = R.string.a11y_chart_empty)
    val a11yDesc = remember(data, a11yPrefix, a11yEmpty, platformLocale) {
        ChartAccessibilityFormatter.formatTrendChartDescription(
            prefix = a11yPrefix,
            emptyLabel = a11yEmpty,
            data = data,
            locale = platformLocale,
            valueFormatter = valueFormatter
        )
    }

    val labelPaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextSecondary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 10.sp.toPx() }
            isAntiAlias = true
        }
    }
    val lineStroke = remember(density) {
        Stroke(width = with(density) { 2.4.dp.toPx() }, cap = StrokeCap.Round)
    }
    val refDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }
    val curvePath = remember { Path() }
    val fillPath = remember { Path() }

    val minVal = data.minValue
    val maxVal = data.maxValue.coerceAtLeast(minVal + 0.001f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = a11yDesc },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .pointerInput(data) {
                    detectTapGestures { tapOffset ->
                        val points = data.points
                        if (points.isEmpty()) return@detectTapGestures
                        val leftPad = 12.dp.toPx()
                        val rightPad = 12.dp.toPx()
                        val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val stepX = if (points.size > 1) usableWidth / (points.size - 1) else 0f
                        val idx = if (points.size == 1) {
                            0
                        } else {
                            ((tapOffset.x - leftPad) / stepX).toInt().coerceIn(0, points.lastIndex)
                        }
                        selectedIndex = idx
                    }
                }
                .drawWithCache {
                    val leftPad = 14.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val topPad = 12.dp.toPx()
                    val bottomPad = 24.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                    val guideColor = OrakniumGold.copy(alpha = 0.12f)
                    val guideStrokeW = 1.dp.toPx()
                    val refColor = OrakniumGold.copy(alpha = 0.55f)
                    val refStrokeW = 1.2.dp.toPx()

                    val refY = data.referenceLineValue?.let { refVal ->
                        val norm = ((refVal - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        topPad + chartH * (1f - norm)
                    }

                    val pts = data.points
                    val coords = Array(pts.size) { idx ->
                        val pt = pts[idx]
                        val x = if (pts.size == 1) {
                            leftPad + chartW / 2f
                        } else {
                            leftPad + (chartW * idx / (pts.size - 1))
                        }
                        val norm = ((pt.value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        val y = topPad + chartH * (1f - norm)
                        Offset(x, y)
                    }

                    val hasCurve = coords.size >= 2
                    if (hasCurve) {
                        curvePath.rewind()
                        fillPath.rewind()
                        curvePath.moveTo(coords[0].x, coords[0].y)
                        fillPath.moveTo(coords[0].x, topPad + chartH)
                        fillPath.lineTo(coords[0].x, coords[0].y)

                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val midX = (p0.x + p1.x) / 2f
                            curvePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                        fillPath.lineTo(coords[coords.lastIndex].x, topPad + chartH)
                        fillPath.close()
                    }

                    val fillBrush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.34f),
                            accentColor.copy(alpha = 0.02f)
                        ),
                        startY = topPad,
                        endY = topPad + chartH
                    )

                    val labelIndices = when {
                        pts.size <= 4 -> pts.indices.toList()
                        else -> listOf(0, pts.lastIndex / 2, pts.lastIndex).distinct()
                    }
                    val labelY = size.height - 4.dp.toPx()
                    val selectedPtRadius = 5.5.dp.toPx()
                    val defaultPtRadius = 3.dp.toPx()
                    val rightEdge = size.width - rightPad

                    onDrawBehind {
                        for (step in 0..2) {
                            val y = topPad + chartH * (step / 2f)
                            drawLine(
                                color = guideColor,
                                start = Offset(leftPad, y),
                                end = Offset(rightEdge, y),
                                strokeWidth = guideStrokeW
                            )
                        }

                        if (refY != null) {
                            drawLine(
                                color = refColor,
                                start = Offset(leftPad, refY),
                                end = Offset(rightEdge, refY),
                                strokeWidth = refStrokeW,
                                pathEffect = refDashEffect
                            )
                        }

                        if (hasCurve) {
                            drawPath(path = fillPath, brush = fillBrush)
                            drawPath(path = curvePath, color = accentColor, style = lineStroke)
                        }

                        for (idx in coords.indices) {
                            val isSelected = idx == selectedIndex
                            drawCircle(
                                color = if (isSelected) OrakniumGold else accentColor,
                                radius = if (isSelected) selectedPtRadius else defaultPtRadius,
                                center = coords[idx]
                            )
                        }

                        for (i in 0 until labelIndices.size) {
                            val idx = labelIndices[i]
                            drawContext.canvas.nativeCanvas.drawText(
                                pts[idx].label,
                                coords[idx].x,
                                labelY,
                                labelPaint
                            )
                        }
                    }
                }
        )

        if (selectedIndex in data.points.indices) {
            val pt = data.points[selectedIndex]
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
            ) {
                Text(
                    text = "${pt.label} : ${valueFormatter(pt.value)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * 60 fps Histogram Chart with adjacent rounded bars, cached geometry & brushes,
 * optional theoretical overlay, and TalkBack accessibility summary.
 */
@Composable
fun MysticHistogramChart(
    data: HistogramData,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold
) {
    if (data.bins.isEmpty()) return

    val density = LocalDensity.current
    val a11yPrefix = stringResource(id = R.string.a11y_chart_histogram_prefix)
    val a11yEmpty = stringResource(id = R.string.a11y_chart_empty)
    val a11yDesc = remember(data, a11yPrefix, a11yEmpty) {
        ChartAccessibilityFormatter.formatHistogramDescription(
            prefix = a11yPrefix,
            emptyLabel = a11yEmpty,
            data = data
        )
    }

    val countPaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextPrimary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }
    val binLabelPaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextSecondary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 11.sp.toPx() }
            isAntiAlias = true
        }
    }
    val maxCount = remember(data) {
        val maxActual = data.bins.maxOfOrNull { it.count }?.toFloat() ?: 1f
        val maxTheo = data.bins.mapNotNull { it.theoreticalCount }.maxOrNull() ?: 0f
        maxOf(maxActual, maxTheo, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .semantics { contentDescription = a11yDesc }
            .drawWithCache {
                val bins = data.bins
                val count = bins.size
                val spacing = 6.dp.toPx()
                val topPad = 20.dp.toPx()
                val bottomPad = 24.dp.toPx()
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val totalSpacing = spacing * (count - 1).coerceAtLeast(0)
                val barWidth = ((size.width - totalSpacing) / count).coerceAtLeast(2f)
                val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                val minBarHeightPx = 2.dp.toPx()
                val countOffsetPx = 5.dp.toPx()
                val minCountYPx = 12.dp.toPx()
                val theoRadiusPx = 3.5.dp.toPx()
                val binLabelY = size.height - 4.dp.toPx()

                val gradientColors = listOf(OrakniumGoldBright, accentColor, OrakniumDarkGold)
                val cachedBars = Array(count) { idx ->
                    val bin = bins[idx]
                    val left = idx * (barWidth + spacing)
                    val barH = (bin.count.toFloat() / maxCount) * chartH
                    val topY = topPad + (chartH - barH)
                    val centerX = left + barWidth / 2f
                    val barBrush = Brush.verticalGradient(
                        colors = gradientColors,
                        startY = topY,
                        endY = topPad + chartH
                    )
                    val theoCenter = bin.theoreticalCount?.let { theo ->
                        Offset(centerX, topPad + chartH - (theo / maxCount) * chartH)
                    }
                    CachedHistogramBar(
                        topLeft = Offset(left, topY),
                        size = Size(barWidth, barH.coerceAtLeast(minBarHeightPx)),
                        brush = barBrush,
                        centerX = centerX,
                        countLabel = if (bin.count > 0) bin.count.toString() else null,
                        countLabelY = (topY - countOffsetPx).coerceAtLeast(minCountYPx),
                        theoCenter = theoCenter,
                        binLabel = bin.label
                    )
                }

                onDrawBehind {
                    for (i in cachedBars.indices) {
                        val bar = cachedBars[i]
                        drawRoundRect(
                            brush = bar.brush,
                            topLeft = bar.topLeft,
                            size = bar.size,
                            cornerRadius = corner
                        )
                        bar.countLabel?.let { label ->
                            drawContext.canvas.nativeCanvas.drawText(
                                label,
                                bar.centerX,
                                bar.countLabelY,
                                countPaint
                            )
                        }
                        bar.theoCenter?.let { center ->
                            drawCircle(
                                color = OrakniumCyan,
                                radius = theoRadiusPx,
                                center = center
                            )
                        }
                        drawContext.canvas.nativeCanvas.drawText(
                            bar.binLabel,
                            bar.centerX,
                            binLabelY,
                            binLabelPaint
                        )
                    }
                }
            }
    )
}

private class CachedHistogramBar(
    val topLeft: Offset,
    val size: Size,
    val brush: Brush,
    val centerX: Float,
    val countLabel: String?,
    val countLabelY: Float,
    val theoCenter: Offset?,
    val binLabel: String
)

/**
 * Horizontal proportional ratio bar with wrapped color legend pills and TalkBack summary.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MysticStackedBarChart(
    data: StackedBarData,
    modifier: Modifier = Modifier,
    segmentColors: List<Color> = OrakniumChartPalette
) {
    val indexedNonZero = remember(data) {
        data.segments.withIndex().filter { it.value.count > 0 }
    }
    if (data.segments.isEmpty()) return
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val a11yPrefix = stringResource(id = R.string.a11y_chart_stacked_prefix)
    val a11yEmpty = stringResource(id = R.string.a11y_chart_empty)
    val a11yDesc = remember(data, a11yPrefix, a11yEmpty, platformLocale) {
        ChartAccessibilityFormatter.formatStackedBarDescription(
            prefix = a11yPrefix,
            emptyLabel = a11yEmpty,
            data = data,
            locale = platformLocale
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = a11yDesc },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val barShape = RoundedCornerShape(50)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(barShape)
                .background(OrakniumSurfaceElevated)
                .border(1.dp, OrakniumGold.copy(alpha = 0.3f), barShape)
        ) {
            if (indexedNonZero.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(OrakniumSurfaceElevated)
                )
            } else {
                indexedNonZero.forEach { (origIndex, segment) ->
                    val color = segmentColors[origIndex % segmentColors.size]
                    Box(
                        modifier = Modifier
                            .weight(segment.count.toFloat().coerceAtLeast(0.01f))
                            .height(18.dp)
                            .background(color)
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            data.segments.forEachIndexed { idx, segment ->
                val color = segmentColors[idx % segmentColors.size]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format(
                            platformLocale,
                            "%s: %d (%.0f%%)",
                            segment.label,
                            segment.count,
                            segment.percentage
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumTextPrimary
                    )
                }
            }
        }
    }
}

/**
 * Ranked horizontal bar list ideal for Top-N symbols, answers, dice sets, or moves.
 */
@Composable
fun MysticHorizontalBarChart(
    items: List<HorizontalBarItem>,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold
) {
    if (items.isEmpty()) return
    val maxCount = remember(items) { items.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1 }
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]
    val barBrush = remember(accentColor) {
        Brush.horizontalGradient(
            colors = listOf(accentColor.copy(alpha = 0.72f), accentColor)
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val fraction = (item.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = OrakniumTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(
                            platformLocale,
                            "%d (%.1f%%)",
                            item.count,
                            item.percentage
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OrakniumSurfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barBrush)
                    )
                }
            }
        }
    }
}

private fun formatNumericValue(
    value: Float,
    locale: Locale = Locale.getDefault()
): String {
    val intVal = value.toInt()
    return if (value == intVal.toFloat()) {
        intVal.toString()
    } else {
        String.format(locale, "%.1f", value)
    }
}
