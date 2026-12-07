package fr.antoinehory.divination.ui.divination.numerology

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.antoinehory.divination.R
import fr.antoinehory.divination.domain.divination.model.FluidityLevel
import fr.antoinehory.divination.domain.divination.numerology.CompatibilityTone
import fr.antoinehory.divination.domain.divination.numerology.NumerologyCompatibilitySummary
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.domain.divination.numerology.NumerologyNumber
import fr.antoinehory.divination.domain.divination.numerology.NumerologyProfileCalculation
import fr.antoinehory.divination.domain.divination.numerology.NumerologyReadingResult
import fr.antoinehory.divination.domain.divination.numerology.ReducedNumerologyValue
import fr.antoinehory.divination.domain.divination.numerology.WordVibrationResult
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.domain.stats.TrendPoint
import fr.antoinehory.divination.domain.stats.TrendSeriesData
import fr.antoinehory.divination.ui.common.EntropyBadgeChip
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.charts.MysticTrendLineChart
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumEmerald
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumGoldBright
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import kotlin.math.roundToInt

private enum class NumerologyResultTab(val labelRes: Int) {
    PILLARS(R.string.num_tab_identity),
    INCLUSION(R.string.num_tab_inclusion),
    CYCLES(R.string.num_tab_cycles),
    SYNTHESIS(R.string.num_tab_synthesis)
}

/**
 * Full Numerology result presenter supporting all 4 modes:
 * Full Theme, Personal Cycles, Two-Profile Compatibility, and Word Vibration.
 */
