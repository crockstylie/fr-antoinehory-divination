package fr.antoinehory.divination.ui.divination.numerology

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingCodec
import fr.antoinehory.divination.domain.model.EntropyTrigger
import fr.antoinehory.divination.ui.common.MysticBirthDateField
import fr.antoinehory.divination.ui.common.MysticBirthDatePickerDialog
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.MysticDateTimeDefaults
import fr.antoinehory.divination.ui.common.rememberCurrentLocale
import fr.antoinehory.divination.ui.common.MysticStatusPill
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.divination.SpreadMiniDiagram
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import java.time.LocalDate
import kotlin.math.hypot

@Composable
fun NumerologyModeOptionCard(
    mode: NumerologyMode,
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
fun NumerologyIdentityInputCard(
    mode: NumerologyMode,
    profiles: List<UserProfileEntity>,
    firstNamesA: String,
    usualNameA: String,
    birthLastNameA: String,
    birthDateIsoA: String,
    onFirstNamesAChange: (String) -> Unit,
    onUsualNameAChange: (String) -> Unit,
    onBirthLastNameAChange: (String) -> Unit,
    onBirthDateIsoAChange: (String) -> Unit,
    onLoadProfileA: (UserProfileEntity) -> Unit,
    firstNamesB: String,
    usualNameB: String,
    birthLastNameB: String,
    birthDateIsoB: String,
    onFirstNamesBChange: (String) -> Unit,
    onUsualNameBChange: (String) -> Unit,
    onBirthLastNameBChange: (String) -> Unit,
    onBirthDateIsoBChange: (String) -> Unit,
    onLoadProfileB: (UserProfileEntity) -> Unit,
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
                text = stringResource(id = R.string.num_identity_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan,
                modifier = Modifier.weight(1f)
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
                    text = stringResource(id = R.string.num_manage_profiles_button),
                    style = MaterialTheme.typography.labelMedium,
                    color = OrakniumGold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (mode == NumerologyMode.COMPATIBILITY) {
            Text(
                text = stringResource(id = R.string.num_identity_profile_a_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        IdentityBlockFields(
            profiles = profiles,
            firstNames = firstNamesA,
            usualName = usualNameA,
            birthLastName = birthLastNameA,
            birthDateIso = birthDateIsoA,
            onFirstNamesChange = onFirstNamesAChange,
            onUsualNameChange = onUsualNameAChange,
            onBirthLastNameChange = onBirthLastNameAChange,
            onBirthDateIsoChange = onBirthDateIsoAChange,
            onLoadProfile = onLoadProfileA
        )

        if (mode == NumerologyMode.COMPATIBILITY) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = OrakniumGold.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(id = R.string.num_identity_profile_b_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(6.dp))

            IdentityBlockFields(
                profiles = profiles,
                firstNames = firstNamesB,
                usualName = usualNameB,
                birthLastName = birthLastNameB,
                birthDateIso = birthDateIsoB,
                onFirstNamesChange = onFirstNamesBChange,
                onUsualNameChange = onUsualNameBChange,
                onBirthLastNameChange = onBirthLastNameBChange,
                onBirthDateIsoChange = onBirthDateIsoBChange,
                onLoadProfile = onLoadProfileB
            )
        }
    }
}

@Composable
private fun IdentityBlockFields(
    profiles: List<UserProfileEntity>,
    firstNames: String,
    usualName: String,
    birthLastName: String,
    birthDateIso: String,
    onFirstNamesChange: (String) -> Unit,
    onUsualNameChange: (String) -> Unit,
    onBirthLastNameChange: (String) -> Unit,
    onBirthDateIsoChange: (String) -> Unit,
    onLoadProfile: (UserProfileEntity) -> Unit
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (profiles.isNotEmpty()) {
            ProfileLoadDropdown(
                profiles = profiles,
                onSelect = onLoadProfile
            )
        }

        NumerologyOutlinedField(
            value = firstNames,
            onValueChange = onFirstNamesChange,
            label = stringResource(id = R.string.num_field_first_names),
            placeholder = stringResource(id = R.string.num_field_first_names_hint)
        )
        NumerologyOutlinedField(
            value = usualName,
            onValueChange = onUsualNameChange,
            label = stringResource(id = R.string.num_field_usual_name),
            placeholder = ""
        )
        NumerologyOutlinedField(
            value = birthLastName,
            onValueChange = onBirthLastNameChange,
            label = stringResource(id = R.string.num_field_birth_last_name),
            placeholder = stringResource(id = R.string.num_field_birth_last_name_hint)
        )
        MysticBirthDateField(
            label = stringResource(id = R.string.num_field_birth_date),
            birthDateIso = birthDateIso,
            onClick = { showDatePicker = true }
        )
    }

    if (showDatePicker) {
        val initialDate = remember(birthDateIso) {
            MysticDateTimeDefaults.parseBirthDateIso(birthDateIso)
                ?: LocalDate.of(
                    MysticDateTimeDefaults.DEFAULT_FALLBACK_YEAR,
                    MysticDateTimeDefaults.DEFAULT_FALLBACK_MONTH,
                    MysticDateTimeDefaults.DEFAULT_FALLBACK_DAY
                )
        }
        MysticBirthDatePickerDialog(
            initialDate = initialDate,
            onConfirm = { picked ->
                onBirthDateIsoChange(MysticDateTimeDefaults.formatBirthDateIso(picked))
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun ProfileLoadDropdown(
    profiles: List<UserProfileEntity>,
    onSelect: (UserProfileEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = OrakniumGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.num_sync_from_profile_button),
                style = MaterialTheme.typography.labelLarge,
                color = OrakniumGold
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = OrakniumSurfaceElevated
        ) {
            val locale = rememberCurrentLocale()
            profiles.forEach { profile ->
                val formattedDate = remember(profile.birthDateIso, locale) {
                    MysticDateTimeDefaults.formatBirthDateDisplay(profile.birthDateIso, locale)
                }
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = profile.fullBirthName.ifBlank { profile.displayName },
                                fontWeight = FontWeight.Bold,
                                color = OrakniumTextPrimary
                            )
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = OrakniumTextSecondary
                            )
                        }
                    },
                    onClick = {
                        onSelect(profile)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun NumerologyWordInputCard(
    wordInput: String,
    useGuideNumber: Boolean,
    onWordInputChange: (String) -> Unit,
    onToggleGuideNumber: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.num_word_section_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(10.dp))

        NumerologyOutlinedField(
            value = wordInput,
            onValueChange = onWordInputChange,
            label = stringResource(id = R.string.num_word_input_label),
            placeholder = stringResource(id = R.string.num_word_input_hint)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.num_word_guide_toggle_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = R.string.num_word_guide_toggle_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
            Switch(
                checked = useGuideNumber,
                onCheckedChange = onToggleGuideNumber,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OrakniumBackground,
                    checkedTrackColor = OrakniumCyan
                )
            )
        }
    }
}

@Composable
fun NumerologyOptionsCard(
    yAsVowel: Boolean,
    reduceMastersInCycles: Boolean,
    showCyclesMasterOption: Boolean,
    onToggleYAsVowel: (Boolean) -> Unit,
    onToggleReduceMastersInCycles: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    MysticCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = OrakniumGold.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.num_options_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.num_option_y_vowel_title),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary
                )
                Text(
                    text = stringResource(id = R.string.num_option_y_vowel_desc),
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary
                )
            }
            Switch(
                checked = yAsVowel,
                onCheckedChange = onToggleYAsVowel,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OrakniumBackground,
                    checkedTrackColor = OrakniumGold
                )
            )
        }

        if (showCyclesMasterOption) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.num_option_reduce_masters_cycles_title),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.num_option_reduce_masters_cycles_desc),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary
                    )
                }
                Switch(
                    checked = reduceMastersInCycles,
                    onCheckedChange = onToggleReduceMastersInCycles,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OrakniumBackground,
                        checkedTrackColor = OrakniumCyan
                    )
                )
            }
        }
    }
}

