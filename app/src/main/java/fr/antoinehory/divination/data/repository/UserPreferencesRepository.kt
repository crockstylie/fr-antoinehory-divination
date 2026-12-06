package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for managing user preferences (interaction mode, active dice set, and hub personalization).
 */
interface UserPreferencesRepository {
    val interactionPreferencesFlow: Flow<InteractionPreferences>
    val activeDiceSetIdFlow: Flow<Long?>
    val lastUsedGameTypeFlow: Flow<GameType?>
    val pinnedGameTypesFlow: Flow<Set<GameType>>

    suspend fun updateActiveInteractionMode(mode: InteractionMode)
    suspend fun setActiveDiceSetId(diceSetId: Long)
    suspend fun clearActiveDiceSetId()
    suspend fun setLastUsedGameType(gameType: GameType)
    suspend fun togglePinnedGameType(gameType: GameType)
}