@Composable
fun NumerologyResultSection(
    result: NumerologyReadingResult,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val availableTabs = remember(result.mode) {
        when (result.mode) {
            NumerologyMode.FULL_PROFILE,
            NumerologyMode.PERSONAL_WEATHER -> listOf(
                NumerologyResultTab.PILLARS,
                NumerologyResultTab.INCLUSION,
                NumerologyResultTab.CYCLES,
                NumerologyResultTab.SYNTHESIS
            )
            NumerologyMode.COMPATIBILITY -> listOf(
                NumerologyResultTab.PILLARS,
                NumerologyResultTab.INCLUSION,
                NumerologyResultTab.SYNTHESIS
            )
            NumerologyMode.WORD_VIBRATION -> listOf(
                NumerologyResultTab.PILLARS,
                NumerologyResultTab.SYNTHESIS
            )
        }
    }

    val initialTabIndex = remember(result.mode) {
        if (result.mode == NumerologyMode.PERSONAL_WEATHER) {
            availableTabs.indexOf(NumerologyResultTab.CYCLES).coerceAtLeast(0)
        } else {
            0
        }
    }
    var selectedTabIndex by rememberSaveable(result.mode.id) { mutableIntStateOf(initialTabIndex) }
    val safeTabIndex = selectedTabIndex.coerceIn(0, availableTabs.lastIndex)
    val activeTab = availableTabs[safeTabIndex]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Card
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.45f),
            contentPadding = PaddingValues(16.dp)
        ) {
            val headerName = when (result.mode) {
                NumerologyMode.WORD_VIBRATION -> result.wordVibration?.rawText.orEmpty()
                NumerologyMode.COMPATIBILITY -> {
                    val a = result.primaryProfile?.input?.displayName.orEmpty()
                    val b = result.secondaryProfile?.input?.displayName.orEmpty()
                    "$a × $b"
                }
                else -> result.primaryProfile?.input?.displayName.orEmpty()
            }
            if (headerName.isNotBlank()) {
                Text(
                    text = headerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = stringResource(id = result.mode.modeTitleRes),
                style = MaterialTheme.typography.labelLarge,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.num_tap_medallion_hint),
                style = MaterialTheme.typography.bodySmall,
                color = OrakniumTextSecondary
            )
        }

        // Tabs
        PrimaryTabRow(
            selectedTabIndex = safeTabIndex,
            containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
            contentColor = OrakniumGold,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(safeTabIndex),
                    color = OrakniumGold
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
        ) {
            availableTabs.forEachIndexed { idx, tab ->
                Tab(
                    selected = safeTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    text = {
                        Text(
                            text = stringResource(id = tab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (safeTabIndex == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selectedContentColor = OrakniumGold,
                    unselectedContentColor = OrakniumTextSecondary
                )
            }
        }

        when (activeTab) {
            NumerologyResultTab.PILLARS -> {
                when (result.mode) {
                    NumerologyMode.COMPATIBILITY -> result.compatibility?.let { compat ->
                        CompatibilityPillarsTab(
                            compat = compat,
                            onInspectCodexEntry = onInspectCodexEntry
                        )
                    }
                    NumerologyMode.WORD_VIBRATION -> result.wordVibration?.let { wordRes ->
                        WordVibrationTab(
                            wordResult = wordRes,
                            entropySnapshot = entropySnapshot,
                            onEntropyBadgeClick = onEntropyBadgeClick,
                            onInspectCodexEntry = onInspectCodexEntry
                        )
                    }
                    else -> result.primaryProfile?.let { calc ->
                        ProfilePillarsTab(
                            calc = calc,
                            onInspectCodexEntry = onInspectCodexEntry
                        )
                    }
                }
            }

            NumerologyResultTab.INCLUSION -> {
                result.primaryProfile?.let { calc ->
                    if (result.secondaryProfile != null) {
                        var showSecond by rememberSaveable(result.mode.id) { mutableIntStateOf(0) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfileSwitchChip(
                                label = calc.input.displayName.ifBlank {
                                    stringResource(id = R.string.num_identity_profile_a_label)
                                },
                                selected = showSecond == 0,
                                onClick = { showSecond = 0 },
                                modifier = Modifier.weight(1f)
                            )
                            ProfileSwitchChip(
                                label = result.secondaryProfile.input.displayName.ifBlank {
                                    stringResource(id = R.string.num_identity_profile_b_label)
                                },
                                selected = showSecond == 1,
                                onClick = { showSecond = 1 },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val target = if (showSecond == 1) result.secondaryProfile else calc
                        InclusionGridCard(
                            inclusionGrid = target.inclusionGrid,
                            arrows = target.arrows,
                            karmicLessons = target.karmicLessons,
                            excessHouses = target.excessHouses
                        )
                    } else {
                        InclusionGridCard(
                            inclusionGrid = calc.inclusionGrid,
                            arrows = calc.arrows,
                            karmicLessons = calc.karmicLessons,
                            excessHouses = calc.excessHouses
                        )
                    }
                }
            }

            NumerologyResultTab.CYCLES -> {
                result.primaryProfile?.let { calc ->
                    CyclesTab(
                        calc = calc,
                        onInspectCodexEntry = onInspectCodexEntry
                    )
                }
            }

            NumerologyResultTab.SYNTHESIS -> {
                SynthesisTab(
                    result = result,
                    onInspectCodexEntry = onInspectCodexEntry
                )
            }
        }
    }
}

@Composable
private fun ProfilePillarsTab(
    calc: NumerologyProfileCalculation,
    onInspectCodexEntry: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = OrakniumGold.copy(alpha = 0.4f),
            contentPadding = PaddingValues(12.dp)
        ) {
            NumerologyMandalaCanvas(
                centerNumber = calc.lifePath.number,
                centerLabel = stringResource(id = R.string.num_pillar_life_path),
                topNumber = calc.soulUrge.number,
                topLabel = stringResource(id = R.string.num_pillar_soul_urge),
                leftNumber = calc.expression.number,
                leftLabel = stringResource(id = R.string.num_pillar_expression),
                rightNumber = calc.personality.number,
                rightLabel = stringResource(id = R.string.num_pillar_personality),
                bottomNumber = calc.personalYear.number,
                bottomLabel = stringResource(id = R.string.num_cycles_personal_year),
                onNumberClick = { num -> onInspectCodexEntry(num.id) }
            )
        }

        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_life_path),
            subtitle = stringResource(id = R.string.num_pillar_life_path_sub),
            value = calc.lifePath,
            accent = OrakniumGold,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_expression),
            subtitle = stringResource(id = R.string.num_pillar_expression_sub),
            value = calc.expression,
            accent = OrakniumCyan,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_soul_urge),
            subtitle = stringResource(id = R.string.num_pillar_soul_urge_sub),
            value = calc.soulUrge,
            accent = OrakniumGold,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_personality),
            subtitle = stringResource(id = R.string.num_pillar_personality_sub),
            value = calc.personality,
            accent = OrakniumCyan,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_active),
            subtitle = calc.input.usualFirstName.ifBlank { calc.input.firstNames },
            value = calc.activeNumber,
            accent = OrakniumEmerald,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_hereditary),
            subtitle = calc.input.birthLastName,
            value = calc.hereditaryNumber,
            accent = OrakniumGold,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_pillar_maturity),
            subtitle = "${stringResource(id = R.string.num_pillar_life_path)} + ${stringResource(id = R.string.num_pillar_expression)}",
            value = calc.maturity,
            accent = OrakniumCyan,
            onInspectCodexEntry = onInspectCodexEntry
        )
    }
}

