package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory [UserPreferencesRepository] fake for unit tests.
 */
class FakeUserPreferencesRepository(
    initialMode: InteractionMode = InteractionMode.TAP,
    initialActiveDiceSetId: Long? = null
) : UserPreferencesRepository {

    private val _interactionPreferencesFlow = MutableStateFlow(InteractionPreferences(initialMode))
    override val interactionPreferencesFlow: Flow<InteractionPreferences> = _interactionPreferencesFlow.asStateFlow()

    private val _activeDiceSetIdFlow = MutableStateFlow(initialActiveDiceSetId)
    override val activeDiceSetIdFlow: Flow<Long?> = _activeDiceSetIdFlow.asStateFlow()

    override suspend fun updateActiveInteractionMode(mode: InteractionMode) {
        _interactionPreferencesFlow.value = InteractionPreferences(mode)
    }

    override suspend fun setActiveDiceSetId(diceSetId: Long) {
        _activeDiceSetIdFlow.value = diceSetId
    }

    override suspend fun clearActiveDiceSetId() {
        _activeDiceSetIdFlow.value = null
    }
}
