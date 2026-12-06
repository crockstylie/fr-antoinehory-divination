package fr.antoinehory.divination.ui.screens.coinflip

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.domain.model.EntropySnapshot
import fr.antoinehory.divination.viewmodels.CoinFace

/**
 * UI State for the Coin Flip screen.
 */
data class CoinFlipUiState(
    val coinFace: CoinFace? = null,
    val message: String = "",
    val isFlipping: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList(),
    val lastEntropySnapshot: EntropySnapshot? = null,
    val flipTrigger: Int = 0
)
