package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumDeepVoid
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumVioletGlow
import kotlin.math.hypot

/**
 * Full-bleed celestial gradient & astrolabe starfield backdrop cached with [Modifier.drawWithCache].
 */
@Composable
fun MysticBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val verticalBrush = Brush.verticalGradient(
                    colors = listOf(
                        OrakniumBackground,
                        OrakniumDeepVoid
                    )
                )
                val centerTop = Offset(size.width * 0.5f, size.height * 0.34f)
                val auraRadius = size.minDimension * 0.85f
                val radialAura = Brush.radialGradient(
                    colors = listOf(
                        OrakniumVioletGlow.copy(alpha = 0.72f),
                        OrakniumBackground.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = centerTop,
                    radius = auraRadius.coerceAtLeast(1f)
                )
                val goldHaloRadius = size.minDimension * 0.42f
                val ringStroke = Stroke(width = 1.dp.toPx())
                val outerRingRadius = size.minDimension * 0.48f
                val innerRingRadius = size.minDimension * 0.32f

                // Deterministic celestial dust points (zero runtime allocation during draw)
                val starPoints = ArrayList<Offset>(28)
                val starRadii = FloatArray(28)
                val starAlphas = FloatArray(28)
                var seed = 0x5A17C9L
                for (i in 0 until 28) {
                    seed = (seed * 6364136223846793005L) + 1442695040888963407L
                    val rx = ((seed ushr 33) and 0xFFFFL) / 65535f
                    seed = (seed * 6364136223846793005L) + 1442695040888963407L
                    val ry = ((seed ushr 33) and 0xFFFFL) / 65535f
                    starPoints.add(Offset(rx * size.width, ry * size.height))
                    starRadii[i] = (1.0f + (i % 3) * 0.65f).dp.toPx()
                    starAlphas[i] = 0.14f + (i % 4) * 0.08f
                }

                onDrawBehind {
                    drawRect(brush = verticalBrush)
                    drawCircle(brush = radialAura, radius = auraRadius, center = centerTop)
                    drawCircle(
                        color = OrakniumGold.copy(alpha = 0.07f),
                        radius = outerRingRadius,
                        center = centerTop,
                        style = ringStroke
                    )
                    drawCircle(
                        color = OrakniumGoldBright.copy(alpha = 0.05f),
                        radius = innerRingRadius,
                        center = centerTop,
                        style = ringStroke
                    )
                    drawCircle(
                        color = OrakniumGold.copy(alpha = 0.04f),
                        radius = goldHaloRadius,
                        center = centerTop
                    )
                    for (i in starPoints.indices) {
                        drawCircle(
                            color = OrakniumGoldBright.copy(alpha = starAlphas[i]),
                            radius = starRadii[i],
                            center = starPoints[i]
                        )
                    }
                }
            },
        content = content
    )
}

/**
 * Elevated dark amethyst card with subtle golden border and vertical sheen.
 */
@Composable
fun MysticCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = OrakniumGold.copy(alpha = 0.38f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        OrakniumSurfaceElevated.copy(alpha = 0.92f),
                        OrakniumSurface.copy(alpha = 0.96f)
                    )
                )
            )
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

/**
 * Compact status pill for active interaction mode, dice set badge, or prompt guidance.
 */
@Composable
fun MysticStatusPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = OrakniumGold
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = OrakniumTextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Circular golden emblem container used for menu & game headers.
 */
@Composable
fun MysticIconBadge(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    accentColor: Color = OrakniumGold,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.24f),
                        OrakniumSurfaceElevated.copy(alpha = 0.9f)
                    )
                )
            )
            .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Captures touch coordinates and press duration for hardware entropy seeding on an interactive
 * game arena without interfering with child clickable controls or vertical scrolling.
 */
fun Modifier.captureArenaTapEntropy(
    enabled: Boolean,
    onTap: (touchX: Float, touchY: Float, pressDurationMs: Long) -> Unit
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(onTap) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true)
            val up = waitForUpOrCancellation()
            if (up != null && !up.isConsumed) {
                val distance = hypot(up.position.x - down.position.x, up.position.y - down.position.y)
                if (distance <= touchSlop) {
                    val durationMs = (up.uptimeMillis - down.uptimeMillis).coerceAtLeast(1L)
                    onTap(up.position.x, up.position.y, durationMs)
                }
            }
        }
    }
}