@Composable
private fun CyclesTab(
    calc: NumerologyProfileCalculation,
    onInspectCodexEntry: (String) -> Unit
) {
    val monthLabels = (1..12).map { m -> stringResource(id = numerologyMonthShortRes(m)) }
    val trendData = remember(calc.monthlyForecast, monthLabels) {
        TrendSeriesData(
            points = calc.monthlyForecast.mapIndexed { idx, pt ->
                TrendPoint(
                    key = "pm_${pt.month}",
                    label = monthLabels.getOrElse(idx) { pt.month.toString() },
                    value = pt.personalMonth.baseValue.toFloat()
                )
            },
            minValue = 1f,
            maxValue = 9f,
            referenceLineValue = 5f
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillarValueCard(
            title = stringResource(id = R.string.num_cycles_personal_year),
            subtitle = calc.referenceYear.toString(),
            value = calc.personalYear,
            accent = OrakniumGold,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_cycles_personal_month),
            subtitle = "${monthLabels.getOrElse(calc.referenceMonth - 1) { calc.referenceMonth.toString() }} ${calc.referenceYear}",
            value = calc.personalMonth,
            accent = OrakniumCyan,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_cycles_personal_day),
            subtitle = "${calc.referenceYear}-${calc.referenceMonth.toString().padStart(2, '0')}-${calc.referenceDay.toString().padStart(2, '0')}",
            value = calc.personalDay,
            accent = OrakniumEmerald,
            onInspectCodexEntry = onInspectCodexEntry
        )

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumCyan.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.num_cycles_curve_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumCyan
            )
            Spacer(modifier = Modifier.height(8.dp))
            MysticTrendLineChart(
                data = trendData,
                accentColor = OrakniumCyan,
                valueFormatter = { v -> v.roundToInt().toString() }
            )
        }

        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumGold.copy(alpha = 0.35f),
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = stringResource(id = R.string.num_pinnacles_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(10.dp))

            val activeIdx = calc.activePinnacleIndex
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                calc.pinnacles.forEach { cycle ->
                    val isActive = cycle.index == activeIdx
                    val border = if (isActive) OrakniumGold else OrakniumGold.copy(alpha = 0.28f)
                    Surface(
                        onClick = { onInspectCodexEntry(cycle.pinnacle.number.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NumerologyNumberBadgeCanvas(
                                label = cycle.pinnacle.number.formattedLabel,
                                accentColor = if (isActive) OrakniumGoldBright else OrakniumCyan,
                                isMasterOrKarmic = cycle.pinnacle.number.isMaster,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(
                                            id = R.string.num_pinnacle_item_fmt,
                                            cycle.index,
                                            stringResource(id = cycle.pinnacle.number.titleRes)
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OrakniumTextPrimary,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isActive) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = OrakniumGold.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.num_active_badge),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = OrakniumGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                val ageRange = if (cycle.endAge != null) {
                                    stringResource(id = R.string.num_pinnacle_age_fmt, cycle.startAge, cycle.endAge)
                                } else {
                                    stringResource(id = R.string.num_pinnacle_age_open_fmt, cycle.startAge)
                                }
                                Text(
                                    text = "$ageRange • ${stringResource(id = R.string.num_challenge_fmt, cycle.challenge)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OrakniumTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompatibilityPillarsTab(
    compat: NumerologyCompatibilitySummary,
    onInspectCodexEntry: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = OrakniumEmerald.copy(alpha = 0.55f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.num_compat_score_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OrakniumEmerald
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${compat.harmonyScorePercent}%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = OrakniumGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (compat.harmonyScorePercent / 100f).coerceIn(0f, 1f) },
                color = OrakniumEmerald,
                trackColor = OrakniumSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        CompatibilityAxisCard(
            axisTitle = stringResource(id = R.string.num_compat_life_path_axis),
            pair = compat.lifePathPair,
            tone = compat.lifePathHarmony,
            nameA = compat.primaryProfile.input.displayName,
            nameB = compat.secondaryProfile.input.displayName,
            onInspectCodexEntry = onInspectCodexEntry
        )
        CompatibilityAxisCard(
            axisTitle = stringResource(id = R.string.num_compat_expression_axis),
            pair = compat.expressionPair,
            tone = compat.expressionHarmony,
            nameA = compat.primaryProfile.input.displayName,
            nameB = compat.secondaryProfile.input.displayName,
            onInspectCodexEntry = onInspectCodexEntry
        )
        CompatibilityAxisCard(
            axisTitle = stringResource(id = R.string.num_compat_soul_axis),
            pair = compat.soulUrgePair,
            tone = compat.soulUrgeHarmony,
            nameA = compat.primaryProfile.input.displayName,
            nameB = compat.secondaryProfile.input.displayName,
            onInspectCodexEntry = onInspectCodexEntry
        )
    }
}

@Composable
private fun CompatibilityAxisCard(
    axisTitle: String,
    pair: Pair<NumerologyNumber, NumerologyNumber>,
    tone: CompatibilityTone,
    nameA: String,
    nameB: String,
    onInspectCodexEntry: (String) -> Unit
) {
    val accent = when (tone) {
        CompatibilityTone.HARMONIC -> OrakniumEmerald
        CompatibilityTone.COMPLEMENTARY -> OrakniumGold
        CompatibilityTone.DYNAMIC -> OrakniumCyan
    }
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.4f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = axisTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = stringResource(id = tone.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { onInspectCodexEntry(pair.first.id) },
                shape = RoundedCornerShape(14.dp),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = nameA.ifBlank { stringResource(id = R.string.num_identity_profile_a_label) },
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary,
                        maxLines = 1
                    )
                    NumerologyNumberBadgeCanvas(
                        label = pair.first.formattedLabel,
                        accentColor = OrakniumGold,
                        isMasterOrKarmic = pair.first.isMaster,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = stringResource(id = pair.first.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { onInspectCodexEntry(pair.second.id) },
                shape = RoundedCornerShape(14.dp),
                color = OrakniumSurfaceElevated,
                border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.4f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = nameB.ifBlank { stringResource(id = R.string.num_identity_profile_b_label) },
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumTextSecondary,
                        maxLines = 1
                    )
                    NumerologyNumberBadgeCanvas(
                        label = pair.second.formattedLabel,
                        accentColor = OrakniumCyan,
                        isMasterOrKarmic = pair.second.isMaster,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = stringResource(id = pair.second.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OrakniumTextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordVibrationTab(
    wordResult: WordVibrationResult,
    entropySnapshot: EntropySnapshot?,
    onEntropyBadgeClick: () -> Unit,
    onInspectCodexEntry: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillarValueCard(
            title = stringResource(id = R.string.num_word_total_label),
            subtitle = wordResult.normalizedText,
            value = wordResult.totalValue,
            accent = OrakniumGold,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_word_vowels_label),
            subtitle = stringResource(id = R.string.num_pillar_soul_urge_sub),
            value = wordResult.vowelsValue,
            accent = OrakniumCyan,
            onInspectCodexEntry = onInspectCodexEntry
        )
        PillarValueCard(
            title = stringResource(id = R.string.num_word_consonants_label),
            subtitle = stringResource(id = R.string.num_pillar_personality_sub),
            value = wordResult.consonantsValue,
            accent = OrakniumEmerald,
            onInspectCodexEntry = onInspectCodexEntry
        )

        wordResult.guideNumber?.let { guide ->
            MysticCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onInspectCodexEntry(guide.id) },
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.55f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumerologyNumberBadgeCanvas(
                        label = guide.formattedLabel,
                        accentColor = OrakniumCyan,
                        isMasterOrKarmic = guide.isMaster,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.num_word_guide_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = OrakniumCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(id = guide.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumTextPrimary
                        )
                        Text(
                            text = stringResource(id = guide.archetypeRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextSecondary
                        )
                    }
                }
                if (entropySnapshot != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        EntropyBadgeChip(snapshot = entropySnapshot, onClick = onEntropyBadgeClick)
                    }
                }
            }
        }

        if (wordResult.letterBreakdown.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumGold.copy(alpha = 0.3f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.num_word_breakdown_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    wordResult.letterBreakdown.forEach { (ch, digit) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ch.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                Text(
                                    text = digit.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrakniumCyan
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SynthesisTab(
    result: NumerologyReadingResult,
    onInspectCodexEntry: (String) -> Unit
) {
    val syn = result.synthesis
    val fluidityColor = when (syn.fluidityLevel) {
        FluidityLevel.FLOWING -> OrakniumEmerald
        FluidityLevel.BALANCED -> OrakniumGold
        FluidityLevel.CHALLENGING -> OrakniumCyan
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MysticCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            borderColor = fluidityColor.copy(alpha = 0.5f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.num_synthesis_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = fluidityColor
            )
            Spacer(modifier = Modifier.height(10.dp))

            SynthesisItemRow(
                label = stringResource(id = R.string.num_synthesis_fluidity_label),
                body = stringResource(id = syn.fluidityLevel.numLabelRes),
                accent = fluidityColor
            )
            Spacer(modifier = Modifier.height(10.dp))

            SynthesisItemRow(
                label = stringResource(id = R.string.num_synthesis_axis_label),
                body = stringResource(id = syn.centralAxisTone.labelRes),
                accent = OrakniumGold
            )
            Spacer(modifier = Modifier.height(10.dp))

            SynthesisItemRow(
                label = stringResource(id = R.string.num_synthesis_inner_outer_label),
                body = stringResource(id = syn.innerOuterTone.labelRes),
                accent = OrakniumCyan
            )

            syn.dominantHouse?.let { house ->
                Spacer(modifier = Modifier.height(10.dp))
                SynthesisItemRow(
                    label = stringResource(id = R.string.num_synthesis_dominant_house_label),
                    body = stringResource(id = inclusionHouseTitleRes(house)),
                    accent = OrakniumGoldBright
                )
            }
        }

        if (syn.karmicDebts.isNotEmpty()) {
            MysticCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = OrakniumCyan.copy(alpha = 0.45f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.num_synthesis_debts_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    syn.karmicDebts.forEach { debt ->
                        Surface(
                            onClick = { onInspectCodexEntry(debt.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = OrakniumSurfaceElevated,
                            border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NumerologyNumberBadgeCanvas(
                                    label = debt.formattedLabel,
                                    accentColor = OrakniumCyan,
                                    isMasterOrKarmic = true,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(id = debt.titleRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OrakniumTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SynthesisItemRow(
    label: String,
    body: String,
    accent: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = OrakniumTextPrimary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PillarValueCard(
    title: String,
    subtitle: String,
    value: ReducedNumerologyValue,
    accent: Color,
    onInspectCodexEntry: (String) -> Unit
) {
    val badgeAccent = if (value.number.isMaster) OrakniumGoldBright else accent
    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onInspectCodexEntry(value.number.id) },
        cornerRadius = 18.dp,
        borderColor = badgeAccent.copy(alpha = 0.4f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NumerologyNumberBadgeCanvas(
                label = value.number.formattedLabel,
                accentColor = badgeAccent,
                isMasterOrKarmic = value.number.isMaster,
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeAccent
                )
                Text(
                    text = stringResource(id = value.number.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumTextPrimary
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = OrakniumTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrakniumSurfaceElevated,
                        border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = stringResource(id = R.string.num_raw_sum_fmt, value.rawSum),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrakniumTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (value.number.isMaster) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = OrakniumGoldBright.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, OrakniumGoldBright.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = stringResource(id = R.string.num_badge_master),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    value.karmicDebt?.let { debt ->
                        Surface(
                            onClick = { onInspectCodexEntry(debt.id) },
                            shape = RoundedCornerShape(50),
                            color = OrakniumCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = stringResource(id = R.string.num_badge_karmic_debt_fmt, debt.formattedLabel),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSwitchChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) OrakniumGold.copy(alpha = 0.22f) else OrakniumSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) OrakniumGold else OrakniumGold.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) OrakniumGold else OrakniumTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
