package fr.antoinehory.divination.ui.divination.numerology

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface as AndroidTypeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (minOf(size.width, size.height) * 0.45f).coerceAtLeast(1f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (isMasterOrKarmic) 0.28f else 0.16f),
                    OrakniumBackground.copy(alpha = 0.85f)
                ),
                center = Offset(cx, cy),
                radius = radius
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        drawCircle(
            color = accentColor.copy(alpha = 0.82f),
            radius = radius,
            center = Offset(cx, cy),
            style = ringStroke
        )

        // Inscribed Pythagorean triangle or square halo
        val innerR = radius * 0.78f
        trianglePath.reset()
        val vertices = if (isMasterOrKarmic) 6 else 3
        for (i in 0 until vertices) {
            val angle = (-PI / 2.0) + (2.0 * PI * i / vertices)
            val vx = cx + (innerR * cos(angle)).toFloat()
            val vy = cy + (innerR * sin(angle)).toFloat()
            if (i == 0) trianglePath.moveTo(vx, vy) else trianglePath.lineTo(vx, vy)
        }
        trianglePath.close()
        drawPath(
            path = trianglePath,
            color = accentColor.copy(alpha = 0.28f),
            style = innerStroke
        )

        // Centered numeral
        val fontFactor = when {
            label.length >= 4 -> 0.34f
            label.length >= 3 -> 0.38f
            else -> 0.56f
        }
        textPaint.color = accentColor.toArgb()
        textPaint.textSize = (minOf(size.width, size.height) * fontFactor).coerceAtLeast(10f)
        val metrics = textPaint.fontMetrics
        val baseline = cy - (metrics.ascent + metrics.descent) / 2f
        drawContext.canvas.nativeCanvas.drawText(label, cx, baseline, textPaint)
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
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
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
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val orbit = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(1f)

            // Outer nonagon web
            enneagramPath.reset()
            for (i in 0 until 9) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / 9.0)
                val x = cx + (orbit * 1.16f * cos(angle)).toFloat()
                val y = cy + (orbit * 1.16f * sin(angle)).toFloat()
                if (i == 0) enneagramPath.moveTo(x, y) else enneagramPath.lineTo(x, y)
            }
            enneagramPath.close()
            drawPath(
                path = enneagramPath,
                color = OrakniumGold.copy(alpha = 0.16f),
                style = ringStroke
            )

            // Cross axes & diamond connecting satellite pillars
            val topPos = Offset(cx, cy - orbit)
            val leftPos = Offset(cx - orbit, cy)
            val rightPos = Offset(cx + orbit, cy)
            val bottomPos = Offset(cx, cy + orbit)

            drawCircle(
                color = OrakniumCyan.copy(alpha = 0.22f),
                radius = orbit,
                center = Offset(cx, cy),
                style = ringStroke
            )
            listOf(
                topPos to rightPos,
                rightPos to bottomPos,
                bottomPos to leftPos,
                leftPos to topPos,
                topPos to bottomPos,
                leftPos to rightPos
            ).forEach { (start, end) ->
                drawLine(
                    color = OrakniumGold.copy(alpha = 0.26f),
                    start = start,
                    end = end,
                    strokeWidth = lineStroke.width
                )
            }

            // Draw nodes
            nodes.forEach { node ->
                val nx = cx + node.nx * orbit
                val ny = cy + node.ny * orbit
                val nodeR = if (node.isCenter) 30.dp.toPx() else 23.dp.toPx()
                val accent = when {
                    node.number.isMaster -> OrakniumGoldBright
                    node.isCenter -> OrakniumGold
                    else -> OrakniumCyan
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.28f),
                            OrakniumSurfaceElevated
                        ),
                        center = Offset(nx, ny),
                        radius = nodeR
                    ),
                    radius = nodeR,
                    center = Offset(nx, ny)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.85f),
                    radius = nodeR,
                    center = Offset(nx, ny),
                    style = lineStroke
                )

                val valStr = node.number.formattedLabel
                nodeValuePaint.color = accent.toArgb()
                nodeValuePaint.textSize = when {
                    node.isCenter && valStr.length <= 2 -> with(density) { 18.sp.toPx() }
                    node.isCenter -> with(density) { 14.sp.toPx() }
                    valStr.length <= 2 -> with(density) { 15.sp.toPx() }
                    else -> with(density) { 11.sp.toPx() }
                }
                val fm = nodeValuePaint.fontMetrics
                val base = ny - (fm.ascent + fm.descent) / 2f
                drawContext.canvas.nativeCanvas.drawText(valStr, nx, base, nodeValuePaint)

                val labelY = if (node.ny < 0f) {
                    ny - nodeR - 6.dp.toPx()
                } else {
                    ny + nodeR + 13.dp.toPx()
                }
                drawContext.canvas.nativeCanvas.drawText(node.label, nx, labelY, nodeTitlePaint)
            }
        }
    }
}

private data class MandalaNodeSpec(
    val nx: Float,
    val ny: Float,
    val number: NumerologyNumber,
    val label: String,
    val isCenter: Boolean
)
