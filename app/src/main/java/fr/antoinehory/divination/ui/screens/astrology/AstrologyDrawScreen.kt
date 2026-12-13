package fr.antoinehory.divination.ui.screens.astrology

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.PersonOutline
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.domain.audio.ChillSoundCue
import fr.antoinehory.divination.domain.divination.astrology.AstrologyCodexProvider
import fr.antoinehory.divination.domain.divination.astrology.AstrologyMode
import fr.antoinehory.divination.domain.divination.astrology.CelestialBody
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.astrology.AstroDiceTapArena
import fr.antoinehory.divination.ui.divination.astrology.AstroOptionsCard
import fr.antoinehory.divination.ui.divination.astrology.AstroProfilePickerCard
import fr.antoinehory.divination.ui.divination.astrology.AstroProfileSheet
import fr.antoinehory.divination.ui.divination.astrology.AstrologyHeaderCards
import fr.antoinehory.divination.ui.divination.astrology.AstrologyModeOptionCard
import fr.antoinehory.divination.ui.divination.astrology.AstrologyResultSection
import fr.antoinehory.divination.ui.divination.astrology.AstrologyWheelCard
import fr.antoinehory.divination.ui.divination.astrology.RecentAstrologyReadingsSection
import fr.antoinehory.divination.ui.divination.astrology.intentionRes
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.AstrologyDrawViewModel
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel

/**
 * Main screen for Complete Offline Astrology (Lot D5):
 * - Natal Chart, Daily Transits (bi-wheel), Synastry (2 profiles), and SHA-256 Astro-Dice
 * - Shared local Birth Profile manager (`AstroProfileSheet`) with offline city gazetteer
 * - Codex quick-inspection and Room replay.
 */
