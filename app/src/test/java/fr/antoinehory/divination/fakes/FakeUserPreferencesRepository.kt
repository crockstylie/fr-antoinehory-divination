package fr.antoinehory.divination.fakes

import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import fr.antoinehory.divination.data.repository.UserPreferencesSnapshot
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

    private var hasExplicitInteractionMode = false

    private val _interactionPreferencesFlow = MutableStateFlow(InteractionPreferences(initialMode))
    override val interactionPreferencesFlow: Flow<InteractionPreferences> = _interactionPreferencesFlow.asStateFlow()

    private val _activeDiceSetIdFlow = MutableStateFlow(initialActiveDiceSetId)
    override val activeDiceSetIdFlow: Flow<Long?> = _activeDiceSetIdFlow.asStateFlow()

    private val _lastUsedGameTypeFlow = MutableStateFlow(initialLastUsedGameType)
    override val lastUsedGameTypeFlow: Flow<GameType?> = _lastUsedGameTypeFlow.asStateFlow()

    private val _pinnedGameTypesFlow = MutableStateFlow(initialPinnedGameTypes)
    override val pinnedGameTypesFlow: Flow<Set<GameType>> = _pinnedGameTypesFlow.asStateFlow()

    override suspend fun updateActiveInteractionMode(mode: InteractionMode) {
        hasExplicitInteractionMode = true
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

    override suspend fun getPreferencesSnapshot(): UserPreferencesSnapshot =
        UserPreferencesSnapshot(
            activeInteractionMode = _interactionPreferencesFlow.value.activeInteractionMode,
            activeDiceSetId = _activeDiceSetIdFlow.value,
            lastUsedGameType = _lastUsedGameTypeFlow.value,
            pinnedGameTypes = _pinnedGameTypesFlow.value
        )

    override suspend fun restorePreferences(snapshot: UserPreferencesSnapshot, replaceAll: Boolean) {
        if (replaceAll) {
            hasExplicitInteractionMode = true
            _interactionPreferencesFlow.value = InteractionPreferences(snapshot.activeInteractionMode)
            _activeDiceSetIdFlow.value = snapshot.activeDiceSetId
            _lastUsedGameTypeFlow.value = snapshot.lastUsedGameType
            _pinnedGameTypesFlow.value = snapshot.pinnedGameTypes
        } else {
            if (!hasExplicitInteractionMode) {
                _interactionPreferencesFlow.value = InteractionPreferences(snapshot.activeInteractionMode)
            }
            if (_activeDiceSetIdFlow.value == null && snapshot.activeDiceSetId != null) {
                _activeDiceSetIdFlow.value = snapshot.activeDiceSetId
            }
            if (_lastUsedGameTypeFlow.value == null && snapshot.lastUsedGameType != null) {
                _lastUsedGameTypeFlow.value = snapshot.lastUsedGameType
            }
            _pinnedGameTypesFlow.value = _pinnedGameTypesFlow.value + snapshot.pinnedGameTypes
        }
    }
}
