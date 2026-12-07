package fr.antoinehory.divination.ui.divination.numerology

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Crisp geometric badge Canvas for a Numerology number (`1..9`, `11/2`, `22/4`, `33/6`)
 * or Karmic Debt (`13/4`, `14/5`, `16/7`, `19/1`).
 * Used inside Codex tiles, detail dialogs, zoom lightbox, and result medallions.
 */
@Composable
fun NumerologyNumberBadgeCanvas(
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold,
    isMasterOrKarmic: Boolean = false
) {
    val badgeDesc = stringResource(id = R.string.a11y_num_badge_fmt, label)
    val density = LocalDensity.current
    val ringStroke = remember(density) { Stroke(width = with(density) { 1.6.dp.toPx() }) }
    val innerStroke = remember(density) { Stroke(width = with(density) { 1.0.dp.toPx() }) }
    val textPaint = remember(density, accentColor) {
        AndroidPaint().apply {
            color = accentColor.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }
    val trianglePath = remember { Path() }

    key(label, accentColor, isMasterOrKarmic) {
        Spacer(
            modifier = modifier
                .semantics { contentDescription = badgeDesc }
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = (minOf(size.width, size.height) * 0.45f).coerceAtLeast(1f)
                    val bgBrush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isMasterOrKarmic) 0.28f else 0.16f),
                            OrakniumBackground.copy(alpha = 0.85f)
                        ),
                        center = Offset(cx, cy),
                        radius = radius
                    )
                    val innerR = radius * 0.78f
                    trianglePath.rewind()
                    val vertices = if (isMasterOrKarmic) 6 else 3
                    for (i in 0 until vertices) {
                        val angle = (-PI / 2.0) + (2.0 * PI * i / vertices)
                        val vx = cx + (innerR * cos(angle)).toFloat()
                        val vy = cy + (innerR * sin(angle)).toFloat()
                        if (i == 0) trianglePath.moveTo(vx, vy) else trianglePath.lineTo(vx, vy)
                    }
                    trianglePath.close()

                    val fontFactor = when {
                        label.length >= 4 -> 0.34f
                        label.length >= 3 -> 0.38f
                        else -> 0.56f
                    }
                    textPaint.color = accentColor.toArgb()
                    textPaint.textSize = (minOf(size.width, size.height) * fontFactor).coerceAtLeast(10f)
                    val metrics = textPaint.fontMetrics
                    val baseline = cy - (metrics.ascent + metrics.descent) / 2f
                    val ringColor = accentColor.copy(alpha = 0.82f)
                    val innerColor = accentColor.copy(alpha = 0.28f)

                    onDrawBehind {
                        drawCircle(
                            brush = bgBrush,
                            radius = radius,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = ringColor,
                            radius = radius,
                            center = Offset(cx, cy),
                            style = ringStroke
                        )
                        drawPath(
                            path = trianglePath,
                            color = innerColor,
                            style = innerStroke
                        )
                        drawContext.canvas.nativeCanvas.drawText(label, cx, baseline, textPaint)
                    }
                }
        )
    }
}

/**
 * Interactive Pythagorean Sacred Mandala plotting the 4 core pillars:
 * Center: Life Path (or Guide/Total)
 * Top: Soul Urge, Left: Expression, Right: Personality, Bottom: Personal Year / Maturity.
 * Tapping any node inspects the corresponding number in the Codex.
 */
