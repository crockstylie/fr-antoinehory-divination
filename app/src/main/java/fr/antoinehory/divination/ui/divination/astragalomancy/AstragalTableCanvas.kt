package fr.antoinehory.divination.ui.divination.astragalomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.CastAstragalToken
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val MARBLE_TABLE_BOUND = 1.05f

/**
 * Interactive antique marble offering table (`AstragalTableCanvas`) rendering 4 or 5 cast
 * knucklebones inside an engraved sanctuary offering ring with physics bounce animation and
 * clickable selection.
 */
@Composable
fun AstragalTableCanvas(
    tokens: List<CastAstragalToken>,
    selectedSlotIndex: Int?,
    animateCast: Boolean,
    onSelectBoneSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val matTitle = stringResource(id = R.string.astragal_screen_title)
    val matDesc = stringResource(id = R.string.a11y_mat_casting_surface_fmt, matTitle, tokens.size)
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = tokens,
        animate = animateCast,
        reducedMotion = reducedMotion,
        durationMs = 760,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .aspectRatio(1.12f)
                .clip(RoundedCornerShape(24.dp))
                .semantics { contentDescription = matDesc }
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val unitRadius = (minOf(size.width, size.height) * 0.48f) / MARBLE_TABLE_BOUND
                    val outerRingR = unitRadius * 0.96f
                    val innerRingR = unitRadius * 0.56f

                    val marbleBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2D1554),
                            OrakniumSurfaceElevated,
                            OrakniumSurface,
                            OrakniumBackground
                        ),
                        center = center,
                        radius = outerRingR * 1.25f
                    )
                    val goldGlow = Brush.radialGradient(
                        colors = listOf(
                            OrakniumGold.copy(alpha = 0.14f),
                            OrakniumCyan.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = innerRingR * 1.3f
                    )
                    val dashedInner = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    val veinColor = Color(0xFF8C6FB8).copy(alpha = 0.14f)

                    onDrawBehind {
                        drawRect(brush = marbleBrush)
                        drawCircle(brush = goldGlow, radius = innerRingR * 1.25f, center = center)

                        // Subtle marble veining lines
                        drawLine(
                            color = veinColor,
                            start = Offset(0f, size.height * 0.28f),
                            end = Offset(size.width, size.height * 0.64f),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = veinColor,
                            start = Offset(size.width * 0.18f, size.height),
                            end = Offset(size.width * 0.85f, size.height * 0.12f),
                            strokeWidth = 1.5.dp.toPx()
                        )

                        // Engraved sanctuary offering ring
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.48f),
                            radius = outerRingR,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.25f),
                            radius = outerRingR * 0.88f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = OrakniumCyan.copy(alpha = 0.30f),
                            radius = innerRingR,
                            center = center,
                            style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashedInner)
                        )

                        // 8 sanctuary cardinal ticks
                        for (i in 0 until 8) {
                            val angleRad = Math.toRadians(i * 45.0)
                            val r1 = outerRingR * 0.92f
                            val r2 = outerRingR * 1.01f
                            drawLine(
                                color = OrakniumGold.copy(alpha = 0.55f),
                                start = Offset(
                                    center.x + (cos(angleRad) * r1).toFloat(),
                                    center.y + (sin(angleRad) * r1).toFloat()
                                ),
                                end = Offset(
                                    center.x + (cos(angleRad) * r2).toFloat(),
                                    center.y + (sin(angleRad) * r2).toFloat()
                                ),
                                strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.2.dp.toPx()
                            )
                        }
                    }
                }
                .border(
                    width = 1.4.dp,
                    color = OrakniumGold.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f
            val unitRadius = (minOf(widthPx, heightPx) * 0.48f) / MARBLE_TABLE_BOUND

            val tokenSizeDp = if (tokens.size >= 5) 60.dp else 66.dp
            val tokenHalfPx = with(density) { (tokenSizeDp / 2).toPx() }
            val arcPeakPx = with(density) { 48.dp.toPx() }
            val bouncePx = with(density) { 14.dp.toPx() }
            val totalTokens = tokens.size

            Box(modifier = Modifier.fillMaxSize()) {
                tokens.forEach { token ->
                    val targetX = centerX + token.x * unitRadius - tokenHalfPx
                    val targetY = centerY + token.y * unitRadius - tokenHalfPx

                    AstragalTableTokenSprite(
                        token = token,
                        totalTokens = totalTokens,
                        castProgressProvider = { castProgress.value },
                        isSelected = token.slotIndex == selectedSlotIndex,
                        targetOffsetXPx = targetX,
                        targetOffsetYPx = targetY,
                        relXPx = token.x * unitRadius,
                        relYPx = token.y * unitRadius,
                        arcPeakPx = arcPeakPx,
                        bouncePx = bouncePx,
                        tokenSize = tokenSizeDp,
                        onClick = { onSelectBoneSlot(token.slotIndex) }
                    )
                }
            }
        }

        Text(
            text = stringResource(id = R.string.astragal_table_tap_hint),
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AstragalTableTokenSprite(
    token: CastAstragalToken,
    totalTokens: Int,
    castProgressProvider: () -> Float,
    isSelected: Boolean,
    targetOffsetXPx: Float,
    targetOffsetYPx: Float,
    relXPx: Float,
    relYPx: Float,
    arcPeakPx: Float,
    bouncePx: Float,
    tokenSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val isRare = token.face == AstragalFace.CHIOS_1 || token.face == AstragalFace.KOOS_6
    val faceName = stringResource(id = token.face.nameRes)
    val tokenDesc = "$faceName (${token.face.value})"
    val spinDir = if (token.slotIndex % 2 == 0) 1f else -1f

    Box(
        modifier = Modifier
            .offset {
                IntOffset(targetOffsetXPx.roundToInt(), targetOffsetYPx.roundToInt())
            }
            .size(tokenSize)
            .graphicsLayer {
                val p = ThrowMotionMath.staggerProgress(castProgressProvider(), token.slotIndex, totalTokens, 0.36f)
                val eased = ThrowMotionMath.easeOutCubic(p)
                translationX = -relXPx * (1f - eased)
                translationY = -relYPx * (1f - eased) +
                    ThrowMotionMath.parabolicArcOffset(p, arcPeakPx) +
                    ThrowMotionMath.impactBounceOffset(p, bouncePx)
                val s = ThrowMotionMath.ballisticScale(p, startScale = 0.42f, apexBoost = 0.28f) *
                    (if (isSelected) 1.12f else 1f)
                scaleX = s
                scaleY = s
                rotationZ = token.angleDeg + ThrowMotionMath.decayingSpin(p, 260f, spinDir)
                alpha = (p * 3.5f).coerceIn(0f, 1f)
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = when {
                    isSelected -> OrakniumGold.copy(alpha = 0.24f)
                    isRare -> OrakniumCyan.copy(alpha = 0.14f)
                    else -> Color.Transparent
                }
            )
            .border(
                BorderStroke(
                    width = if (isSelected) 2.dp else 0.dp,
                    color = if (isSelected) OrakniumGold else Color.Transparent
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .semantics(mergeDescendants = true) {
                contentDescription = tokenDesc
            }
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = token.face.drawableRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )

        // Small numeric value badge in bottom-right corner
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp),
            shape = CircleShape,
            color = if (isSelected) OrakniumGold else OrakniumBackground.copy(alpha = 0.92f),
            border = BorderStroke(
                1.dp,
                if (isRare) OrakniumGold else OrakniumCyan.copy(alpha = 0.7f)
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = token.face.value.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) OrakniumBackground else OrakniumTextPrimary
                )
            }
        }
    }
}
