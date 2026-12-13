package fr.antoinehory.divination.ui.divination.conchyomancy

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.conchyomancy.CastConchyomancyUseCase
import fr.antoinehory.divination.domain.divination.conchyomancy.CowrieToken
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.MatCluster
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
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val ATE_MAT_BOUND = 1.18f

/**
 * Interactive 2D circular woven *Ate* mat (`CONCHY_ODU_SIXTEEN`) displaying the inner
 * *Vie personnelle* ring (`r <= 0.62`), outer *Influences externes* ring (`0.62 < r <= 1.0`),
 * *Iré* (≥3 open) and *Osogbo* (≥3 closed) cluster links, and clickable rotated cowrie sprites.
 */
@Composable
fun CowrieMatCanvas(
    outcome: CastMatOutcome<CowrieToken>,
    ireClusters: List<MatCluster<CowrieToken>>,
    osogboClusters: List<MatCluster<CowrieToken>>,
    selectedSlotIndex: Int?,
    onSelectCowrieIndex: (Int) -> Unit,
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
        durationMs = 840,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    val matTitle = stringResource(id = R.string.conchy_screen_title)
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
                    val unitRadius = (minOf(size.width, size.height) * 0.5f) / ATE_MAT_BOUND
                    val outerR = unitRadius * CastConchyomancyUseCase.ATE_MAT_CONFIG.outerRadius
                    val innerR = unitRadius * CastConchyomancyUseCase.ATE_MAT_CONFIG.heartRadius

                    val matBrush = Brush.radialGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.98f),
                            OrakniumSurface.copy(alpha = 0.98f),
                            OrakniumBackground
                        ),
                        center = center,
                        radius = outerR * 1.18f
                    )
                    val innerGlow = Brush.radialGradient(
                        colors = listOf(
                            OrakniumGold.copy(alpha = 0.14f),
                            OrakniumCyan.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = innerR * 1.15f
                    )
                    val wovenDash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    val clusterDash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)

                    fun buildClusterSegments(clusters: List<MatCluster<CowrieToken>>): List<Pair<Offset, Offset>> =
                        buildList {
                            clusters.forEach { cluster ->
                                val members = cluster.items
                                for (i in members.indices) {
                                    for (j in (i + 1) until members.size) {
                                        val a = members[i]
                                        val b = members[j]
                                        if (hypot(a.x - b.x, a.y - b.y) <= 0.36f) {
                                            add(
                                                Offset(center.x + a.x * unitRadius, center.y + a.y * unitRadius) to
                                                    Offset(center.x + b.x * unitRadius, center.y + b.y * unitRadius)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                    val ireSegments = buildClusterSegments(ireClusters)
                    val osogboSegments = buildClusterSegments(osogboClusters)

                    onDrawBehind {
                        drawRect(brush = matBrush)
                        drawCircle(brush = innerGlow, radius = innerR * 1.15f, center = center)

                        // Woven Ate outer rim
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.62f),
                            radius = outerR,
                            center = center,
                            style = Stroke(width = 2.6f)
                        )
                        drawCircle(
                            color = OrakniumGold.copy(alpha = 0.26f),
                            radius = outerR * 0.95f,
                            center = center,
                            style = Stroke(width = 1.4f, pathEffect = wovenDash)
                        )

                        // Inner ring separating Personal Life (r <= 0.62) from External Influences
                        drawCircle(
                            color = OrakniumCyan.copy(alpha = 0.56f),
                            radius = innerR,
                            center = center,
                            style = Stroke(width = 2.0f, pathEffect = wovenDash)
                        )

                        // Subtle cardinal woven axes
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

                        // Iré & Osogbo cluster links fade in once cowries settle
                        val connectorAlpha = ThrowMotionMath.connectorFadeAlpha(castProgress.value)
                        if (connectorAlpha > 0f) {
                            ireSegments.forEach { (start, end) ->
                                drawLine(
                                    color = OrakniumEmerald.copy(alpha = 0.65f * connectorAlpha),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.6f,
                                    cap = StrokeCap.Round
                                )
                            }

                            osogboSegments.forEach { (start, end) ->
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.65f * connectorAlpha),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.4f,
                                    cap = StrokeCap.Round,
                                    pathEffect = clusterDash
                                )
                            }
                        }
                    }
                }
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val unitPx = (minOf(widthPx, heightPx) * 0.5f) / ATE_MAT_BOUND
            val tokenDp = 34.dp
            val hitDp = 48.dp
            val hitPx = with(density) { hitDp.toPx() }
            val openLabel = stringResource(id = R.string.conchy_cowrie_open_label)
            val closedLabel = stringResource(id = R.string.conchy_cowrie_closed_label)

            AteRingTag(
                label = stringResource(id = R.string.conchy_mat_inner_label),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 148.dp)
            )
            AteRingTag(
                label = stringResource(id = R.string.conchy_mat_outer_label),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )

            val arcPeakPx = with(density) { 40.dp.toPx() }
            val bouncePx = with(density) { 10.dp.toPx() }
            val totalItems = orderedForRender.size

            orderedForRender.forEachIndexed { renderIndex, item ->
                val slotIndex = item.symbol.order - 1
                val centerX = widthPx * 0.5f + item.x * unitPx
                val centerY = heightPx * 0.5f + item.y * unitPx
                val isSelected = selectedSlotIndex == slotIndex
                val cowrieDesc = "#${item.symbol.order} — ${if (item.isFaceDown) closedLabel else openLabel}"
                val relX = item.x * unitPx
                val relY = item.y * unitPx
                val spinDir = if (renderIndex % 2 == 0) 1f else -1f
                val spinTotal = 200f + (renderIndex % 4) * 75f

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
                            val p = ThrowMotionMath.staggerProgress(castProgress.value, renderIndex, totalItems, 0.42f)
                            val eased = ThrowMotionMath.easeOutCubic(p)
                            translationX = -relX * (1f - eased)
                            translationY = -relY * (1f - eased) +
                                ThrowMotionMath.parabolicArcOffset(p, arcPeakPx) +
                                ThrowMotionMath.impactBounceOffset(p, bouncePx)
                            val s = ThrowMotionMath.ballisticScale(p, startScale = 0.36f, apexBoost = 0.24f)
                            scaleX = s
                            scaleY = s
                            rotationZ = ThrowMotionMath.decayingSpin(p, spinTotal, spinDir)
                            alpha = (p * 3.5f).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .semantics(mergeDescendants = true) {
                            contentDescription = cowrieDesc
                        }
                        .clickable { onSelectCowrieIndex(slotIndex) },
                    contentAlignment = Alignment.Center
                ) {
                    CowrieMatToken(
                        item = item,
                        isSelected = isSelected,
                        modifier = Modifier.size(tokenDp)
                    )
                }
            }
        }

        Text(
            text = stringResource(id = R.string.conchy_mat_tap_hint),
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CowrieMatToken(
    item: CastObjectItem<CowrieToken>,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isSelected -> OrakniumGold
        !item.isFaceDown -> OrakniumGold.copy(alpha = 0.65f)
        else -> OrakniumCyan.copy(alpha = 0.55f)
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (isSelected) OrakniumSurfaceElevated else OrakniumBackground.copy(alpha = 0.85f)
            )
            .border(
                BorderStroke(if (isSelected) 2.dp else 1.1.dp, borderColor),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = if (item.isFaceDown) R.drawable.ic_cowrie_closed else R.drawable.ic_cowrie_open
            ),
            contentDescription = stringResource(
                id = if (item.isFaceDown) R.string.conchy_cowrie_closed_label else R.string.conchy_cowrie_open_label
            ),
            modifier = Modifier
                .fillMaxSize(0.84f)
                .graphicsLayer {
                    rotationZ = item.angleDeg
                }
        )
    }
}

@Composable
private fun AteRingTag(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.30f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = OrakniumGold.copy(alpha = 0.88f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