@Composable
fun NumerologyMandalaCanvas(
    centerNumber: NumerologyNumber,
    centerLabel: String,
    topNumber: NumerologyNumber,
    topLabel: String,
    leftNumber: NumerologyNumber,
    leftLabel: String,
    rightNumber: NumerologyNumber,
    rightLabel: String,
    bottomNumber: NumerologyNumber,
    bottomLabel: String,
    onNumberClick: (NumerologyNumber) -> Unit,
    modifier: Modifier = Modifier
) {
    val mandalaDesc = stringResource(id = R.string.a11y_num_mandala_fmt, centerNumber.formattedLabel)
    val density = LocalDensity.current
    val lineStroke = remember(density) { Stroke(width = with(density) { 1.4.dp.toPx() }) }
    val ringStroke = remember(density) { Stroke(width = with(density) { 1.2.dp.toPx() }) }
    val nodeTitlePaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextSecondary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            textSize = with(density) { 10.sp.toPx() }
            isAntiAlias = true
        }
    }
    val nodeValuePaint = remember(density) {
        AndroidPaint().apply {
            color = OrakniumTextPrimary.toArgb()
            textAlign = AndroidPaint.Align.CENTER
            isAntiAlias = true
            typeface = AndroidTypeface.create(AndroidTypeface.DEFAULT, AndroidTypeface.BOLD)
        }
    }
    val enneagramPath = remember { Path() }

    val nodes = remember(
        centerNumber, centerLabel,
        topNumber, topLabel,
        leftNumber, leftLabel,
        rightNumber, rightLabel,
        bottomNumber, bottomLabel
    ) {
        listOf(
            MandalaNodeSpec(0f, 0f, centerNumber, centerLabel, true),
            MandalaNodeSpec(0f, -1f, topNumber, topLabel, false),
            MandalaNodeSpec(-1f, 0f, leftNumber, leftLabel, false),
            MandalaNodeSpec(1f, 0f, rightNumber, rightLabel, false),
            MandalaNodeSpec(0f, 1f, bottomNumber, bottomLabel, false)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = mandalaDesc },
        contentAlignment = Alignment.Center
    ) {
        key(nodes) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(268.dp)
                    .pointerInput(nodes) {
                        detectTapGestures { tapOffset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val orbit = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)
                            val hitRadius = 38.dp.toPx()

                            val tapped = nodes.firstOrNull { node ->
                                val nx = cx + node.nx * orbit
                                val ny = cy + node.ny * orbit
                                hypot(tapOffset.x - nx, tapOffset.y - ny) <= hitRadius
                            }
                            tapped?.let { onNumberClick(it.number) }
                        }
                    }
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val orbit = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)

                        enneagramPath.rewind()
                        for (i in 0 until 9) {
                            val angle = (-PI / 2.0) + (2.0 * PI * i / 9.0)
                            val x = cx + (orbit * 1.16f * cos(angle)).toFloat()
                            val y = cy + (orbit * 1.16f * sin(angle)).toFloat()
                            if (i == 0) enneagramPath.moveTo(x, y) else enneagramPath.lineTo(x, y)
                        }
                        enneagramPath.close()

                        val topPos = Offset(cx, cy - orbit)
                        val leftPos = Offset(cx - orbit, cy)
                        val rightPos = Offset(cx + orbit, cy)
                        val bottomPos = Offset(cx, cy + orbit)
                        val axisSegments = listOf(
                            topPos to rightPos,
                            rightPos to bottomPos,
                            bottomPos to leftPos,
                            leftPos to topPos,
                            topPos to bottomPos,
                            leftPos to rightPos
                        )

                        val centerNodeR = 30.dp.toPx()
                        val outerNodeR = 23.dp.toPx()
                        val labelOffsetAbove = 6.dp.toPx()
                        val labelOffsetBelow = 13.dp.toPx()
                        val nodeVisuals = nodes.map { node ->
                            val nx = cx + node.nx * orbit
                            val ny = cy + node.ny * orbit
                            val nodeR = if (node.isCenter) centerNodeR else outerNodeR
                            val accent = when {
                                node.number.isMaster -> OrakniumGoldBright
                                node.isCenter -> OrakniumGold
                                else -> OrakniumCyan
                            }
                            val brush = Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.28f),
                                    OrakniumSurfaceElevated
                                ),
                                center = Offset(nx, ny),
                                radius = nodeR
                            )
                            val valStr = node.number.formattedLabel
                            val textSizePx = when {
                                node.isCenter && valStr.length <= 2 -> 18.sp.toPx()
                                node.isCenter -> 14.sp.toPx()
                                valStr.length <= 2 -> 15.sp.toPx()
                                else -> 11.sp.toPx()
                            }
                            val labelY = if (node.ny < 0f) {
                                ny - nodeR - labelOffsetAbove
                            } else {
                                ny + nodeR + labelOffsetBelow
                            }
                            MandalaNodeRenderItem(
                                node = node,
                                nx = nx,
                                ny = ny,
                                nodeR = nodeR,
                                accent = accent,
                                accentArgb = accent.toArgb(),
                                brush = brush,
                                valStr = valStr,
                                textSizePx = textSizePx,
                                labelY = labelY
                            )
                        }

                        onDrawBehind {
                            drawPath(
                                path = enneagramPath,
                                color = OrakniumGold.copy(alpha = 0.16f),
                                style = ringStroke
                            )
                            drawCircle(
                                color = OrakniumCyan.copy(alpha = 0.22f),
                                radius = orbit,
                                center = Offset(cx, cy),
                                style = ringStroke
                            )
                            for (i in 0 until axisSegments.size) {
                                val (start, end) = axisSegments[i]
                                drawLine(
                                    color = OrakniumGold.copy(alpha = 0.26f),
                                    start = start,
                                    end = end,
                                    strokeWidth = lineStroke.width
                                )
                            }

                            for (i in 0 until nodeVisuals.size) {
                                val item = nodeVisuals[i]
                                drawCircle(
                                    brush = item.brush,
                                    radius = item.nodeR,
                                    center = Offset(item.nx, item.ny)
                                )
                                drawCircle(
                                    color = item.accent.copy(alpha = 0.85f),
                                    radius = item.nodeR,
                                    center = Offset(item.nx, item.ny),
                                    style = lineStroke
                                )
                                nodeValuePaint.color = item.accentArgb
                                nodeValuePaint.textSize = item.textSizePx
                                val fm = nodeValuePaint.fontMetrics
                                val base = item.ny - (fm.ascent + fm.descent) / 2f
                                drawContext.canvas.nativeCanvas.drawText(
                                    item.valStr,
                                    item.nx,
                                    base,
                                    nodeValuePaint
                                )
                                drawContext.canvas.nativeCanvas.drawText(
                                    item.node.label,
                                    item.nx,
                                    item.labelY,
                                    nodeTitlePaint
                                )
                            }
                        }
                    }
            )
        }
    }
}

private data class MandalaNodeRenderItem(
    val node: MandalaNodeSpec,
    val nx: Float,
    val ny: Float,
    val nodeR: Float,
    val accent: Color,
    val accentArgb: Int,
    val brush: Brush,
    val valStr: String,
    val textSizePx: Float,
    val labelY: Float
)

private data class MandalaNodeSpec(
    val nx: Float,
    val ny: Float,
    val number: NumerologyNumber,
    val label: String,
    val isCenter: Boolean
)
