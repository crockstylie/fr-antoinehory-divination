package fr.antoinehory.divination.ui.screens.magicball

import fr.antoinehory.divination.data.database.entity.LaunchLog

/**
 * UI State for the Magic 8-Ball screen.
 *
 * @property responseText The current response text displayed by the Magic 8-Ball.
 * @property isPredicting Whether the Magic 8-Ball is currently in the process of predicting.
 * @property recentLogs The list of recent Magic 8-Ball game logs.
 */
data class MagicBallUiState(
    val responseText: String = "",
    val isPredicting: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList()
)
