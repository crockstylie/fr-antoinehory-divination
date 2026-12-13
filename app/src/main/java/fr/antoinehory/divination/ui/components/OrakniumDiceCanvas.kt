package fr.antoinehory.divination.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumDarkGold
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.IndividualDiceRollResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin

/**
 * Polyhedral Compose Canvas die renderer supporting D2, D3, D4, D6 (authentic gold pips!),
 * D8, D10, D12, and D20 with faceted geometry, lock glow, and animated roll tumble.
 */
@Composable
fun OrakniumDiceCanvas(
    result: IndividualDiceRollResult,
    index: Int,
    rollTrigger: Int,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 78.dp
) {
    val isRollingValue = result.value == 0 && !result.isLocked
    val reducedMotion = rememberReducedMotionEnabled()

    // Fast intermediate face shuffle while rolling (unlocked dice only; locked stay anchored).
    var rollingDisplayValue by remember(result.diceType, index) {
        mutableIntStateOf((index % result.diceType.sides) + 1)
    }
    LaunchedEffect(isRollingValue, reducedMotion, result.diceType.sides, index) {
        if (!isRollingValue || reducedMotion) return@LaunchedEffect
        var step = index + 1
        while (currentCoroutineContext().isActive) {
            rollingDisplayValue = ((step * 7 + index * 3) % result.diceType.sides) + 1
            step++
            delay(55L)
        }
    }

    val shakeWave = rememberActiveShakeWave(
        isActive = isRollingValue,
        reducedMotion = reducedMotion,
        cycleDurationMs = 340
    )

    val landAnim = remember { Animatable(1f) }
    LaunchedEffect(rollTrigger, result.value) {
        if (rollTrigger > 0 && !result.isLocked && !isRollingValue && !reducedMotion) {
            val staggerMs = (index.coerceAtMost(8) * 38L)
            landAnim.snapTo(0f)
            if (staggerMs > 0L) delay(staggerMs)
            landAnim.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        } else {
            landAnim.snapTo(1f)
        }
    }

    val displayedValue = if (isRollingValue && !reducedMotion) rollingDisplayValue else result.value
    val accentBorder = when {
        result.isLocked -> OrakniumEmerald
        !isRollingValue && result.value == result.diceType.sides && result.diceType.sides >= 6 -> OrakniumGoldBright
        else -> OrakniumGold
    }
    val showD6Pips = result.diceType == DiceType.D6 && displayedValue in 1..6
    val tileA11yDesc = when {
        isRollingValue -> stringResource(
            R.string.dice_tile_rolling_a11y_fmt,
            result.diceType.displayName
        )
        result.isLocked -> stringResource(
            R.string.dice_tile_locked_a11y_fmt,
            result.diceType.displayName,
            result.value
        )
        else -> stringResource(
            R.string.dice_tile_a11y_fmt,
            result.diceType.displayName,
            result.value
        )
    }

    val direction = if (index % 2 == 0) 1f else -1f
    val spinTotalDeg = 360f + (index % 3) * 120f

    Box(
        modifier = modifier
            .size(tileSize)
            .semantics(mergeDescendants = true) {
                contentDescription = tileA11yDesc
            }
            .graphicsLayer {
                if (result.isLocked || reducedMotion) {
                    translationX = 0f
                    translationY = 0f
                    rotationZ = 0f
                    scaleX = 1f
                    scaleY = 1f
                } else if (isRollingValue) {
                    val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5.5f)
                    translationX = w * 6f
                    translationY = -kotlin.math.abs(ThrowMotionMath.agitationPhaseCos(shakeWave.value * 2f)) * 18f
                    rotationZ = direction * shakeWave.value * 360f
                    val s = 0.94f + kotlin.math.abs(w) * 0.14f
                    scaleX = s
                    scaleY = s
                } else {
                    val p = landAnim.value
                    translationX = 0f
                    translationY = ThrowMotionMath.parabolicArcOffset(p, 40f) +
                        ThrowMotionMath.impactBounceOffset(p, 12f)
                    rotationZ = ThrowMotionMath.decayingSpin(p, spinTotalDeg, direction)
                    val s = ThrowMotionMath.ballisticScale(p, startScale = 0.72f, apexBoost = 0.20f)
                    scaleX = s
                    scaleY = s
                }
                alpha = if (result.isLocked) 0.92f else 1f
            }
            .clickable(
                role = Role.Button,
                onClick = { onClick(index) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(tileSize - 8.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val r = (size.minDimension / 2f) - 2.dp.toPx()

                    val bodyBrush = Brush.linearGradient(
                        colors = if (result.isLocked) {
                            listOf(Color(0xFF1A4338), Color(0xFF0E2620))
                        } else {
                            listOf(OrakniumSurfaceElevated, OrakniumSurface)
                        },
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val borderBrush = Brush.linearGradient(
                        colors = listOf(accentBorder, accentBorder.copy(alpha = 0.55f), OrakniumDarkGold),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                    val stroke = Stroke(width = if (result.isLocked) 2.2.dp.toPx() else 1.7.dp.toPx())
                    val facetStroke = Stroke(width = 1.dp.toPx())
                    val cornerPx = 14.dp.toPx()

                    val polyPath: Path? = when (result.diceType) {
                        DiceType.D3, DiceType.D4 -> buildRegularPolygonPath(cx, cy, r, sides = 3, startAngleDeg = -90f)
                        DiceType.D8 -> buildRegularPolygonPath(cx, cy, r, sides = 4, startAngleDeg = -90f)
                        DiceType.D10 -> buildKiteDiamondPath(cx, cy, r)
                        DiceType.D12 -> buildRegularPolygonPath(cx, cy, r, sides = 5, startAngleDeg = -90f)
                        DiceType.D20 -> buildRegularPolygonPath(cx, cy, r, sides = 6, startAngleDeg = -90f)
                        DiceType.D2, DiceType.D6 -> null
                    }
                    val innerFacetPath: Path? = when (result.diceType) {
                        DiceType.D20 -> buildRegularPolygonPath(cx, cy, r * 0.58f, sides = 3, startAngleDeg = 90f)
                        DiceType.D12 -> buildRegularPolygonPath(cx, cy, r * 0.52f, sides = 5, startAngleDeg = -90f)
                        DiceType.D8 -> Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx, cy + r)
                            moveTo(cx - r, cy)
                            lineTo(cx + r, cy)
                        }
                        else -> null
                    }

                    val pipRadius = (size.minDimension * 0.085f).coerceAtLeast(2.5f)
                    val pipOffsets: List<Offset> = if (showD6Pips) {
                        computeD6PipOffsets(displayedValue, cx, cy, r * 0.54f)
                    } else {
                        emptyList()
                    }
                    val pipColor = if (result.isLocked) OrakniumEmerald else OrakniumGoldBright

                    onDrawBehind {
                        when (result.diceType) {
                            DiceType.D2 -> {
                                drawCircle(brush = bodyBrush, radius = r, center = Offset(cx, cy))
                                drawCircle(brush = borderBrush, radius = r, center = Offset(cx, cy), style = stroke)
                                drawCircle(
                                    color = accentBorder.copy(alpha = 0.28f),
                                    radius = r * 0.78f,
                                    center = Offset(cx, cy),
                                    style = facetStroke
                                )
                            }
                            DiceType.D6 -> {
                                val pad = 2.dp.toPx()
                                val rectSize = Size(w - pad * 2f, h - pad * 2f)
                                drawRoundRect(
                                    brush = bodyBrush,
                                    topLeft = Offset(pad, pad),
                                    size = rectSize,
                                    cornerRadius = CornerRadius(cornerPx, cornerPx)
                                )
                                drawRoundRect(
                                    brush = borderBrush,
                                    topLeft = Offset(pad, pad),
                                    size = rectSize,
                                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                                    style = stroke
                                )
                                for (i in 0 until pipOffsets.size) {
                                    drawCircle(
                                        color = pipColor,
                                        radius = pipRadius,
                                        center = pipOffsets[i]
                                    )
                                }
                            }
                            else -> {
                                polyPath?.let { path ->
                                    drawPath(path = path, brush = bodyBrush)
                                    innerFacetPath?.let { inner ->
                                        drawPath(
                                            path = inner,
                                            color = accentBorder.copy(alpha = 0.24f),
                                            style = facetStroke
                                        )
                                    }
                                    drawPath(path = path, brush = borderBrush, style = stroke)
                                }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (!showD6Pips) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRollingValue && reducedMotion) "…" else displayedValue.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (displayedValue >= 10) 19.sp else 21.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (result.isLocked) OrakniumEmerald else OrakniumTextPrimary
                    )
                    Text(
                        text = result.diceType.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (result.isLocked) OrakniumEmerald.copy(alpha = 0.85f) else OrakniumTextSecondary
                    )
                }
            }
        }

        if (result.isLocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(OrakniumEmerald),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = Color(0xFF002112),
                    modifier = Modifier.size(13.dp)
                )
            }
        } else if (result.value == result.diceType.sides && result.diceType.sides >= 6) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(OrakniumCyan)
            )
        }
    }
}

