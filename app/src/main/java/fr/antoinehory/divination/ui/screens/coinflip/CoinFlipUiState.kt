package fr.antoinehory.divination.ui.screens.coinflip

import fr.antoinehory.divination.data.database.entity.LaunchLog
import fr.antoinehory.divination.viewmodels.CoinFace

/**
 * UI State for the Coin Flip screen.
 *
 * @property coinFace The current face of the coin (Heads, Tails, or null if unknown).
 * @property message The message to display to the user.
 * @property isFlipping Whether the coin is currently being flipped.
 * @property recentLogs The list of recent game logs.
 */
data class CoinFlipUiState(
    val coinFace: CoinFace? = null,
    val message: String = "",
    val isFlipping: Boolean = false,
    val recentLogs: List<LaunchLog> = emptyList()
)
