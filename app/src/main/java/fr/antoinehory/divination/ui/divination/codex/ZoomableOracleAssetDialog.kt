package fr.antoinehory.divination.ui.divination.codex

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.ui.divination.conchyomancy.ObiPatternCanvas
import fr.antoinehory.divination.ui.divination.conchyomancy.OduPatternCanvas
import fr.antoinehory.divination.ui.divination.lithomancy.OrakniumStoneCanvas
import fr.antoinehory.divination.ui.divination.numerology.NumerologyNumberBadgeCanvas
import fr.antoinehory.divination.ui.divination.tarot.TarotCardFace
import fr.antoinehory.divination.ui.divination.yijing.YiJingPolarityLinesCanvas
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.roundToInt

/**
 * Full-screen interactive Mystic Arcana lightbox allowing pinch-to-zoom, pan, double-tap,
 * `+`/`−`/reset controls, and orientation flip to inspect fine Tarot, Rune, and Yi Jing details.
 */
@Composable
fun ZoomableOracleAssetDialog(
    entry: ResolvedCodexEntry,
    isReversed: Boolean,
    onToggleReversed: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    var scale by rememberSaveable(entry.id) { mutableFloatStateOf(1f) }
    var offset by remember(entry.id) { mutableStateOf(Offset.Zero) }

    val rotationAngle by animateFloatAsState(
        targetValue = if (isReversed && entry.canBeReversed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ZoomAssetRotation"
    )

    val accentColor = if (isReversed && entry.canBeReversed) OrakniumCyan else OrakniumGold
    val displayName = entry.resolveDisplayName()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OrakniumBackground.copy(alpha = 0.96f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildString {
                            append("#${entry.order.toString().padStart(2, '0')}")
                            if (!entry.glyphBadge.isNullOrBlank()) {
                                append(" • ${entry.glyphBadge}")
                            }
                            if (entry.canBeReversed) {
                                append(" • ")
                                append(
                                    if (isReversed) {
                                        stringResource(id = R.string.codex_orientation_reversed)
                                    } else {
                                        stringResource(id = R.string.codex_orientation_upright)
                                    }
                                )
                            }
                        }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.codex_close_button),
                            tint = OrakniumTextPrimary
                        )
                    }
                }

                // Interactive zoom & pan viewport
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val density = LocalDensity.current
                    val viewportW = with(density) { maxWidth.toPx() }
                    val viewportH = with(density) { maxHeight.toPx() }

                    fun clampOffset(candidate: Offset, targetScale: Float): Offset {
                        if (targetScale <= 1f) return Offset.Zero
                        val maxX = ((viewportW * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
                        val maxY = ((viewportH * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
                        return Offset(
                            x = candidate.x.coerceIn(-maxX, maxX),
                            y = candidate.y.coerceIn(-maxY, maxY)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(entry.id) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (scale > 1.25f) {
                                            scale = 1f
                                            offset = Offset.Zero
                                        } else {
                                            scale = 2.4f
                                        }
                                    }
                                )
                            }
                            .pointerInput(entry.id, viewportW, viewportH) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                    val newOffset = if (newScale > 1f) {
                                        clampOffset(offset + pan, newScale)
                                    } else {
                                        Offset.Zero
                                    }
                                    scale = newScale
                                    offset = newOffset
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                entry.lithomancyStone != null -> {
                                    Box(
                                        modifier = Modifier
                                            .size(250.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.24f),
                                                        OrakniumSurfaceElevated
                                                    )
                                                )
                                            )
                                            .border(2.dp, accentColor.copy(alpha = 0.7f), CircleShape)
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OrakniumStoneCanvas(
                                            stone = entry.lithomancyStone,
                                            isSelected = true,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                entry.obiFigure != null -> {
                                    Box(
                                        modifier = Modifier
                                            .size(250.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.24f),
                                                        OrakniumSurfaceElevated
                                                    )
                                                )
                                            )
                                            .border(2.dp, accentColor.copy(alpha = 0.7f), CircleShape)
                                            .padding(36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ObiPatternCanvas(
                                            figure = entry.obiFigure,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                entry.oduSign != null -> {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .fillMaxWidth(0.74f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.22f),
                                                        OrakniumSurfaceElevated
                                                    )
                                                )
                                            )
                                            .border(2.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OduPatternCanvas(
                                            odu = entry.oduSign,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                entry.yijingLines != null -> {
                                    Box(
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .fillMaxWidth(0.72f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.22f),
                                                        OrakniumSurfaceElevated
                                                    )
                                                )
                                            )
                                            .border(2.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                                            .padding(28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        YiJingPolarityLinesCanvas(
                                            linesYang = entry.yijingLines,
                                            accentColor = accentColor,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                entry.tarotMajorArcana != null -> {
                                    TarotCardFace(
                                        card = TarotCard.Major(entry.tarotMajorArcana),
                                        isReversed = isReversed,
                                        isSelected = true,
                                        showTitleFooter = true,
                                        compact = false,
                                        modifier = Modifier
                                            .widthIn(max = 270.dp)
                                            .fillMaxWidth(0.70f)
                                    )
                                }

                                entry.tarotMinorSuit != null && entry.tarotMinorRank != null -> {
                                    TarotCardFace(
                                        card = TarotCard.Minor(entry.tarotMinorSuit, entry.tarotMinorRank),
                                        isReversed = isReversed,
                                        isSelected = true,
                                        showTitleFooter = true,
                                        compact = false,
                                        modifier = Modifier
                                            .widthIn(max = 270.dp)
                                            .fillMaxWidth(0.70f)
                                    )
                                }

                                entry.numerologyBadge != null -> {
                                    NumerologyNumberBadgeCanvas(
                                        label = entry.numerologyBadge,
                                        accentColor = if (entry.numerologyIsMasterOrKarmic) OrakniumCyan else OrakniumGold,
                                        isMasterOrKarmic = entry.numerologyIsMasterOrKarmic,
                                        modifier = Modifier.size(240.dp)
                                    )
                                }

                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(250.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.26f),
                                                        OrakniumSurfaceElevated
                                                    )
                                                )
                                            )
                                            .border(2.dp, accentColor.copy(alpha = 0.7f), CircleShape)
                                            .padding(36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = entry.drawableRes),
                                            contentDescription = displayName,
                                            tint = if (entry.useOriginalColors) Color.Unspecified else accentColor,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    rotationZ = rotationAngle
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.codex_zoom_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurface,
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val next = (scale - ZOOM_STEP).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                    scale = next
                                    if (next <= 1f) offset = Offset.Zero
                                },
                                enabled = scale > MIN_ZOOM
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ZoomOut,
                                    contentDescription = stringResource(id = R.string.codex_zoom_out_desc),
                                    tint = if (scale > MIN_ZOOM) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.4f)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = OrakniumSurfaceElevated,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = {
                                                scale = 1f
                                                offset = Offset.Zero
                                            }
                                        )
                                    }
                            ) {
                                Text(
                                    text = "${(scale * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    scale = (scale + ZOOM_STEP).coerceIn(MIN_ZOOM, MAX_ZOOM)
                                },
                                enabled = scale < MAX_ZOOM
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ZoomIn,
                                    contentDescription = stringResource(id = R.string.codex_zoom_in_desc),
                                    tint = if (scale < MAX_ZOOM) OrakniumGold else OrakniumTextSecondary.copy(alpha = 0.4f)
                                )
                            }

                            IconButton(
                                onClick = {
                                    scale = 1f
                                    offset = Offset.Zero
                                },
                                enabled = scale != 1f || offset != Offset.Zero
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RestartAlt,
                                    contentDescription = stringResource(id = R.string.codex_zoom_reset_desc),
                                    tint = if (scale != 1f || offset != Offset.Zero) OrakniumCyan else OrakniumTextSecondary.copy(alpha = 0.4f)
                                )
                            }

                            if (entry.canBeReversed && onToggleReversed != null) {
                                Spacer(modifier = Modifier.width(2.dp))
                                IconButton(onClick = onToggleReversed) {
                                    Icon(
                                        imageVector = Icons.Outlined.FlipCameraAndroid,
                                        contentDescription = stringResource(id = R.string.codex_orientation_reversed),
                                        tint = accentColor
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

private const val MIN_ZOOM = 1f
private const val MAX_ZOOM = 4f
private const val ZOOM_STEP = 0.5f
