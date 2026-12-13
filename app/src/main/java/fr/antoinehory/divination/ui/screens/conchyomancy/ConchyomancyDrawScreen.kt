package fr.antoinehory.divination.ui.screens.conchyomancy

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
import androidx.compose.runtime.DisposableEffect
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
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancyCodexProvider
import fr.antoinehory.divination.domain.divination.conchyomancy.ConchyomancySpreadType
import fr.antoinehory.divination.domain.divination.conchyomancy.ObiFigure
import fr.antoinehory.divination.domain.divination.conchyomancy.OduSign
import fr.antoinehory.divination.domain.divination.conchyomancy.ShellSymbol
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
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.divination.conchyomancy.ConchyomancyBoardSection
import fr.antoinehory.divination.ui.divination.conchyomancy.ConchyomancyDrawTray
import fr.antoinehory.divination.ui.divination.conchyomancy.ConchyomancySynthesisAndDetailSection
import fr.antoinehory.divination.ui.divination.conchyomancy.ObiPatternCanvas
import fr.antoinehory.divination.ui.divination.conchyomancy.OduPatternCanvas
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyDescRes
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyLevelRes
import fr.antoinehory.divination.ui.divination.conchyomancy.conchyTitleRes
import fr.antoinehory.divination.ui.divination.conchyomancy.obiNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.oduNameRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellDrawableRes
import fr.antoinehory.divination.ui.divination.conchyomancy.shellNameRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumCyan
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumSurfaceElevated
import fr.antoinehory.divination.ui.theme.OrakniumTextPrimary
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.ConchyomancyDrawViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Main screen for Conchyomancy (Lot D9 — Cowries & Sea Shells):
 * - 4 consultation methods: Obi (4 cowries + 2nd confirmation throw), Cross (8 cowries),
 *   Merindinlogun (16 cowries on woven *Ate* mat, Simple or Double 256-path mode), Intuitive Shells (3 shells)
 * - Tap & Shake SHA-256 hardware entropy
 * - Interactive *Ate* mat, Iré/Osogbo clusters, Codex links, and exact spatial replay of recent readings.
 */
