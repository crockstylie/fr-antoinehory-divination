package fr.antoinehory.divination.ui.screens.magicball

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.domain.model.EntropySnapshot

/**
 * UI State for the Magic 8-Ball screen.
 */
data class MagicBallUiState(
    val responseText: String = "",
    val isPredicting: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList(),
    val lastEntropySnapshot: EntropySnapshot? = null,
    val predictionTrigger: Int = 0
)
