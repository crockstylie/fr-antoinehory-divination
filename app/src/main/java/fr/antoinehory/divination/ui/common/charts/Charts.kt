package fr.antoinehory.divination.ui.common.charts

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.data.model.GameType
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
 * Horizontally scrollable golden gradient bar chart visualizing global distribution across modules,
 * with 2-line wrapped labels and count badges visible even on short bars.
 */
@Composable
fun GlobalDistributionChart(
    chartEntries: List<GameGlobalShareEntry>,
    modifier: Modifier = Modifier,
    onBarClick: ((GameType) -> Unit)? = null
) {
    if (chartEntries.isEmpty()) return

    val density = LocalDensity.current
    val valueTextColorInBar = Color(0xFF1A0A00)
    val valueTextPaintInBar = remember(valueTextColorInBar, density) {
        AndroidPaint().apply {
            color = valueTextColorInBar.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 12.sp.toPx() }
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }
    val valueTextPaintAboveBar = remember(density) {
        AndroidPaint().apply {
            color = OrakniumGoldBright.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 12.sp.toPx() }
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }

    val topPaddingPx = with(density) { 22.dp.toPx() }
    val valueTextMarginFromBarPx = with(density) { 6.dp.toPx() }
    val cornerRadiusPx = with(density) { 10.dp.toPx() }
    val minVisibleBarHeightPx = with(density) { 4.dp.toPx() }
    val textBounds = remember { android.graphics.Rect() }
    val maxPercentage = remember(chartEntries) {
        chartEntries.maxOfOrNull { it.sharePercentage }?.takeIf { it > 0f } ?: 1f
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        chartEntries.forEach { entry ->
            val slotModifier = if (onBarClick != null) {
                Modifier
                    .width(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBarClick(entry.gameType) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            } else {
                Modifier
                    .width(84.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            }

            Column(
                modifier = slotModifier,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                ) {
                    val barAreaHeight = (size.height - topPaddingPx).coerceAtLeast(1f)
                    val rawHeight = (entry.sharePercentage / maxPercentage) * barAreaHeight
                    val barHeight = if (entry.totalPlaysForGame > 0) {
                        rawHeight.coerceAtLeast(minVisibleBarHeightPx)
                    } else {
                        0f
                    }
                    val barTopY = size.height - barHeight
                    val barWidth = (size.width * 0.68f).coerceAtLeast(18.dp.toPx())
                    val barLeft = (size.width - barWidth) / 2f

                    val barBrush = Brush.verticalGradient(
                        colors = listOf(OrakniumGoldBright, OrakniumGold, OrakniumDarkGold),
                        startY = barTopY,
                        endY = size.height
                    )

                    if (barHeight > 0f) {
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(x = barLeft, y = barTopY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                        )
                    }

                    val valueText = entry.totalPlaysForGame.toString()
                    valueTextPaintInBar.getTextBounds(valueText, 0, valueText.length, textBounds)
                    val valueTextHeight = textBounds.height()
                    val centerX = size.width / 2f

                    if (barHeight > valueTextHeight + (2 * valueTextMarginFromBarPx)) {
                        val baselineY = size.height - valueTextMarginFromBarPx - textBounds.bottom
                        drawContext.canvas.nativeCanvas.drawText(
                            valueText,
                            centerX,
                            baselineY,
                            valueTextPaintInBar
                        )
                    } else {
                        val baselineY = (barTopY - valueTextMarginFromBarPx)
                            .coerceAtLeast(valueTextHeight.toFloat() + 2f)
                        drawContext.canvas.nativeCanvas.drawText(
                            valueText,
                            centerX,
                            baselineY,
                            valueTextPaintAboveBar
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = entry.gameDisplayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
