package fr.antoinehory.divination.ui.divination.lithomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.lithomancy.LithomancyStone
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.roundToInt

private const val MAT_COORD_BOUND = 1.22f

/**
 * Interactive 2D concentric casting cloth visualizing stone placement across the 4 zones
 * (Heart, Active, Periphery, Outside), cluster synergy connectors, and elemental compass directions.
 */
@Composable
fun LithomancyMatCanvas(
    outcome: CastMatOutcome<LithomancyStone>,
    selectedStoneId: String?,
    onSelectStone: (LithomancyStone) -> Unit,
    modifier: Modifier = Modifier,
    animateCast: Boolean = false
) {
    val orderedForRender = remember(outcome.items) {
        outcome.items.sortedBy { it.layerIndex }
    }
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = outcome,
        animate = animateCast,
        reducedMotion = reducedMotion,
        durationMs = 820,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    val matTitle = stringResource(id = R.string.lithomancy_screen_title)
    val matDesc = stringResource(id = R.string.a11y_mat_casting_surface_fmt, matTitle, outcome.items.size)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .semantics { contentDescription = matDesc }
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val unitRadius = (minOf(size.width, size.height) * 0.5f) / MAT_COORD_BOUND
                    val heartR = unitRadius * 0.35f
                    val activeR = unitRadius * 0.85f
                    val outerR = unitRadius * 1.00f

                    val clothBrush = Brush.radialGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.98f),
                            OrakniumSurface.copy(alpha = 0.98f),
                            OrakniumBackground
                        ),
                        center = center,
                        radius = outerR * 1.18f
                    )
                    val heartGlow = Brush.radialGradient(
                        colors = listOf(
                            OrakniumGold.copy(alpha = 0.20f),
                            OrakniumGold.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = heartR * 1.1f
                    )
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                    val clusterLines = buildList {
                        outcome.clusters.forEach { cluster ->
                            val members = cluster.items
                            for (i in members.indices) {
                                for (j in (i + 1) until members.size) {
                                    val a = members[i]
                                    val b = members[j]
                                    val dx = a.x - b.x
                                    val dy = a.y - b.y
                                    if (kotlin.math.hypot(dx, dy) <= 0.32f) {
                                        add(
                                            Offset(center.x + a.x * unitRadius, center.y + a.y * unitRadius) to
                                                Offset(center.x + b.x * unitRadius, center.y + b.y * unitRadius)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    onDrawBehind {
                        drawRect(brush = clothBrush)
                        drawCircle(brush = heartGlow, radius = heartR, center = center)

                        // Compass crosshairs inside the circle
                        drawLine(
                            color = OrakniumGold.copy(alpha = 0.14f),
                            start = Offset(center.x - outerR, center.y),
                            end = Offset(center.x + outerR, center.y),
                            strokeWidth = 1.2f
                        )
                        drawLine(
                            color = OrakniumGold.copy(alpha = 0.14f),
                            start = Offset(center.x, center.y - outerR),
                            end = Offset(center.x, center.y + outerR),
                            strokeWidth = 1.2f
                        )

                        // Outer rim (r = 1.0)
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.55f),
                            radius = outerR,
                            center = center,
                            style = Stroke(width = 2.2f)
                        )

                        // Active circle boundary (r = 0.85)
                        drawCircle(
                            color = OrakniumCyan.copy(alpha = 0.35f),
                            radius = activeR,
                            center = center,
                            style = Stroke(width = 1.5f, pathEffect = dashEffect)
                        )

                        // Heart circle boundary (r = 0.35)
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.72f),
                            radius = heartR,
                            center = center,
                            style = Stroke(width = 2.0f)
                        )

                        // Cluster synergy links fade in smoothly once stones settle
                        val connectorAlpha = ThrowMotionMath.connectorFadeAlpha(castProgress.value)
                        if (connectorAlpha > 0f) {
                            clusterLines.forEach { (start, end) ->
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.65f * connectorAlpha),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.6f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val unitPx = (minOf(widthPx, heightPx) * 0.5f) / MAT_COORD_BOUND
            val stoneDp = if (outcome.items.size <= 4) 44.dp else 34.dp
            val hitDp = 48.dp
            val hitPx = with(density) { hitDp.toPx() }

            // Compass labels (N/E/S/W)
            CompassElementTag(
                label = stringResource(id = R.string.lithomancy_mat_compass_n),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            )
            CompassElementTag(
                label = stringResource(id = R.string.lithomancy_mat_compass_s),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            )
            CompassElementTag(
                label = stringResource(id = R.string.lithomancy_mat_compass_w),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
            )
            CompassElementTag(
                label = stringResource(id = R.string.lithomancy_mat_compass_e),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
            )

            val arcPeakPx = with(density) { 42.dp.toPx() }
            val bouncePx = with(density) { 12.dp.toPx() }
            val totalItems = orderedForRender.size

            // Interactive Stones on Mat (48.dp minimum touch target wrapping visual pebble)
            orderedForRender.forEachIndexed { renderIndex, item ->
                val centerX = widthPx * 0.5f + item.x * unitPx
                val centerY = heightPx * 0.5f + item.y * unitPx
                val isSelected = item.symbol.id == selectedStoneId
                val isShadowZone = item.zone == MatZone.PERIPHERY || item.zone == MatZone.OUTSIDE
                val zoneHalo = when {
                    isSelected -> OrakniumGold
                    item.clusterId != null -> OrakniumCyan
                    item.zone == MatZone.HEART -> OrakniumEmerald
                    else -> null
                }
                val stoneDesc = stringResource(
                    id = R.string.a11y_stone_visual_fmt,
                    stringResource(id = item.symbol.nameRes)
                )
                val relX = item.x * unitPx
                val relY = item.y * unitPx
                val spinDir = if (renderIndex % 2 == 0) 1f else -1f
                val spinTotal = 220f + (renderIndex % 3) * 85f

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (centerX - hitPx * 0.5f).roundToInt(),
                                y = (centerY - hitPx * 0.5f).roundToInt()
                            )
                        }
                        .size(hitDp)
                        .graphicsLayer {
                            val p = ThrowMotionMath.staggerProgress(castProgress.value, renderIndex, totalItems, 0.36f)
                            val eased = ThrowMotionMath.easeOutCubic(p)
                            translationX = -relX * (1f - eased)
                            translationY = -relY * (1f - eased) +
                                ThrowMotionMath.parabolicArcOffset(p, arcPeakPx) +
                                ThrowMotionMath.impactBounceOffset(p, bouncePx)
                            val s = ThrowMotionMath.ballisticScale(p, startScale = 0.36f, apexBoost = 0.26f)
                            scaleX = s
                            scaleY = s
                            rotationZ = ThrowMotionMath.decayingSpin(p, spinTotal, spinDir)
                            alpha = (p * 3.5f).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .semantics(mergeDescendants = true) {
                            contentDescription = stoneDesc
                        }
                        .clickable { onSelectStone(item.symbol) },
                    contentAlignment = Alignment.Center
                ) {
                    OrakniumStoneCanvas(
                        stone = item.symbol,
                        isShadowZone = isShadowZone,
                        isSelected = isSelected,
                        haloColor = zoneHalo,
                        seedAngleDeg = item.angleDeg,
                        modifier = Modifier.size(stoneDp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.lithomancy_mat_tap_hint),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompassElementTag(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.30f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold.copy(alpha = 0.85f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
