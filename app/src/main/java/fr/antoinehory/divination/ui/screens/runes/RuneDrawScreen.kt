package fr.antoinehory.divination.ui.screens.runes

import androidx.compose.foundation.BorderStroke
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
import fr.antoinehory.divination.domain.divination.runes.Rune
import fr.antoinehory.divination.domain.divination.runes.RuneCodexProvider
import fr.antoinehory.divination.domain.divination.runes.RuneSpreadType
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.InteractiveDrawTray
import fr.antoinehory.divination.ui.divination.ReadingDetailAndSynthesisSection
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.SpreadBoardLayout
import fr.antoinehory.divination.ui.divination.SpreadSelectorPanel
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.divination.runes.descriptionRes
import fr.antoinehory.divination.ui.divination.runes.levelRes
import fr.antoinehory.divination.ui.divination.runes.nameRes
import fr.antoinehory.divination.ui.divination.runes.titleRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.RuneDrawViewModel

/**
 * Main screen for Viking Runes (Elder Futhark) spreads, sequential Tap/Shake drawing,
 * board visualization, global synthesis, and recent readings replay.
 */
@Composable
fun RuneDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    runeDrawViewModel: RuneDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by runeDrawViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            runeDrawViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }
    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedRuneId by rememberSaveable { mutableStateOf<String?>(null) }
    var inspectedRuneReversed by rememberSaveable { mutableStateOf(false) }
    var inspectedRuneZoomed by rememberSaveable { mutableStateOf(false) }

    val isDrawingPhase = uiState.phase is RuneDrawPhase.DrawingOneByOne
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, isDrawingPhase) {
        interactionViewModel.setDetectionActive(isDrawingPhase)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<RuneDrawPhase>(RuneDrawPhase.ChoosingSpread) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is RuneDrawPhase.DrawingOneByOne && uiState.phase is RuneDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanDraw by rememberUpdatedState(
        isDrawingPhase && !uiState.isAnimatingReveal
    )
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, runeDrawViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanDraw && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.CARD_DRAW
                    )
                    runeDrawViewModel.drawNextAvailableStone(trigger)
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
        val lore = remember { RuneCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.runes_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedRuneId?.let { runeId ->
        val entry = remember(runeId) { resolveCodexEntry(DivinationSystem.RUNES, runeId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = inspectedRuneReversed,
                initialZoomOpen = inspectedRuneZoomed,
                onDismiss = { inspectedRuneId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is RuneDrawPhase.ChoosingSpread,
        initialReadingId = initialReadingId,
        onResetToRootPhase = runeDrawViewModel::resetToSpreadSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.runes_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is RuneDrawPhase.ChoosingSpread) {
                IconButton(onClick = runeDrawViewModel::resetToSpreadSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.runes_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.RUNES) }) {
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
                RuneDrawPhase.ChoosingSpread -> {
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
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            SpreadSelectorPanel(
                                spreads = RuneSpreadType.entries,
                                selectedSpread = uiState.selectedSpread,
                                allowReversals = uiState.allowReversals,
                                onSelectSpread = runeDrawViewModel::selectSpread,
                                onToggleReversals = runeDrawViewModel::toggleAllowReversals,
                                onStartDraw = runeDrawViewModel::startDraw,
                                titleResolver = { stringResource(id = it.titleRes) },
                                levelResolver = { stringResource(id = it.levelRes) },
                                descriptionResolver = { stringResource(id = it.descriptionRes) },
                                preStartContent = {
                                    GrimoireQuestionInputCard(
                                        questionText = uiState.pendingQuestionText,
                                        onQuestionChange = runeDrawViewModel::updatePendingQuestion
                                    )
                                }
                            )

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentRuneReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = runeDrawViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                RuneDrawPhase.DrawingOneByOne -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            InteractiveDrawTray(
                                spread = uiState.selectedSpread,
                                drawnRunes = uiState.drawnRunes,
                                drawnStoneIndices = uiState.drawnStoneIndices,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onDrawStone = { stoneIndex, trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.CARD_DRAW
                                    )
                                    runeDrawViewModel.drawStone(stoneIndex, trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = runeDrawViewModel::resetToSpreadSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.runes_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is RuneDrawPhase.ReadingComplete -> {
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
                                    text = stringResource(id = uiState.selectedSpread.titleRes),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                SpreadBoardLayout(
                                    spread = uiState.selectedSpread,
                                    drawnRunes = phase.reading.drawnSymbols,
                                    selectedSlotIndex = phase.selectedSlotIndex,
                                    onSelectSlot = runeDrawViewModel::selectSlot
                                )
                                Button(
                                    onClick = runeDrawViewModel::resetToSpreadSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.runes_new_reading_button),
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
                                ReadingDetailAndSynthesisSection(
                                    reading = phase.reading,
                                    selectedSlotIndex = phase.selectedSlotIndex,
                                    onSelectSlot = runeDrawViewModel::selectSlot,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectRune = { rune, isReversed ->
                                        inspectedRuneId = rune.id
                                        inspectedRuneReversed = isReversed
                                        inspectedRuneZoomed = false
                                    },
                                    onZoomRune = { rune, isReversed ->
                                        inspectedRuneId = rune.id
                                        inspectedRuneReversed = isReversed
                                        inspectedRuneZoomed = true
                                    }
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
                                text = stringResource(id = uiState.selectedSpread.titleRes),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            SpreadBoardLayout(
                                spread = uiState.selectedSpread,
                                drawnRunes = phase.reading.drawnSymbols,
                                selectedSlotIndex = phase.selectedSlotIndex,
                                onSelectSlot = runeDrawViewModel::selectSlot
                            )
                            ReadingDetailAndSynthesisSection(
                                reading = phase.reading,
                                selectedSlotIndex = phase.selectedSlotIndex,
                                onSelectSlot = runeDrawViewModel::selectSlot,
                                entropySnapshot = uiState.lastEntropySnapshot,
                                onEntropyBadgeClick = { showEntropyDialog = true },
                                onInspectRune = { rune, isReversed ->
                                    inspectedRuneId = rune.id
                                    inspectedRuneReversed = isReversed
                                    inspectedRuneZoomed = false
                                },
                                onZoomRune = { rune, isReversed ->
                                    inspectedRuneId = rune.id
                                    inspectedRuneReversed = isReversed
                                    inspectedRuneZoomed = true
                                }
                            )
                            ReadingGrimoireCard(
                                entryState = grimoireState,
                                onToggleFavorite = grimoireViewModel::toggleFavorite,
                                onQuestionChange = grimoireViewModel::updateQuestion,
                                onNoteChange = grimoireViewModel::updateNote,
                                onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                            )
                            Button(
                                onClick = runeDrawViewModel::resetToSpreadSelection,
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
                                    text = stringResource(id = R.string.runes_new_reading_button),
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
private fun RecentRuneReadingsSection(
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
                text = stringResource(id = R.string.runes_recent_readings_title),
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
                val spread = RuneSpreadType.fromId(entity.spreadId)
                val items = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val runeNames = items.mapNotNull { item ->
                    val rune = Rune.fromId(item.symbolId) ?: return@mapNotNull null
                    val name = stringResource(id = rune.nameRes)
                    if (item.isReversed) "$name ↓" else name
                }.joinToString(", ")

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
                            text = runeNames,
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
