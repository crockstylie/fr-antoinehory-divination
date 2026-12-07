package fr.antoinehory.divination.ui.divination.codex

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.conchyomancy.ObiPatternCanvas
import fr.antoinehory.divination.ui.divination.conchyomancy.OduPatternCanvas
import fr.antoinehory.divination.ui.divination.lithomancy.OrakniumStoneCanvas
import fr.antoinehory.divination.ui.divination.numerology.NumerologyNumberBadgeCanvas
import fr.antoinehory.divination.ui.divination.tarot.TarotCardFace
import fr.antoinehory.divination.ui.divination.yijing.YiJingPolarityLinesCanvas
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlinx.coroutines.launch

/**
 * Interactive Mystic Arcana pop-up displaying an encyclopedic [ResolvedCodexEntry],
 * featuring a live 180-degree Upright/Reversed toggle, tap-to-zoom lightbox inspection,
 * and left/right horizontal swipe browsing across [entries].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OracleSymbolDetailDialog(
    entry: ResolvedCodexEntry,
    onDismiss: () -> Unit,
    initialReversed: Boolean = false,
    entries: List<ResolvedCodexEntry> = listOf(entry),
    onEntryChanged: ((ResolvedCodexEntry) -> Unit)? = null,
    initialZoomOpen: Boolean = false
) {
    val safeEntries = remember(entries, entry) {
        if (entries.any { it.id == entry.id }) entries else listOf(entry)
    }
    val targetIndex = remember(safeEntries, entry.id) {
        safeEntries.indexOfFirst { it.id == entry.id }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = targetIndex,
        pageCount = { safeEntries.size }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(targetIndex, safeEntries) {
        if (pagerState.currentPage != targetIndex) {
            pagerState.scrollToPage(targetIndex)
        }
    }

    val currentEntry = safeEntries.getOrNull(pagerState.currentPage) ?: entry

    LaunchedEffect(pagerState.currentPage, safeEntries) {
        safeEntries.getOrNull(pagerState.currentPage)?.let { visibleEntry ->
            if (visibleEntry.id != entry.id) {
                onEntryChanged?.invoke(visibleEntry)
            }
        }
    }

    var showReversed by rememberSaveable(currentEntry.id, initialReversed) {
        mutableStateOf(
            if (currentEntry.id == entry.id) {
                initialReversed && currentEntry.canBeReversed
            } else {
                false
            }
        )
    }
    var isZoomOpen by rememberSaveable(entry.id, initialZoomOpen) {
        mutableStateOf(initialZoomOpen)
    }

    if (isZoomOpen) {
        ZoomableOracleAssetDialog(
            entry = currentEntry,
            isReversed = showReversed,
            onToggleReversed = if (currentEntry.canBeReversed) {
                { showReversed = !showReversed }
            } else {
                null
            },
            onDismiss = { isZoomOpen = false }
        )
    }

    val accentColor = if (showReversed && currentEntry.canBeReversed) OrakniumCyan else OrakniumGold

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .heightIn(max = 740.dp),
            shape = RoundedCornerShape(24.dp),
            color = OrakniumSurface,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Header row: #order + phonetic/glyph + pager counter + close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerMeta = buildString {
                        append("#${currentEntry.order.toString().padStart(2, '0')}")
                        if (!currentEntry.glyphBadge.isNullOrBlank()) {
                            append(" • ${currentEntry.glyphBadge}")
                        }
                        if (!currentEntry.phoneticBadge.isNullOrBlank()) {
                            append(" [${currentEntry.phoneticBadge}]")
                        }
                    }
                    Text(
                        text = headerMeta,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (safeEntries.size > 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                    coroutineScope.launch { pagerState.animateScrollToPage(prev) }
                                },
                                enabled = pagerState.currentPage > 0,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = stringResource(id = R.string.codex_prev_entry_desc),
                                    tint = if (pagerState.currentPage > 0) accentColor else OrakniumTextSecondary.copy(alpha = 0.35f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = OrakniumSurfaceElevated,
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${pagerState.currentPage + 1}/${safeEntries.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrakniumTextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val next = (pagerState.currentPage + 1).coerceAtMost(safeEntries.lastIndex)
                                    coroutineScope.launch { pagerState.animateScrollToPage(next) }
                                },
                                enabled = pagerState.currentPage < safeEntries.lastIndex,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(id = R.string.codex_next_entry_desc),
                                    tint = if (pagerState.currentPage < safeEntries.lastIndex) accentColor else OrakniumTextSecondary.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.codex_close_button),
                            tint = OrakniumTextSecondary
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    beyondViewportPageCount = 1
                ) { pageIndex ->
                    val pageEntry = safeEntries[pageIndex]
                    val isPageActive = pageEntry.id == currentEntry.id
                    val pageReversed = if (isPageActive) showReversed else false
                    OracleSymbolDetailPageBody(
                        entry = pageEntry,
                        showReversed = pageReversed,
                        onSelectReversed = { reversed ->
                            if (isPageActive) {
                                showReversed = reversed
                            }
                        },
                        onOpenZoom = { isZoomOpen = true }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = OrakniumGold.copy(alpha = 0.18f))
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = OrakniumBackground
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.codex_close_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OracleSymbolDetailPageBody(
    entry: ResolvedCodexEntry,
    showReversed: Boolean,
    onSelectReversed: (Boolean) -> Unit,
    onOpenZoom: () -> Unit
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (showReversed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "CodexSymbolRotation"
    )
    val accentColor = if (showReversed && entry.canBeReversed) OrakniumCyan else OrakniumGold
    val name = entry.resolveDisplayName()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Clickable asset preview with zoom badge
        val tarotCard: TarotCard? = when {
            entry.tarotMajorArcana != null -> TarotCard.Major(entry.tarotMajorArcana)
            entry.tarotMinorSuit != null && entry.tarotMinorRank != null ->
                TarotCard.Minor(entry.tarotMinorSuit, entry.tarotMinorRank)
            else -> null
        }

        Box(
            modifier = Modifier.clickable(onClick = onOpenZoom),
            contentAlignment = Alignment.BottomEnd
        ) {
            if (tarotCard != null) {
                TarotCardFace(
                    card = tarotCard,
                    isReversed = showReversed,
                    isSelected = true,
                    showTitleFooter = false,
                    compact = false,
                    modifier = Modifier.width(108.dp)
                )
            } else if (entry.numerologyBadge != null) {
                NumerologyNumberBadgeCanvas(
                    label = entry.numerologyBadge,
                    accentColor = if (entry.numerologyIsMasterOrKarmic) OrakniumCyan else OrakniumGold,
                    isMasterOrKarmic = entry.numerologyIsMasterOrKarmic,
                    modifier = Modifier.size(116.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.24f),
                                    OrakniumSurfaceElevated
                                )
                            )
                        )
                        .border(2.dp, accentColor.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (entry.lithomancyStone != null) {
                        OrakniumStoneCanvas(
                            stone = entry.lithomancyStone,
                            isSelected = true,
                            modifier = Modifier.size(76.dp)
                        )
                    } else if (entry.obiFigure != null) {
                        ObiPatternCanvas(
                            figure = entry.obiFigure,
                            modifier = Modifier.size(66.dp)
                        )
                    } else if (entry.oduSign != null) {
                        OduPatternCanvas(
                            odu = entry.oduSign,
                            modifier = Modifier.size(74.dp)
                        )
                    } else if (entry.yijingLines != null) {
                        YiJingPolarityLinesCanvas(
                            linesYang = entry.yijingLines,
                            accentColor = accentColor,
                            modifier = Modifier.size(width = 62.dp, height = 62.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = entry.drawableRes),
                            contentDescription = name,
                            tint = if (entry.useOriginalColors) Color.Unspecified else accentColor,
                            modifier = Modifier
                                .size(68.dp)
                                .graphicsLayer {
                                    rotationZ = rotationAngle
                                }
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
                modifier = Modifier.padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ZoomIn,
                    contentDescription = stringResource(id = R.string.codex_zoom_open_desc, name),
                    tint = accentColor,
                    modifier = Modifier
                        .padding(5.dp)
                        .size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (entry.canBeReversed) {
            OrientationToggleRow(
                isReversed = showReversed,
                onSelectReversed = onSelectReversed
            )
        } else if (entry.yijingLines == null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, OrakniumEmerald.copy(alpha = 0.45f))
            ) {
                Text(
                    text = stringResource(id = R.string.codex_orientation_symmetric_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumEmerald,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetadataChip(
                label = stringResource(id = entry.categoryLabelRes),
                accent = OrakniumGold
            )
            entry.elementRes?.let { resId ->
                MetadataChip(
                    label = stringResource(id = resId),
                    accent = OrakniumCyan
                )
            }
            entry.polarityRes?.let { resId ->
                MetadataChip(
                    label = stringResource(id = resId),
                    accent = OrakniumEmerald
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderColor = OrakniumGold.copy(alpha = 0.25f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.codex_literal_section),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = entry.literalRes),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(id = entry.keywordsRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumCyan
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        MeaningSectionCard(
            title = stringResource(id = entry.uprightTitleOverrideRes ?: R.string.codex_upright_section),
            body = stringResource(id = entry.uprightRes),
            accent = OrakniumGold,
            isHighlighted = !showReversed
        )

        entry.reversedRes?.let { reversedResId ->
            Spacer(modifier = Modifier.height(10.dp))
            val sectionTitle = when {
                entry.secondaryTitleOverrideRes != null -> stringResource(id = entry.secondaryTitleOverrideRes)
                entry.canBeReversed -> stringResource(id = R.string.codex_reversed_section)
                else -> stringResource(id = R.string.codex_symmetric_section)
            }
            MeaningSectionCard(
                title = sectionTitle,
                body = stringResource(id = reversedResId),
                accent = if (entry.canBeReversed) OrakniumCyan else OrakniumEmerald,
                isHighlighted = showReversed
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun OrientationToggleRow(
    isReversed: Boolean,
    onSelectReversed: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(OrakniumSurfaceElevated)
            .border(1.dp, OrakniumGold.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OrientationTogglePill(
            label = stringResource(id = R.string.codex_orientation_upright),
            selected = !isReversed,
            accent = OrakniumGold,
            onClick = { onSelectReversed(false) }
        )
        OrientationTogglePill(
            label = stringResource(id = R.string.codex_orientation_reversed),
            selected = isReversed,
            accent = OrakniumCyan,
            showFlipIcon = true,
            onClick = { onSelectReversed(true) }
        )
    }
}

@Composable
private fun OrientationTogglePill(
    label: String,
    selected: Boolean,
    accent: Color,
    showFlipIcon: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showFlipIcon) {
                Icon(
                    imageVector = Icons.Outlined.FlipCameraAndroid,
                    contentDescription = null,
                    tint = if (selected) OrakniumBackground else accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) OrakniumBackground else OrakniumTextSecondary
            )
        }
    }
}

@Composable
private fun MetadataChip(
    label: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun MeaningSectionCard(
    title: String,
    body: String,
    accent: Color,
    isHighlighted: Boolean
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = if (isHighlighted) accent else accent.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )
    }
}
