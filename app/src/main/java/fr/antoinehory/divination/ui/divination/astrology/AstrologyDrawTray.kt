package fr.antoinehory.divination.ui.divination.astrology

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.HouseSystem
import fr.antoinehory.divination.domain.divination.astrology.ZodiacSign
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.common.ThrowMotionMath
import fr.antoinehory.divination.ui.common.rememberActiveShakeWave
import fr.antoinehory.divination.ui.common.rememberReducedMotionEnabled
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.divination.SpreadMiniDiagram
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.hypot

@Composable
fun AstrologyModeOptionCard(
    mode: AstrologyMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (selected) OrakniumGold else OrakniumCyan.copy(alpha = 0.78f)
    val borderColor = if (selected) OrakniumGold else OrakniumGold.copy(alpha = 0.24f)
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        borderColor = borderColor,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpreadMiniDiagram(
                layoutType = mode.layoutType,
                accentColor = accent,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(id = mode.modeTitleRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) OrakniumGold else OrakniumTextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) OrakniumGold.copy(alpha = 0.18f) else OrakniumSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            (if (selected) OrakniumGold else OrakniumCyan).copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = stringResource(id = mode.modeLevelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OrakniumGold else OrakniumCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = mode.modeDescRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
fun AstroProfilePickerCard(
    mode: AstrologyMode,
    profiles: List<UserProfileEntity>,
    selectedPrimary: UserProfileEntity?,
    selectedSecondary: UserProfileEntity?,
    onSelectPrimary: (Long) -> Unit,
    onSelectSecondary: (Long) -> Unit,
    onOpenProfileManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(id = R.string.astro_profile_list_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            OutlinedButton(
                onClick = onOpenProfileManager,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = OrakniumGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.astro_profile_manage_button),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (profiles.isEmpty()) {
            Text(
                text = stringResource(id = R.string.astro_profile_empty),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
        } else {
            ProfileDropdownRow(
                label = stringResource(id = R.string.astro_profile_primary_label),
                profiles = profiles,
                selectedProfile = selectedPrimary,
                onSelect = onSelectPrimary
            )

            if (mode == AstrologyMode.SYNASTRY) {
                Spacer(modifier = Modifier.height(10.dp))
                ProfileDropdownRow(
                    label = stringResource(id = R.string.astro_profile_secondary_label),
                    profiles = profiles,
                    selectedProfile = selectedSecondary,
                    onSelect = onSelectSecondary
                )
                if (profiles.size < 2) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(id = R.string.astro_profile_pick_partner_warning),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumGold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDropdownRow(
    label: String,
    profiles: List<UserProfileEntity>,
    selectedProfile: UserProfileEntity?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = OrakniumSurfaceElevated.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = null,
                    tint = OrakniumGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary
                    )
                    Text(
                        text = selectedProfile?.let { p ->
                            val time = p.birthTimeIso ?: "~12:00 UT"
                            "${p.displayName} (${p.birthDateIso} • $time)"
                        } ?: "-",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = OrakniumSurfaceElevated
        ) {
            profiles.forEach { profile ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = profile.displayName,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumTextPrimary
                            )
                            Text(
                                text = "${profile.birthDateIso} • ${profile.cityName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OrakniumTextSecondary
                            )
                        }
                    },
                    onClick = {
                        onSelect(profile.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstroOptionsCard(
    selectedHouseSystem: HouseSystem,
    includeMinorAspects: Boolean,
    includeSecondaryPoints: Boolean,
    onSelectHouseSystem: (HouseSystem) -> Unit,
    onToggleMinorAspects: (Boolean) -> Unit,
    onToggleSecondaryPoints: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.astro_house_system_label),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HouseSystem.entries.forEach { system ->
                val selected = system == selectedHouseSystem
                FilterChip(
                    selected = selected,
                    onClick = { onSelectHouseSystem(system) },
                    label = {
                        Text(
                            text = stringResource(id = system.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrakniumGold,
                        selectedLabelColor = OrakniumBackground,
                        containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                        labelColor = OrakniumTextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = OrakniumGold.copy(alpha = 0.35f),
                        selectedBorderColor = OrakniumGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(id = R.string.astro_toggle_minor_aspects),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Switch(
                checked = includeMinorAspects,
                onCheckedChange = onToggleMinorAspects,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OrakniumBackground,
                    checkedTrackColor = OrakniumCyan
                )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(id = R.string.astro_toggle_secondary_points),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Switch(
                checked = includeSecondaryPoints,
                onCheckedChange = onToggleSecondaryPoints,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OrakniumBackground,
                    checkedTrackColor = OrakniumGold
                )
            )
        }
    }
}

@Composable
fun AstroDiceTapArena(
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onRollDice: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val instructionText = stringResource(
        id = if (isShakeModeActive) R.string.astro_dice_shake_instruction
        else R.string.astro_dice_tap_instruction
    )
    val arenaShape = RoundedCornerShape(24.dp)
    val reducedMotion = rememberReducedMotionEnabled()
    val shakeWave = rememberActiveShakeWave(
        isActive = isAnimatingReveal,
        reducedMotion = reducedMotion,
        cycleDurationMs = 360
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MysticStatusPill(
            text = instructionText,
            icon = if (isShakeModeActive) Icons.Outlined.Vibration else Icons.Outlined.AutoAwesome,
            accentColor = if (isShakeModeActive) OrakniumCyan else OrakniumGold
        )

        OracleIntentionGuidanceCard(
            guidanceText = stringResource(id = AstrologyMode.ASTRO_DICE.intentionRes),
            guidanceKey = "ASTRO_DICE_ARENA"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(arenaShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            OrakniumSurfaceElevated.copy(alpha = 0.94f),
                            OrakniumSurface.copy(alpha = 0.98f)
                        )
                    )
                )
                .border(
                    BorderStroke(
                        width = 1.6.dp,
                        color = if (!isAnimatingReveal) OrakniumGold.copy(alpha = 0.65f) else OrakniumCyan.copy(alpha = 0.55f)
                    ),
                    shape = arenaShape
                )
                .semantics {
                    role = Role.Button
                    contentDescription = instructionText
                }
                .pointerInput(!isAnimatingReveal) {
                    if (isAnimatingReveal) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTime = down.uptimeMillis
                        val up = waitForUpOrCancellation()
                        if (up != null) {
                            val moveDistance = hypot(
                                (up.position.x - down.position.x).toDouble(),
                                (up.position.y - down.position.y).toDouble()
                            )
                            if (moveDistance < 54.0) {
                                onRollDice(
                                    EntropyTrigger(
                                        triggeredByShake = false,
                                        touchX = up.position.x,
                                        touchY = up.position.y,
                                        pressDurationMs = (up.uptimeMillis - downTime).coerceAtLeast(1L)
                                    )
                                )
                            }
                        }
                    }
                }
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            val w = ThrowMotionMath.dampedShakeWave(shakeWave.value, 5.5f)
                            translationX = w * 14f
                            translationY = -kotlin.math.abs(w) * 12f
                            rotationZ = if (isAnimatingReveal && !reducedMotion) shakeWave.value * 360f else 0f
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    OrakniumGold.copy(alpha = 0.22f),
                                    OrakniumBackground.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .border(2.dp, OrakniumGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_astro_menu),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(OrakniumGold),
                        modifier = Modifier.size(64.dp)
                    )
                }
                Text(
                    text = "☉ × ♈ × I–XII",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
            }
        }
    }
}

@Composable
fun RecentAstrologyReadingsSection(
    readings: List<DivinationReadingEntity>,
    onOpenReading: (DivinationReadingEntity) -> Unit,
    modifier: Modifier = Modifier,
    onViewAllInJournal: (() -> Unit)? = null
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.25f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(id = R.string.astro_recent_readings_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            if (onViewAllInJournal != null) {
                androidx.compose.material3.TextButton(
                    onClick = onViewAllInJournal,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.journal_view_all_link),
                        style = MaterialTheme.typography.labelMedium,
                        color = OrakniumCyan
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            readings.forEach { entity ->
                val mode = AstrologyMode.fromId(entity.spreadId)
                val firstRecord = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).firstOrNull()
                val payload = AstroReadingCodec.decodeZoneMeta(firstRecord?.zone)
                val sign = firstRecord?.let { ZodiacSign.fromId(it.symbolId) }
                val shape = RoundedCornerShape(12.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = sign?.drawableRes ?: R.drawable.ic_astro_menu),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(OrakniumGold),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (mode != null) stringResource(id = mode.modeTitleRes) else entity.spreadId,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan
                        )
                        val summary = buildString {
                            payload?.primaryProfile?.displayName?.let { append(it) }
                            payload?.secondaryProfile?.displayName?.let { append(" × ").append(it) }
                            if (sign != null) {
                                if (isNotEmpty()) append(" • ")
                                append(sign.glyph).append(' ').append(stringResource(id = sign.titleRes))
                            }
                        }.ifBlank { entity.dominantGroup }
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (entity.seedHex.isNotBlank() && entity.seedHex != "OFFLINE") {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (entity.seedHex.startsWith("#")) entity.seedHex else "#${entity.seedHex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumTextSecondary
                        )
                    }
                }
            }
        }
    }
}
