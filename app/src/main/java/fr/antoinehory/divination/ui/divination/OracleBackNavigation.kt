package fr.antoinehory.divination.ui.divination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Unifies top-bar Back and system Back gesture/button navigation for multi-phase Oracle screens:
 * - When inside an active draw, casting tray, or reading/replay opened from the module's own
 *   home screen, Back returns to the module's setup screen via [onResetToRootPhase].
 * - When already on the module's setup screen—or when viewing a reading opened directly from
 *   the unified Oracle Journal ([initialReadingId] > 0) without having reset to setup—Back
 *   exits the screen via [onNavigateBack].
 */
@Composable
fun rememberOracleBackAction(
    isRootPhase: Boolean,
    initialReadingId: Long,
    onResetToRootPhase: () -> Unit,
    onNavigateBack: () -> Unit,
): () -> Unit {
    var openedDirectlyFromJournal by rememberSaveable(initialReadingId) {
        mutableStateOf(value = initialReadingId > 0L)
    }
    var hasEnteredJournalReading by rememberSaveable(initialReadingId) {
        mutableStateOf(value = false)
    }

    LaunchedEffect(isRootPhase) {
        if (!isRootPhase && openedDirectlyFromJournal) {
            hasEnteredJournalReading = true
        } else if (isRootPhase && hasEnteredJournalReading) {
            openedDirectlyFromJournal = false
        }
    }

    val shouldReturnToRootPhase = !isRootPhase && !openedDirectlyFromJournal
    val navigationEventState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)

    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = shouldReturnToRootPhase,
        onBackCompleted = onResetToRootPhase
    )

    return {
        if (shouldReturnToRootPhase) {
            onResetToRootPhase()
        } else {
            onNavigateBack()
        }
    }
}
