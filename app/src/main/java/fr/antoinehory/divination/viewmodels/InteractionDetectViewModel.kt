package fr.antoinehory.divination.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.antoinehory.divination.data.model.InteractionMode
import fr.antoinehory.divination.data.model.InteractionPreferences
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for orchestrating interaction detection and hardware entropy collection
 * based on user preferences and active screen lifecycle state.
 */
@HiltViewModel
class InteractionDetectViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val shakeDetector: ShakeDetector,
    private val tapDetector: TapDetector,
    private val entropyCollector: EntropyCollector
) : ViewModel() {

    val interactionPreferences: StateFlow<InteractionPreferences> =
        userPreferencesRepository.interactionPreferencesFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = InteractionPreferences()
            )

    private val _interactionTriggered = MutableSharedFlow<InteractionEvent>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val interactionTriggered: SharedFlow<InteractionEvent> = _interactionTriggered.asSharedFlow()

    private var shakeJob: Job? = null
    private var tapJob: Job? = null
    private var isShakeRegistered = false
    private var isTapRegistered = false
    private var isEntropyRegistered = false

    private val _isShakeAvailable = MutableStateFlow(false)
    val isShakeAvailable: StateFlow<Boolean> = _isShakeAvailable.asStateFlow()

    private val _isDetectionActive = MutableStateFlow(false)

    private var isProcessingGlobalInteraction = false
    private val globalInteractionCooldownMs = 500L

    init {
        viewModelScope.launch {
            shakeDetector.isAccelerometerAvailable.collect { available ->
                _isShakeAvailable.value = available
                if (!available && interactionPreferences.value.activeInteractionMode == InteractionMode.SHAKE) {
                    setActiveInteractionMode(InteractionMode.TAP)
                }
            }
        }

        viewModelScope.launch {
            combine(interactionPreferences, _isDetectionActive, _isShakeAvailable) { prefs, active, shakeAvailable ->
                Triple(prefs, active, shakeAvailable)
            }.collect { (prefs, active, shakeAvailable) ->
                updateListeners(prefs, active, shakeAvailable)
            }
        }
    }

    /**
     * Enables or disables active sensor/tap detection and entropy sampling for this screen (e.g. tied to RESUMED/PAUSED lifecycle).
     */
    fun setDetectionActive(active: Boolean) {
        _isDetectionActive.value = active
    }

    private fun updateListeners(
        prefs: InteractionPreferences,
        isActive: Boolean,
        shakeAvailable: Boolean
    ) {
        if (!isActive) {
            stopEntropyListening()
            stopShakeListener()
            stopTapListener()
            return
        }

        startEntropyListening()
        val shouldUseShake = prefs.activeInteractionMode == InteractionMode.SHAKE && shakeAvailable
        if (shouldUseShake) {
            stopTapListener()
            startShakeListener()
        } else {
            stopShakeListener()
            startTapListener()
        }
    }

    private fun startEntropyListening() {
        if (!isEntropyRegistered) {
            entropyCollector.startListening()
            isEntropyRegistered = true
        }
    }

    private fun stopEntropyListening() {
        if (isEntropyRegistered) {
            entropyCollector.stopListening()
            isEntropyRegistered = false
        }
    }

    private fun startShakeListener() {
        if (!isShakeRegistered) {
            shakeDetector.registerListener()
            isShakeRegistered = true
        }
        if (shakeJob == null || shakeJob?.isActive == false) {
            shakeJob = viewModelScope.launch {
                shakeDetector.interactionDetected.collect { event ->
                    handleDetectedInteraction(event, shakeDetector::completeInteractionProcessing)
                }
            }
        }
    }

    private fun stopShakeListener() {
        shakeJob?.cancel()
        shakeJob = null
        if (isShakeRegistered) {
            shakeDetector.unregisterListener()
            isShakeRegistered = false
        }
    }

    private fun startTapListener() {
        if (!isTapRegistered) {
            tapDetector.registerListener()
            isTapRegistered = true
        }
        if (tapJob == null || tapJob?.isActive == false) {
            tapJob = viewModelScope.launch {
                tapDetector.interactionDetected.collect { event ->
                    handleDetectedInteraction(event, tapDetector::completeInteractionProcessing)
                }
            }
        }
    }

    private fun stopTapListener() {
        tapJob?.cancel()
        tapJob = null
        if (isTapRegistered) {
            tapDetector.unregisterListener()
            isTapRegistered = false
        }
    }

    private suspend fun handleDetectedInteraction(event: InteractionEvent, onProcessedCallback: () -> Unit) {
        if (!isProcessingGlobalInteraction) {
            isProcessingGlobalInteraction = true
            _interactionTriggered.tryEmit(event)
            onProcessedCallback()
            delay(globalInteractionCooldownMs)
            isProcessingGlobalInteraction = false
        } else {
            onProcessedCallback()
        }
    }

    fun setActiveInteractionMode(mode: InteractionMode) {
        viewModelScope.launch {
            if (mode == InteractionMode.SHAKE && !_isShakeAvailable.value) {
                return@launch
            }
            userPreferencesRepository.updateActiveInteractionMode(mode)
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateHapticEnabled(enabled)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateSoundEnabled(enabled)
        }
    }

    fun userTappedScreen(
        touchX: Float = 0f,
        touchY: Float = 0f,
        pressDurationMs: Long = 0L
    ) {
        if (_isDetectionActive.value) {
            tapDetector.onScreenTapped(
                touchX = touchX,
                touchY = touchY,
                pressDurationMs = pressDurationMs
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopEntropyListening()
        stopShakeListener()
        stopTapListener()
    }
}