@Composable
fun ConchyomancyDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    conchyViewModel: ConchyomancyDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by conchyViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            conchyViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }

    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedEntryId by rememberSaveable { mutableStateOf<String?>(null) }

    val canDetectShake = !uiState.isAnimatingReveal && (
        uiState.phase is ConchyomancyDrawPhase.CastingOrDrawing ||
            (uiState.phase as? ConchyomancyDrawPhase.ReadingComplete)?.evaluation?.obiNeedsConfirmation == true
        )
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    DisposableEffect(conchyViewModel) {
        onDispose {
            conchyViewModel.commitPendingObiIfNeeded()
        }
    }

    LifecycleResumeEffect(interactionViewModel, canDetectShake) {
        interactionViewModel.setDetectionActive(canDetectShake)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<ConchyomancyDrawPhase>(ConchyomancyDrawPhase.ChoosingSpread) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is ConchyomancyDrawPhase.CastingOrDrawing && uiState.phase is ConchyomancyDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanCast by rememberUpdatedState(canDetectShake)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, conchyViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanCast && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.STONE_CAST
                    )
                    conchyViewModel.handleInteractionTrigger(trigger)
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
        val lore = remember { ConchyomancyCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.conchy_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedEntryId?.let { entryId ->
        val entry = remember(entryId) { resolveCodexEntry(DivinationSystem.CONCHYOMANCY, entryId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = false,
                onDismiss = { inspectedEntryId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is ConchyomancyDrawPhase.ChoosingSpread,
        initialReadingId = initialReadingId,
        onResetToRootPhase = conchyViewModel::resetToSpreadSelection,
        onNavigateBack = {
            conchyViewModel.commitPendingObiIfNeeded()
            onNavigateBack()
        }
    )

    AppScaffold(
        title = stringResource(id = R.string.conchy_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is ConchyomancyDrawPhase.ChoosingSpread) {
                IconButton(onClick = conchyViewModel::resetToSpreadSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.conchy_new_reading_button),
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
            IconButton(
                onClick = {
                    conchyViewModel.commitPendingObiIfNeeded()
                    onNavigateToStats(GameType.CONCHYOMANCY)
                }
            ) {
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
                ConchyomancyDrawPhase.ChoosingSpread -> {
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
                                text = stringResource(id = R.string.conchy_choose_spread_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            Text(
                                text = stringResource(id = R.string.conchy_choose_spread_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextSecondary
                            )

                            ConchyomancySpreadType.entries.forEach { spread ->
                                ConchySpreadOptionCard(
                                    spread = spread,
                                    selected = uiState.selectedSpread == spread,
                                    onClick = { conchyViewModel.selectSpread(spread) }
                                )
                            }

                            if (uiState.selectedSpread == ConchyomancySpreadType.CONCHY_ODU_SIXTEEN) {
                                DoubleOduOptionCard(
                                    checked = uiState.doubleOduMode,
                                    onCheckedChange = conchyViewModel::toggleDoubleOduMode
                                )
                            }

                            GrimoireQuestionInputCard(
                                questionText = uiState.pendingQuestionText,
                                onQuestionChange = conchyViewModel::updatePendingQuestion
                            )

                            Button(
                                onClick = conchyViewModel::startConsultation,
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
                                    text = stringResource(id = R.string.conchy_start_draw_button),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentConchyReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = conchyViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                ConchyomancyDrawPhase.CastingOrDrawing -> {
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
                            ConchyomancyDrawTray(
                                spread = uiState.selectedSpread,
                                awaitingSecondOdu = uiState.awaitingSecondOdu,
                                firstOduPreview = uiState.firstOduPreview,
                                availableShells = uiState.availableShells,
                                drawnShells = uiState.drawnShells,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onCastCowries = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.STONE_CAST
                                    )
                                    conchyViewModel.castCowries(trigger)
                                },
                                onPickShell = { shell, trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.CARD_DRAW
                                    )
                                    conchyViewModel.pickSpecificShell(shell, trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = conchyViewModel::resetToSpreadSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.conchy_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is ConchyomancyDrawPhase.ReadingComplete -> {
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
                                    text = stringResource(id = R.string.conchy_reading_complete_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                ConchyomancyBoardSection(
                                    evaluation = evaluation,
                                    selectedCowrieSlotIndex = phase.selectedCowrieSlotIndex,
                                    selectedShellId = phase.selectedShellId,
                                    viewingSecondaryMat = phase.viewingSecondaryMat,
                                    isAnimatingReveal = uiState.isAnimatingReveal,
                                    isShakeModeActive = isShakeModeActive,
                                    onSelectCowrieSlot = conchyViewModel::selectCowrieSlot,
                                    onSelectShell = conchyViewModel::selectShell,
                                    onToggleViewingSecondaryMat = conchyViewModel::toggleViewingSecondaryMat,
                                    onTriggerObiConfirmation = conchyViewModel::castObiConfirmation,
                                    onInspectCodexEntry = { inspectedEntryId = it },
                                    animateCast = phase.animateCast && initialReadingId <= 0L
                                )
                                Button(
                                    onClick = conchyViewModel::resetToSpreadSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.conchy_new_reading_button),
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
                                ConchyomancySynthesisAndDetailSection(
                                    evaluation = evaluation,
                                    onInspectCodexEntry = { inspectedEntryId = it },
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
                                text = stringResource(id = R.string.conchy_reading_complete_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            ConchyomancyBoardSection(
                                evaluation = evaluation,
                                selectedCowrieSlotIndex = phase.selectedCowrieSlotIndex,
                                selectedShellId = phase.selectedShellId,
                                viewingSecondaryMat = phase.viewingSecondaryMat,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onSelectCowrieSlot = conchyViewModel::selectCowrieSlot,
                                onSelectShell = conchyViewModel::selectShell,
                                onToggleViewingSecondaryMat = conchyViewModel::toggleViewingSecondaryMat,
                                onTriggerObiConfirmation = conchyViewModel::castObiConfirmation,
                                onInspectCodexEntry = { inspectedEntryId = it },
                                animateCast = phase.animateCast && initialReadingId <= 0L
                            )
                            ConchyomancySynthesisAndDetailSection(
                                evaluation = evaluation,
                                onInspectCodexEntry = { inspectedEntryId = it },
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
                                onClick = conchyViewModel::resetToSpreadSelection,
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
                                    text = stringResource(id = R.string.conchy_new_reading_button),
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
private fun ConchySpreadOptionCard(
    spread: ConchyomancySpreadType,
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
                        text = stringResource(id = spread.conchyTitleRes),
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
                            text = stringResource(id = spread.conchyLevelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OrakniumGold else OrakniumCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = spread.conchyDescRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DoubleOduOptionCard(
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
                    text = stringResource(id = R.string.conchy_double_odu_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.conchy_double_odu_subtitle),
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
private fun RecentConchyReadingsSection(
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
                text = stringResource(id = R.string.conchy_recent_readings_title),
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
                val spread = ConchyomancySpreadType.fromId(entity.spreadId)
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val shape = RoundedCornerShape(12.dp)

                val summaryText = when (spread) {
                    ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                        val open = records.take(4).count { !it.isReversed }
                        val fig = ObiFigure.fromOpenCount(open)
                        stringResource(id = fig.obiNameRes)
                    }
                    ConchyomancySpreadType.CONCHY_CROSS_EIGHT -> {
                        val open = records.count { !it.isReversed }
                        stringResource(id = R.string.conchy_cowrie_count_fmt, open, (records.size - open).coerceAtLeast(0))
                    }
                    ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                        val open = records.take(16).count { !it.isReversed }
                        val odu = OduSign.fromOpenCount(open)
                        "${stringResource(id = odu.oduNameRes)} (${odu.openCount}/16)"
                    }
                    ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                        records.mapNotNull { ShellSymbol.fromId(it.symbolId) }
                            .map { stringResource(id = it.shellNameRes) }
                            .joinToString(" • ")
                    }
                    null -> entity.dominantGroup
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (spread) {
                        ConchyomancySpreadType.CONCHY_OBI_FOUR -> {
                            val open = records.take(4).count { !it.isReversed }
                            ObiPatternCanvas(
                                figure = ObiFigure.fromOpenCount(open),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        ConchyomancySpreadType.CONCHY_ODU_SIXTEEN -> {
                            val open = records.take(16).count { !it.isReversed }
                            OduPatternCanvas(
                                odu = OduSign.fromOpenCount(open),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        ConchyomancySpreadType.CONCHY_SHELL_PICK -> {
                            records.firstOrNull()?.let { first ->
                                ShellSymbol.fromId(first.symbolId)?.let { shell ->
                                    Image(
                                        painter = painterResource(id = shell.shellDrawableRes),
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                            }
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = R.drawable.ic_cowrie_open),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (spread != null) stringResource(id = spread.conchyTitleRes) else entity.spreadId,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan
                        )
                        if (summaryText.isNotBlank()) {
                            Text(
                                text = summaryText,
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
