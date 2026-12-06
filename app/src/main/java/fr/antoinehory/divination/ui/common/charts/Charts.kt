package fr.antoinehory.divination.ui.common.charts

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumChartPalette
import fr.antoinehory.divination.ui.theme.OrakniumDarkGold
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.GameGlobalShareEntry
import fr.antoinehory.divination.viewmodels.StatItem

/**
 * Generates high-contrast slice & legend colors for a list of [StatItem]s.
 * Cycles through [OrakniumChartPalette] so even small slices remain clearly visible
 * against the dark violet background.
 */
fun getStatItemColors(
    statItems: List<StatItem>,
    startColor: Color = OrakniumGold,
    endColor: Color = OrakniumBackground
): Map<String, Color> {
    if (statItems.isEmpty()) return emptyMap()
    val sortedItems = statItems.sortedByDescending { it.percentage }
    val colors = mutableMapOf<String, Color>()
    val paletteSize = OrakniumChartPalette.size
    sortedItems.forEachIndexed { index, item ->
        val color = if (index < paletteSize) {
            OrakniumChartPalette[index]
        } else {
            val base = OrakniumChartPalette[index % paletteSize]
            lerp(base, startColor.takeIf { it != endColor } ?: OrakniumGoldBright, 0.28f)
        }
        colors[item.resultKey] = color
    }
    return colors
}

/**
 * Donut-style Mystic Pie Chart displaying result distributions with high-contrast colors.
 */
@Composable
fun GameResultPieChart(
    statItems: List<StatItem>,
    modifier: Modifier = Modifier,
    borderColor: Color = OrakniumGold.copy(alpha = 0.7f),
    borderWidthDp: Dp = 1.5.dp
) {
    if (statItems.isEmpty()) return

    val sortedItems = remember(statItems) { statItems.sortedByDescending { it.percentage } }
    val itemColors = remember(sortedItems) { getStatItemColors(sortedItems) }
    val totalCount = remember(sortedItems) { sortedItems.sumOf { it.count }.toFloat().coerceAtLeast(0.001f) }
    val density = LocalDensity.current
    val borderWidthPx = with(density) { borderWidthDp.toPx() }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var currentStartAngle = -90f
            sortedItems.forEach { item ->
                val sweepAngle = (item.count.toFloat() / totalCount) * 360f
                val sliceColor = itemColors[item.resultKey] ?: OrakniumGold
                if (sweepAngle > 0f) {
                    drawArc(
                        color = sliceColor,
                        startAngle = currentStartAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true
                    )
                }
                currentStartAngle += sweepAngle
            }

            // Inner mystic donut cutout for cleaner legibility
            drawCircle(
                color = OrakniumBackground,
                radius = size.minDimension * 0.24f
            )
            drawCircle(
                color = borderColor.copy(alpha = 0.45f),
                radius = size.minDimension * 0.24f,
                style = Stroke(width = borderWidthPx)
            )

            if (borderWidthPx > 0f) {
                drawArc(
                    color = borderColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = borderWidthPx)
                )
            }
        }
    }
}

/**
 * Rounded golden gradient bar chart visualizing global distribution across mini-games.
 */
@Composable
fun GlobalDistributionChart(
    chartEntries: List<GameGlobalShareEntry>,
    modifier: Modifier = Modifier,
    onBarClick: ((fr.antoinehory.divination.data.model.GameType) -> Unit)? = null
) {
    if (chartEntries.isEmpty()) return

    val density = LocalDensity.current
    val gameNameTextColor = OrakniumTextSecondary
    val gameNameTextPaint = remember(gameNameTextColor, density) {
        AndroidPaint().apply {
            color = gameNameTextColor.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 12.sp.toPx() }
            isAntiAlias = true
        }
    }

    val valueTextColorInBar = Color(0xFF1A0A00)
    val valueTextPaint = remember(valueTextColorInBar, density) {
        AndroidPaint().apply {
            color = valueTextColorInBar.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 12.sp.toPx() }
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }

    val bottomPaddingForGameName = with(density) { 26.dp.toPx() }
    val topPadding = with(density) { 8.dp.toPx() }
    val spacingBetweenBars = with(density) { 10.dp.toPx() }
    val valueTextMarginFromBarBottomPx = with(density) { 6.dp.toPx() }
    val gameNameOffsetY = with(density) { 16.dp.toPx() }
    val cornerRadiusPx = with(density) { 10.dp.toPx() }
    val textBounds = remember { android.graphics.Rect() }

    val tapModifier = if (onBarClick != null) {
        Modifier.pointerInput(chartEntries, onBarClick) {
            detectTapGestures { tapOffset ->
                val numBars = chartEntries.size
                if (numBars == 0) return@detectTapGestures
                val totalSpacing = spacingBetweenBars * (numBars - 1).coerceAtLeast(0)
                val barWidth = (size.width - totalSpacing) / numBars
                if (barWidth <= 0f) return@detectTapGestures
                val slotWidth = barWidth + spacingBetweenBars
                val tappedIndex = (tapOffset.x / slotWidth).toInt().coerceIn(0, numBars - 1)
                onBarClick(chartEntries[tappedIndex].gameType)
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .then(tapModifier)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val numBars = chartEntries.size
        val totalSpacing = spacingBetweenBars * (numBars - 1).coerceAtLeast(0)
        val barWidth = if (numBars > 0) (canvasWidth - totalSpacing) / numBars else 0f

        if (barWidth <= 0f && numBars > 0) return@Canvas

        val maxPercentage = chartEntries.maxOfOrNull { it.sharePercentage }?.takeIf { it > 0f } ?: 1f
        val chartAreaHeight = canvasHeight - topPadding - bottomPaddingForGameName
        if (chartAreaHeight <= 0f) return@Canvas

        chartEntries.forEachIndexed { index, entry ->
            val barHeight = (entry.sharePercentage / maxPercentage) * chartAreaHeight
            val barLeft = index * (barWidth + spacingBetweenBars)
            val barTopY = canvasHeight - bottomPaddingForGameName - barHeight
            val barBottomY = canvasHeight - bottomPaddingForGameName

            val barBrush = Brush.verticalGradient(
                colors = listOf(OrakniumGoldBright, OrakniumGold, OrakniumDarkGold),
                startY = barTopY,
                endY = barBottomY
            )

            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(x = barLeft, y = barTopY),
                size = Size(barWidth.coerceAtLeast(0f), barHeight.coerceAtLeast(0f)),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
            )

            val valueText = entry.totalPlaysForGame.toString()
            valueTextPaint.getTextBounds(valueText, 0, valueText.length, textBounds)
            val valueTextHeight = textBounds.height()

            if (barHeight > valueTextHeight + (2 * valueTextMarginFromBarBottomPx)) {
                val valueTextBaselineY = barBottomY - valueTextMarginFromBarBottomPx - textBounds.bottom
                drawContext.canvas.nativeCanvas.drawText(
                    valueText,
                    barLeft + barWidth / 2f,
                    valueTextBaselineY,
                    valueTextPaint
                )
            }

            val gameNameBaselineY = canvasHeight - bottomPaddingForGameName + gameNameOffsetY
            drawContext.canvas.nativeCanvas.drawText(
                entry.gameDisplayName,
                barLeft + barWidth / 2f,
                gameNameBaselineY,
                gameNameTextPaint
            )
        }
    }
}
