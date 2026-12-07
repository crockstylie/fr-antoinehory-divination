package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Snapshot of DataStore preferences included in offline JSON backups (Lot R1.4).
 */
data class UserPreferencesSnapshot(
    val activeInteractionMode: InteractionMode = InteractionMode.TAP,
    val activeDiceSetId: Long? = null,
    val lastUsedGameType: GameType? = null,
    val pinnedGameTypes: Set<GameType> = emptySet(),
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = true
)

/**
 * Abstraction for managing user preferences (interaction mode, sensory feedback, active dice set, and hub personalization).
 */
interface UserPreferencesRepository {
    val interactionPreferencesFlow: Flow<InteractionPreferences>
    val activeDiceSetIdFlow: Flow<Long?>
    val lastUsedGameTypeFlow: Flow<GameType?>
    val pinnedGameTypesFlow: Flow<Set<GameType>>

    suspend fun updateActiveInteractionMode(mode: InteractionMode)
    suspend fun updateHapticEnabled(enabled: Boolean)
    suspend fun updateSoundEnabled(enabled: Boolean)
    suspend fun setActiveDiceSetId(diceSetId: Long)
    suspend fun clearActiveDiceSetId()
    suspend fun setLastUsedGameType(gameType: GameType)
    suspend fun togglePinnedGameType(gameType: GameType)

    suspend fun getPreferencesSnapshot(): UserPreferencesSnapshot
    suspend fun restorePreferences(snapshot: UserPreferencesSnapshot, replaceAll: Boolean)
}
