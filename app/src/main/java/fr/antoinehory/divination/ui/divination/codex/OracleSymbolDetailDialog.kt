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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.divination.tarot.TarotMinorCardCanvas
import fr.antoinehory.divination.ui.divination.yijing.YiJingPolarityLinesCanvas
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Interactive Mystic Arcana pop-up displaying an encyclopedic [ResolvedCodexEntry],
 * featuring a live 180-degree Upright/Reversed toggle when supported by the symbol.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OracleSymbolDetailDialog(
    entry: ResolvedCodexEntry,
    onDismiss: () -> Unit,
    initialReversed: Boolean = false
) {
    var showReversed by remember(entry.id, initialReversed) {
        mutableStateOf(initialReversed && entry.canBeReversed)
    }
    val rotationAngle by animateFloatAsState(
        targetValue = if (showReversed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "CodexSymbolRotation"
    )
    val accentColor = if (showReversed) OrakniumCyan else OrakniumGold
    val name = entry.resolveDisplayName()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(24.dp),
            color = OrakniumSurface,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Header row: #order + phonetic/glyph + close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerMeta = buildString {
                        append("#${entry.order.toString().padStart(2, '0')}")
                        if (!entry.glyphBadge.isNullOrBlank()) {
                            append(" • ${entry.glyphBadge}")
                        }
                        if (!entry.phoneticBadge.isNullOrBlank()) {
                            append(" [${entry.phoneticBadge}]")
                        }
                    }
                    Text(
                        text = headerMeta,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.codex_close_button),
                            tint = OrakniumTextSecondary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Medallion with animated symbol rotation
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
                        if (entry.yijingLines != null) {
                            YiJingPolarityLinesCanvas(
                                linesYang = entry.yijingLines,
                                accentColor = accentColor,
                                modifier = Modifier.size(width = 62.dp, height = 62.dp)
                            )
                        } else if (entry.tarotMinorSuit != null && entry.tarotMinorRank != null) {
                            TarotMinorCardCanvas(
                                suit = entry.tarotMinorSuit,
                                rank = entry.tarotMinorRank,
                                accentColor = accentColor,
                                modifier = Modifier
                                    .size(width = 50.dp, height = 78.dp)
                                    .graphicsLayer {
                                        rotationZ = rotationAngle
                                    }
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = entry.drawableRes),
                                contentDescription = name,
                                tint = accentColor,
                                modifier = Modifier
                                    .size(68.dp)
                                    .graphicsLayer {
                                        rotationZ = rotationAngle
                                    }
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

                    // Upright / Reversed toggle or symmetric notice
                    if (entry.canBeReversed) {
                        OrientationToggleRow(
                            isReversed = showReversed,
                            onSelectReversed = { showReversed = it }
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

                    // Metadata badges (Category, Element, Polarity)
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

                    // Literal meaning & keywords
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

                    // Upright / Judgment meaning card
                    MeaningSectionCard(
                        title = stringResource(id = entry.uprightTitleOverrideRes ?: R.string.codex_upright_section),
                        body = stringResource(id = entry.uprightRes),
                        accent = OrakniumGold,
                        isHighlighted = !showReversed
                    )

                    // Reversed / Symmetric / Lines meaning card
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
