package fr.antoinehory.divination.ui.screens.tarot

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import fr.antoinehory.divination.domain.divination.tarot.TarotCard
import fr.antoinehory.divination.domain.divination.tarot.TarotCodexProvider
import fr.antoinehory.divination.domain.divination.tarot.TarotDeckMode
import fr.antoinehory.divination.domain.divination.tarot.TarotSpreadType
import fr.antoinehory.divination.domain.divination.tarot.TarotThreeLineVariant
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.MysticCard
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.SpreadSelectorPanel
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.divination.tarot.TarotDrawTray
import fr.antoinehory.divination.ui.divination.tarot.TarotSpreadBoardLayout
import fr.antoinehory.divination.ui.divination.tarot.TarotSynthesisAndDetailSection
import fr.antoinehory.divination.ui.divination.tarot.descriptionRes
import fr.antoinehory.divination.ui.divination.tarot.levelRes
import fr.antoinehory.divination.ui.divination.tarot.localizedName
import fr.antoinehory.divination.ui.divination.tarot.titleRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.TarotDrawViewModel

/**
 * Main screen for Tarot de Marseille (78 cards), spread & deck scope selection,
 * sequential Tap/Shake card drawing, interactive spread boards, global synthesis,
 * and recent readings replay.
 */
@Composable
fun TarotDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    tarotDrawViewModel: TarotDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by tarotDrawViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            tarotDrawViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }
    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var inspectedCardReversed by rememberSaveable { mutableStateOf(false) }
    var inspectedCardZoomed by rememberSaveable { mutableStateOf(false) }

    val isDrawingPhase = uiState.phase is TarotDrawPhase.DrawingOneByOne
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, isDrawingPhase) {
        interactionViewModel.setDetectionActive(isDrawingPhase)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<TarotDrawPhase>(TarotDrawPhase.ChoosingSpread) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is TarotDrawPhase.DrawingOneByOne && uiState.phase is TarotDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanDraw by rememberUpdatedState(
        isDrawingPhase && !uiState.isAnimatingReveal
    )
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, tarotDrawViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanDraw && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.CARD_DRAW
                    )
                    tarotDrawViewModel.drawNextAvailableCard(trigger)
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
        val lore = remember { TarotCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.tarot_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedCardId?.let { cardId ->
        val entry = remember(cardId) { resolveCodexEntry(DivinationSystem.TAROT, cardId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = inspectedCardReversed,
                initialZoomOpen = inspectedCardZoomed,
                onDismiss = { inspectedCardId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is TarotDrawPhase.ChoosingSpread,
        initialReadingId = initialReadingId,
        onResetToRootPhase = tarotDrawViewModel::resetToSpreadSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.tarot_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is TarotDrawPhase.ChoosingSpread) {
                IconButton(onClick = tarotDrawViewModel::resetToSpreadSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.tarot_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.TAROT) }) {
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
                TarotDrawPhase.ChoosingSpread -> {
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
                                spreads = TarotSpreadType.entries,
                                selectedSpread = uiState.selectedSpread,
                                allowReversals = uiState.allowReversals,
                                onSelectSpread = tarotDrawViewModel::selectSpread,
                                onToggleReversals = tarotDrawViewModel::toggleAllowReversals,
                                onStartDraw = tarotDrawViewModel::startDraw,
                                titleResolver = { stringResource(id = it.titleRes) },
                                levelResolver = { stringResource(id = it.levelRes) },
                                descriptionResolver = { stringResource(id = it.descriptionRes) },
                                chooseTitleRes = R.string.tarot_choose_spread_title,
                                chooseSubtitleRes = R.string.tarot_choose_spread_subtitle,
                                allowReversalsTitleRes = R.string.tarot_allow_reversals_title,
                                allowReversalsSubtitleRes = R.string.tarot_allow_reversals_subtitle,
                                startDrawButtonRes = R.string.tarot_start_draw_button,
                                extraOptionsContent = {
                                    TarotDeckScopeCard(
                                        selectedMode = uiState.deckMode,
                                        onSelectMode = tarotDrawViewModel::selectDeckMode
                                    )
                                    if (uiState.selectedSpread == TarotSpreadType.THREE_LINE) {
                                        TarotThreeLineVariantCard(
                                            selectedVariant = uiState.threeLineVariant,
                                            onSelectVariant = tarotDrawViewModel::selectThreeLineVariant
                                        )
                                    }
                                },
                                preStartContent = {
                                    GrimoireQuestionInputCard(
                                        questionText = uiState.pendingQuestionText,
                                        onQuestionChange = tarotDrawViewModel::updatePendingQuestion
                                    )
                                }
                            )

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentTarotReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = tarotDrawViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                TarotDrawPhase.DrawingOneByOne -> {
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
                            TarotDrawTray(
                                spread = uiState.selectedSpread,
                                deckMode = uiState.deckMode,
                                threeLineVariant = uiState.threeLineVariant,
                                drawnCards = uiState.drawnCards,
                                drawnDeckIndices = uiState.drawnDeckIndices,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onDrawCard = { index, trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.CARD_DRAW
                                    )
                                    tarotDrawViewModel.drawCard(index, trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = tarotDrawViewModel::resetToSpreadSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.tarot_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is TarotDrawPhase.ReadingComplete -> {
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
                                    text = stringResource(id = uiState.selectedSpread.titleRes),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                TarotSpreadBoardLayout(
                                    spread = uiState.selectedSpread,
                                    drawnCards = evaluation.reading.drawnSymbols,
                                    selectedSlotIndex = phase.selectedSlotIndex,
                                    onSelectSlot = tarotDrawViewModel::selectSlot,
                                    isCalculatedCrossSynthesis = evaluation.details.isCalculatedCrossSynthesis,
                                    onZoomSlot = { slotIdx ->
                                        evaluation.reading.drawnSymbols
                                            .firstOrNull { it.slot.index == slotIdx }
                                            ?.let { drawn ->
                                                inspectedCardId = drawn.symbol.id
                                                inspectedCardReversed = drawn.isReversed
                                                inspectedCardZoomed = true
                                            }
                                    }
                                )
                                Button(
                                    onClick = tarotDrawViewModel::resetToSpreadSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.tarot_new_reading_button),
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
                                TarotSynthesisAndDetailSection(
                                    evaluation = evaluation,
                                    selectedSlotIndex = phase.selectedSlotIndex,
                                    onSelectSlot = tarotDrawViewModel::selectSlot,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCard = { card, isReversed ->
                                        inspectedCardId = card.id
                                        inspectedCardReversed = isReversed
                                        inspectedCardZoomed = false
                                    },
                                    onZoomCard = { card, isReversed ->
                                        inspectedCardId = card.id
                                        inspectedCardReversed = isReversed
                                        inspectedCardZoomed = true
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
                            TarotSpreadBoardLayout(
                                spread = uiState.selectedSpread,
                                drawnCards = evaluation.reading.drawnSymbols,
                                selectedSlotIndex = phase.selectedSlotIndex,
                                onSelectSlot = tarotDrawViewModel::selectSlot,
                                isCalculatedCrossSynthesis = evaluation.details.isCalculatedCrossSynthesis,
                                onZoomSlot = { slotIdx ->
                                    evaluation.reading.drawnSymbols
                                        .firstOrNull { it.slot.index == slotIdx }
                                        ?.let { drawn ->
                                            inspectedCardId = drawn.symbol.id
                                            inspectedCardReversed = drawn.isReversed
                                            inspectedCardZoomed = true
                                        }
                                }
                            )
                            TarotSynthesisAndDetailSection(
                                evaluation = evaluation,
                                selectedSlotIndex = phase.selectedSlotIndex,
                                onSelectSlot = tarotDrawViewModel::selectSlot,
                                entropySnapshot = uiState.lastEntropySnapshot,
                                onEntropyBadgeClick = { showEntropyDialog = true },
                                onInspectCard = { card, isReversed ->
                                    inspectedCardId = card.id
                                    inspectedCardReversed = isReversed
                                    inspectedCardZoomed = false
                                },
                                onZoomCard = { card, isReversed ->
                                    inspectedCardId = card.id
                                    inspectedCardReversed = isReversed
                                    inspectedCardZoomed = true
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
                                onClick = tarotDrawViewModel::resetToSpreadSelection,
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
                                    text = stringResource(id = R.string.tarot_new_reading_button),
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
private fun TarotDeckScopeCard(
    selectedMode: TarotDeckMode,
    onSelectMode: (TarotDeckMode) -> Unit
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = OrakniumGold.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.tarot_deck_mode_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumGold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(
                    TarotDeckMode.MAJOR_22,
                    R.string.tarot_deck_mode_major_22,
                    R.string.tarot_deck_mode_major_22_desc
                ),
                Triple(
                    TarotDeckMode.FULL_78,
                    R.string.tarot_deck_mode_full_78,
                    R.string.tarot_deck_mode_full_78_desc
                )
            ).forEach { (mode, labelRes, descRes) ->
                val isSelected = mode == selectedMode
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectMode(mode) },
                    modifier = Modifier.weight(1f),
                    label = {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = stringResource(id = labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(id = descRes),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrakniumGold.copy(alpha = 0.2f),
                        selectedLabelColor = OrakniumGold,
                        containerColor = OrakniumSurfaceElevated.copy(alpha = 0.7f),
                        labelColor = OrakniumTextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = OrakniumGold.copy(alpha = 0.25f),
                        selectedBorderColor = OrakniumGold
                    )
                )
            }
        }
    }
}

@Composable
private fun TarotThreeLineVariantCard(
    selectedVariant: TarotThreeLineVariant,
    onSelectVariant: (TarotThreeLineVariant) -> Unit
) {
    MysticCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = OrakniumCyan.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = stringResource(id = R.string.tarot_three_variant_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OrakniumCyan
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                TarotThreeLineVariant.CHRONOLOGICAL to R.string.tarot_three_variant_chrono,
                TarotThreeLineVariant.ANALYTICAL to R.string.tarot_three_variant_analytical
            ).forEach { (variant, labelRes) ->
                val isSelected = variant == selectedVariant
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectVariant(variant) },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            text = stringResource(id = labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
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
private fun RecentTarotReadingsSection(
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
                text = stringResource(id = R.string.tarot_recent_readings_title),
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
                val spread = TarotSpreadType.fromId(entity.spreadId)
                val items = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val cardNames = items.mapNotNull { item ->
                    val card = TarotCard.fromId(item.symbolId) ?: return@mapNotNull null
                    val name = card.localizedName()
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
                            text = cardNames,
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
