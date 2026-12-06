package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for managing user-defined dice sets.
 */
@HiltViewModel
class DiceSetViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val diceSetDao: DiceSetDao
) : ViewModel() {

    private val _diceSetToDeleteConfirm = MutableStateFlow<DiceSet?>(null)
    val diceSetToDeleteConfirm: StateFlow<DiceSet?> = _diceSetToDeleteConfirm.asStateFlow()

    private val _diceSetToCopyConfirm = MutableStateFlow<DiceSet?>(null)
    val diceSetToCopyConfirm: StateFlow<DiceSet?> = _diceSetToCopyConfirm.asStateFlow()

    private val _diceSetToSetActiveConfirm = MutableStateFlow<DiceSet?>(null)
    val diceSetToSetActiveConfirm: StateFlow<DiceSet?> = _diceSetToSetActiveConfirm.asStateFlow()

    val allDiceSets: StateFlow<List<DiceSet>> = diceSetDao.getAllDiceSets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteDiceSets: StateFlow<List<DiceSet>> = diceSetDao.getFavoriteDiceSets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeDiceSetId: StateFlow<Long?> = userPreferencesRepository.activeDiceSetIdFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    init {
        viewModelScope.launch {
            val activeSetId = userPreferencesRepository.activeDiceSetIdFlow.firstOrNull()
            if (activeSetId == null) {
                val existingSets = diceSetDao.getAllDiceSets().first()
                if (existingSets.isEmpty()) {
                    createAndActivateDefaultSet()
                } else {
                    userPreferencesRepository.setActiveDiceSetId(existingSets.first().id)
                }
            }
        }
    }

    private suspend fun createAndActivateDefaultSet() {
        val defaultDiceConfigs = listOf(DiceConfig(diceType = DiceType.D6, count = 1))
        val defaultSet = DiceSet(
            name = "Quick Roll",
            diceConfigs = defaultDiceConfigs,
            isFavorite = false
        )
        val newSetId = diceSetDao.insert(defaultSet)
        if (newSetId > 0L) {
            userPreferencesRepository.setActiveDiceSetId(newSetId)
        }
    }

    fun requestDeleteConfirmation(diceSet: DiceSet) {
        _diceSetToDeleteConfirm.value = diceSet
    }

    fun cancelDeleteConfirmation() {
        _diceSetToDeleteConfirm.value = null
    }

    fun requestCopyConfirmation(diceSet: DiceSet) {
        _diceSetToCopyConfirm.value = diceSet
    }

    fun cancelCopyConfirmation() {
        _diceSetToCopyConfirm.value = null
    }

    fun confirmAndCopyDiceSet(diceSetToCopy: DiceSet) {
        viewModelScope.launch {
            val newName = "${diceSetToCopy.name} (Copy)"
            val newSet = diceSetToCopy.copy(
                id = 0,
                name = newName,
                isFavorite = false
            )
            diceSetDao.insert(newSet)
            _diceSetToCopyConfirm.value = null
        }
    }

    fun requestSetActiveConfirmation(diceSet: DiceSet) {
        _diceSetToSetActiveConfirm.value = diceSet
    }

    fun cancelSetActiveConfirmation() {
        _diceSetToSetActiveConfirm.value = null
    }

    fun activateDiceSet(diceSet: DiceSet) {
        if (diceSet.id != 0L) {
            viewModelScope.launch {
                userPreferencesRepository.setActiveDiceSetId(diceSet.id)
            }
        }
    }

    fun confirmSetActiveDiceSet(diceSetToActivate: DiceSet) {
        if (diceSetToActivate.id != 0L) {
            viewModelScope.launch {
                userPreferencesRepository.setActiveDiceSetId(diceSetToActivate.id)
                _diceSetToSetActiveConfirm.value = null
            }
        } else {
            _diceSetToSetActiveConfirm.value = null
        }
    }

    fun addDiceSet(name: String, diceConfigs: List<DiceConfig>) {
        viewModelScope.launch {
            val newDiceSet = DiceSet(name = name, diceConfigs = diceConfigs, isFavorite = false)
            diceSetDao.insert(newDiceSet)
        }
    }

    fun updateDiceSet(diceSet: DiceSet) {
        viewModelScope.launch {
            diceSetDao.update(diceSet)
        }
    }

    fun deleteDiceSet(diceSet: DiceSet) {
        viewModelScope.launch {
            val activeSetId = userPreferencesRepository.activeDiceSetIdFlow.firstOrNull()
            diceSetDao.delete(diceSet)
            if (_diceSetToDeleteConfirm.value?.id == diceSet.id) {
                _diceSetToDeleteConfirm.value = null
            }
            if (activeSetId == diceSet.id) {
                val remaining = diceSetDao.getAllDiceSets().first()
                if (remaining.isNotEmpty()) {
                    userPreferencesRepository.setActiveDiceSetId(remaining.first().id)
                } else {
                    userPreferencesRepository.clearActiveDiceSetId()
                }
            }
        }
    }

    fun toggleFavoriteStatus(diceSet: DiceSet) {
        viewModelScope.launch {
            val updatedSet = diceSet.copy(isFavorite = !diceSet.isFavorite)
            diceSetDao.update(updatedSet)
        }
    }
}
