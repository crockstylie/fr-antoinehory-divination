package fr.antoinehory.divination.ui.screens.charms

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import fr.antoinehory.divination.domain.divination.charms.CharmCodexProvider
import fr.antoinehory.divination.domain.divination.charms.CharmSpreadType
import fr.antoinehory.divination.domain.divination.charms.CharmSymbol
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.SpreadMiniDiagram
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.charms.CharmCastingBoardSection
import fr.antoinehory.divination.ui.divination.charms.CharmCastingDrawTray
import fr.antoinehory.divination.ui.divination.charms.CharmCastingSynthesisAndDetailSection
import fr.antoinehory.divination.ui.divination.charms.descRes
import fr.antoinehory.divination.ui.divination.charms.drawableRes
import fr.antoinehory.divination.ui.divination.charms.levelRes
import fr.antoinehory.divination.ui.divination.charms.nameRes
import fr.antoinehory.divination.ui.divination.charms.titleRes
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.CharmCastingDrawViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Main screen for Charm Casting / Magpie Oracle (Lot D7):
 * - 7 modes (4 interactive spatial mats + 3 sequential bag draws) & Face-Down orientation switch
 * - Interactive velvet pouch cast / draw with Tap & Shake SHA-256 hardware entropy
 * - Mat canvas with directional pointers, overlaps, clusters, zone distribution, synthesis,
 *   Codex inspection, and exact spatial replay of recent readings.
 */
