package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.model.GameType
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
    initialActiveDiceSetId: Long? = null,
    initialLastUsedGameType: GameType? = null,
    initialPinnedGameTypes: Set<GameType> = emptySet()
) : UserPreferencesRepository {

    private val _interactionPreferencesFlow = MutableStateFlow(InteractionPreferences(initialMode))
    override val interactionPreferencesFlow: Flow<InteractionPreferences> = _interactionPreferencesFlow.asStateFlow()

    private val _activeDiceSetIdFlow = MutableStateFlow(initialActiveDiceSetId)
    override val activeDiceSetIdFlow: Flow<Long?> = _activeDiceSetIdFlow.asStateFlow()

    private val _lastUsedGameTypeFlow = MutableStateFlow(initialLastUsedGameType)
    override val lastUsedGameTypeFlow: Flow<GameType?> = _lastUsedGameTypeFlow.asStateFlow()

    private val _pinnedGameTypesFlow = MutableStateFlow(initialPinnedGameTypes)
    override val pinnedGameTypesFlow: Flow<Set<GameType>> = _pinnedGameTypesFlow.asStateFlow()

    override suspend fun updateActiveInteractionMode(mode: InteractionMode) {
        _interactionPreferencesFlow.value = InteractionPreferences(mode)
    }

    override suspend fun setActiveDiceSetId(diceSetId: Long) {
        _activeDiceSetIdFlow.value = diceSetId
    }

    override suspend fun clearActiveDiceSetId() {
        _activeDiceSetIdFlow.value = null
    }

    override suspend fun setLastUsedGameType(gameType: GameType) {
        _lastUsedGameTypeFlow.value = gameType
    }

    override suspend fun togglePinnedGameType(gameType: GameType) {
        val current = _pinnedGameTypesFlow.value.toMutableSet()
        if (!current.add(gameType)) {
            current.remove(gameType)
        }
        _pinnedGameTypesFlow.value = current
    }
}
