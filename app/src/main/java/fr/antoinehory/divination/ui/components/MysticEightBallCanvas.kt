package fr.antoinehory.divination.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumDarkGold
import fr.antoinehory.divination.ui.theme.OrakniumDeepVoid
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumVioletGlow
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Compose Canvas Magic 8-Ball with obsidian glass sphere, celestial astrolabe ring,
 * inverted oracle triangle, and animated mystic levitation/wobble via [Modifier.graphicsLayer].
 */
@Composable
fun MysticEightBallCanvas(
    isPredicting: Boolean,
    hasPrediction: Boolean,
    predictionTrigger: Int,
    modifier: Modifier = Modifier,
    size: Dp = 228.dp
) {
    val contentDesc = stringResource(id = R.string.magic_ball_content_description)
    val infiniteTransition = rememberInfiniteTransition(label = "eightBallIdle")
    val idleFloat = infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eightBallFloatY"
    )
    val auraPulse = infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eightBallAuraPulse"
    )

    val shakeAnim = remember { Animatable(0f) }
    val scaleBounce = remember { Animatable(1f) }

    LaunchedEffect(predictionTrigger, isPredicting) {
        if (isPredicting) {
            scaleBounce.animateTo(0.94f, tween(140))
            for (step in 0..5) {
                val targetAngle = if (step % 2 == 0) 9f else -9f
                shakeAnim.animateTo(targetAngle, tween(95, easing = LinearEasing))
            }
            shakeAnim.animateTo(0f, tween(120))
        } else if (predictionTrigger > 0) {
            shakeAnim.snapTo(0f)
            scaleBounce.animateTo(1.06f, tween(180, easing = FastOutSlowInEasing))
            scaleBounce.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDesc }
            .graphicsLayer {
                translationY = if (isPredicting) 0f else idleFloat.value.dp.toPx()
                rotationZ = shakeAnim.value
                val s = scaleBounce.value * (if (isPredicting) auraPulse.value else 1f)
                scaleX = s
                scaleY = s
            }
            .drawWithCache {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val sphereRadius = this.size.minDimension * 0.42f
                val outerHaloRadius = this.size.minDimension * 0.49f

                val haloBrush = Brush.radialGradient(
                    colors = listOf(
                        OrakniumVioletGlow.copy(alpha = 0.85f),
                        OrakniumCyan.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = outerHaloRadius
                )

                val sphereBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3E2270),
                        Color(0xFF190A33),
                        Color(0xFF0A0318)
                    ),
                    center = Offset(center.x - sphereRadius * 0.28f, center.y - sphereRadius * 0.28f),
                    radius = sphereRadius * 1.45f
                )

                val rimBrush = Brush.linearGradient(
                    colors = listOf(OrakniumGoldBright, OrakniumGold, OrakniumDarkGold),
                    start = Offset(center.x - sphereRadius, center.y - sphereRadius),
                    end = Offset(center.x + sphereRadius, center.y + sphereRadius)
                )

                val innerWindowRadius = sphereRadius * 0.48f
                val windowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1C2C6B),
                        Color(0xFF0A1030),
                        OrakniumDeepVoid
                    ),
                    center = center,
                    radius = innerWindowRadius
                )

                val specularBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(center.x - sphereRadius * 0.36f, center.y - sphereRadius * 0.40f),
                    radius = sphereRadius * 0.44f
                )

                val triangleRadius = innerWindowRadius * 0.78f
                val trianglePath = Path().apply {
                    // Inverted oracle triangle
                    val topY = center.y - triangleRadius * 0.56f
                    val bottomY = center.y + triangleRadius * 0.92f
                    val halfBase = triangleRadius * 0.88f
                    moveTo(center.x - halfBase, topY)
                    lineTo(center.x + halfBase, topY)
                    lineTo(center.x, bottomY)
                    close()
                }
                val triangleFill = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2855B8),
                        Color(0xFF13296B)
                    ),
                    startY = center.y - triangleRadius,
                    endY = center.y + triangleRadius
                )

                val tickCoords = ArrayList<Pair<Offset, Offset>>(12)
                val orbitR = sphereRadius * 1.11f
                val tickLen = 4.dp.toPx()
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * Math.PI / 180.0
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    tickCoords.add(
                        Offset(center.x + (orbitR - tickLen) * cosA, center.y + (orbitR - tickLen) * sinA) to
                            Offset(center.x + (orbitR + tickLen) * cosA, center.y + (orbitR + tickLen) * sinA)
                    )
                }

                val rimStroke = Stroke(width = 2.4.dp.toPx())
                val orbitStroke = Stroke(width = 1.dp.toPx())
                val windowStroke = Stroke(width = 1.8.dp.toPx())
                val triStroke = Stroke(width = 1.4.dp.toPx())
                val tickStrokePx = 1.4.dp.toPx()

                onDrawBehind {
                    // Ambient outer glow & astrolabe orbit
                    drawCircle(brush = haloBrush, radius = outerHaloRadius, center = center)
                    drawCircle(
                        color = OrakniumGold.copy(alpha = 0.28f),
                        radius = orbitR,
                        center = center,
                        style = orbitStroke
                    )
                    for (i in 0 until tickCoords.size) {
                        val tick = tickCoords[i]
                        drawLine(
                            color = if (i % 3 == 0) OrakniumGoldBright.copy(alpha = 0.75f) else OrakniumGold.copy(alpha = 0.35f),
                            start = tick.first,
                            end = tick.second,
                            strokeWidth = tickStrokePx,
                            cap = StrokeCap.Round
                        )
                    }

                    // Main obsidian sphere
                    drawCircle(brush = sphereBrush, radius = sphereRadius, center = center)
                    drawCircle(brush = rimBrush, radius = sphereRadius, center = center, style = rimStroke)

                    // Glossy crescent highlight
                    drawCircle(
                        brush = specularBrush,
                        radius = sphereRadius * 0.44f,
                        center = Offset(center.x - sphereRadius * 0.34f, center.y - sphereRadius * 0.36f)
                    )

                    // Inner crystal oracle window
                    drawCircle(brush = windowBrush, radius = innerWindowRadius, center = center)
                    drawCircle(
                        color = OrakniumGold.copy(alpha = 0.72f),
                        radius = innerWindowRadius,
                        center = center,
                        style = windowStroke
                    )

                    // Oracle inverted triangle
                    drawPath(path = trianglePath, brush = triangleFill)
                    drawPath(
                        path = trianglePath,
                        color = OrakniumCyan.copy(alpha = 0.75f),
                        style = triStroke
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val glyphText = when {
            isPredicting -> "✦"
            hasPrediction -> "★"
            else -> "8"
        }
        Text(
            text = glyphText,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontSize = if (glyphText == "8") 30.sp else 24.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isPredicting) OrakniumCyan else OrakniumTextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}
