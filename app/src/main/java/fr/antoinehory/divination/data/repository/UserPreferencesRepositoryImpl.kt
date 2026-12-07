package fr.antoinehory.divination.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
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
import kotlinx.coroutines.flow.first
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
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    override val interactionPreferencesFlow: Flow<InteractionPreferences> = context.userSettingsDataStore.data
        .map { preferences ->
            val modeString = preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] ?: InteractionMode.TAP.name
            val mode = runCatching { InteractionMode.valueOf(modeString) }
                .getOrDefault(InteractionMode.TAP)
            val hapticEnabled = preferences[PreferencesKeys.HAPTIC_ENABLED] ?: true
            val soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true
            InteractionPreferences(
                activeInteractionMode = mode,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled
            )
        }.distinctUntilChanged()

    override suspend fun updateActiveInteractionMode(mode: InteractionMode) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] = mode.name
        }
    }

    override suspend fun updateHapticEnabled(enabled: Boolean) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.HAPTIC_ENABLED] = enabled
        }
    }

    override suspend fun updateSoundEnabled(enabled: Boolean) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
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

    override suspend fun getPreferencesSnapshot(): UserPreferencesSnapshot {
        val preferences = context.userSettingsDataStore.data.first()
        val mode = preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE]
            ?.let { raw -> runCatching { InteractionMode.valueOf(raw) }.getOrNull() }
            ?: InteractionMode.TAP
        val activeDiceSetId = preferences[PreferencesKeys.ACTIVE_DICE_SET_ID]
        val lastUsed = preferences[PreferencesKeys.LAST_USED_GAME_TYPE]
            ?.let { raw -> runCatching { GameType.valueOf(raw) }.getOrNull() }
        val pinned = preferences[PreferencesKeys.PINNED_GAME_TYPES]
            .orEmpty()
            .mapNotNull { raw -> runCatching { GameType.valueOf(raw) }.getOrNull() }
            .toSet()
        val hapticEnabled = preferences[PreferencesKeys.HAPTIC_ENABLED] ?: true
        val soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: true
        return UserPreferencesSnapshot(
            activeInteractionMode = mode,
            activeDiceSetId = activeDiceSetId,
            lastUsedGameType = lastUsed,
            pinnedGameTypes = pinned,
            hapticEnabled = hapticEnabled,
            soundEnabled = soundEnabled
        )
    }

    override suspend fun restorePreferences(snapshot: UserPreferencesSnapshot, replaceAll: Boolean) {
        context.userSettingsDataStore.edit { preferences ->
            if (replaceAll) {
                preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] = snapshot.activeInteractionMode.name
                preferences[PreferencesKeys.HAPTIC_ENABLED] = snapshot.hapticEnabled
                preferences[PreferencesKeys.SOUND_ENABLED] = snapshot.soundEnabled
                if (snapshot.activeDiceSetId != null) {
                    preferences[PreferencesKeys.ACTIVE_DICE_SET_ID] = snapshot.activeDiceSetId
                } else {
                    preferences.remove(PreferencesKeys.ACTIVE_DICE_SET_ID)
                }
                if (snapshot.lastUsedGameType != null) {
                    preferences[PreferencesKeys.LAST_USED_GAME_TYPE] = snapshot.lastUsedGameType.name
                } else {
                    preferences.remove(PreferencesKeys.LAST_USED_GAME_TYPE)
                }
                preferences[PreferencesKeys.PINNED_GAME_TYPES] =
                    snapshot.pinnedGameTypes.map { it.name }.toSet()
            } else {
                if (PreferencesKeys.ACTIVE_INTERACTION_MODE !in preferences) {
                    preferences[PreferencesKeys.ACTIVE_INTERACTION_MODE] = snapshot.activeInteractionMode.name
                }
                if (PreferencesKeys.HAPTIC_ENABLED !in preferences) {
                    preferences[PreferencesKeys.HAPTIC_ENABLED] = snapshot.hapticEnabled
                }
                if (PreferencesKeys.SOUND_ENABLED !in preferences) {
                    preferences[PreferencesKeys.SOUND_ENABLED] = snapshot.soundEnabled
                }
                if (PreferencesKeys.ACTIVE_DICE_SET_ID !in preferences && snapshot.activeDiceSetId != null) {
                    preferences[PreferencesKeys.ACTIVE_DICE_SET_ID] = snapshot.activeDiceSetId
                }
                if (PreferencesKeys.LAST_USED_GAME_TYPE !in preferences && snapshot.lastUsedGameType != null) {
                    preferences[PreferencesKeys.LAST_USED_GAME_TYPE] = snapshot.lastUsedGameType.name
                }
                val mergedPins = preferences[PreferencesKeys.PINNED_GAME_TYPES].orEmpty() +
                    snapshot.pinnedGameTypes.map { it.name }
                preferences[PreferencesKeys.PINNED_GAME_TYPES] = mergedPins
            }
        }
    }
}
