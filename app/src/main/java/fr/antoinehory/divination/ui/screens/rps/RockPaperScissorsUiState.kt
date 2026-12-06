package fr.antoinehory.divination.ui.screens.rps

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.viewmodels.RPSOutcome

/**
 * UI State for the Rock Paper Scissors screen.
 *
 * @property currentMessage The message currently displayed to the user.
 * @property rpsOutcome The outcome of the game (Rock, Paper, Scissors, or null).
 * @property isProcessing Whether the game is currently being "played" (simulated delay).
 * @property recentLogs The list of recent game logs.
 */
data class RockPaperScissorsUiState(
    val currentMessage: String = "",
    val rpsOutcome: RPSOutcome? = null,
    val isProcessing: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList()
)