@Composable
fun NumerologyGuideTapArena(
    wordInput: String,
    isAnimatingReveal: Boolean,
    isShakeModeActive: Boolean,
    onDrawGuideNumber: (EntropyTrigger) -> Unit,
    modifier: Modifier = Modifier
) {
    val instructionText = stringResource(
        id = when {
            isAnimatingReveal -> R.string.num_word_guide_animating
            isShakeModeActive -> R.string.num_word_guide_shake_prompt
            else -> R.string.num_word_guide_tap_prompt
        }
    )
    val arenaShape = RoundedCornerShape(24.dp)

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
            guidanceText = wordInput.trim().ifBlank { stringResource(id = NumerologyMode.WORD_VIBRATION.intentionRes) },
            guidanceKey = "NUM_GUIDE_ARENA"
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
                                onDrawGuideNumber(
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
                        painter = painterResource(id = R.drawable.ic_numerology_menu),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(OrakniumGold),
                        modifier = Modifier.size(64.dp)
                    )
                }
                Text(
                    text = "1..9 • 11 • 22 • 33",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
            }
        }
    }
}

@Composable
fun RecentNumerologyReadingsSection(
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
                text = stringResource(id = R.string.num_recent_readings_title),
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
                val decodedRecords = DrawnItemsJsonCodec.decode(entity.drawnItemsJson)
                val payload = NumerologyReadingCodec.decodeRecords(decodedRecords)
                val mode = payload?.mode ?: NumerologyMode.fromId(entity.spreadId)
                val highlightNum = decodedRecords.firstOrNull()?.let { NumerologyNumber.fromId(it.symbolId) }
                val shape = RoundedCornerShape(12.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumerologyNumberBadgeCanvas(
                        label = highlightNum?.formattedLabel ?: "#",
                        accentColor = if (highlightNum?.isMaster == true) OrakniumCyan else OrakniumGold,
                        isMasterOrKarmic = highlightNum?.isMaster == true,
                        modifier = Modifier.size(34.dp)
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
                            when (mode) {
                                NumerologyMode.COMPATIBILITY -> {
                                    payload?.primaryInput?.displayName?.let { append(it) }
                                    payload?.secondaryInput?.displayName?.let { append(" × ").append(it) }
                                }
                                NumerologyMode.WORD_VIBRATION -> {
                                    payload?.wordInput?.takeIf { it.isNotBlank() }?.let { append(it) }
                                }
                                else -> {
                                    payload?.primaryInput?.displayName?.let { append(it) }
                                }
                            }
                            if (highlightNum != null) {
                                if (isNotEmpty()) append(" • ")
                                append(stringResource(id = highlightNum.titleRes))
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

@Composable
private fun NumerologyOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(text = placeholder, color = OrakniumTextSecondary.copy(alpha = 0.7f)) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            keyboardType = keyboardType
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OrakniumGold,
            unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
            focusedLabelColor = OrakniumGold,
            unfocusedLabelColor = OrakniumTextSecondary,
            focusedTextColor = OrakniumTextPrimary,
            unfocusedTextColor = OrakniumTextPrimary,
            cursorColor = OrakniumGold,
            focusedContainerColor = OrakniumSurfaceElevated.copy(alpha = 0.6f),
            unfocusedContainerColor = OrakniumSurface.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
