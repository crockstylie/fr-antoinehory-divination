package fr.antoinehory.divination.ui.screens.rps

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.viewmodels.RPSOutcome

/**
 * UI State for the Rock Paper Scissors screen.
 */
data class RockPaperScissorsUiState(
    val currentMessage: String = "",
    val rpsOutcome: RPSOutcome? = null,
    val isProcessing: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList(),
    val lastEntropySnapshot: EntropySnapshot? = null,
    val playTrigger: Int = 0
)
