package fr.antoinehory.divination.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.antoinehory.divination.R
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurface
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/**
 * Pure Kotlin date/time helpers backing [MysticBirthDatePickerDialog],
 * [MysticBirthTimePickerDialog], and clickable profile/numerology selector fields.
 */
object MysticDateTimeDefaults {
    const val DEFAULT_MIN_YEAR = 1900
    const val DEFAULT_MAX_YEAR = 2100
    const val DEFAULT_FALLBACK_YEAR = 1990
    const val DEFAULT_FALLBACK_MONTH = 6
    const val DEFAULT_FALLBACK_DAY = 21
    const val DEFAULT_FALLBACK_HOUR = 12
    const val DEFAULT_FALLBACK_MINUTE = 0

    private val QUICK_DECADES = listOf(1940, 1950, 1960, 1970, 1980, 1990, 2000, 2010, 2020)

    /** Returns the number of calendar days for [year] and [month] (leap-year aware). */
    fun daysInMonth(year: Int, month: Int): Int {
        val safeMonth = month.coerceIn(1, 12)
        return YearMonth.of(year, safeMonth).lengthOfMonth()
    }

    /** Clamps [day] into the valid calendar range for [year] and [month]. */
    fun clampDayToMonth(year: Int, month: Int, day: Int): Int {
        return day.coerceIn(1, daysInMonth(year, month))
    }

    /** Returns decade shortcut years bounded by [minYear]..[maxYear]. */
    fun decadeShortcuts(
        minYear: Int = DEFAULT_MIN_YEAR,
        maxYear: Int = DEFAULT_MAX_YEAR
    ): List<Int> = QUICK_DECADES.filter { it in minYear..maxYear }

    /** Parses an ISO-8601 date (`yyyy-MM-dd`) strictly, returning `null` if invalid. */
    fun parseBirthDateIso(iso: String): LocalDate? {
        val trimmed = iso.trim()
        if (trimmed.isEmpty()) return null
        return runCatching { LocalDate.parse(trimmed) }.getOrNull()
    }

    /** Formats a [LocalDate] into canonical ISO-8601 (`yyyy-MM-dd`). */
    fun formatBirthDateIso(date: LocalDate): String {
        return String.format(Locale.US, "%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)
    }

    /** Formats a [LocalDate] using the active [locale] (e.g. `21 juin 1990`, `June 21, 1990`). */
    fun formatBirthDateLocalized(date: LocalDate, locale: Locale): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale)
        return date.format(formatter)
    }

    /**
     * Formats an ISO date string into a localized human-readable label, falling back safely
     * to [iso] when the input is not a valid calendar date.
     */
    fun formatBirthDateDisplay(iso: String, locale: Locale): String {
        val parsed = parseBirthDateIso(iso) ?: return iso
        return formatBirthDateLocalized(parsed, locale)
    }

    /** Returns the capitalized full standalone month name for [month] (1..12) in [locale]. */
    fun monthDisplayName(month: Int, locale: Locale): String {
        val raw = Month.of(month.coerceIn(1, 12)).getDisplayName(TextStyle.FULL_STANDALONE, locale)
        return raw.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(locale) else ch.toString()
        }
    }

    /** Parses an ISO time (`HH:mm`) returning `(hour, minute)` if valid. */
    fun parseBirthTimeIso(iso: String?): Pair<Int, Int>? {
        val trimmed = iso?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull()?.takeIf { it in 0..23 } ?: return null
        val minute = parts[1].toIntOrNull()?.takeIf { it in 0..59 } ?: return null
        return hour to minute
    }

    /** Formats [hour] and [minute] into canonical `HH:mm`. */
    fun formatBirthTimeIso(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    /** Formats [hour] and [minute] according to the active [locale] (`09:15` or `9:15 AM`). */
    fun formatBirthTimeLocalized(hour: Int, minute: Int, locale: Locale): String {
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
        return time.format(formatter)
    }
}

/**
 * Clickable Mystic Arcana field replacing raw numeric date/time inputs while exposing
 * proper TalkBack button semantics and locale-formatted values.
 */
