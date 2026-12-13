package fr.antoinehory.divination.ui.screens.astragalomancy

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
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalFace
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalSpreadType
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalTables
import fr.antoinehory.divination.domain.divination.astragalomancy.AstragalomancyCodexProvider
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
import fr.antoinehory.divination.ui.divination.astragalomancy.AstragalomancyBoardSection
import fr.antoinehory.divination.ui.divination.astragalomancy.AstragalomancyDrawTray
import fr.antoinehory.divination.ui.divination.astragalomancy.AstragalomancySynthesisAndDetailSection
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalDescRes
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalLevelRes
import fr.antoinehory.divination.ui.divination.astragalomancy.astragalTitleRes
import fr.antoinehory.divination.ui.divination.astragalomancy.drawableRes
import fr.antoinehory.divination.ui.divination.astragalomancy.resBundle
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
import fr.antoinehory.divination.viewmodels.AstragalomancyDrawViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Main screen for Astragalomancy (Lot D4 — Antique Knucklebones):
 * - 3 sanctuary spreads: Oracle of Boura (4 bones, 35 throws), Asia Minor Pillars (5 bones, 56 oracles),
 *   Greek Acrostic (4 bones -> 24 Greek letters Alpha-Omega)
 * - Authentic 10/40/40/10% vs uniform 25% physics toggle
 * - Tap & Shake SHA-256 hardware entropy, interactive marble table, Codex deep-links, and exact replay.
 */
