package fr.antoinehory.divination.ui.screens.yijing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import fr.antoinehory.divination.data.database.entity.DrawnItemsJsonCodec
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.yijing.YiJingCastSpeed
import fr.antoinehory.divination.domain.divination.yijing.YiJingCodexProvider
import fr.antoinehory.divination.domain.divination.yijing.YiJingHexagram
import fr.antoinehory.divination.domain.divination.yijing.YiJingLineSymbol
import fr.antoinehory.divination.domain.divination.yijing.YiJingMethod
import fr.antoinehory.divination.domain.divination.yijing.YiJingSpreadType
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.divination.yijing.YiJingDrawTray
import fr.antoinehory.divination.ui.divination.yijing.YiJingHexagramsComparisonBoard
import fr.antoinehory.divination.ui.divination.yijing.YiJingSynthesisAndDetailSection
import fr.antoinehory.divination.ui.divination.yijing.descRes
import fr.antoinehory.divination.ui.divination.yijing.levelRes
import fr.antoinehory.divination.ui.divination.yijing.nameRes
import fr.antoinehory.divination.ui.divination.yijing.titleRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.YiJingDrawViewModel

/**
 * Main screen for the Yi Jing (Book of Changes) module:
 * - Method selection (Three Coins vs 49 Yarrow Stalks) & Cadence (Step-by-Step vs Lightning)
 * - Live bottom-to-top 6-line casting tray with Tap/Shake SHA-256 hardware entropy
 * - Present vs Perspective hexagrams, Hidden Figures (Nuclear & Opposite), 3-block synthesis,
 *   Codex inspection, and recent readings replay.
 */
