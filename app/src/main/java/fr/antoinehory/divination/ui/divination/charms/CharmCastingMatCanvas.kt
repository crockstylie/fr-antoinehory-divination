package fr.antoinehory.divination.ui.divination.charms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import fr.antoinehory.divination.domain.divination.charms.CharmInsight
import fr.antoinehory.divination.domain.divination.charms.CharmMatType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.spatial.CastMatOutcome
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private const val CHARM_MAT_BOUND = 1.24f
private val ROMAN_HOUSES = listOf(
    "I", "II", "III", "IV", "V", "VI",
    "VII", "VIII", "IX", "X", "XI", "XII"
)

/**
 * Interactive 2D Charm Casting cloth rendering the 4 mat geometries
 * (`SELF_CONCENTRIC`, `TIMELINE_BANDS`, `LIFE_QUADRANTS`, `ZODIAC_WHEEL_12`),
 * cluster links, directional pointer rays (`±30°` cone matches), layer stacking by `layerIndex`,
 * and face-down veil indicators.
 */
@Composable
fun CharmCastingMatCanvas(
    matType: CharmMatType,
    outcome: CastMatOutcome<CharmSymbol>,
    directionalInsights: List<CharmInsight.DirectionalPointer>,
    selectedCharmId: String?,
    onSelectCharm: (CharmSymbol) -> Unit,
    modifier: Modifier = Modifier,
    animateCast: Boolean = false
) {
    val orderedForRender = remember(outcome.items) {
        outcome.items.sortedBy { it.layerIndex }
    }
    val itemByCharm = remember(outcome.items) {
        outcome.items.associateBy { it.symbol }
    }
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = outcome,
        animate = animateCast,
        reducedMotion = reducedMotion,
        durationMs = 860,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    val matTitle = stringResource(id = R.string.charm_casting_screen_title)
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
                    val unitRadius = (minOf(size.width, size.height) * 0.5f) / CHARM_MAT_BOUND
                    val outerR = unitRadius * 1.00f

                    val clothBrush = Brush.radialGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.98f),
                            OrakniumSurface.copy(alpha = 0.98f),
                            OrakniumBackground
                        ),
                        center = center,
                        radius = outerR * 1.22f
                    )
                    val centerGlow = Brush.radialGradient(
                        colors = listOf(
                            OrakniumGold.copy(alpha = 0.16f),
                            OrakniumCyan.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = outerR * 0.65f
                    )
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    val rayDashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

                    val clusterLines = buildList {
                        outcome.clusters.forEach { cluster ->
                            val members = cluster.items
                            for (i in members.indices) {
                                for (j in (i + 1) until members.size) {
                                    val a = members[i]
                                    val b = members[j]
                                    if (hypot(a.x - b.x, a.y - b.y) <= 0.30f) {
                                        add(
                                            Offset(center.x + a.x * unitRadius, center.y + a.y * unitRadius) to
                                                Offset(center.x + b.x * unitRadius, center.y + b.y * unitRadius)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val pointerRays = directionalInsights.mapNotNull { insight ->
                        val src = itemByCharm[insight.sourceCharm] ?: return@mapNotNull null
                        val dst = itemByCharm[insight.targetCharm] ?: return@mapNotNull null
                        Offset(center.x + src.x * unitRadius, center.y + src.y * unitRadius) to
                            Offset(center.x + dst.x * unitRadius, center.y + dst.y * unitRadius)
                    }

                    onDrawBehind {
                        drawRect(brush = clothBrush)
                        drawCircle(brush = centerGlow, radius = outerR * 0.65f, center = center)

                        when (matType) {
                            CharmMatType.SELF_CONCENTRIC -> {
                                val heartR = unitRadius * 0.42f
                                val activeR = unitRadius * 0.78f
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.55f),
                                    radius = outerR,
                                    center = center,
                                    style = Stroke(width = 2.2f)
                                )
                                drawCircle(
                                    color = OrakniumCyan.copy(alpha = 0.38f),
                                    radius = activeR,
                                    center = center,
                                    style = Stroke(width = 1.6f, pathEffect = dashEffect)
                                )
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.72f),
                                    radius = heartR,
                                    center = center,
                                    style = Stroke(width = 2.0f)
                                )
                            }

                            CharmMatType.TIMELINE_BANDS -> {
                                val boxHalf = unitRadius * 1.05f
                                val topLeft = Offset(center.x - boxHalf, center.y - boxHalf)
                                val boxSize = Size(boxHalf * 2f, boxHalf * 2f)
                                val presentHalf = unitRadius * 0.33f
                                drawRoundRect(
                                    color = OrakniumGold.copy(alpha = 0.55f),
                                    topLeft = topLeft,
                                    size = boxSize,
                                    cornerRadius = CornerRadius(24f, 24f),
                                    style = Stroke(width = 2.2f)
                                )
                                drawRect(
                                    color = OrakniumGold.copy(alpha = 0.06f),
                                    topLeft = Offset(center.x - presentHalf, center.y - boxHalf),
                                    size = Size(presentHalf * 2f, boxHalf * 2f)
                                )
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.45f),
                                    start = Offset(center.x - presentHalf, center.y - boxHalf),
                                    end = Offset(center.x - presentHalf, center.y + boxHalf),
                                    strokeWidth = 1.8f,
                                    pathEffect = dashEffect
                                )
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.45f),
                                    start = Offset(center.x + presentHalf, center.y - boxHalf),
                                    end = Offset(center.x + presentHalf, center.y + boxHalf),
                                    strokeWidth = 1.8f,
                                    pathEffect = dashEffect
                                )
                            }

                            CharmMatType.LIFE_QUADRANTS -> {
                                val coreR = unitRadius * 0.28f
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.55f),
                                    radius = outerR,
                                    center = center,
                                    style = Stroke(width = 2.2f)
                                )
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.35f),
                                    start = Offset(center.x - outerR, center.y),
                                    end = Offset(center.x + outerR, center.y),
                                    strokeWidth = 1.5f,
                                    pathEffect = dashEffect
                                )
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.35f),
                                    start = Offset(center.x, center.y - outerR),
                                    end = Offset(center.x, center.y + outerR),
                                    strokeWidth = 1.5f,
                                    pathEffect = dashEffect
                                )
                                drawCircle(
                                    color = OrakniumSurfaceElevated,
                                    radius = coreR,
                                    center = center
                                )
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.72f),
                                    radius = coreR,
                                    center = center,
                                    style = Stroke(width = 2.0f)
                                )
                            }

                            CharmMatType.ZODIAC_WHEEL_12 -> {
                                val innerHubR = unitRadius * 0.24f
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.58f),
                                    radius = outerR,
                                    center = center,
                                    style = Stroke(width = 2.2f)
                                )
                                drawCircle(
                                    color = OrakniumCyan.copy(alpha = 0.35f),
                                    radius = unitRadius * 0.66f,
                                    center = center,
                                    style = Stroke(width = 1.2f, pathEffect = dashEffect)
                                )
                                for (sector in 0 until 12) {
                                    val rad = (sector * 30.0) * (PI / 180.0)
                                    val dx = sin(rad).toFloat()
                                    val dy = -cos(rad).toFloat()
                                    drawLine(
                                        color = OrakniumGold.copy(alpha = 0.26f),
                                        start = Offset(center.x + dx * innerHubR, center.y + dy * innerHubR),
                                        end = Offset(center.x + dx * outerR, center.y + dy * outerR),
                                        strokeWidth = 1.3f
                                    )
                                }
                                drawCircle(
                                    color = OrakniumGold.copy(alpha = 0.52f),
                                    radius = innerHubR,
                                    center = center,
                                    style = Stroke(width = 1.8f)
                                )
                            }
                        }

                        // Cluster synergy links & directional rays fade in after charms settle
                        val connectorAlpha = ThrowMotionMath.connectorFadeAlpha(castProgress.value)
                        if (connectorAlpha > 0f) {
                            clusterLines.forEach { (start, end) ->
                                drawLine(
                                    color = OrakniumCyan.copy(alpha = 0.55f * connectorAlpha),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.4f,
                                    cap = StrokeCap.Round
                                )
                            }

                            pointerRays.forEach { (start, end) ->
                                drawLine(
                                    color = OrakniumGold.copy(alpha = 0.72f * connectorAlpha),
                                    start = start,
                                    end = end,
                                    strokeWidth = 2.0f,
                                    cap = StrokeCap.Round,
                                    pathEffect = rayDashEffect
                                )
                            }
                        }
                    }
                }
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val unitPx = (minOf(widthPx, heightPx) * 0.5f) / CHARM_MAT_BOUND
            val tokenDp = if (outcome.items.size >= 11) 36.dp else 40.dp
            val hitDp = 48.dp
            val hitPx = with(density) { hitDp.toPx() }
            val faceDownText = stringResource(id = R.string.a11y_mat_item_face_down)
            val signifierText = stringResource(id = R.string.a11y_mat_item_signifier)

            // Zone Labels per mat geometry
            when (matType) {
                CharmMatType.SELF_CONCENTRIC -> Unit
                CharmMatType.TIMELINE_BANDS -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MatTag(stringResource(id = R.string.charm_mat_band_past))
                        MatTag(stringResource(id = R.string.charm_mat_band_present))
                        MatTag(stringResource(id = R.string.charm_mat_band_future))
                    }
                }
                CharmMatType.LIFE_QUADRANTS -> {
                    MatTag(
                        label = stringResource(id = R.string.charm_mat_quad_heart),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                    MatTag(
                        label = stringResource(id = R.string.charm_mat_quad_work),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    )
                    MatTag(
                        label = stringResource(id = R.string.charm_mat_quad_energy),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                    MatTag(
                        label = stringResource(id = R.string.charm_mat_quad_spirit),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                    MatTag(
                        label = stringResource(id = R.string.charm_mat_quad_center),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                CharmMatType.ZODIAC_WHEEL_12 -> {
                    val labelRadiusPx = unitPx * 1.11f
                    ROMAN_HOUSES.forEachIndexed { idx, numeral ->
                        val angleRad = (idx * 30.0 + 15.0) * (PI / 180.0)
                        val cx = widthPx * 0.5f + (sin(angleRad) * labelRadiusPx).toFloat()
                        val cy = heightPx * 0.5f - (cos(angleRad) * labelRadiusPx).toFloat()
                        Text(
                            text = numeral,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold.copy(alpha = 0.78f),
                            modifier = Modifier.offset {
                                IntOffset(
                                    x = (cx - 10.dp.toPx()).roundToInt(),
                                    y = (cy - 8.dp.toPx()).roundToInt()
                                )
                            }
                        )
                    }
                }
            }

            val arcPeakPx = with(density) { 46.dp.toPx() }
            val bouncePx = with(density) { 12.dp.toPx() }
            val totalItems = orderedForRender.size

            // Charm Tokens rendered strictly by layerIndex so overlaps visually stack accurately.
            orderedForRender.forEachIndexed { renderIndex, item ->
                val centerX = widthPx * 0.5f + item.x * unitPx
                val centerY = heightPx * 0.5f + item.y * unitPx
                val isSelected = item.symbol.id == selectedCharmId
                val charmName = stringResource(id = item.symbol.nameRes)
                val charmDesc = buildString {
                    append(charmName)
                    if (item.symbol.isSignifier) {
                        append(", ")
                        append(signifierText)
                    }
                    if (item.isFaceDown) {
                        append(", ")
                        append(faceDownText)
                    }
                }
                val relX = item.x * unitPx
                val relY = item.y * unitPx
                val spinDir = if (renderIndex % 2 == 0) 1f else -1f
                val spinTotal = 240f + (renderIndex % 4) * 70f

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
                            val s = ThrowMotionMath.ballisticScale(p, startScale = 0.34f, apexBoost = 0.28f)
                            scaleX = s
                            scaleY = s
                            rotationZ = ThrowMotionMath.decayingSpin(p, spinTotal, spinDir)
                            alpha = (p * 3.5f).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .semantics(mergeDescendants = true) {
                            contentDescription = charmDesc
                        }
                        .clickable { onSelectCharm(item.symbol) },
                    contentAlignment = Alignment.Center
                ) {
                    CharmMatToken(
                        item = item,
                        isSelected = isSelected,
                        modifier = Modifier.size(tokenDp)
                    )
                }
            }
        }

        Text(
            text = stringResource(id = R.string.charm_mat_tap_hint),
            style = MaterialTheme.typography.labelSmall,
            color = OrakniumTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CharmMatToken(
    item: CastObjectItem<CharmSymbol>,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val charm = item.symbol
    val borderColor = when {
        isSelected -> OrakniumGold
        charm.isSignifier -> OrakniumEmerald
        item.isFaceDown -> OrakniumCyan
        charm.isChallenge -> OrakniumError.copy(alpha = 0.85f)
        item.clusterId != null -> OrakniumCyan.copy(alpha = 0.75f)
        else -> OrakniumGold.copy(alpha = 0.55f)
    }
    val bgColor = if (item.isFaceDown) {
        OrakniumBackground.copy(alpha = 0.94f)
    } else {
        OrakniumSurfaceElevated.copy(alpha = 0.96f)
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (item.isFaceDown) {
                    Modifier.drawWithCache {
                        val dashStroke = Stroke(
                            width = 3.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                        )
                        onDrawBehind {
                            drawCircle(
                                color = borderColor,
                                style = dashStroke
                            )
                        }
                    }
                } else {
                    Modifier.border(
                        BorderStroke(if (isSelected) 2.2.dp else 1.4.dp, borderColor),
                        CircleShape
                    )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = charm.drawableRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(0.76f)
                .graphicsLayer {
                    rotationZ = item.angleDeg
                    alpha = if (item.isFaceDown) 0.58f else 1f
                }
        )
    }
}

@Composable
private fun MatTag(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.32f))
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