@Composable
fun MysticDateTimeSelectorField(
    label: String,
    valueText: String,
    leadingIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold,
    trailingIcon: ImageVector = Icons.Outlined.EditCalendar,
    accessibilityHint: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val a11yDescription = if (accessibilityHint.isNullOrBlank()) {
        "$label: $valueText"
    } else {
        "$label: $valueText. $accessibilityHint"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = a11yDescription
            },
        shape = shape,
        color = OrakniumSurfaceElevated.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = accentColor,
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
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OrakniumTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.78f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Convenience clickable field formatted for an ISO birth date (`yyyy-MM-dd`).
 */
@Composable
fun MysticBirthDateField(
    label: String,
    birthDateIso: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumGold
) {
    val locale = rememberCurrentLocale()
    val displayText = remember(birthDateIso, locale) {
        MysticDateTimeDefaults.formatBirthDateDisplay(birthDateIso, locale)
    }
    MysticDateTimeSelectorField(
        label = label,
        valueText = displayText,
        leadingIcon = Icons.Outlined.CalendarMonth,
        trailingIcon = Icons.Outlined.EditCalendar,
        accentColor = accentColor,
        accessibilityHint = stringResource(id = R.string.picker_tap_to_change_hint),
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Convenience clickable field formatted for a birth time (`hour`, `minute`).
 */
@Composable
fun MysticBirthTimeField(
    label: String,
    hour: Int,
    minute: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = OrakniumCyan
) {
    val locale = rememberCurrentLocale()
    val displayText = remember(hour, minute, locale) {
        MysticDateTimeDefaults.formatBirthTimeLocalized(hour, minute, locale)
    }
    MysticDateTimeSelectorField(
        label = label,
        valueText = displayText,
        leadingIcon = Icons.Outlined.Schedule,
        trailingIcon = Icons.Outlined.EditCalendar,
        accentColor = accentColor,
        accessibilityHint = stringResource(id = R.string.picker_tap_to_change_hint),
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Mystic Arcana birth date selector featuring 3 smooth snapping drum wheels
 * (`Day | Localized Month | Year 1900..2100`), dynamic leap-year/month day clamping,
 * `CLOCK_TICK` micro-haptics via [LocalOrakniumFeedback], and a horizontal decade quick-jump bar.
 */
@Composable
fun MysticBirthDatePickerDialog(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(id = R.string.picker_birth_date_title),
    minYear: Int = MysticDateTimeDefaults.DEFAULT_MIN_YEAR,
    maxYear: Int = MysticDateTimeDefaults.DEFAULT_MAX_YEAR
) {
    val locale = rememberCurrentLocale()
    val feedback = LocalOrakniumFeedback.current
    val scope = rememberCoroutineScope()

    val safeMinYear = minYear.coerceAtMost(maxYear)
    val safeMaxYear = maxYear.coerceAtLeast(safeMinYear)

    val initialYear = initialDate.year.coerceIn(safeMinYear, safeMaxYear)
    val initialMonth = initialDate.monthValue.coerceIn(1, 12)
    val initialDay = MysticDateTimeDefaults.clampDayToMonth(
        initialYear,
        initialMonth,
        initialDate.dayOfMonth
    )

    var selectedYear by remember(initialDate) { mutableIntStateOf(initialYear) }
    var selectedMonth by remember(initialDate) { mutableIntStateOf(initialMonth) }
    var selectedDay by remember(initialDate) { mutableIntStateOf(initialDay) }

    val years = remember(safeMinYear, safeMaxYear) { (safeMinYear..safeMaxYear).toList() }
    val yearLabels = remember(years) { years.map { it.toString() } }
    val months = remember { (1..12).toList() }
    val monthLabels = remember(locale) {
        months.map { MysticDateTimeDefaults.monthDisplayName(it, locale) }
    }
    val maxDayInMonth = remember(selectedYear, selectedMonth) {
        MysticDateTimeDefaults.daysInMonth(selectedYear, selectedMonth)
    }
    val dayLabels = remember(maxDayInMonth) {
        (1..maxDayInMonth).map { it.toString() }
    }
    val decades = remember(safeMinYear, safeMaxYear) {
        MysticDateTimeDefaults.decadeShortcuts(safeMinYear, safeMaxYear)
    }
    val activeDecade = (selectedYear / 10) * 10

    val dayListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedDay - 1)
    val monthListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedMonth - 1)
    val yearListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedYear - safeMinYear)
    val decadeRowState = rememberLazyListState(
        initialFirstVisibleItemIndex = decades.indexOf(activeDecade).coerceAtLeast(0)
    )

    var programmaticYearScroll by remember { mutableStateOf(false) }

    LaunchedEffect(maxDayInMonth) {
        if (selectedDay > maxDayInMonth) {
            selectedDay = maxDayInMonth
            dayListState.animateScrollToItem(maxDayInMonth - 1)
        }
    }

    val previewDate = remember(selectedYear, selectedMonth, selectedDay) {
        LocalDate.of(
            selectedYear,
            selectedMonth,
            MysticDateTimeDefaults.clampDayToMonth(selectedYear, selectedMonth, selectedDay)
        )
    }
    val previewFormatted = remember(previewDate, locale) {
        MysticDateTimeDefaults.formatBirthDateLocalized(previewDate, locale)
    }

    val dayColumnLabel = stringResource(id = R.string.picker_day_label)
    val monthColumnLabel = stringResource(id = R.string.picker_month_label)
    val yearColumnLabel = stringResource(id = R.string.picker_year_label)

    MysticPickerDialogFrame(
        title = title,
        previewText = previewFormatted,
        onCancel = onDismiss,
        onConfirm = { onConfirm(previewDate) }
    ) {
        // Horizontal quick-jump decade bar
        if (decades.isNotEmpty()) {
            val decadesA11y = stringResource(id = R.string.picker_decade_jump_label)
            LazyRow(
                state = decadeRowState,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = decadesA11y },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(
                    items = decades,
                    key = { it },
                    contentType = { "decade_chip" }
                ) { decade ->
                    val isSelected = decade == activeDecade
                    val chipShape = RoundedCornerShape(50)
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(chipShape)
                            .clickable(role = Role.Button) {
                                feedback.perform(haptic = OrakniumHapticCue.SELECT)
                                selectedYear = decade
                                val targetIndex = (decade - safeMinYear).coerceIn(0, years.lastIndex)
                                scope.launch {
                                    programmaticYearScroll = true
                                    try {
                                        yearListState.animateScrollToItem(targetIndex)
                                    } finally {
                                        programmaticYearScroll = false
                                    }
                                }
                            }
                            .semantics {
                                selected = isSelected
                                role = Role.Button
                            },
                        shape = chipShape,
                        color = if (isSelected) {
                            OrakniumGold
                        } else {
                            OrakniumSurfaceElevated.copy(alpha = 0.85f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) OrakniumGoldBright else OrakniumGold.copy(alpha = 0.3f)
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = decade.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) OrakniumBackground else OrakniumTextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Column headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WheelColumnHeader(text = dayColumnLabel, modifier = Modifier.weight(0.9f))
            WheelColumnHeader(text = monthColumnLabel, modifier = Modifier.weight(1.7f))
            WheelColumnHeader(text = yearColumnLabel, modifier = Modifier.weight(1.1f))
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 3 synchronized drum wheels with shared selection band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OrakniumSurfaceElevated.copy(alpha = 0.45f))
                .border(1.dp, OrakniumGold.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
        ) {
            SelectionBandHighlight(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(WHEEL_ITEM_HEIGHT)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MysticWheelColumn(
                    items = dayLabels,
                    selectedIndex = (selectedDay - 1).coerceIn(0, dayLabels.lastIndex),
                    listState = dayListState,
                    columnLabel = dayColumnLabel,
                    onSelectedIndexChange = { idx ->
                        selectedDay = (idx + 1).coerceIn(1, maxDayInMonth)
                    },
                    modifier = Modifier.weight(0.9f)
                )
                MysticWheelColumn(
                    items = monthLabels,
                    selectedIndex = (selectedMonth - 1).coerceIn(0, monthLabels.lastIndex),
                    listState = monthListState,
                    columnLabel = monthColumnLabel,
                    onSelectedIndexChange = { idx ->
                        selectedMonth = (idx + 1).coerceIn(1, 12)
                    },
                    modifier = Modifier.weight(1.7f)
                )
                MysticWheelColumn(
                    items = yearLabels,
                    selectedIndex = (selectedYear - safeMinYear).coerceIn(0, yearLabels.lastIndex),
                    listState = yearListState,
                    columnLabel = yearColumnLabel,
                    suppressScrollHaptics = programmaticYearScroll,
                    onSelectedIndexChange = { idx ->
                        selectedYear = (safeMinYear + idx).coerceIn(safeMinYear, safeMaxYear)
                    },
                    modifier = Modifier.weight(1.1f)
                )
            }

            WheelEdgeFadeOverlay(modifier = Modifier.matchParentSize())
        }
    }
}

/**
 * Companion Mystic Arcana birth time selector featuring 2 smooth snapping drum wheels
 * (`Hour 00..23 | Minute 00..59`) with `CLOCK_TICK` micro-haptics.
 */
@Composable
fun MysticBirthTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(id = R.string.picker_birth_time_title)
) {
    val locale = rememberCurrentLocale()
    val safeHour = initialHour.coerceIn(0, 23)
    val safeMinute = initialMinute.coerceIn(0, 59)

    var selectedHour by remember(initialHour, initialMinute) { mutableIntStateOf(safeHour) }
    var selectedMinute by remember(initialHour, initialMinute) { mutableIntStateOf(safeMinute) }

    val hourLabels = remember { (0..23).map { String.format(Locale.US, "%02d", it) } }
    val minuteLabels = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }

    val hourListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedHour)
    val minuteListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedMinute)

    val previewFormatted = remember(selectedHour, selectedMinute, locale) {
        val localized = MysticDateTimeDefaults.formatBirthTimeLocalized(selectedHour, selectedMinute, locale)
        val iso = MysticDateTimeDefaults.formatBirthTimeIso(selectedHour, selectedMinute)
        if (localized == iso) localized else "$iso ($localized)"
    }

    val hourColumnLabel = stringResource(id = R.string.picker_hour_label)
    val minuteColumnLabel = stringResource(id = R.string.picker_minute_label)

    MysticPickerDialogFrame(
        title = title,
        previewText = previewFormatted,
        onCancel = onDismiss,
        onConfirm = { onConfirm(selectedHour, selectedMinute) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WheelColumnHeader(text = hourColumnLabel, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(12.dp))
            WheelColumnHeader(text = minuteColumnLabel, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(OrakniumSurfaceElevated.copy(alpha = 0.45f))
                .border(1.dp, OrakniumGold.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
        ) {
            SelectionBandHighlight(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(WHEEL_ITEM_HEIGHT)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MysticWheelColumn(
                    items = hourLabels,
                    selectedIndex = selectedHour,
                    listState = hourListState,
                    columnLabel = hourColumnLabel,
                    onSelectedIndexChange = { idx ->
                        selectedHour = idx.coerceIn(0, 23)
                    },
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = ":",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(12.dp)
                )
                MysticWheelColumn(
                    items = minuteLabels,
                    selectedIndex = selectedMinute,
                    listState = minuteListState,
                    columnLabel = minuteColumnLabel,
                    onSelectedIndexChange = { idx ->
                        selectedMinute = idx.coerceIn(0, 59)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            WheelEdgeFadeOverlay(modifier = Modifier.matchParentSize())
        }
    }
}

@Composable
private fun MysticPickerDialogFrame(
    title: String,
    previewText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = OrakniumSurface,
            border = BorderStroke(1.2.dp, OrakniumGold.copy(alpha = 0.55f)),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                content()

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.cancel),
                            color = OrakniumGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrakniumGold,
                            contentColor = OrakniumBackground
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.picker_confirm_button),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WheelColumnHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = OrakniumTextSecondary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun SelectionBandHighlight(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(OrakniumGold.copy(alpha = 0.12f))
    ) {
        HorizontalDivider(
            modifier = Modifier.align(Alignment.TopCenter),
            color = OrakniumGold.copy(alpha = 0.65f),
            thickness = 1.dp
        )
        HorizontalDivider(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = OrakniumGold.copy(alpha = 0.65f),
            thickness = 1.dp
        )
    }
}

@Composable
private fun WheelEdgeFadeOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawWithCache {
            val fadeFraction = 0.34f
            val topBrush = Brush.verticalGradient(
                0f to OrakniumSurface.copy(alpha = 0.9f),
                fadeFraction to Color.Transparent,
                1f - fadeFraction to Color.Transparent,
                1f to OrakniumSurface.copy(alpha = 0.9f)
            )
            onDrawBehind {
                drawRect(brush = topBrush)
            }
        }
    )
}