@Composable
fun AstrologyDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    astrologyViewModel: AstrologyDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by astrologyViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            astrologyViewModel.loadReadingById(initialReadingId)
        }
    }
    LaunchedEffect(uiState.activeReadingId) {
        grimoireViewModel.bindReading(uiState.activeReadingId)
    }

    var showProfileSheet by rememberSaveable { mutableStateOf(false) }
    var showEntropyDialog by rememberSaveable { mutableStateOf(false) }
    var showLoreSheet by rememberSaveable { mutableStateOf(false) }
    var inspectedEntryId by rememberSaveable { mutableStateOf<String?>(null) }

    val canDetectShake = !uiState.isAnimatingReveal &&
        uiState.phase is AstrologyDrawPhase.RollingAstroDice
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, canDetectShake) {
        interactionViewModel.setDetectionActive(canDetectShake)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<AstrologyDrawPhase>(AstrologyDrawPhase.ChoosingMode) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is AstrologyDrawPhase.RollingAstroDice && uiState.phase is AstrologyDrawPhase.ChartComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPhase by rememberUpdatedState(uiState.phase)
    val currentCanDetectShake by rememberUpdatedState(canDetectShake)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, astrologyViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanDetectShake &&
                    trigger.triggeredByShake &&
                    currentPhase is AstrologyDrawPhase.RollingAstroDice
                ) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.DICE_IMPACT
                    )
                    astrologyViewModel.rollAstroDice(trigger)
                }
            }
        }
    }

    if (showProfileSheet) {
        AstroProfileSheet(
            profiles = uiState.profiles,
            citySearchResults = uiState.citySearchResults,
            onSearchCities = astrologyViewModel::searchCities,
            onSaveProfile = astrologyViewModel::saveProfile,
            onDeleteProfile = astrologyViewModel::deleteProfile,
            onSetPrimaryProfile = astrologyViewModel::setPrimaryProfile,
            onDismiss = { showProfileSheet = false },
            onPickProfile = { profile ->
                astrologyViewModel.selectPrimaryProfile(profile.id)
                showProfileSheet = false
            }
        )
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
        val lore = remember { AstrologyCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.astro_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedEntryId?.let { entryId ->
        val entry = remember(entryId) { resolveCodexEntry(DivinationSystem.ASTROLOGY, entryId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = false,
                onDismiss = { inspectedEntryId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is AstrologyDrawPhase.ChoosingMode,
        initialReadingId = initialReadingId,
        onResetToRootPhase = astrologyViewModel::resetToModeSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.astro_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            IconButton(onClick = { showProfileSheet = true }) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = stringResource(id = R.string.astro_profile_manage_button),
                    tint = OrakniumGold
                )
            }
            if (uiState.phase !is AstrologyDrawPhase.ChoosingMode) {
                IconButton(onClick = astrologyViewModel::resetToModeSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.astro_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.ASTROLOGY) }) {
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
                .consumeWindowInsets(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 720.dp
            when (val phase = uiState.phase) {
                AstrologyDrawPhase.ChoosingMode -> {
                    val modeListBlock: @Composable () -> Unit = {
                        Text(
                            text = stringResource(id = R.string.astro_choose_mode_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold
                        )
                        Text(
                            text = stringResource(id = R.string.astro_choose_mode_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextSecondary
                        )

                        AstrologyMode.entries.forEach { mode ->
                            AstrologyModeOptionCard(
                                mode = mode,
                                selected = uiState.selectedMode == mode,
                                onClick = { astrologyViewModel.selectMode(mode) }
                            )
                        }
                    }

                    val setupConfigBlock: @Composable () -> Unit = {
                        if (uiState.selectedMode != AstrologyMode.ASTRO_DICE) {
                            AstroProfilePickerCard(
                                mode = uiState.selectedMode,
                                profiles = uiState.profiles,
                                selectedPrimary = uiState.selectedPrimaryProfile,
                                selectedSecondary = uiState.selectedSecondaryProfile,
                                onSelectPrimary = astrologyViewModel::selectPrimaryProfile,
                                onSelectSecondary = astrologyViewModel::selectSecondaryProfile,
                                onOpenProfileManager = { showProfileSheet = true }
                            )
                        }

                        AstroOptionsCard(
                            selectedHouseSystem = uiState.houseSystem,
                            includeMinorAspects = uiState.includeMinorAspects,
                            includeSecondaryPoints = uiState.includeSecondaryPoints,
                            onSelectHouseSystem = astrologyViewModel::selectHouseSystem,
                            onToggleMinorAspects = astrologyViewModel::toggleMinorAspects,
                            onToggleSecondaryPoints = astrologyViewModel::toggleSecondaryPoints
                        )

                        OracleIntentionGuidanceCard(
                            guidanceText = stringResource(id = uiState.selectedMode.intentionRes),
                            guidanceKey = "ASTRO_SETUP_${uiState.selectedMode.id}"
                        )

                        GrimoireQuestionInputCard(
                            questionText = uiState.pendingQuestionText,
                            onQuestionChange = astrologyViewModel::updatePendingQuestion
                        )

                        val needsProfileCreation =
                            uiState.selectedMode != AstrologyMode.ASTRO_DICE && uiState.profiles.isEmpty()

                        Button(
                            onClick = {
                                if (needsProfileCreation) {
                                    showProfileSheet = true
                                } else {
                                    astrologyViewModel.startConsultation()
                                }
                            },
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
                                text = stringResource(
                                    id = if (needsProfileCreation) {
                                        R.string.astro_profile_create_title
                                    } else {
                                        R.string.astro_calculate_button
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.46f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                modeListBlock()
                                if (uiState.recentReadings.isNotEmpty()) {
                                    RecentAstrologyReadingsSection(
                                        readings = uiState.recentReadings,
                                        onOpenReading = astrologyViewModel::openRecentReading,
                                        onViewAllInJournal = onNavigateToJournal
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(0.54f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                setupConfigBlock()
                            }
                        }
                    } else {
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
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                modeListBlock()
                                setupConfigBlock()
                                if (uiState.recentReadings.isNotEmpty()) {
                                    RecentAstrologyReadingsSection(
                                        readings = uiState.recentReadings,
                                        onOpenReading = astrologyViewModel::openRecentReading,
                                        onViewAllInJournal = onNavigateToJournal
                                    )
                                }
                            }
                        }
                    }
                }

                AstrologyDrawPhase.RollingAstroDice -> {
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
                            AstroDiceTapArena(
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onRollDice = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.DICE_IMPACT
                                    )
                                    astrologyViewModel.rollAstroDice(trigger)
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = astrologyViewModel::resetToModeSelection,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.astro_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is AstrologyDrawPhase.ChartComplete -> {
                    var selectedBodyFilterName by rememberSaveable(phase.result.mode.id, uiState.activeReadingId) {
                        mutableStateOf<String?>(null)
                    }
                    val selectedBodyFilter = selectedBodyFilterName?.let { name ->
                        CelestialBody.entries.firstOrNull { it.name == name }
                    }
                    val onSelectBody: (CelestialBody?) -> Unit = { body ->
                        selectedBodyFilterName = body?.name
                    }

                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 1040.dp)
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.46f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                AstrologyHeaderCards(
                                    result = phase.result,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCodexEntry = { entryId -> inspectedEntryId = entryId },
                                    animateReveal = phase.animateReveal && initialReadingId <= 0L
                                )
                                AstrologyWheelCard(
                                    result = phase.result,
                                    selectedBodyFilter = selectedBodyFilter,
                                    onSelectBody = onSelectBody
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(0.54f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AstrologyResultSection(
                                    result = phase.result,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCodexEntry = { entryId -> inspectedEntryId = entryId },
                                    includeWheelTab = false,
                                    includeHeaderCards = false,
                                    externalSelectedBodyFilter = selectedBodyFilter,
                                    onExternalSelectBody = onSelectBody,
                                    animateReveal = phase.animateReveal && initialReadingId <= 0L
                                )

                                ReadingGrimoireCard(
                                    entryState = grimoireState,
                                    onToggleFavorite = grimoireViewModel::toggleFavorite,
                                    onQuestionChange = grimoireViewModel::updateQuestion,
                                    onNoteChange = grimoireViewModel::updateNote,
                                    onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                                )

                                Button(
                                    onClick = astrologyViewModel::resetToModeSelection,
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
                                        text = stringResource(id = R.string.astro_new_reading_button),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 720.dp)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AstrologyResultSection(
                                    result = phase.result,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCodexEntry = { entryId -> inspectedEntryId = entryId },
                                    externalSelectedBodyFilter = selectedBodyFilter,
                                    onExternalSelectBody = onSelectBody,
                                    animateReveal = phase.animateReveal && initialReadingId <= 0L
                                )

                                ReadingGrimoireCard(
                                    entryState = grimoireState,
                                    onToggleFavorite = grimoireViewModel::toggleFavorite,
                                    onQuestionChange = grimoireViewModel::updateQuestion,
                                    onNoteChange = grimoireViewModel::updateNote,
                                    onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                                )

                                Button(
                                    onClick = astrologyViewModel::resetToModeSelection,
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
                                        text = stringResource(id = R.string.astro_new_reading_button),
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
}
