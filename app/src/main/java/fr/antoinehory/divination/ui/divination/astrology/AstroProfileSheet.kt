package fr.antoinehory.divination.ui.divination.astrology

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumError
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/**
 * Shared local Birth Profile manager bottom sheet used by Astrology (D5) and Settings (UX-2.5),
 * ready for Numerology (D6) via [UserProfileEntity.fullBirthName].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstroProfileSheet(
    profiles: List<UserProfileEntity>,
    citySearchResults: List<OfflineCity>,
    onSearchCities: (String) -> Unit,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onSetPrimaryProfile: (Long) -> Unit,
    onDismiss: () -> Unit,
    onPickProfile: ((UserProfileEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingProfile by remember { mutableStateOf<UserProfileEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(profiles.isEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = OrakniumSurface,
        contentColor = OrakniumTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isCreatingNew || editingProfile != null) {
                ProfileEditorForm(
                    existing = editingProfile,
                    isFirstProfile = profiles.isEmpty(),
                    citySearchResults = citySearchResults,
                    onSearchCities = onSearchCities,
                    onSave = { entity ->
                        onSaveProfile(entity)
                        editingProfile = null
                        isCreatingNew = false
                    },
                    onCancel = {
                        editingProfile = null
                        isCreatingNew = false
                    }
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(id = R.string.astro_profile_list_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumGold
                    )
                    Button(
                        onClick = {
                            onSearchCities("")
                            editingProfile = null
                            isCreatingNew = true
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrakniumGold,
                            contentColor = OrakniumBackground
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(id = R.string.astro_profile_new_button),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (profiles.isEmpty()) {
                    MysticCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        borderColor = OrakniumGold.copy(alpha = 0.25f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.astro_profile_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextSecondary
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        profiles.forEach { profile ->
                            ProfileListRowCard(
                                profile = profile,
                                onSelect = onPickProfile?.let { pick -> { pick(profile) } },
                                onSetPrimary = { onSetPrimaryProfile(profile.id) },
                                onEdit = {
                                    onSearchCities("")
                                    editingProfile = profile
                                    isCreatingNew = false
                                },
                                onDelete = { onDeleteProfile(profile.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ProfileListRowCard(
    profile: UserProfileEntity,
    onSelect: (() -> Unit)?,
    onSetPrimary: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .let { mod -> if (onSelect != null) mod.clickable(onClick = onSelect) else mod },
        cornerRadius = 16.dp,
        borderColor = if (profile.isPrimary) OrakniumGold else OrakniumGold.copy(alpha = 0.24f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSetPrimary) {
                Icon(
                    imageVector = if (profile.isPrimary) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                    contentDescription = stringResource(id = R.string.astro_profile_set_primary),
                    tint = if (profile.isPrimary) OrakniumGold else OrakniumTextSecondary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OrakniumTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (profile.isPrimary) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OrakniumGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = stringResource(id = R.string.astro_profile_primary_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = OrakniumGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                val timePart = profile.birthTimeIso ?: "~12:00 UT"
                val cityPart = profile.cityName.ifBlank {
                    String.format(Locale.US, "%.2f°, %.2f°", profile.latitude, profile.longitude)
                }
                Text(
                    text = "${profile.birthDateIso} • $timePart • $cityPart",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(id = R.string.astro_profile_edit_title),
                    tint = OrakniumCyan
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(id = R.string.astro_profile_delete_button),
                    tint = OrakniumError
                )
            }
        }
    }
}

@Composable
private fun ProfileEditorForm(
    existing: UserProfileEntity?,
    isFirstProfile: Boolean,
    citySearchResults: List<OfflineCity>,
    onSearchCities: (String) -> Unit,
    onSave: (UserProfileEntity) -> Unit,
    onCancel: () -> Unit
) {
    val dateParts = existing?.birthDateIso?.split("-")
    val timeParts = existing?.birthTimeIso?.split(":")

    var displayName by remember(existing) { mutableStateOf(existing?.displayName.orEmpty()) }
    var fullBirthName by remember(existing) { mutableStateOf(existing?.fullBirthName.orEmpty()) }
    var yearText by remember(existing) { mutableStateOf(dateParts?.getOrNull(0) ?: "1990") }
    var monthText by remember(existing) { mutableStateOf(dateParts?.getOrNull(1) ?: "6") }
    var dayText by remember(existing) { mutableStateOf(dateParts?.getOrNull(2) ?: "21") }
    var unknownTime by remember(existing) {
        mutableStateOf(existing != null && existing.birthTimeIso == null)
    }
    var hourText by remember(existing) { mutableStateOf(timeParts?.getOrNull(0) ?: "12") }
    var minuteText by remember(existing) { mutableStateOf(timeParts?.getOrNull(1) ?: "00") }

    var cityQuery by remember(existing) { mutableStateOf(existing?.cityName.orEmpty()) }
    var selectedCityName by remember(existing) { mutableStateOf(existing?.cityName ?: "Paris, FR") }
    var latText by remember(existing) { mutableStateOf((existing?.latitude ?: 48.8566).toString()) }
    var lonText by remember(existing) { mutableStateOf((existing?.longitude ?: 2.3522).toString()) }
    var tzText by remember(existing) { mutableStateOf(existing?.timeZoneId ?: "Europe/Paris") }
    var showManualCoords by remember(existing) { mutableStateOf(false) }
    var hasValidationError by remember(existing) { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = OrakniumGold,
        unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
        focusedLabelColor = OrakniumGold,
        unfocusedLabelColor = OrakniumTextSecondary,
        focusedTextColor = OrakniumTextPrimary,
        unfocusedTextColor = OrakniumTextPrimary,
        cursorColor = OrakniumGold
    )

    Text(
        text = stringResource(
            id = if (existing == null) R.string.astro_profile_create_title else R.string.astro_profile_edit_title
        ),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = OrakniumGold
    )

    OutlinedTextField(
        value = displayName,
        onValueChange = { displayName = it; hasValidationError = false },
        label = { Text(stringResource(id = R.string.astro_profile_name_label)) },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = fullBirthName,
        onValueChange = { fullBirthName = it },
        label = { Text(stringResource(id = R.string.astro_profile_full_name_label)) },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth()
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = dayText,
            onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit); hasValidationError = false },
            label = { Text(stringResource(id = R.string.astro_profile_day_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = monthText,
            onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit); hasValidationError = false },
            label = { Text(stringResource(id = R.string.astro_profile_month_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = yearText,
            onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit); hasValidationError = false },
            label = { Text(stringResource(id = R.string.astro_profile_year_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.weight(1.4f)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(id = R.string.astro_profile_unknown_time),
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = unknownTime,
            onCheckedChange = { unknownTime = it; hasValidationError = false },
            colors = SwitchDefaults.colors(
                checkedThumbColor = OrakniumBackground,
                checkedTrackColor = OrakniumCyan
            )
        )
    }

    AnimatedVisibility(visible = !unknownTime) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = hourText,
                onValueChange = { if (it.length <= 2) hourText = it.filter(Char::isDigit); hasValidationError = false },
                label = { Text(stringResource(id = R.string.astro_profile_hour_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minuteText,
                onValueChange = { if (it.length <= 2) minuteText = it.filter(Char::isDigit); hasValidationError = false },
                label = { Text(stringResource(id = R.string.astro_profile_minute_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }
    }

    OutlinedTextField(
        value = cityQuery,
        onValueChange = {
            cityQuery = it
            onSearchCities(it)
        },
        label = { Text(stringResource(id = R.string.astro_profile_city_search_label)) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = OrakniumCyan
            )
        },
        singleLine = true,
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth()
    )

    if (citySearchResults.isNotEmpty() && cityQuery.isNotBlank()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = OrakniumSurfaceElevated,
            border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                citySearchResults.take(6).forEachIndexed { index, city ->
                    if (index > 0) {
                        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val label = "${city.name}, ${city.countryCode}"
                                cityQuery = label
                                selectedCityName = label
                                latText = city.latitude.toString()
                                lonText = city.longitude.toString()
                                tzText = city.timeZoneId
                                onSearchCities("")
                                hasValidationError = false
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${city.name}, ${city.countryCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumTextPrimary
                        )
                        Text(
                            text = city.timeZoneId,
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumCyan
                        )
                    }
                }
            }
        }
    }

    Text(
        text = "$selectedCityName (${latText.take(6)}, ${lonText.take(6)} • $tzText)",
        style = MaterialTheme.typography.labelMedium,
        color = OrakniumCyan
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(id = R.string.astro_profile_manual_coords),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumTextSecondary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = showManualCoords,
            onCheckedChange = { showManualCoords = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = OrakniumBackground,
                checkedTrackColor = OrakniumGold
            )
        )
    }

    AnimatedVisibility(visible = showManualCoords) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it; hasValidationError = false },
                    label = { Text(stringResource(id = R.string.astro_profile_lat_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lonText,
                    onValueChange = { lonText = it; hasValidationError = false },
                    label = { Text(stringResource(id = R.string.astro_profile_lon_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = tzText,
                onValueChange = { tzText = it; hasValidationError = false },
                label = { Text(stringResource(id = R.string.astro_profile_tz_label)) },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (hasValidationError) {
        Text(
            text = stringResource(id = R.string.astro_profile_validation_error),
            style = MaterialTheme.typography.bodySmall,
            color = OrakniumError
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
        ) {
            Text(text = stringResource(id = R.string.cancel), color = OrakniumGold)
        }
        Button(
            onClick = {
                val trimmedName = displayName.trim()
                val y = yearText.toIntOrNull()
                val m = monthText.toIntOrNull()
                val d = dayText.toIntOrNull()
                val validDate = if (y != null && m != null && d != null && y in 1800..2200) {
                    runCatching { LocalDate.of(y, m, d) }.getOrNull()
                } else null

                val hr = if (unknownTime) null else hourText.toIntOrNull()?.takeIf { it in 0..23 }
                val min = if (unknownTime) null else minuteText.toIntOrNull()?.takeIf { it in 0..59 }
                val timeValid = unknownTime || (hr != null && min != null)

                val lat = latText.replace(',', '.').toDoubleOrNull()?.takeIf { it in -90.0..90.0 }
                val lon = lonText.replace(',', '.').toDoubleOrNull()?.takeIf { it in -180.0..180.0 }
                val tzValid = runCatching { ZoneId.of(tzText.trim()) }.isSuccess

                if (trimmedName.isEmpty() || validDate == null || !timeValid || lat == null || lon == null || !tzValid) {
                    hasValidationError = true
                } else {
                    val dateIso = String.format(Locale.US, "%04d-%02d-%02d", validDate.year, validDate.monthValue, validDate.dayOfMonth)
                    val timeIso = if (unknownTime) null else String.format(Locale.US, "%02d:%02d", hr, min)
                    val finalCity = cityQuery.trim().ifBlank { selectedCityName }
                    onSave(
                        UserProfileEntity(
                            id = existing?.id ?: 0L,
                            displayName = trimmedName,
                            fullBirthName = fullBirthName.trim(),
                            birthDateIso = dateIso,
                            birthTimeIso = timeIso,
                            cityName = finalCity,
                            latitude = lat,
                            longitude = lon,
                            timeZoneId = tzText.trim(),
                            isPrimary = existing?.isPrimary ?: isFirstProfile,
                            createdAt = existing?.createdAt ?: Date()
                        )
                    )
                }
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrakniumGold,
                contentColor = OrakniumBackground
            )
        ) {
            Text(
                text = stringResource(id = R.string.astro_profile_save_button),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
