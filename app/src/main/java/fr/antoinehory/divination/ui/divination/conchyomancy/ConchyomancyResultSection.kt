package fr.antoinehory.divination.ui.divination.conchyomancy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyMatPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyCodexProvider
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyEvaluation
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisBreakdown
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiAnswerPolarity
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.spatial.CastObjectItem
import fr.antoinehory.divination.domain.divination.spatial.MatZone
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.common.rememberCastTimeline
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.runes.fluidityLabelRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary

/**
 * Interactive visual board for Conchyomancie:
 * - `CONCHY_OBI_FOUR`: 4 cowries + figure badge + optional 2nd confirmation throw & CTA button
 * - `CONCHY_CROSS_EIGHT`: 4-axis North/South/West/East cowrie layout
 * - `CONCHY_ODU_SIXTEEN`: Interactive *Ate* circular mat + Primary/Secondary throw selector + Dedans/Dehors & cluster pills + selected cowrie inspector
 * - `CONCHY_SHELL_PICK`: 3-shell sequential board
 */
@Composable
fun ConchyomancyBoardSection(
    evaluation: ConchyomancyEvaluation,
    selectedCowrieSlotIndex: Int?,
    selectedShellId: String?,
    viewingSecondaryMat: Boolean,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onSelectCowrieSlot: (Int) -> Unit,
    onSelectShell: (ShellSymbol) -> Unit,
    onToggleViewingSecondaryMat: (Boolean) -> Unit,
    onTriggerObiConfirmation: (EntropyTrigger) -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    modifier: Modifier = Modifier,
    animateCast: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (evaluation.spread) {
            ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                ObiBoard(
                    evaluation = evaluation,
                    isAnimatingReveal = isAnimatingReveal,
                    isShakeModeActive = isShakeModeActive,
                    animateCast = animateCast,
                    onTriggerObiConfirmation = onTriggerObiConfirmation,
                    onInspectCodexEntry = onInspectCodexEntry
                )
            }

            ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                CrossEightBoard(
                    evaluation = evaluation,
                    animateCast = animateCast
                )
            }

            ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                OduMatBoard(
                    evaluation = evaluation,
                    selectedCowrieSlotIndex = selectedCowrieSlotIndex,
                    viewingSecondaryMat = viewingSecondaryMat,
                    animateCast = animateCast,
                    onSelectCowrieSlot = onSelectCowrieSlot,
                    onToggleViewingSecondaryMat = onToggleViewingSecondaryMat,
                    onInspectCodexEntry = onInspectCodexEntry
                )
            }

            ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                ShellPickBoard(
                    evaluation = evaluation,
                    selectedShellId = selectedShellId,
                    onSelectShell = onSelectShell,
                    onInspectCodexEntry = onInspectCodexEntry
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObiBoard(
    evaluation: ConchyomancyEvaluation,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    animateCast: Boolean,
    onTriggerObiConfirmation: (EntropyTrigger) -> Unit,
    onInspectCodexEntry: (String) -> Unit
) {
    val primary = evaluation.obiPrimary ?: return
    val confirmation = evaluation.obiConfirmation
    val effectivePolarity = evaluation.obiConfirmedPolarity ?: primary.polarity
    val primaryColor = obiPolarityColor(primary.polarity)

    ObiThrowCard(
        label = stringResource(id = R.string.conchy_obi_primary_throw_label),
        figure = primary,
        cowriesClosed = evaluation.reading.drawnSymbols.take(4).map { it.isReversed },
        accent = primaryColor,
        animateCast = animateCast && confirmation == null,
        onInspect = {
            onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_OBI}${primary.name}")
        }
    )

    if (confirmation != null) {
        val confirmColor = obiPolarityColor(effectivePolarity)
        ObiThrowCard(
            label = stringResource(id = R.string.conchy_obi_confirm_throw_label),
            figure = confirmation,
            cowriesClosed = evaluation.reading.drawnSymbols.drop(4).take(4).map { it.isReversed },
            accent = confirmColor,
            animateCast = animateCast,
            onInspect = {
                onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_OBI}${confirmation.name}")
            }
        )
    } else if (evaluation.obiNeedsConfirmation) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumCyan.copy(alpha = 0.6f),
            contentPadding = PaddingValues(14.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ConchyBadgePill(
                    label = stringResource(id = R.string.conchy_obi_confirm_badge),
                    accent = OrakniumCyan
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    id = if (isShakeModeActive) {
                        R.string.conchy_drawing_obi_confirm_shake_instruction
                    } else {
                        R.string.conchy_drawing_obi_confirm_tap_instruction
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onTriggerObiConfirmation(EntropyTrigger(triggeredByShake = false)) },
                enabled = !isAnimatingReveal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrakniumCyan,
                    contentColor = OrakniumBackground
                )
            ) {
                Text(
                    text = stringResource(id = R.string.conchy_obi_confirm_cta),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ObiThrowCard(
    label: String,
    figure: ObiFigure,
    cowriesClosed: List<Boolean>,
    accent: Color,
    animateCast: Boolean,
    onInspect: () -> Unit
) {
    val figureName = stringResource(id = figure.obiNameRes)
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = figure to cowriesClosed,
        animate = animateCast,
        reducedMotion = reducedMotion,
        durationMs = 680,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.58f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = figureName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = figure.obiAnswerRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            IconButton(onClick = onInspect) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.conchy_inspect_symbol_desc, figureName),
                    tint = accent
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cowriesClosed.forEachIndexed { idx, isClosed ->
                val spinDir = if (idx % 2 == 0) 1f else -1f
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .graphicsLayer {
                            val p = ThrowMotionMath.staggerProgress(castProgress.value, idx, cowriesClosed.size, 0.35f)
                            translationY = ThrowMotionMath.parabolicArcOffset(p, 52f) +
                                ThrowMotionMath.impactBounceOffset(p, 12f) -
                                (1f - ThrowMotionMath.easeOutCubic(p)) * 28f
                            val s = ThrowMotionMath.ballisticScale(p, startScale = 0.55f, apexBoost = 0.22f)
                            scaleX = s
                            scaleY = s
                            rotationZ = ThrowMotionMath.decayingSpin(p, 190f, spinDir)
                            alpha = (p * 3f).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .background(OrakniumBackground.copy(alpha = 0.88f))
                        .border(
                            1.5.dp,
                            if (isClosed) OrakniumCyan.copy(alpha = 0.55f) else OrakniumGold.copy(alpha = 0.72f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = if (isClosed) R.drawable.ic_cowrie_closed else R.drawable.ic_cowrie_open
                        ),
                        contentDescription = stringResource(
                            id = if (isClosed) R.string.conchy_cowrie_closed_label else R.string.conchy_cowrie_open_label
                        ),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                id = R.string.conchy_cowrie_count_fmt,
                figure.openCount,
                figure.closedCount
            ),
            style = MaterialTheme.typography.labelMedium,
            color = OrakniumTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CrossEightBoard(
    evaluation: ConchyomancyEvaluation,
    animateCast: Boolean
) {
    val axesByRole = evaluation.crossAxes.associateBy { it.role }
    val drawn = evaluation.reading.drawnSymbols
    val reducedMotion = rememberReducedMotionEnabled()
    val feedback = LocalOrakniumFeedback.current
    val castProgress = rememberCastTimeline(
        triggerKey = evaluation.crossAxes,
        animate = animateCast,
        reducedMotion = reducedMotion,
        durationMs = 740,
        onImpact = { feedback.perform(haptic = OrakniumHapticCue.SELECT) }
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        axesByRole[fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole.TOP_PROTECTION]?.let { top ->
            CrossAxisTile(
                breakdown = top,
                cowriesClosed = top.role.slotRange.mapNotNull { drawn.getOrNull(it)?.isReversed },
                axisIndex = 0,
                castProgressProvider = { castProgress.value },
                modifier = Modifier.fillMaxWidth(0.76f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            axesByRole[fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole.LEFT_PAST]?.let { left ->
                CrossAxisTile(
                    breakdown = left,
                    cowriesClosed = left.role.slotRange.mapNotNull { drawn.getOrNull(it)?.isReversed },
                    axisIndex = 1,
                    castProgressProvider = { castProgress.value },
                    modifier = Modifier.weight(1f)
                )
            }
            axesByRole[fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole.RIGHT_FUTURE]?.let { right ->
                CrossAxisTile(
                    breakdown = right,
                    cowriesClosed = right.role.slotRange.mapNotNull { drawn.getOrNull(it)?.isReversed },
                    axisIndex = 2,
                    castProgressProvider = { castProgress.value },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        axesByRole[fr.antoinehory.divination.domain.divination.conchyomancy.CrossAxisRole.BOTTOM_ANCHOR]?.let { bottom ->
            CrossAxisTile(
                breakdown = bottom,
                cowriesClosed = bottom.role.slotRange.mapNotNull { drawn.getOrNull(it)?.isReversed },
                axisIndex = 3,
                castProgressProvider = { castProgress.value },
                modifier = Modifier.fillMaxWidth(0.76f)
            )
        }
    }
}

@Composable
private fun CrossAxisTile(
    breakdown: CrossAxisBreakdown,
    cowriesClosed: List<Boolean>,
    axisIndex: Int,
    castProgressProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val accent = polarityColor(breakdown.polarity)
    MysticCard(
        modifier = modifier.graphicsLayer {
            val p = ThrowMotionMath.staggerProgress(castProgressProvider(), axisIndex, 4, 0.36f)
            val s = ThrowMotionMath.ballisticScale(p, startScale = 0.78f, apexBoost = 0.08f)
            scaleX = s
            scaleY = s
            translationY = (1f - ThrowMotionMath.easeOutCubic(p)) * 22f
            alpha = (p * 3f).coerceIn(0f, 1f)
        },
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.50f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(id = breakdown.role.axisTitleRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                cowriesClosed.forEachIndexed { cIdx, isClosed ->
                    Image(
                        painter = painterResource(
                            id = if (isClosed) R.drawable.ic_cowrie_closed else R.drawable.ic_cowrie_open
                        ),
                        contentDescription = stringResource(
                            id = if (isClosed) R.string.conchy_cowrie_closed_label else R.string.conchy_cowrie_open_label
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                val p = ThrowMotionMath.staggerProgress(castProgressProvider(), axisIndex * 2 + cIdx, 8, 0.44f)
                                rotationZ = ThrowMotionMath.decayingSpin(p, 160f, if (cIdx % 2 == 0) 1f else -1f)
                                translationY = ThrowMotionMath.parabolicArcOffset(p, 26f)
                            }
                    )
                }
            }
            Text(
                text = stringResource(
                    id = R.string.conchy_cross_axis_summary_fmt,
                    breakdown.openCount,
                    breakdown.closedCount
                ),
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OduMatBoard(
    evaluation: ConchyomancyEvaluation,
    selectedCowrieSlotIndex: Int?,
    viewingSecondaryMat: Boolean,
    animateCast: Boolean,
    onSelectCowrieSlot: (Int) -> Unit,
    onToggleViewingSecondaryMat: (Boolean) -> Unit,
    onInspectCodexEntry: (String) -> Unit
) {
    val activeOutcome = if (viewingSecondaryMat && evaluation.secondaryMatOutcome != null) {
        evaluation.secondaryMatOutcome
    } else {
        evaluation.primaryMatOutcome
    } ?: return
    val activeOdu = if (viewingSecondaryMat && evaluation.oduSecondary != null) {
        evaluation.oduSecondary
    } else {
        evaluation.oduPrimary
    }

    if (evaluation.isDoubleOduMode) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !viewingSecondaryMat,
                onClick = { onToggleViewingSecondaryMat(false) },
                label = {
                    Text(
                        text = stringResource(id = R.string.conchy_odu_primary_throw_label),
                        fontWeight = if (!viewingSecondaryMat) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OrakniumGold,
                    selectedLabelColor = OrakniumBackground,
                    containerColor = OrakniumSurfaceElevated,
                    labelColor = OrakniumTextPrimary
                )
            )
            FilterChip(
                selected = viewingSecondaryMat,
                onClick = { onToggleViewingSecondaryMat(true) },
                label = {
                    Text(
                        text = stringResource(id = R.string.conchy_odu_secondary_throw_label),
                        fontWeight = if (viewingSecondaryMat) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = OrakniumCyan,
                    selectedLabelColor = OrakniumBackground,
                    containerColor = OrakniumSurfaceElevated,
                    labelColor = OrakniumTextPrimary
                )
            )
        }
    }

    if (activeOdu != null) {
        val oduName = stringResource(id = activeOdu.oduNameRes)
        val accent = if (activeOdu.isFavorable) OrakniumGold else OrakniumCyan
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = accent.copy(alpha = 0.52f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OduPatternCanvas(
                    odu = activeOdu,
                    modifier = Modifier.size(48.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$oduName (${activeOdu.openCount}/16)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = stringResource(id = activeOdu.oduArchetypeRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumTextPrimary
                    )
                }
                IconButton(
                    onClick = {
                        onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_ODU}${activeOdu.name}")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = stringResource(id = R.string.conchy_inspect_symbol_desc, oduName),
                        tint = accent
                    )
                }
            }
        }
    }

    CowrieMatCanvas(
        outcome = activeOutcome,
        ireClusters = if (viewingSecondaryMat) emptyList() else evaluation.ireClusters,
        osogboClusters = if (viewingSecondaryMat) emptyList() else evaluation.osogboClusters,
        selectedSlotIndex = selectedCowrieSlotIndex,
        onSelectCowrieIndex = onSelectCowrieSlot,
        animateCast = animateCast
    )

    // Selected cowrie inspector card
    val activeItem: CastObjectItem<*>? = activeOutcome.items.firstOrNull {
        it.symbol.order - 1 == selectedCowrieSlotIndex
    } ?: activeOutcome.items.firstOrNull()
    if (activeItem != null) {
        val zoneLabel = when (activeItem.zone) {
            MatZone.HEART -> stringResource(id = R.string.conchy_mat_inner_label)
            MatZone.ACTIVE, MatZone.PERIPHERY -> stringResource(id = R.string.conchy_mat_outer_label)
            MatZone.OUTSIDE -> stringResource(id = R.string.conchy_mat_outside_label)
        }
        val faceLabel = stringResource(
            id = if (activeItem.isFaceDown) R.string.conchy_cowrie_closed_label else R.string.conchy_cowrie_open_label
        )
        val itemAccent = if (activeItem.isFaceDown) OrakniumCyan else OrakniumGold

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = OrakniumSurfaceElevated.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, itemAccent.copy(alpha = 0.50f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (activeItem.isFaceDown) R.drawable.ic_cowrie_closed else R.drawable.ic_cowrie_open
                    ),
                    contentDescription = faceLabel,
                    modifier = Modifier.size(34.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.conchy_selected_cowrie_fmt, activeItem.symbol.order),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary
                    )
                    Text(
                        text = "$faceLabel • $zoneLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = itemAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun ShellPickBoard(
    evaluation: ConchyomancyEvaluation,
    selectedShellId: String?,
    onSelectShell: (ShellSymbol) -> Unit,
    onInspectCodexEntry: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        evaluation.reading.drawnSymbols.forEach { drawn ->
            val shell = drawn.symbol as? ShellSymbol ?: return@forEach
            val isSelected = shell.id == selectedShellId
            val shape = RoundedCornerShape(16.dp)
            MysticCard(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .clickable {
                        onSelectShell(shell)
                        onInspectCodexEntry(shell.id)
                    },
                cornerRadius = 16.dp,
                borderColor = if (isSelected) OrakniumGold else OrakniumCyan.copy(alpha = 0.40f),
                contentPadding = PaddingValues(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(id = conchySlotTitleRes(evaluation.spread, drawn.slot.index)),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumCyan,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(OrakniumBackground.copy(alpha = 0.86f))
                            .border(1.4.dp, OrakniumGold.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = shell.shellDrawableRes),
                            contentDescription = stringResource(id = shell.shellNameRes),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = shell.shellNameRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Synthesis & detail cards for Conchyomancie readings (Obi answer, Cross axes,
 * Odu Dedans/Dehors + Iré/Osogbo clusters + secondary Odu, or 3 Shells),
 * with `EntropyBadgeChip` and Codex deep-links.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConchyomancySynthesisAndDetailSection(
    evaluation: ConchyomancyEvaluation,
    onInspectCodexEntry: (String) -> Unit,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val synthesis = evaluation.reading.synthesis
    val fluidityColor = when (synthesis.fluidityLevel) {
        FluidityLevel.FLOWING -> OrakniumEmerald
        FluidityLevel.BALANCED -> OrakniumGold
        FluidityLevel.CHALLENGING -> OrakniumCyan
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = OrakniumGold.copy(alpha = 0.55f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                text = stringResource(id = R.string.conchy_synthesis_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = conchyArchetypeRes(synthesis.archetypeTitleKey)),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ConchyBadgePill(
                    label = stringResource(id = fluidityLabelRes(synthesis.fluidityLevel)),
                    accent = fluidityColor
                )
                ConchyBadgePill(
                    label = stringResource(id = evaluation.polarity.labelRes),
                    accent = polarityColor(evaluation.polarity)
                )
                if (evaluation.spread != ConchyomancySpreadType.CONCHY_SHELL_PICK) {
                    ConchyBadgePill(
                        label = stringResource(
                            id = R.string.conchy_cowrie_count_fmt,
                            evaluation.openCount,
                            evaluation.closedCount
                        ),
                        accent = OrakniumGold
                    )
                }
                evaluation.doublePathNumber?.let { pathNo ->
                    ConchyBadgePill(
                        label = stringResource(id = R.string.conchy_odu_double_path_fmt, pathNo),
                        accent = OrakniumCyan
                    )
                }
            }

            if (evaluation.spread == ConchyomancySpreadType.CONCHY_ODU_SIXTEEN) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        id = R.string.conchy_mat_inside_stats_fmt,
                        evaluation.insideCircleOpen,
                        evaluation.insideCircleClosed
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(
                        id = R.string.conchy_mat_outside_stats_fmt,
                        evaluation.outsideCircleOpen,
                        evaluation.outsideCircleClosed
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumTextSecondary
                )
                if (evaluation.ireClusters.isNotEmpty() || evaluation.osogboClusters.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (evaluation.ireClusters.isNotEmpty()) {
                            ConchyBadgePill(
                                label = stringResource(
                                    id = R.string.conchy_cluster_ire_badge_fmt,
                                    evaluation.ireClusters.size
                                ),
                                accent = OrakniumEmerald
                            )
                        }
                        if (evaluation.osogboClusters.isNotEmpty()) {
                            ConchyBadgePill(
                                label = stringResource(
                                    id = R.string.conchy_cluster_osogbo_badge_fmt,
                                    evaluation.osogboClusters.size
                                ),
                                accent = OrakniumCyan
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = conchyNarrativeRes(synthesis.narrativeKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.conchy_advice_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = conchyAdviceRes(evaluation.adviceKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = OrakniumTextPrimary
            )

            if (entropySnapshot != null) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = OrakniumGold.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    EntropyBadgeChip(
                        snapshot = entropySnapshot,
                        onClick = onEntropyBadgeClick
                    )
                }
            }
        }

        // Per-spread detailed cards
        when (evaluation.spread) {
            ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                evaluation.obiPrimary?.let { fig ->
                    ObiDetailCard(
                        label = stringResource(id = R.string.conchy_obi_primary_throw_label),
                        figure = fig,
                        onInspect = {
                            onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_OBI}${fig.name}")
                        }
                    )
                }
                evaluation.obiConfirmation?.let { fig ->
                    ObiDetailCard(
                        label = stringResource(id = R.string.conchy_obi_confirm_throw_label),
                        figure = fig,
                        onInspect = {
                            onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_OBI}${fig.name}")
                        }
                    )
                }
            }

            ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                evaluation.crossAxes.forEach { axis ->
                    val accent = polarityColor(axis.polarity)
                    MysticCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        borderColor = accent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = axis.role.axisTitleRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = stringResource(
                                    id = R.string.conchy_cross_axis_summary_fmt,
                                    axis.openCount,
                                    axis.closedCount
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = OrakniumGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = axis.role.axisDescRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextSecondary
                        )
                    }
                }
            }

            ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                evaluation.oduPrimary?.let { odu ->
                    OduDetailCard(
                        label = if (evaluation.isDoubleOduMode) {
                            stringResource(id = R.string.conchy_odu_primary_throw_label)
                        } else {
                            null
                        },
                        odu = odu,
                        onInspect = {
                            onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_ODU}${odu.name}")
                        }
                    )
                }
                evaluation.oduSecondary?.let { odu2 ->
                    OduDetailCard(
                        label = stringResource(id = R.string.conchy_odu_secondary_throw_label),
                        odu = odu2,
                        onInspect = {
                            onInspectCodexEntry("${ConchyomancyCodexProvider.ENTRY_PREFIX_ODU}${odu2.name}")
                        }
                    )
                }
            }

            ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                evaluation.reading.drawnSymbols.forEach { drawn ->
                    val shell = drawn.symbol as? ShellSymbol ?: return@forEach
                    val shellName = stringResource(id = shell.shellNameRes)
                    MysticCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        borderColor = OrakniumGold.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = shell.shellDrawableRes),
                                contentDescription = shellName,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${stringResource(id = conchySlotTitleRes(evaluation.spread, drawn.slot.index))} — $shellName",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                Text(
                                    text = stringResource(id = shell.shellKeywordsRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrakniumCyan
                                )
                            }
                            IconButton(onClick = { onInspectCodexEntry(shell.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = stringResource(id = R.string.conchy_inspect_symbol_desc, shellName),
                                    tint = OrakniumGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = shell.shellUprightRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ObiDetailCard(
    label: String,
    figure: ObiFigure,
    onInspect: () -> Unit
) {
    val name = stringResource(id = figure.obiNameRes)
    val accent = obiPolarityColor(figure.polarity)
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.42f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ObiPatternCanvas(figure = figure, modifier = Modifier.size(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$label • $name",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = stringResource(id = figure.obiKeywordsRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
            IconButton(onClick = onInspect) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.conchy_inspect_symbol_desc, name),
                    tint = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = figure.obiMeaningRes),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary
        )
    }
}

@Composable
private fun OduDetailCard(
    label: String?,
    odu: OduSign,
    onInspect: () -> Unit
) {
    val name = stringResource(id = odu.oduNameRes)
    val accent = if (odu.isFavorable) OrakniumGold else OrakniumCyan
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.42f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OduPatternCanvas(odu = odu, modifier = Modifier.size(44.dp))
            Column(modifier = Modifier.weight(1f)) {
                val heading = if (label != null) "$label • $name" else name
                Text(
                    text = "$heading (${odu.openCount}/16)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = stringResource(id = odu.oduKeywordsRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
            IconButton(onClick = onInspect) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.conchy_inspect_symbol_desc, name),
                    tint = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = odu.oduMessageRes),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextPrimary
        )
    }
}

@Composable
private fun ConchyBadgePill(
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
            color = accent,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

private fun obiPolarityColor(polarity: ObiAnswerPolarity): Color = when (polarity) {
    ObiAnswerPolarity.YES_BRIGHT, ObiAnswerPolarity.YES_FIRM -> OrakniumEmerald
    ObiAnswerPolarity.YES_NUANCED -> OrakniumGold
    ObiAnswerPolarity.NO_WARNING -> OrakniumCyan
    ObiAnswerPolarity.NO_SILENCE -> OrakniumError
}

private fun polarityColor(polarity: ConchyMatPolarity): Color = when (polarity) {
    ConchyMatPolarity.IRE -> OrakniumEmerald
    ConchyMatPolarity.BALANCED -> OrakniumGold
    ConchyMatPolarity.OSOGBO -> OrakniumCyan
}
