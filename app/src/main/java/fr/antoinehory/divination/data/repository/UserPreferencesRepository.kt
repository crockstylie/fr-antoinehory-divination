package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for managing user preferences (interaction mode and active dice set).
 */
interface UserPreferencesRepository {
    val interactionPreferencesFlow: Flow<InteractionPreferences>
    val activeDiceSetIdFlow: Flow<Long?>

    suspend fun updateActiveInteractionMode(mode: InteractionMode)
    suspend fun setActiveDiceSetId(diceSetId: Long)
    suspend fun clearActiveDiceSetId()
}
