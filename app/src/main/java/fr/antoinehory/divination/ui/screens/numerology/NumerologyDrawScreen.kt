package fr.antoinehory.divination.ui.screens.numerology

import androidx.compose.foundation.BorderStroke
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
import fr.antoinehory.divination.domain.divination.model.DivinationSystem
import fr.antoinehory.divination.domain.divination.numerology.NumerologyCodexProvider
import fr.antoinehory.divination.domain.divination.numerology.NumerologyMode
import fr.antoinehory.divination.ui.common.AppScaffold
import fr.antoinehory.divination.ui.common.EntropyTraceDialog
import fr.antoinehory.divination.ui.common.feedback.LocalOrakniumFeedback
import fr.antoinehory.divination.ui.common.feedback.OrakniumHapticCue
import fr.antoinehory.divination.ui.divination.GrimoireEntryViewModel
import fr.antoinehory.divination.ui.divination.GrimoireQuestionInputCard
import fr.antoinehory.divination.ui.divination.OracleIntentionGuidanceCard
import fr.antoinehory.divination.ui.divination.ReadingGrimoireCard
import fr.antoinehory.divination.ui.divination.rememberOracleBackAction
import fr.antoinehory.divination.ui.divination.astrology.AstroProfileSheet
import fr.antoinehory.divination.ui.divination.codex.OracleLoreSheet
import fr.antoinehory.divination.ui.divination.codex.OracleSymbolDetailDialog
import fr.antoinehory.divination.ui.divination.codex.resolveCodexEntry
import fr.antoinehory.divination.ui.divination.codex.resolveUiResources
import fr.antoinehory.divination.ui.divination.numerology.NumerologyGuideTapArena
import fr.antoinehory.divination.ui.divination.numerology.NumerologyIdentityInputCard
import fr.antoinehory.divination.ui.divination.numerology.NumerologyModeOptionCard
import fr.antoinehory.divination.ui.divination.numerology.NumerologyOptionsCard
import fr.antoinehory.divination.ui.divination.numerology.NumerologyResultSection
import fr.antoinehory.divination.ui.divination.numerology.NumerologyWordInputCard
import fr.antoinehory.divination.ui.divination.numerology.RecentNumerologyReadingsSection
import fr.antoinehory.divination.ui.divination.numerology.intentionRes
import fr.antoinehory.divination.ui.theme.OrakniumBackground
import fr.antoinehory.divination.ui.theme.OrakniumGold
import fr.antoinehory.divination.ui.theme.OrakniumTextSecondary
import fr.antoinehory.divination.viewmodels.InteractionDetectViewModel
import fr.antoinehory.divination.viewmodels.NumerologyDrawViewModel

/**
 * Main screen for Pythagorean Numerology (Lot D6):
 * - Full Profile, Personal Cycles & Weather, Two-Profile Compatibility, and Word/Project Vibration
 * - Shared local Birth Profiles (`AstroProfileSheet`) & editable identity inputs
 * - Optional SHA-256 Guide Number draw with Tap/Shake sensor support
 * - Codex quick-inspection & Room reading replay.
 */
