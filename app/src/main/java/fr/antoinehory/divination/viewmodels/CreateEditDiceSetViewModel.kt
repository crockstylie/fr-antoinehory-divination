package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.R
import fr.antoinehory.divination.data.database.dao.DiceSetDao
import fr.antoinehory.divination.data.model.DiceConfig
import fr.antoinehory.divination.data.model.DiceSet
import fr.antoinehory.divination.data.model.DiceType
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.navigation.AppDestinations
import fr.antoinehory.divination.ui.common.StringProvider
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Maximum count for a single type of dice in a configuration within the ViewModel.
 */
const val MAX_DICE_COUNT_VM = 1000

/**
 * Maximum total count of all dice within a single dice set.
 */
const val MAX_TOTAL_DICE_IN_SET = 1000

/**
 * Sealed interface for UI events that the ViewModel can send to the Screen.
 */
sealed interface UiEvent {
    data class ShowToast(val messageResId: Int, val args: List<Any> = emptyList()) : UiEvent
}

/**
 * ViewModel for the screen used to create or edit a [DiceSet].
 */
@HiltViewModel
class CreateEditDiceSetViewModel @Inject constructor(
    private val stringProvider: StringProvider,
    private val diceSetDao: DiceSetDao,
    savedStateHandle: SavedStateHandle,
    private val dispatchers: AppDispatchers
) : ViewModel() {

    private val diceSetId: Long? = savedStateHandle.get<String>(AppDestinations.DICE_SET_ID_ARG)?.toLongOrNull()

    private val _isLoading = MutableStateFlow(diceSetId != null)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _setName = MutableStateFlow("")
    val setName: StateFlow<String> = _setName.asStateFlow()

    private val _diceConfigs = MutableStateFlow<List<DiceConfig>>(emptyList())
    val diceConfigs: StateFlow<List<DiceConfig>> = _diceConfigs.asStateFlow()

    private val _saveError = MutableStateFlow<Int?>(null)
    val saveError: StateFlow<Int?> = _saveError.asStateFlow()

    private val _currentDiceTypeForInput = MutableStateFlow(DiceType.D6)
    val currentDiceTypeForInput: StateFlow<DiceType> = _currentDiceTypeForInput.asStateFlow()

    private val _currentDiceCountStringForInput = MutableStateFlow("1")
    val currentDiceCountStringForInput: StateFlow<String> = _currentDiceCountStringForInput.asStateFlow()

    private val _editingConfigIndex = MutableStateFlow<Int?>(null)
    val editingConfigIndex: StateFlow<Int?> = _editingConfigIndex.asStateFlow()

    private val _uiEvents = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvents: Flow<UiEvent> = _uiEvents.receiveAsFlow()

    private val _navigateBackEvent = Channel<Unit>(Channel.BUFFERED)
    val navigateBackEvent: Flow<Unit> = _navigateBackEvent.receiveAsFlow()

    private var originalDiceSetForEdit: DiceSet? = null

    init {
        if (diceSetId != null) {
            loadDiceSet(diceSetId)
        } else {
            _setName.value = stringProvider.getString(R.string.default_new_dice_set_name)
            prepareForNewConfig()
        }
    }

    private fun loadDiceSet(id: Long) {
        viewModelScope.launch {
            try {
                val loadedSet = withContext(dispatchers.io) {
                    diceSetDao.getDiceSetByIdBlocking(id)
                }
                if (loadedSet != null) {
                    originalDiceSetForEdit = loadedSet
                    _setName.value = loadedSet.name
                    _diceConfigs.value = loadedSet.diceConfigs
                    prepareForNewConfig()
                } else {
                    _uiEvents.send(UiEvent.ShowToast(R.string.error_active_set_not_found))
                    _navigateBackEvent.send(Unit)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateSetName(newName: String) {
        _setName.value = newName
        if (newName.isNotBlank() && _saveError.value == R.string.error_set_name_empty) {
            _saveError.value = null
        }
    }

    fun updateDiceTypeForInput(newType: DiceType) {
        _currentDiceTypeForInput.value = newType
    }

    fun updateDiceCountStringForInput(newString: String) {
        if (newString.isEmpty()) {
            _currentDiceCountStringForInput.value = ""
        } else if (newString.all { it.isDigit() }) {
            val countAsLong = newString.toLongOrNull()
            _currentDiceCountStringForInput.value = if (countAsLong != null && countAsLong <= MAX_DICE_COUNT_VM) {
                newString
            } else {
                MAX_DICE_COUNT_VM.toString()
            }
        }
    }

    fun prepareForNewConfig() {
        _currentDiceTypeForInput.value = DiceType.D6
        _currentDiceCountStringForInput.value = "1"
        _editingConfigIndex.value = null
    }

    fun prepareToEditConfig(index: Int) {
        if (index >= 0 && index < _diceConfigs.value.size) {
            val configToEdit = _diceConfigs.value[index]
            _editingConfigIndex.value = index
            _currentDiceTypeForInput.value = configToEdit.diceType
            _currentDiceCountStringForInput.value = configToEdit.count.toString()
        }
    }

    fun cancelConfigInput() {
        prepareForNewConfig()
    }

    fun submitDiceConfig(): Boolean {
        val countString = _currentDiceCountStringForInput.value
        val count = countString.toIntOrNull()

        if (count == null || count <= 0) {
            viewModelScope.launch { _uiEvents.send(UiEvent.ShowToast(R.string.error_invalid_dice_count)) }
            return false
        }
        if (count > MAX_DICE_COUNT_VM) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_DICE_COUNT_VM)))
            }
            return false
        }

        val typeToSubmit = _currentDiceTypeForInput.value
        val indexBeingEdited = _editingConfigIndex.value

        val projectedList = _diceConfigs.value.toMutableList()
        if (indexBeingEdited != null) {
            if (indexBeingEdited >= 0 && indexBeingEdited < projectedList.size) {
                val otherConfigWithNewTypeIndex = projectedList.indexOfFirst {
                    it.diceType == typeToSubmit && projectedList.indexOf(it) != indexBeingEdited
                }
                if (otherConfigWithNewTypeIndex != -1) {
                    val targetConfig = projectedList[otherConfigWithNewTypeIndex]
                    val mergedCount = (targetConfig.count + count).coerceAtMost(MAX_DICE_COUNT_VM)
                    projectedList[otherConfigWithNewTypeIndex] = targetConfig.copy(count = mergedCount)
                    projectedList.removeAt(indexBeingEdited)
                } else {
                    projectedList[indexBeingEdited] = projectedList[indexBeingEdited].copy(
                        diceType = typeToSubmit,
                        count = count
                    )
                }
            }
        } else {
            val existingConfigIndex = projectedList.indexOfFirst { it.diceType == typeToSubmit }
            if (existingConfigIndex != -1) {
                val existingConfig = projectedList[existingConfigIndex]
                val newTotalCount = (existingConfig.count + count).coerceAtMost(MAX_DICE_COUNT_VM)
                projectedList[existingConfigIndex] = existingConfig.copy(count = newTotalCount)
            } else {
                projectedList.add(DiceConfig(diceType = typeToSubmit, count = count))
            }
        }

        val potentialNewTotalDiceInSet = projectedList.sumOf { it.count }
        if (potentialNewTotalDiceInSet > MAX_TOTAL_DICE_IN_SET) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_TOTAL_DICE_IN_SET)))
            }
            return false
        }

        _diceConfigs.value = projectedList

        if (_saveError.value == R.string.error_no_dice_configs || _saveError.value == R.string.error_max_dice_count_exceeded) {
            _saveError.value = null
        }
        prepareForNewConfig()
        return true
    }

    fun removeDiceConfig(index: Int) {
        _diceConfigs.update { currentList ->
            if (index >= 0 && index < currentList.size) {
                currentList.toMutableList().apply { removeAt(index) }
            } else {
                currentList
            }
        }
    }

    fun incrementDiceCount(index: Int) {
        _diceConfigs.update { currentList ->
            if (index >= 0 && index < currentList.size) {
                val config = currentList[index]
                val currentTotalWithoutThisConfig = currentList.filterIndexed { i, _ -> i != index }.sumOf { it.count }

                if (config.count < MAX_DICE_COUNT_VM && (currentTotalWithoutThisConfig + config.count + 1) <= MAX_TOTAL_DICE_IN_SET) {
                    currentList.toMutableList().apply { this[index] = config.copy(count = config.count + 1) }
                } else {
                    val limit = if (config.count >= MAX_DICE_COUNT_VM) MAX_DICE_COUNT_VM else MAX_TOTAL_DICE_IN_SET
                    viewModelScope.launch {
                        _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(limit)))
                    }
                    currentList
                }
            } else {
                currentList
            }
        }
    }

    fun decrementDiceCount(index: Int) {
        _diceConfigs.update { currentList ->
            if (index >= 0 && index < currentList.size) {
                val config = currentList[index]
                if (config.count > 1) {
                    currentList.toMutableList().apply { this[index] = config.copy(count = config.count - 1) }
                } else {
                    currentList
                }
            } else {
                currentList
            }
        }
    }

    fun setDiceCountForType(diceType: DiceType, count: Int): Boolean {
        if (count <= 0) {
            _diceConfigs.update { currentList ->
                currentList.filterNot { it.diceType == diceType }
            }
            return true
        }
        if (count > MAX_DICE_COUNT_VM) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_DICE_COUNT_VM)))
            }
            return false
        }
        val currentList = _diceConfigs.value
        val otherTotal = currentList.filter { it.diceType != diceType }.sumOf { it.count }
        if (otherTotal + count > MAX_TOTAL_DICE_IN_SET) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_TOTAL_DICE_IN_SET)))
            }
            return false
        }

        val updatedList = currentList.toMutableList()
        val existingIdx = updatedList.indexOfFirst { it.diceType == diceType }
        if (existingIdx >= 0) {
            updatedList[existingIdx] = updatedList[existingIdx].copy(count = count)
        } else {
            updatedList.add(DiceConfig(diceType = diceType, count = count))
        }
        _diceConfigs.value = updatedList.sortedBy { it.diceType.ordinal }
        if (_saveError.value == R.string.error_no_dice_configs || _saveError.value == R.string.error_max_dice_count_exceeded) {
            _saveError.value = null
        }
        return true
    }

    fun incrementDiceType(diceType: DiceType): Boolean {
        val currentCount = _diceConfigs.value.firstOrNull { it.diceType == diceType }?.count ?: 0
        return setDiceCountForType(diceType, currentCount + 1)
    }

    fun decrementDiceType(diceType: DiceType): Boolean {
        val currentCount = _diceConfigs.value.firstOrNull { it.diceType == diceType }?.count ?: 0
        if (currentCount <= 0) return false
        return setDiceCountForType(diceType, currentCount - 1)
    }

    fun applyPreset(configs: List<DiceConfig>) {
        val cleaned = configs.filter { it.count > 0 }
        val total = cleaned.sumOf { it.count }
        if (total > MAX_TOTAL_DICE_IN_SET) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_TOTAL_DICE_IN_SET)))
            }
            return
        }
        _diceConfigs.value = cleaned.sortedBy { it.diceType.ordinal }
        if (_saveError.value == R.string.error_no_dice_configs || _saveError.value == R.string.error_max_dice_count_exceeded) {
            _saveError.value = null
        }
    }

    fun saveDiceSet() {
        if (_isLoading.value) return

        val nameToSave = _setName.value.trim()
        val configsToSave = _diceConfigs.value

        if (nameToSave.isBlank()) {
            _saveError.value = R.string.error_set_name_empty
            return
        }
        if (configsToSave.isEmpty()) {
            _saveError.value = R.string.error_no_dice_configs
            return
        }

        val totalDiceInSet = configsToSave.sumOf { it.count }
        if (totalDiceInSet > MAX_TOTAL_DICE_IN_SET) {
            _saveError.value = R.string.error_max_dice_count_exceeded
            viewModelScope.launch {
                _uiEvents.send(UiEvent.ShowToast(R.string.error_max_dice_count_exceeded, listOf(MAX_TOTAL_DICE_IN_SET)))
            }
            return
        }

        val isNewSet = diceSetId == null
        val existingSet = originalDiceSetForEdit
        if (!isNewSet && existingSet == null) {
            viewModelScope.launch { _uiEvents.send(UiEvent.ShowToast(R.string.error_active_set_not_found)) }
            return
        }

        _saveError.value = null

        viewModelScope.launch {
            val setToPersist = if (isNewSet) {
                DiceSet(name = nameToSave, diceConfigs = configsToSave, isFavorite = false)
            } else {
                existingSet!!.copy(
                    name = nameToSave,
                    diceConfigs = configsToSave
                )
            }

            withContext(dispatchers.io) {
                if (isNewSet) {
                    diceSetDao.insert(setToPersist)
                } else {
                    diceSetDao.update(setToPersist)
                }
            }
            _navigateBackEvent.send(Unit)
        }
    }
}