@Composable
fun AstragalomancyDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    astragalViewModel: AstragalomancyDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by astragalViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            astragalViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }

    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedEntryId by rememberSaveable { mutableStateOf<String?>(null) }

    val canDetectShake = !uiState.isAnimatingReveal && uiState.phase is AstragalomancyDrawPhase.Casting
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, canDetectShake) {
        interactionViewModel.setDetectionActive(canDetectShake)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<AstragalomancyDrawPhase>(AstragalomancyDrawPhase.ChoosingSpread) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is AstragalomancyDrawPhase.Casting && uiState.phase is AstragalomancyDrawPhase.ReadingComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCanCast by rememberUpdatedState(canDetectShake)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, astragalViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanCast && trigger.triggeredByShake) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.DICE_IMPACT
                    )
                    astragalViewModel.castAstragals(trigger)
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
        val lore = remember { AstragalomancyCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.astragal_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedEntryId?.let { entryId ->
        val entry = remember(entryId) { resolveCodexEntry(DivinationSystem.ASTRAGALOMANCY, entryId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = false,
                onDismiss = { inspectedEntryId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is AstragalomancyDrawPhase.ChoosingSpread,
        initialReadingId = initialReadingId,
        onResetToRootPhase = astragalViewModel::resetToSpreadSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.astragal_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            if (uiState.phase !is AstragalomancyDrawPhase.ChoosingSpread) {
                IconButton(onClick = astragalViewModel::resetToSpreadSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.astragal_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.ASTRAGALOMANCY) }) {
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
                AstragalomancyDrawPhase.ChoosingSpread -> {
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
                                text = stringResource(id = R.string.astragal_choose_spread_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            Text(
                                text = stringResource(id = R.string.astragal_choose_spread_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrakniumTextSecondary
                            )

                            AstragalSpreadType.entries.forEach { spread ->
                                AstragalSpreadOptionCard(
                                    spread = spread,
                                    selected = uiState.selectedSpread == spread,
                                    onClick = { astragalViewModel.selectSpread(spread) }
                                )
                            }

                            RealisticPhysicsOptionCard(
                                checked = uiState.realisticPhysics,
                                onCheckedChange = astragalViewModel::toggleRealisticPhysics
                            )

                            GrimoireQuestionInputCard(
                                questionText = uiState.pendingQuestionText,
                                onQuestionChange = astragalViewModel::updatePendingQuestion
                            )

                            Button(
                                onClick = astragalViewModel::startConsultation,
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
                                    text = stringResource(id = R.string.astragal_start_cast_button),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (uiState.recentReadings.isNotEmpty()) {
                                RecentAstragalReadingsSection(
                                    readings = uiState.recentReadings,
                                    onOpenReading = astragalViewModel::openRecentReading,
                                    onViewAllInJournal = onNavigateToJournal
                                )
                            }
                        }
                    }
                }

                AstragalomancyDrawPhase.Casting -> {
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
                            AstragalomancyDrawTray(
                                spread = uiState.selectedSpread,
                                realisticPhysics = uiState.realisticPhysics,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onCastAstragals = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.DICE_IMPACT
                                    )
                                    astragalViewModel.castAstragals(trigger)
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = astragalViewModel::resetToSpreadSelection,
                                border = BorderStroke(1.dp, OrakniumGold.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.astragal_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is AstragalomancyDrawPhase.ReadingComplete -> {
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
                                    text = stringResource(id = R.string.astragal_reading_complete_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OrakniumGold
                                )
                                AstragalomancyBoardSection(
                                    evaluation = evaluation,
                                    selectedBoneSlotIndex = phase.selectedBoneSlotIndex,
                                    animateCast = phase.animateCast && initialReadingId <= 0L,
                                    onSelectBoneSlot = astragalViewModel::selectBoneSlot,
                                    onInspectCodexEntry = { inspectedEntryId = it }
                                )
                                Button(
                                    onClick = astragalViewModel::resetToSpreadSelection,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrakniumGold,
                                        contentColor = OrakniumBackground
                                    )
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.astragal_new_reading_button),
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
                                AstragalomancySynthesisAndDetailSection(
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
                                text = stringResource(id = R.string.astragal_reading_complete_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrakniumGold
                            )
                            AstragalomancyBoardSection(
                                evaluation = evaluation,
                                selectedBoneSlotIndex = phase.selectedBoneSlotIndex,
                                animateCast = phase.animateCast && initialReadingId <= 0L,
                                onSelectBoneSlot = astragalViewModel::selectBoneSlot,
                                onInspectCodexEntry = { inspectedEntryId = it }
                            )
                            AstragalomancySynthesisAndDetailSection(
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
                                onClick = astragalViewModel::resetToSpreadSelection,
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
                                    text = stringResource(id = R.string.astragal_new_reading_button),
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
private fun AstragalSpreadOptionCard(
    spread: AstragalSpreadType,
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
                        text = stringResource(id = spread.astragalTitleRes),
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
                            text = stringResource(id = spread.astragalLevelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OrakniumGold else OrakniumCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = spread.astragalDescRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = OrakniumTextSecondary
                )
            }
        }
    }
}

@Composable
private fun RealisticPhysicsOptionCard(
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
                    text = stringResource(id = R.string.astragal_physics_realistic_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrakniumCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.astragal_physics_realistic_subtitle),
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
private fun RecentAstragalReadingsSection(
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
                text = stringResource(id = R.string.astragal_recent_readings_title),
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
                val spread = AstragalSpreadType.fromId(entity.spreadId)
                val records = DrawnItemsJsonCodec.decode(entity.drawnItemsJson).sortedBy { it.slotIndex }
                val faces = records.mapNotNull { AstragalFace.fromId(it.symbolId) }
                val sortedFaces = faces.sortedBy { it.value }
                val shape = RoundedCornerShape(12.dp)

                val oracleTitle = when (spread) {
                    AstragalSpreadType.BOURA_4 -> if (sortedFaces.size == 4) {
                        stringResource(id = AstragalTables.lookupBoura(sortedFaces).resBundle.titleRes)
                    } else entity.dominantGroup
                    AstragalSpreadType.ASIA_MINOR_5 -> if (sortedFaces.size == 5) {
                        stringResource(id = AstragalTables.lookupAsiaMinor(sortedFaces).resBundle.titleRes)
                    } else entity.dominantGroup
                    AstragalSpreadType.ALPHABET_24 -> if (faces.size == 4) {
                        stringResource(id = AstragalTables.lookupGreekLetter(faces).resBundle.nameRes)
                    } else entity.dominantGroup
                    null -> entity.dominantGroup
                }

                val firstFace = faces.firstOrNull() ?: AstragalFace.PRANES_4
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onOpenReading(entity) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = firstFace.drawableRes),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (spread != null) stringResource(id = spread.astragalTitleRes) else entity.spreadId,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = OrakniumCyan
                        )
                        Text(
                            text = oracleTitle,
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