@Composable
fun NumerologyDrawScreen(
    onNavigateBack: () -> Unit,
    onNavigateToStats: (GameType) -> Unit,
    onNavigateToCodex: () -> Unit = {},
    initialReadingId: Long = -1L,
    onNavigateToJournal: (() -> Unit)? = null,
    interactionViewModel: InteractionDetectViewModel = hiltViewModel(),
    numerologyViewModel: NumerologyDrawViewModel = hiltViewModel(),
    grimoireViewModel: GrimoireEntryViewModel = hiltViewModel()
) {
    val uiState by numerologyViewModel.uiState.collectAsStateWithLifecycle()
    val grimoireState by grimoireViewModel.uiState.collectAsStateWithLifecycle()
    val interactionPrefs by interactionViewModel.interactionPreferences.collectAsStateWithLifecycle()
    val isShakeAvailable by interactionViewModel.isShakeAvailable.collectAsStateWithLifecycle()

    LaunchedEffect(initialReadingId) {
        if (initialReadingId > 0L) {
            numerologyViewModel.loadReadingById(initialReadingId)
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
        uiState.phase is NumerologyDrawPhase.DrawingGuideNumber
    val isShakeModeActive =
        interactionPrefs.activeInteractionMode == InteractionMode.SHAKE && isShakeAvailable

    LifecycleResumeEffect(interactionViewModel, canDetectShake) {
        interactionViewModel.setDetectionActive(canDetectShake)
        onPauseOrDispose {
            interactionViewModel.setDetectionActive(false)
        }
    }

    val feedback = LocalOrakniumFeedback.current
    var previousPhase by remember { mutableStateOf<NumerologyDrawPhase>(NumerologyDrawPhase.ChoosingMode) }
    LaunchedEffect(uiState.phase) {
        if (previousPhase is NumerologyDrawPhase.DrawingGuideNumber && uiState.phase is NumerologyDrawPhase.ResultComplete) {
            feedback.perform(haptic = OrakniumHapticCue.REVEAL, sound = ChillSoundCue.ORACLE_REVEAL)
        }
        previousPhase = uiState.phase
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPhase by rememberUpdatedState(uiState.phase)
    val currentCanDetectShake by rememberUpdatedState(canDetectShake)
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(interactionViewModel, numerologyViewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            interactionViewModel.interactionTriggered.collect { event ->
                val trigger = event.toEntropyTrigger()
                if (currentCanDetectShake &&
                    trigger.triggeredByShake &&
                    currentPhase is NumerologyDrawPhase.DrawingGuideNumber
                ) {
                    currentFeedback.perform(
                        haptic = OrakniumHapticCue.SHAKE_TRIGGER,
                        sound = ChillSoundCue.UI_SELECT
                    )
                    numerologyViewModel.drawGuideNumber(trigger)
                }
            }
        }
    }

    if (showProfileSheet) {
        AstroProfileSheet(
            profiles = uiState.profiles,
            citySearchResults = uiState.citySearchResults,
            onSearchCities = numerologyViewModel::searchCities,
            onSaveProfile = numerologyViewModel::saveProfile,
            onDeleteProfile = numerologyViewModel::deleteProfile,
            onSetPrimaryProfile = numerologyViewModel::setPrimaryProfile,
            onDismiss = { showProfileSheet = false },
            onPickProfile = { profile ->
                numerologyViewModel.loadProfileA(profile)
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
        val lore = remember { NumerologyCodexProvider.buildCatalog().lore.resolveUiResources() }
        OracleLoreSheet(
            title = stringResource(id = R.string.num_screen_title),
            lore = lore,
            onDismiss = { showLoreSheet = false },
            onOpenCodex = onNavigateToCodex
        )
    }

    inspectedEntryId?.let { entryId ->
        val entry = remember(entryId) { resolveCodexEntry(DivinationSystem.NUMEROLOGY, entryId) }
        if (entry != null) {
            OracleSymbolDetailDialog(
                entry = entry,
                initialReversed = false,
                onDismiss = { inspectedEntryId = null }
            )
        }
    }

    val handleBack = rememberOracleBackAction(
        isRootPhase = uiState.phase is NumerologyDrawPhase.ChoosingMode,
        initialReadingId = initialReadingId,
        onResetToRootPhase = numerologyViewModel::resetToModeSelection,
        onNavigateBack = onNavigateBack
    )

    AppScaffold(
        title = stringResource(id = R.string.num_screen_title),
        canNavigateBack = true,
        onNavigateBack = handleBack,
        actions = {
            IconButton(onClick = { showProfileSheet = true }) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = stringResource(id = R.string.num_manage_profiles_button),
                    tint = OrakniumGold
                )
            }
            if (uiState.phase !is NumerologyDrawPhase.ChoosingMode) {
                IconButton(onClick = numerologyViewModel::resetToModeSelection) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(id = R.string.num_new_reading_button),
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
            IconButton(onClick = { onNavigateToStats(GameType.NUMEROLOGY) }) {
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
                NumerologyDrawPhase.ChoosingMode -> {
                    val modeSelectionBlock: @Composable () -> Unit = {
                        Text(
                            text = stringResource(id = R.string.num_choose_mode_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrakniumGold
                        )
                        Text(
                            text = stringResource(id = R.string.num_choose_mode_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrakniumTextSecondary
                        )

                        NumerologyMode.entries.forEach { mode ->
                            NumerologyModeOptionCard(
                                mode = mode,
                                selected = uiState.selectedMode == mode,
                                onClick = { numerologyViewModel.selectMode(mode) }
                            )
                        }
                    }

                    val setupConfigBlock: @Composable () -> Unit = {
                        if (uiState.selectedMode == NumerologyMode.WORD_VIBRATION) {
                            NumerologyWordInputCard(
                                wordInput = uiState.wordInput,
                                useGuideNumber = uiState.useGuideNumber,
                                onWordInputChange = numerologyViewModel::updateWordInput,
                                onToggleGuideNumber = numerologyViewModel::toggleGuideNumber
                            )
                        } else {
                            NumerologyIdentityInputCard(
                                mode = uiState.selectedMode,
                                profiles = uiState.profiles,
                                firstNamesA = uiState.firstNamesA,
                                usualNameA = uiState.usualNameA,
                                birthLastNameA = uiState.birthLastNameA,
                                birthDateIsoA = uiState.birthDateIsoA,
                                onFirstNamesAChange = numerologyViewModel::updateFirstNamesA,
                                onUsualNameAChange = numerologyViewModel::updateUsualNameA,
                                onBirthLastNameAChange = numerologyViewModel::updateBirthLastNameA,
                                onBirthDateIsoAChange = numerologyViewModel::updateBirthDateIsoA,
                                onLoadProfileA = numerologyViewModel::loadProfileA,
                                firstNamesB = uiState.firstNamesB,
                                usualNameB = uiState.usualNameB,
                                birthLastNameB = uiState.birthLastNameB,
                                birthDateIsoB = uiState.birthDateIsoB,
                                onFirstNamesBChange = numerologyViewModel::updateFirstNamesB,
                                onUsualNameBChange = numerologyViewModel::updateUsualNameB,
                                onBirthLastNameBChange = numerologyViewModel::updateBirthLastNameB,
                                onBirthDateIsoBChange = numerologyViewModel::updateBirthDateIsoB,
                                onLoadProfileB = numerologyViewModel::loadProfileB,
                                onOpenProfileManager = { showProfileSheet = true }
                            )
                        }

                        NumerologyOptionsCard(
                            yAsVowel = uiState.yAsVowel,
                            reduceMastersInCycles = uiState.reduceMastersInCycles,
                            showCyclesMasterOption = uiState.selectedMode != NumerologyMode.WORD_VIBRATION,
                            onToggleYAsVowel = numerologyViewModel::toggleYAsVowel,
                            onToggleReduceMastersInCycles = numerologyViewModel::toggleReduceMastersInCycles
                        )

                        OracleIntentionGuidanceCard(
                            guidanceText = stringResource(id = uiState.selectedMode.intentionRes),
                            guidanceKey = "NUM_SETUP_${uiState.selectedMode.id}"
                        )

                        GrimoireQuestionInputCard(
                            questionText = uiState.pendingQuestionText,
                            onQuestionChange = numerologyViewModel::updatePendingQuestion
                        )

                        uiState.validationErrorRes?.let { errorRes ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(id = errorRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = numerologyViewModel::startConsultation,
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
                                text = stringResource(id = R.string.num_calculate_button),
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
                                    .weight(0.45f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                modeSelectionBlock()
                                if (uiState.recentReadings.isNotEmpty()) {
                                    RecentNumerologyReadingsSection(
                                        readings = uiState.recentReadings,
                                        onOpenReading = numerologyViewModel::openRecentReading,
                                        onViewAllInJournal = onNavigateToJournal
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(0.55f)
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
                                modeSelectionBlock()
                                setupConfigBlock()
                                if (uiState.recentReadings.isNotEmpty()) {
                                    RecentNumerologyReadingsSection(
                                        readings = uiState.recentReadings,
                                        onOpenReading = numerologyViewModel::openRecentReading,
                                        onViewAllInJournal = onNavigateToJournal
                                    )
                                }
                            }
                        }
                    }
                }

                NumerologyDrawPhase.DrawingGuideNumber -> {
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
                            NumerologyGuideTapArena(
                                wordInput = uiState.wordInput,
                                isAnimatingReveal = uiState.isAnimatingReveal,
                                isShakeModeActive = isShakeModeActive,
                                onDrawGuideNumber = { trigger ->
                                    feedback.perform(
                                        haptic = OrakniumHapticCue.SELECT,
                                        sound = ChillSoundCue.UI_SELECT
                                    )
                                    numerologyViewModel.drawGuideNumber(trigger)
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = numerologyViewModel::resetToModeSelection,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.num_new_reading_button),
                                    color = OrakniumGold
                                )
                            }
                        }
                    }
                }

                is NumerologyDrawPhase.ResultComplete -> {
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
                                    .weight(0.58f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                NumerologyResultSection(
                                    result = phase.result,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCodexEntry = { entryId -> inspectedEntryId = entryId }
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(0.42f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ReadingGrimoireCard(
                                    entryState = grimoireState,
                                    onToggleFavorite = grimoireViewModel::toggleFavorite,
                                    onQuestionChange = grimoireViewModel::updateQuestion,
                                    onNoteChange = grimoireViewModel::updateNote,
                                    onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                                )

                                Button(
                                    onClick = numerologyViewModel::resetToModeSelection,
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
                                        text = stringResource(id = R.string.num_new_reading_button),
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
                                NumerologyResultSection(
                                    result = phase.result,
                                    entropySnapshot = uiState.lastEntropySnapshot,
                                    onEntropyBadgeClick = { showEntropyDialog = true },
                                    onInspectCodexEntry = { entryId -> inspectedEntryId = entryId }
                                )

                                ReadingGrimoireCard(
                                    entryState = grimoireState,
                                    onToggleFavorite = grimoireViewModel::toggleFavorite,
                                    onQuestionChange = grimoireViewModel::updateQuestion,
                                    onNoteChange = grimoireViewModel::updateNote,
                                    onSaveEdits = grimoireViewModel::saveNoteAndQuestion
                                )

                                Button(
                                    onClick = numerologyViewModel::resetToModeSelection,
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
                                        text = stringResource(id = R.string.num_new_reading_button),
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
