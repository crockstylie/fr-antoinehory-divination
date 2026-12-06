package fr.antoinehory.divination.ui.common.charts

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * optional secondary comparison series, and tap-to-inspect vertex tooltip.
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
    val webPath = remember { Path() }
    val maxVal = data.maxValue.coerceAtLeast(1f)
    val hasSecondary = remember(data) { data.axes.any { it.secondaryValue != null } }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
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
        ) {
            val count = data.axes.size
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)

            // Concentric polygonal web levels (25%, 50%, 75%, 100%)
            for (level in 1..4) {
                val levelRadius = radius * (level / 4f)
                webPath.reset()
                for (i in 0 until count) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                    val x = cx + (levelRadius * cos(angle)).toFloat()
                    val y = cy + (levelRadius * sin(angle)).toFloat()
                    if (i == 0) webPath.moveTo(x, y) else webPath.lineTo(x, y)
                }
                webPath.close()
                drawPath(
                    path = webPath,
                    color = OrakniumGold.copy(alpha = if (level == 4) 0.28f else 0.13f),
                    style = webRingStroke
                )
            }

            // Spokes & perimeter labels
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()
                drawLine(
                    color = OrakniumGold.copy(alpha = 0.16f),
                    start = Offset(cx, cy),
                    end = Offset(cx + radius * cosA, cy + radius * sinA),
                    strokeWidth = webRingStroke.width
                )
                val labelRadius = radius + 22.dp.toPx()
                val lx = cx + labelRadius * cosA
                val ly = cy + labelRadius * sinA + 4.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText(
                    data.axes[i].label,
                    lx,
                    ly,
                    labelTextPaint
                )
            }

            // Optional secondary comparison polygon
            if (hasSecondary) {
                secondaryPath.reset()
                for (i in 0 until count) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                    val ratio = ((data.axes[i].secondaryValue ?: 0f) / maxVal).coerceIn(0f, 1f)
                    val x = cx + (radius * ratio * cos(angle)).toFloat()
                    val y = cy + (radius * ratio * sin(angle)).toFloat()
                    if (i == 0) secondaryPath.moveTo(x, y) else secondaryPath.lineTo(x, y)
                }
                secondaryPath.close()
                drawPath(
                    path = secondaryPath,
                    color = secondaryColor.copy(alpha = 0.14f)
                )
                drawPath(
                    path = secondaryPath,
                    color = secondaryColor.copy(alpha = 0.85f),
                    style = secondaryStroke
                )
            }

            // Primary polygon fill & stroke
            primaryPath.reset()
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val ratio = (data.axes[i].value / maxVal).coerceIn(0f, 1f)
                val x = cx + (radius * ratio * cos(angle)).toFloat()
                val y = cy + (radius * ratio * sin(angle)).toFloat()
                if (i == 0) primaryPath.moveTo(x, y) else primaryPath.lineTo(x, y)
            }
            primaryPath.close()
            drawPath(
                path = primaryPath,
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.38f),
                        accentColor.copy(alpha = 0.14f)
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                )
            )
            drawPath(
                path = primaryPath,
                color = accentColor,
                style = polygonStroke
            )

            // Vertices
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val ratio = (data.axes[i].value / maxVal).coerceIn(0f, 1f)
                val x = cx + (radius * ratio * cos(angle)).toFloat()
                val y = cy + (radius * ratio * sin(angle)).toFloat()
                val isSelected = i == selectedAxisIndex
                drawCircle(
                    color = if (isSelected) OrakniumTextPrimary else accentColor,
                    radius = if (isSelected) 5.5.dp.toPx() else 3.8.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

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
                    text = "${selected.label}: ${formatNumericValue(selected.value)}",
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
 * optional reference dashed line, and tap-to-inspect point marker.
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
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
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
        ) {
            val leftPad = 14.dp.toPx()
            val rightPad = 14.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 24.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Horizontal guide lines
            for (step in 0..2) {
                val y = topPad + chartH * (step / 2f)
                drawLine(
                    color = OrakniumGold.copy(alpha = 0.12f),
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Optional reference line (e.g., 50% Coin Flip or Mean)
            data.referenceLineValue?.let { refVal ->
                val norm = ((refVal - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                val refY = topPad + chartH * (1f - norm)
                drawLine(
                    color = OrakniumGold.copy(alpha = 0.55f),
                    start = Offset(leftPad, refY),
                    end = Offset(size.width - rightPad, refY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = refDashEffect
                )
            }

            val pts = data.points
            val coords = pts.mapIndexed { idx, pt ->
                val x = if (pts.size == 1) leftPad + chartW / 2f else leftPad + (chartW * idx / (pts.size - 1))
                val norm = ((pt.value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                val y = topPad + chartH * (1f - norm)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                curvePath.reset()
                fillPath.reset()
                curvePath.moveTo(coords.first().x, coords.first().y)
                fillPath.moveTo(coords.first().x, topPad + chartH)
                fillPath.lineTo(coords.first().x, coords.first().y)

                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val midX = (p0.x + p1.x) / 2f
                    curvePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
                fillPath.lineTo(coords.last().x, topPad + chartH)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.34f),
                            accentColor.copy(alpha = 0.02f)
                        ),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )
                drawPath(
                    path = curvePath,
                    color = accentColor,
                    style = lineStroke
                )
            }

            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                drawCircle(
                    color = if (isSelected) OrakniumGold else accentColor,
                    radius = if (isSelected) 5.5.dp.toPx() else 3.dp.toPx(),
                    center = pt
                )
            }

            // Sparse X-axis labels (first, middle, last) to prevent crowding
            val labelIndices = when {
                pts.size <= 4 -> pts.indices.toList()
                else -> listOf(0, pts.lastIndex / 2, pts.lastIndex).distinct()
            }
            labelIndices.forEach { idx ->
                drawContext.canvas.nativeCanvas.drawText(
                    pts[idx].label,
                    coords[idx].x,
                    size.height - 4.dp.toPx(),
                    labelPaint
                )
            }
        }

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
 * 60 fps Histogram Chart with adjacent rounded bars, count labels, and optional theoretical overlay.
 */
@Composable
fun MysticHistogramChart(
    data: HistogramData,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold
) {
    if (data.bins.isEmpty()) return

    val density = LocalDensity.current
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

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
    ) {
        val bins = data.bins
        val count = bins.size
        val spacing = 6.dp.toPx()
        val topPad = 20.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val totalSpacing = spacing * (count - 1).coerceAtLeast(0)
        val barWidth = ((size.width - totalSpacing) / count).coerceAtLeast(2f)
        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

        bins.forEachIndexed { idx, bin ->
            val left = idx * (barWidth + spacing)
            val barH = (bin.count.toFloat() / maxCount) * chartH
            val topY = topPad + (chartH - barH)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(OrakniumGoldBright, accentColor, OrakniumDarkGold),
                    startY = topY,
                    endY = topPad + chartH
                ),
                topLeft = Offset(left, topY),
                size = Size(barWidth, barH.coerceAtLeast(2.dp.toPx())),
                cornerRadius = corner
            )

            if (bin.count > 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    bin.count.toString(),
                    left + barWidth / 2f,
                    (topY - 5.dp.toPx()).coerceAtLeast(12.dp.toPx()),
                    countPaint
                )
            }

            bin.theoreticalCount?.let { theo ->
                val theoY = topPad + chartH - (theo / maxCount) * chartH
                drawCircle(
                    color = OrakniumCyan,
                    radius = 3.5.dp.toPx(),
                    center = Offset(left + barWidth / 2f, theoY)
                )
            }

            drawContext.canvas.nativeCanvas.drawText(
                bin.label,
                left + barWidth / 2f,
                size.height - 4.dp.toPx(),
                binLabelPaint
            )
        }
    }
}

/**
 * Horizontal proportional ratio bar with wrapped color legend pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MysticStackedBarChart(
    data: StackedBarData,
    modifier: Modifier = Modifier,
    segmentColors: List<Color> = OrakniumChartPalette
) {
    val nonZero = remember(data) { data.segments.filter { it.count > 0 } }
    if (data.segments.isEmpty()) return
    val locales = LocalConfiguration.current.locales
    val platformLocale = if (locales.isEmpty) Locale.ROOT else locales[0]

    Column(
        modifier = modifier.fillMaxWidth(),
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
            if (nonZero.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .background(OrakniumSurfaceElevated)
                )
            } else {
                nonZero.forEachIndexed { idx, segment ->
                    val origIndex = data.segments.indexOf(segment).coerceAtLeast(idx)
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val fraction = (item.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(accentColor.copy(alpha = 0.72f), accentColor)
                                )
                            )
                    )
                }
            }
        }
    }
}

private fun formatNumericValue(value: Float): String {
    val intVal = value.toInt()
    return if (value == intVal.toFloat()) {
        intVal.toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}