@Composable
private fun MysticWheelColumn(
    items: List<String>,
    selectedIndex: Int,
    listState: LazyListState,
    columnLabel: String,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    suppressScrollHaptics: Boolean = false,
    itemHeight: Dp = WHEEL_ITEM_HEIGHT
) {
    val feedback = LocalOrakniumFeedback.current
    val scope = rememberCoroutineScope()
    val snapBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center
    )
    val currentItemsSize by rememberUpdatedState(items.size)
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChange)
    val currentSuppressHaptics by rememberUpdatedState(suppressScrollHaptics)

    var tapScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(listState) {
        var lastEmitted = selectedIndex
        snapshotFlow { resolveCenteredIndex(listState, currentItemsSize) }
            .distinctUntilChanged()
            .collect { centered ->
                if (centered != null && centered != lastEmitted) {
                    lastEmitted = centered
                    if (listState.isScrollInProgress && !currentSuppressHaptics && !tapScrolling) {
                        feedback.perform(haptic = OrakniumHapticCue.SELECT)
                    }
                    currentOnSelected(centered)
                }
            }
    }

    val paddingVertical = itemHeight * WHEEL_HALF_VISIBLE
    val columnA11y = "$columnLabel: ${items.getOrElse(selectedIndex) { "" }}"

    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        contentPadding = PaddingValues(vertical = paddingVertical),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .height(itemHeight * WHEEL_VISIBLE_COUNT)
            .semantics {
                contentDescription = columnA11y
            }
    ) {
        items(
            count = items.size,
            key = { idx -> "${columnLabel}_$idx" },
            contentType = { "wheel_item" }
        ) { index ->
            val label = items[index]
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .graphicsLayer {
                        val layoutInfo = listState.layoutInfo
                        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                        if (itemInfo != null) {
                            val viewportCenter =
                                (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) * 0.5f
                            val itemCenter = itemInfo.offset + itemInfo.size * 0.5f
                            val maxDist = (itemInfo.size * 2.4f).coerceAtLeast(1f)
                            val normalized = ((itemCenter - viewportCenter) / maxDist).coerceIn(-1f, 1f)
                            val absNorm = abs(normalized)
                            alpha = (1f - absNorm * 0.7f).coerceIn(0.24f, 1f)
                            val scale = (1f - absNorm * 0.2f).coerceIn(0.78f, 1f)
                            scaleX = scale
                            scaleY = scale
                            rotationX = -normalized * 30f
                            cameraDistance = 12f * density
                        }
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button
                    ) {
                        if (!isSelected) {
                            feedback.perform(haptic = OrakniumHapticCue.SELECT)
                            currentOnSelected(index)
                            scope.launch {
                                tapScrolling = true
                                try {
                                    listState.animateScrollToItem(index)
                                } finally {
                                    tapScrolling = false
                                }
                            }
                        }
                    }
                    .semantics {
                        selected = isSelected
                        contentDescription = "$columnLabel: $label"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = if (isSelected) 16.sp else 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) OrakniumGoldBright else OrakniumTextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

private fun resolveCenteredIndex(listState: LazyListState, itemCount: Int): Int? {
    if (itemCount <= 0) return null
    val layoutInfo = listState.layoutInfo
    val visibleItems = layoutInfo.visibleItemsInfo
    if (visibleItems.isEmpty()) return null
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
    var closestIndex = -1
    var minDistance = Int.MAX_VALUE
    for (item in visibleItems) {
        if (item.index in 0 until itemCount) {
            val itemCenter = item.offset + item.size / 2
            val distance = abs(itemCenter - viewportCenter)
            if (distance < minDistance) {
                minDistance = distance
                closestIndex = item.index
            }
        }
    }
    return if (closestIndex >= 0) closestIndex else null
}

@Composable
internal fun rememberCurrentLocale(): Locale {
    val locales = LocalConfiguration.current.locales
    return if (locales.isEmpty) Locale.ROOT else locales[0]
}

private val WHEEL_ITEM_HEIGHT: Dp = 42.dp
private const val WHEEL_VISIBLE_COUNT = 5
private const val WHEEL_HALF_VISIBLE = WHEEL_VISIBLE_COUNT / 2
