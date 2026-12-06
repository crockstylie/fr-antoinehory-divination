package fr.antoinehory.divination.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.antoinehory.divination.data.model.GameType
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides access to user settings stored in [DataStore].
 */
val Context.userSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

/**
 * DataStore-backed implementation of [UserPreferencesRepository].
 */
@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : UserPreferencesRepository {

    private object PreferencesKeys {
        val ACTIVE_INTERACTION_MODE = stringPreferencesKey("active_interaction_mode")
        val ACTIVE_DICE_SET_ID = longPreferencesKey("active_dice_set_id")
        val LAST_USED_GAME_TYPE = stringPreferencesKey("last_used_game_type")
        val PINNED_GAME_TYPES = stringSetPreferencesKey("pinned_game_types")
    }

    override val interactionPreferencesFlow: Flow<InteractionPreferences> = context.userSettingsDataStore.data
        .map { preferences ->
            val modeString = preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] ?: InteractionMode.TAP.name
            val mode = runCatching { InteractionMode.valueOf(modeString) }
                .getOrDefault(InteractionMode.TAP)
            InteractionPreferences(mode)
        }.distinctUntilChanged()

    override suspend fun updateActiveInteractionMode(mode: InteractionMode) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] = mode.name
        }
    }

    override val activeDiceSetIdFlow: Flow<Long?> = context.userSettingsDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.ACTIVE_DICE_SET_ID]
        }.distinctUntilChanged()

    override suspend fun setActiveDiceSetId(diceSetId: Long) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.ACTIVE_DICE_SET_ID] = diceSetId
        }
    }

    override suspend fun clearActiveDiceSetId() {
        context.userSettingsDataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.ACTIVE_DICE_SET_ID)
        }
    }

    override val lastUsedGameTypeFlow: Flow<GameType?> = context.userSettingsDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LAST_USED_GAME_TYPE]?.let { raw ->
                runCatching { GameType.valueOf(raw) }.getOrNull()
            }
        }.distinctUntilChanged()

    override val pinnedGameTypesFlow: Flow<Set<GameType>> = context.userSettingsDataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.PINNED_GAME_TYPES]
                .orEmpty()
                .mapNotNull { raw -> runCatching { GameType.valueOf(raw) }.getOrNull() }
                .toSet()
        }.distinctUntilChanged()

    override suspend fun setLastUsedGameType(gameType: GameType) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_USED_GAME_TYPE] = gameType.name
        }
    }

    override suspend fun togglePinnedGameType(gameType: GameType) {
        context.userSettingsDataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.PINNED_GAME_TYPES].orEmpty().toMutableSet()
            if (!current.add(gameType.name)) {
                current.remove(gameType.name)
            }
            preferences[PreferencesKeys.PINNED_GAME_TYPES] = current
        }
    }
}