@Composable
fun YiJingDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    yiJingDrawViewModel: YiJingDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by yiJingDrawViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            yiJingDrawViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }

    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedHexagramId by rememberSaveable { mutableStateOf<String?>(null) }

    val isManualCasting = uiState.phase is YiJingDrawPhase.CastingLines &&
        !uiState.isAutoCasting &&
        !uiState.isTransitioning
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, isManualCasting) {
        interactionViewModel.setDetectionActive(isManualCasting)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<YiJingDrawPhase>(YiJingDrawPhase.ChoosingMethod) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is YiJingDrawPhase.CastingLines && uiState.phase is YiJingDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanCast by rememberUpdatedState(isManualCasting)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, yiJingDrawViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanCast && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.STONE_CAST
                    )
                    yiJingDrawViewModel.castNextLine(trigger)
                }
            }
        }
    }

    if (showEntropyDialog) {
        uiState.lastEntropySnapshot?.let { snapshot ->
            EntropyTraceDialog(
                snapshot = snapshot,
                onDismiss = { showEntropyDialog = false }
            )
        }
    }

    if (showLoreSheet) {
        val lore = remember { YiJingCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.yijing_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedHexagramId?.let { hexId ->
        val entry = remember(hexId) { resolveCodexEntry(DivinationSystem.YIJING, hexId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                onDismiss = { inspectedHexagramId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is YiJingDrawPhase.ChoosingMethod,
        initialReadingId = initialReadingId,
        onResetToRootPhase = yiJingDrawViewModel::resetToMethodSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.yijing_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is YiJingDrawPhase.ChoosingMethod) {
                IconButton(onClick = yiJingDrawViewModel::resetToMethodSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.yijing_new_reading_button),
                        tint = OrakniumGold
                    )
                }
            }
            IconButton(onClick = onNavigateToCodex) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = stringResource(id = R.string.codex_open_desc),
                    tint = OrakniumGold
                )
            }
            IconButton(onClick = { showLoreSheet = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = stringResource(id = R.string.codex_lore_sheet_desc),
                    tint = OrakniumGold
                )
            }
            IconButton(onClick = { onNavigateToStats(GameType.YIJING) }) {
                Icon(
                    imageVector = Icons.Outlined.Insights,
                    contentDescription = stringResource(id = R.string.game_stats_icon_description),
                    tint = OrakniumGold
                )
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            val isWideScreen = maxWidth >= 600.dp

            when (val phase = uiState.phase) {
                YiJingDrawPhase.ChoosingMethod -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 580.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.yijing_choose_method_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            Text(
                                text = stringResource(id = R.string.yijing_choose_method_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextSecondary
                            )

                            YiJingMethod.entries.forEach { method ->
                                YiJingMethodOptionCard(
                                    method = method,
                                    selected = uiState.selectedMethod == method,
                                    onClick = { yiJingDrawViewModel.selectMethod(method) }
                                )
                            }

                            YiJingSpeedSelectorCard(
                                selectedSpeed = uiState.selectedSpeed,
                                onSelectSpeed = yiJingDrawViewModel::selectSpeed
                            )

                            GrimoireQuestionInputCard(
                                questionText = uiState.pendingQuestionText,
                                onQuestionChange = yiJingDrawViewModel::updatePendingQuestion
                            )

                            Button(
                                onClick = { yiJingDrawViewModel.startConsultation() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OrakniumGold,
                                    contentColor = OrakniumBackground
                                )
                            ) {
                                Text(
                                    text = stringResource(id = R.string.yijing_start_draw_button),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentYiJingReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = yiJingDrawViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                YiJingDrawPhase.CastingLines -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            YiJingDrawTray(
                                method = uiState.selectedMethod,
                                castOutcomes = uiState.castOutcomes,
                                isAutoCasting = uiState.isAutoCasting,
                                isTransitioning = uiState.isTransitioning,
                                isShakeModeActive = isShakeModeActive,
                                onCastNextLine = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.STONE_CAST
                                    )
                                    yiJingDrawViewModel.castNextLine(trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = yiJingDrawViewModel::resetToMethodSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.yijing_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is YiJingDrawPhase.ReadingComplete -> {
                    val evaluation = phase.evaluation
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.45f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.yijing_reading_complete_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                YiJingHexagramsComparisonBoard(
                                    evaluation = evaluation,
                                    onInspectHexagram = { inspectedHexagramId = it.id }
                                )
                                Button(
                                    onClick = yiJingDrawViewModel::resetToMethodSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.yijing_new_reading_button),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.55f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                YiJingSynthesisAndDetailSection(
                                    evaluation = evaluation,
                                    selectedLineNumber = phase.selectedLineNumber,
                                    onSelectLine = yiJingDrawViewModel::selectLine,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectHexagram = { inspectedHexagramId = it.id }
                                )
                                ReadingGrimoireCard(
                                    entryState = grimoireState,
                                    onToggleFavorite = grimoireViewModel::toggleFavorite,
                                    onQuestionChange = grimoireViewModel::updateQuestion,
                                    onNoteChange = grimoireViewModel::updateNote,
                                    onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.yijing_reading_complete_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            YiJingHexagramsComparisonBoard(
                                evaluation = evaluation,
                                onInspectHexagram = { inspectedHexagramId = it.id }
                            )
                            YiJingSynthesisAndDetailSection(
                                evaluation = evaluation,
                                selectedLineNumber = phase.selectedLineNumber,
                                onSelectLine = yiJingDrawViewModel::selectLine,
                                entropySnapshot = uiState.lastEntropySnapshot,
                                onEntropyBadgeClick = { showEntropyDialog = true },
                                onInspectHexagram = { inspectedHexagramId = it.id }
                            )
                            ReadingGrimoireCard(
                                entryState = grimoireState,
                                onToggleFavorite = grimoireViewModel::toggleFavorite,
                                onQuestionChange = grimoireViewModel::updateQuestion,
                                onNoteChange = grimoireViewModel::updateNote,
                                onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                            )
                            Button(
                                onClick = yiJingDrawViewModel::resetToMethodSelection,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OrakniumGold,
                                    contentColor = OrakniumBackground
                                )
                            ) {
                                Text(
                                    text = stringResource(id = R.string.yijing_new_reading_button),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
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
private fun YiJingMethodOptionCard(
    method: YiJingMethod,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = if (selected) OrakniumGold else OrakniumTextSecondary
    val borderColor = if (selected) OrakniumGold else OrakniumGold.copy(alpha = 0.25f)
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        borderColor = borderColor,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (method == YiJingMethod.THREE_COINS) {
                Image(
                    painter = painterResource(id = R.drawable.ic_yijing_coin_yang),
                    contentDescription = null,
                    modifier = Modifier.size(38.dp)
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_yijing_stalks),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(38.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = method.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) OrakniumGold else OrakniumTextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OrakniumSurfaceElevated,
                    border = BorderStroke(1.dp, OrakniumCyan.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = stringResource(id = method.levelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = OrakniumCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = method.descRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
private fun YiJingSpeedSelectorCard(
    selectedSpeed: YiJingCastSpeed,
    onSelectSpeed: (YiJingCastSpeed) -> Unit
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.yijing_speed_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YiJingCastSpeed.entries.forEach { speed ->
                val isSelected = speed == selectedSpeed
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectSpeed(speed) },
                    modifier = Modifier.weight(1f),
                    label = {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = stringResource(id = speed.titleRes),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(id = speed.descRes),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrakniumCyan.copy(alpha = 0.2f),
                        selectedLabelColor = OrakniumCyan,
                        containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                        labelColor = OrakniumTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = OrakniumCyan.copy(alpha = 0.25f),
                        selectedBorderColor = OrakniumCyan
                    )
                )
            }
        }
    }
}

@Composable
private fun RecentYiJingReadingsSection(
    readings: List<DivinationReadingEntity>,
    onOpenReading: (DivinationReadingEntity) -> Unit,
    onViewAllInJournal: (() -> Unit)? = null
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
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
                text = stringResource(id = R.string.yijing_recent_readings_title),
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
                val spread = YiJingSpreadType.fromId(entity.spreadId)
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val lineValues = records.mapNotNull { YiJingLineSymbol.fromId(it.symbolId)?.value }
                val summaryTitle = if (lineValues.size == 6) {
                    val initHex = YiJingHexagram.fromSixLines(lineValues.map { it.isYang })
                    val mutHex = if (lineValues.any { it.isMutant }) {
                        YiJingHexagram.fromSixLines(lineValues.map { it.transformedIsYang })
                    } else {
                        null
                    }
                    if (mutHex != null && mutHex.number != initHex.number) {
                        "#${initHex.number} ${stringResource(id = initHex.nameRes)} → #${mutHex.number} ${stringResource(id = mutHex.nameRes)}"
                    } else {
                        "#${initHex.number} ${stringResource(id = initHex.nameRes)}"
                    }
                } else {
                    entity.spreadId
                }

                val shape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (spread != null) stringResource(id = spread.titleRes) else entity.spreadId,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan
                        )
                        Text(
                            text = summaryTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OrakniumTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
