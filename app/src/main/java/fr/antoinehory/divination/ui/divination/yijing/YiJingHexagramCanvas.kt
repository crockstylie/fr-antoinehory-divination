package fr.antoinehory.divination.ui.divination.yijing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineValue
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Hardware-accelerated cached Canvas renderer for Yi Jing Trigrams (3 lines) and Hexagrams (6 lines),
 * always drawn strictly **bottom-to-top** (line 1 at bottom, line 6 at top).
 *
 * - Solid Yang bars (`7`, `9`) render as continuous horizontal bars.
 * - Broken Yin bars (`6`, `8`) render as twin horizontal segments with a clean center break.
 * - Mutant lines draw a right-margin glyph (`×` for Old Yin `6`, `○` for Old Yang `9`).
 * - Uncast slots (`null`) render as subtle dashed ghost outlines when [showGhostSlots] is enabled.
 */
@Composable
fun YiJingHexagramCanvas(
    lines: List<YiJingLineValue?>,
    modifier: Modifier = Modifier,
    showGhostSlots: Boolean = true,
    showMutantMarkers: Boolean = true,
    focusLineNumbers: Set<Int> = emptySet(),
    accentColor: Color = OrakniumGold,
    mutantColor: Color = OrakniumCyan,
    ghostColor: Color = OrakniumTextSecondary.copy(alpha = 0.25f)
) {
    val normalizedLines = if (lines.isEmpty()) List(6) { null } else lines
    val yangLabel = stringResource(id = R.string.stats_yijing_yang_short)
    val yinLabel = stringResource(id = R.string.stats_yijing_yin_short)
    val lineSummary = normalizedLines.mapIndexed { idx, line ->
        val polarity = when {
            line == null -> "—"
            line.isYang -> yangLabel
            else -> yinLabel
        }
        val mutantSuffix = if (line?.isMutant == true) " (${line.numericValue})" else ""
        "${idx + 1}:$polarity$mutantSuffix"
    }.joinToString(", ")
    val a11yDescription = stringResource(id = R.string.a11y_yijing_hexagram_lines_fmt, lineSummary)

    Box(
        modifier = modifier
            .semantics { contentDescription = a11yDescription }
            .drawWithCache {
            val count = normalizedLines.size
            val hasMarkers = showMutantMarkers && normalizedLines.any { it?.isMutant == true }
            val hasFocusDots = focusLineNumbers.isNotEmpty()

            val leftMargin = if (hasFocusDots) size.width * 0.11f else 0f
            val rightMargin = if (hasMarkers) size.width * 0.18f else 0f
            val barAreaWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(12f)
            val barStartX = leftMargin
            val yinGap = barAreaWidth * 0.18f
            val halfBarWidth = (barAreaWidth - yinGap) / 2f

            val extraTrigramGap = if (count == 6) size.height * 0.06f else 0f
            val verticalPadding = size.height * 0.05f
            val usableHeight = (size.height - 2f * verticalPadding - extraTrigramGap).coerceAtLeast(12f)
            val step = usableHeight / count
            val barHeight = (step * 0.56f).coerceIn(3f, 16f)
            val corner = CornerRadius(barHeight / 2f, barHeight / 2f)
            val ghostStroke = Stroke(
                width = (barHeight * 0.22f).coerceIn(1f, 2.2f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
            val markerStrokeWidth = (barHeight * 0.30f).coerceIn(1.5f, 3.2f)
            val markerStroke = Stroke(width = markerStrokeWidth, cap = StrokeCap.Round)

            onDrawBehind {
                for (index in 0 until count) {
                    // Bottom-to-top mapping: index 0 is bottom slot, count - 1 is top slot
                    val visualRowFromTop = (count - 1) - index
                    val trigramOffset = if (count == 6 && index < 3) extraTrigramGap else 0f
                    val centerY = verticalPadding + visualRowFromTop * step + step * 0.5f + trigramOffset
                    val topY = centerY - barHeight / 2f
                    val lineNumber = index + 1
                    val isFocus = lineNumber in focusLineNumbers
                    val value = normalizedLines[index]

                    if (value == null) {
                        if (showGhostSlots) {
                            drawRoundRect(
                                color = ghostColor,
                                topLeft = Offset(barStartX, topY),
                                size = Size(barAreaWidth, barHeight),
                                cornerRadius = corner,
                                style = ghostStroke
                            )
                        }
                        continue
                    }

                    val lineColor = when {
                        value.isMutant -> mutantColor
                        isFocus -> accentColor
                        focusLineNumbers.isNotEmpty() -> accentColor.copy(alpha = 0.72f)
                        else -> accentColor
                    }

                    if (isFocus) {
                        val dotRadius = (barHeight * 0.38f).coerceIn(2.5f, 5f)
                        drawCircle(
                            color = mutantColor,
                            radius = dotRadius,
                            center = Offset(leftMargin * 0.45f, centerY)
                        )
                    }

                    if (value.isYang) {
                        drawRoundRect(
                            color = lineColor,
                            topLeft = Offset(barStartX, topY),
                            size = Size(barAreaWidth, barHeight),
                            cornerRadius = corner
                        )
                    } else {
                        drawRoundRect(
                            color = lineColor,
                            topLeft = Offset(barStartX, topY),
                            size = Size(halfBarWidth, barHeight),
                            cornerRadius = corner
                        )
                        drawRoundRect(
                            color = lineColor,
                            topLeft = Offset(barStartX + halfBarWidth + yinGap, topY),
                            size = Size(halfBarWidth, barHeight),
                            cornerRadius = corner
                        )
                    }

                    if (showMutantMarkers && value.isMutant) {
                        val markerCenterX = barStartX + barAreaWidth + rightMargin * 0.55f
                        val radius = (barHeight * 0.52f).coerceIn(3f, rightMargin * 0.32f)
                        if (value == YiJingLineValue.OLD_YANG) {
                            drawCircle(
                                color = mutantColor,
                                radius = radius,
                                center = Offset(markerCenterX, centerY),
                                style = markerStroke
                            )
                        } else {
                            drawLine(
                                color = mutantColor,
                                start = Offset(markerCenterX - radius, centerY - radius),
                                end = Offset(markerCenterX + radius, centerY + radius),
                                strokeWidth = markerStrokeWidth,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = mutantColor,
                                start = Offset(markerCenterX - radius, centerY + radius),
                                end = Offset(markerCenterX + radius, centerY - radius),
                                strokeWidth = markerStrokeWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    )
}

/**
 * Convenience Canvas wrapper accepting static boolean polarities (`true = Yang`, `false = Yin`)
 * for Codex entries, trigram badges, nuclear/opposite previews, and perspective hexagrams.
 */
@Composable
fun YiJingPolarityLinesCanvas(
    linesYang: List<Boolean>,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold
) {
    val mapped = linesYang.map { isYang ->
        if (isYang) YiJingLineValue.YOUNG_YANG else YiJingLineValue.YOUNG_YIN
    }
    Box(modifier = modifier) {
        YiJingHexagramCanvas(
            lines = mapped,
            modifier = Modifier.fillMaxSize(),
            showGhostSlots = false,
            showMutantMarkers = false,
            accentColor = accentColor
        )
    }
}