private fun buildRegularPolygonPath(
    cx: Float,
    cy: Float,
    radius: Float,
    sides: Int,
    startAngleDeg: Float
): Path = Path().apply {
    for (i in 0 until sides) {
        val angleRad = Math.toRadians((startAngleDeg + i * (360f / sides)).toDouble())
        val x = cx + radius * cos(angleRad).toFloat()
        val y = cy + radius * sin(angleRad).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun buildKiteDiamondPath(cx: Float, cy: Float, radius: Float): Path = Path().apply {
    moveTo(cx, cy - radius)
    lineTo(cx + radius * 0.86f, cy - radius * 0.10f)
    lineTo(cx, cy + radius)
    lineTo(cx - radius * 0.86f, cy - radius * 0.10f)
    close()
}

private fun computeD6PipOffsets(
    value: Int,
    cx: Float,
    cy: Float,
    spread: Float
): List<Offset> {
    val tl = Offset(cx - spread, cy - spread)
    val tr = Offset(cx + spread, cy - spread)
    val ml = Offset(cx - spread, cy)
    val mr = Offset(cx + spread, cy)
    val bl = Offset(cx - spread, cy + spread)
    val br = Offset(cx + spread, cy + spread)
    val c = Offset(cx, cy)
    return when (value) {
        1 -> listOf(c)
        2 -> listOf(tl, br)
        3 -> listOf(tl, c, br)
        4 -> listOf(tl, tr, bl, br)
        5 -> listOf(tl, tr, c, bl, br)
        6 -> listOf(tl, tr, ml, mr, bl, br)
        else -> emptyList()
    }
}