@Composable
fun CharmCastingDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    charmViewModel: CharmCastingDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by charmViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            charmViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }

    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedCharmId by rememberSaveable { mutableStateOf<String?>(null) }
    var inspectedCharmFaceDown by rememberSaveable { mutableStateOf(false) }

    val canDetectShake = uiState.phase is CharmCastingDrawPhase.CastingOrDrawing && !uiState.isAnimatingReveal
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, canDetectShake) {
        interactionViewModel.setDetectionActive(canDetectShake)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<CharmCastingDrawPhase>(CharmCastingDrawPhase.ChoosingSpread) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is CharmCastingDrawPhase.CastingOrDrawing && uiState.phase is CharmCastingDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanCast by rememberUpdatedState(canDetectShake)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, charmViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanCast && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.STONE_CAST
                    )
                    charmViewModel.handleInteractionTrigger(trigger)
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
        val lore = remember { CharmCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.charm_casting_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedCharmId?.let { charmId ->
        val entry = remember(charmId) { resolveCodexEntry(DivinationSystem.CHARM_CASTING, charmId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = inspectedCharmFaceDown,
                onDismiss = { inspectedCharmId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is CharmCastingDrawPhase.ChoosingSpread,
        initialReadingId = initialReadingId,
        onResetToRootPhase = charmViewModel::resetToSpreadSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.charm_casting_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is CharmCastingDrawPhase.ChoosingSpread) {
                IconButton(onClick = charmViewModel::resetToSpreadSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.charm_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.CHARM_CASTING) }) {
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
                CharmCastingDrawPhase.ChoosingSpread -> {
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
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.charm_choose_spread_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            Text(
                                text = stringResource(id = R.string.charm_choose_spread_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextSecondary
                            )

                            CharmSpreadType.entries.forEach { spread ->
                                CharmSpreadOptionCard(
                                    spread = spread,
                                    selected = uiState.selectedSpread == spread,
                                    onClick = { charmViewModel.selectSpread(spread) }
                                )
                            }

                            FaceDownOptionCard(
                                checked = uiState.allowFaceDown,
                                onCheckedChange = charmViewModel::toggleAllowFaceDown
                            )

                            GrimoireQuestionInputCard(
                                questionText = uiState.pendingQuestionText,
                                onQuestionChange = charmViewModel::updatePendingQuestion
                            )

                            Button(
                                onClick = charmViewModel::startConsultation,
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
                                    text = stringResource(id = R.string.charm_start_draw_button),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentCharmReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = charmViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                CharmCastingDrawPhase.CastingOrDrawing -> {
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
                            CharmCastingDrawTray(
                                spread = uiState.selectedSpread,
                                drawnCharms = uiState.drawnCharms,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onCastSpatial = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.STONE_CAST
                                    )
                                    charmViewModel.castSpatial(trigger)
                                },
                                onDrawBagCharm = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.STONE_CAST
                                    )
                                    charmViewModel.drawNextFromBag(trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = charmViewModel::resetToSpreadSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.charm_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is CharmCastingDrawPhase.ReadingComplete -> {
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
                                    .weight(0.46f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.charm_reading_complete_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                CharmCastingBoardSection(
                                    evaluation = evaluation,
                                    selectedCharmId = phase.selectedCharmId,
                                    onSelectCharm = charmViewModel::selectCharm,
                                    onInspectCharm = { charm, faceDown ->
                                        inspectedCharmId = charm.id
                                        inspectedCharmFaceDown = faceDown
                                    },
                                    animateCast = phase.animateCast && initialReadingId <= 0L
                                )
                                Button(
                                    onClick = charmViewModel::resetToSpreadSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.charm_new_reading_button),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.54f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CharmCastingSynthesisAndDetailSection(
                                    evaluation = evaluation,
                                    selectedCharmId = phase.selectedCharmId,
                                    onSelectCharm = charmViewModel::selectCharm,
                                    onInspectCharm = { charm, faceDown ->
                                        inspectedCharmId = charm.id
                                        inspectedCharmFaceDown = faceDown
                                    },
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true }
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
                                text = stringResource(id = R.string.charm_reading_complete_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            CharmCastingBoardSection(
                                evaluation = evaluation,
                                selectedCharmId = phase.selectedCharmId,
                                onSelectCharm = charmViewModel::selectCharm,
                                onInspectCharm = { charm, faceDown ->
                                    inspectedCharmId = charm.id
                                    inspectedCharmFaceDown = faceDown
                                },
                                animateCast = phase.animateCast && initialReadingId <= 0L
                            )
                            CharmCastingSynthesisAndDetailSection(
                                evaluation = evaluation,
                                selectedCharmId = phase.selectedCharmId,
                                onSelectCharm = charmViewModel::selectCharm,
                                onInspectCharm = { charm, faceDown ->
                                    inspectedCharmId = charm.id
                                    inspectedCharmFaceDown = faceDown
                                },
                                entropySnapshot = uiState.lastEntropySnapshot,
                                onEntropyBadgeClick = { showEntropyDialog = true }
                            )
                            ReadingGrimoireCard(
                                entryState = grimoireState,
                                onToggleFavorite = grimoireViewModel::toggleFavorite,
                                onQuestionChange = grimoireViewModel::updateQuestion,
                                onNoteChange = grimoireViewModel::updateNote,
                                onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                            )
                            Button(
                                onClick = charmViewModel::resetToSpreadSelection,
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
                                    text = stringResource(id = R.string.charm_new_reading_button),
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
private fun CharmSpreadOptionCard(
    spread: CharmSpreadType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = if (selected) OrakniumGold else OrakniumCyan.copy(alpha = 0.78f)
    val borderColor = if (selected) OrakniumGold else OrakniumGold.copy(alpha = 0.24f)
    val shape = RoundedCornerShape(18.dp)

    MysticCard(
        modifier = Modifier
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
                layoutType = spread.layoutType,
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
                        text = stringResource(id = spread.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) OrakniumGold else OrakniumTextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) {
                            OrakniumGold.copy(alpha = 0.18f)
                        } else {
                            OrakniumSurfaceElevated
                        },
                        border = BorderStroke(
                            1.dp,
                            (if (selected) OrakniumGold else OrakniumCyan).copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = stringResource(id = spread.levelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OrakniumGold else OrakniumCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = spread.descRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
private fun FaceDownOptionCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.charm_allow_facedown_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.charm_allow_facedown_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OrakniumBackground,
                    checkedTrackColor = OrakniumCyan,
                    uncheckedThumbColor = OrakniumTextSecondary,
                    uncheckedTrackColor = OrakniumSurfaceElevated
                )
            )
        }
    }
}

@Composable
private fun RecentCharmReadingsSection(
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
                text = stringResource(id = R.string.charm_recent_readings_title),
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
                val spread = CharmSpreadType.fromId(entity.spreadId)
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val leadCharms = records
                    .mapNotNull { CharmSymbol.fromId(it.symbolId) }
                    .filterNot { it.isSignifier }
                    .take(3)
                    .ifEmpty { records.take(3).mapNotNull { CharmSymbol.fromId(it.symbolId) } }
                val summaryNames = leadCharms.map { stringResource(id = it.nameRes) }.joinToString(" • ")

                val shape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leadCharms.firstOrNull()?.let { lead ->
                        Image(
                            painter = painterResource(id = lead.drawableRes),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (spread != null) stringResource(id = spread.titleRes) else entity.spreadId,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan
                        )
                        if (summaryNames.isNotBlank()) {
                            Text(
                                text = summaryNames,
                                style = MaterialTheme.typography.bodySmall,
                                color = OrakniumTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
