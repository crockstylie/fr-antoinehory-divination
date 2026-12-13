package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

/**
 * Explicit card summarizing the currently validated birth location (distinct from any search query).
 * Tapping opens [MysticCitySearchDialog].
 */
@Composable
fun MysticValidatedLocationCard(
    cityLabel: String,
    regionLabel: String,
    latitudeText: String,
    longitudeText: String,
    timeZoneId: String,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val coordsSummary = remember(latitudeText, longitudeText, timeZoneId) {
        val lat = latitudeText.replace(',', '.').toDoubleOrNull()
        val lon = longitudeText.replace(',', '.').toDoubleOrNull()
        val coordPart = if (lat != null && lon != null) {
            String.format(Locale.US, "%.4f°, %.4f°", lat, lon)
        } else {
            "$latitudeText, $longitudeText"
        }
        "$coordPart • $timeZoneId"
    }
    val subtitleText = if (regionLabel.isNotBlank()) {
        "$regionLabel • $coordsSummary"
    } else {
        coordsSummary
    }
    val actionLabel = stringResource(id = R.string.astro_city_change_button)
    val headerLabel = stringResource(id = R.string.astro_city_validated_label)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .semantics {
                role = Role.Button
                contentDescription = "$headerLabel: $cityLabel. $subtitleText. $actionLabel"
            }
            .clickable(onClick = onChangeClick),
        shape = shape,
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = OrakniumCyan,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = headerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumCyan,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = cityLabel.ifBlank { coordsSummary },
                    style = MaterialTheme.typography.bodyLarge,
                    color = OrakniumTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = OrakniumGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = OrakniumGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Full-height dedicated offline city search dialog so the scrollable results list
 * is never occluded by the virtual keyboard inside a [androidx.compose.material3.ModalBottomSheet].
 */
@Composable
fun MysticCitySearchDialog(
    initialQuery: String,
    results: List<OfflineCity>,
    onSearchQueryChange: (String) -> Unit,
    onCitySelected: (OfflineCity) -> Unit,
    onSwitchToManualCoords: () -> Unit,
    onDismiss: () -> Unit
) {
    val feedback = LocalOrakniumFeedback.current
    var query by remember { mutableStateOf(initialQuery) }
    var showEmptyState by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        onSearchQueryChange(initialQuery)
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(query, results) {
        if (query.isBlank() || results.isNotEmpty()) {
            showEmptyState = false
        } else {
            // Brief settle delay avoids flashing "No city found" while the gzipped gazetteer loads.
            delay(280.milliseconds)
            showEmptyState = true
        }
    }

    Dialog(
        onDismissRequest = {
            onSearchQueryChange("")
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                shape = RoundedCornerShape(24.dp),
                color = OrakniumSurface,
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.35f)),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.astro_city_dialog_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(id = R.string.astro_city_dialog_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                onSearchQueryChange("")
                                onDismiss()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(id = R.string.astro_city_close),
                                tint = OrakniumTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { updated ->
                            query = updated
                            showEmptyState = false
                            onSearchQueryChange(updated)
                        },
                        label = { Text(stringResource(id = R.string.astro_profile_city_search_label)) },
                        placeholder = { Text(stringResource(id = R.string.astro_city_search_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = OrakniumCyan
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        query = ""
                                        showEmptyState = false
                                        onSearchQueryChange("")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(id = R.string.astro_city_clear_search),
                                        tint = OrakniumTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrakniumGold,
                            unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
                            focusedLabelColor = OrakniumGold,
                            unfocusedLabelColor = OrakniumTextSecondary,
                            focusedTextColor = OrakniumTextPrimary,
                            unfocusedTextColor = OrakniumTextPrimary,
                            cursorColor = OrakniumGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    when {
                        query.isBlank() -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = OrakniumGold.copy(alpha = 0.65f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(id = R.string.astro_city_search_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OrakniumTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        results.isNotEmpty() -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                itemsIndexed(
                                    items = results,
                                    key = { index, city -> "${city.name}_${city.countryCode}_${city.region}_$index" }
                                ) { index, city ->
                                    if (index > 0) {
                                        HorizontalDivider(color = OrakniumGold.copy(alpha = 0.14f))
                                    }
                                    CitySuggestionRow(
                                        city = city,
                                        onClick = {
                                            feedback.perform(haptic = OrakniumHapticCue.SELECT)
                                            onSearchQueryChange("")
                                            onCitySelected(city)
                                        }
                                    )
                                }
                            }
                        }

                        showEmptyState -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EditLocationAlt,
                                    contentDescription = null,
                                    tint = OrakniumGold,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(id = R.string.astro_city_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(id = R.string.astro_city_empty_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OrakniumTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        onSearchQueryChange("")
                                        onSwitchToManualCoords()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EditLocationAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(id = R.string.astro_city_switch_manual_btn),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }

                    Text(
                        text = stringResource(id = R.string.astro_city_geonames_micro_credit),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CitySuggestionRow(
    city: OfflineCity,
    onClick: () -> Unit
) {
    val subtitle = remember(city) { city.formatLocationSubtitle() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = OrakniumCyan,
            modifier = Modifier.size(20.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = city.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = OrakniumTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = OrakniumSurfaceElevated,
            border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.3f))
        ) {
            Text(
                text = city.timeZoneId,
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Clickable field summarizing the selected IANA timezone, opening [MysticTimeZonePickerDialog].
 */
@Composable
fun MysticTimeZoneField(
    label: String,
    timeZoneId: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val offset = remember(timeZoneId) { formatUtcOffset(timeZoneId) }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .semantics {
                role = Role.Button
                contentDescription = "$label: $timeZoneId ($offset)"
            }
            .clickable(onClick = onClick),
        shape = shape,
        color = OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Public,
                contentDescription = null,
                tint = OrakniumCyan,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OrakniumTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = timeZoneId,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = offset,
                style = MaterialTheme.typography.labelSmall,
                color = OrakniumGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Full-height searchable IANA `ZoneId` picker dialog.
 */
@Composable
fun MysticTimeZonePickerDialog(
    selectedZoneId: String,
    onZoneSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val feedback = LocalOrakniumFeedback.current
    val allZones = remember { ZoneId.getAvailableZoneIds().sorted() }
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val filteredZones = remember(query, allZones) {
        val norm = query.trim().lowercase(Locale.ROOT).replace('_', ' ')
        if (norm.isEmpty()) {
            allZones
        } else {
            val prefix = ArrayList<String>()
            val contains = ArrayList<String>()
            for (z in allZones) {
                val zNorm = z.lowercase(Locale.ROOT).replace('_', ' ')
                when {
                    zNorm.startsWith(norm) -> prefix.add(z)
                    zNorm.contains(norm) -> contains.add(z)
                }
            }
            prefix + contains
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                shape = RoundedCornerShape(24.dp),
                color = OrakniumSurface,
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.35f)),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(id = R.string.astro_tz_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(id = R.string.astro_city_close),
                                tint = OrakniumTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(stringResource(id = R.string.astro_tz_search_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Public,
                                contentDescription = null,
                                tint = OrakniumCyan
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(id = R.string.astro_city_clear_search),
                                        tint = OrakniumTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrakniumGold,
                            unfocusedBorderColor = OrakniumGold.copy(alpha = 0.35f),
                            focusedLabelColor = OrakniumGold,
                            unfocusedLabelColor = OrakniumTextSecondary,
                            focusedTextColor = OrakniumTextPrimary,
                            unfocusedTextColor = OrakniumTextPrimary,
                            cursorColor = OrakniumGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    if (filteredZones.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(id = R.string.astro_tz_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            itemsIndexed(
                                items = filteredZones,
                                key = { _, zoneId -> zoneId }
                            ) { index, zoneId ->
                                if (index > 0) {
                                    HorizontalDivider(color = OrakniumGold.copy(alpha = 0.12f))
                                }
                                val isCurrent = zoneId == selectedZoneId
                                val offset = remember(zoneId) { formatUtcOffset(zoneId) }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .semantics { selected = isCurrent }
                                        .clickable {
                                            feedback.perform(haptic = OrakniumHapticCue.SELECT)
                                            onZoneSelected(zoneId)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = zoneId,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCurrent) OrakniumGold else OrakniumTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = offset,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) OrakniumGold else OrakniumCyan
                                    )
                                    if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = OrakniumGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatUtcOffset(zoneId: String): String {
    return runCatching {
        val offset = ZoneId.of(zoneId).rules.getOffset(Instant.now())
        if (offset.totalSeconds == 0) "UTC" else "UTC$offset"
    }.getOrDefault("UTC")
}
