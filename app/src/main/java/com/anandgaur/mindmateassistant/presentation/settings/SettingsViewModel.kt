package com.anandgaur.mindmateassistant.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anandgaur.mindmateassistant.domain.config.FeatureFlags
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceAvailability
import com.anandgaur.mindmateassistant.domain.network.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    val featureFlags: FeatureFlags,
    val networkMonitor: NetworkMonitor,
    private val onDeviceAvailability: OnDeviceAvailability
) : ViewModel() {

    val aiEnabled: StateFlow<Boolean> = featureFlags.aiEnabled
    val toolsEnabled: StateFlow<Boolean> = featureFlags.toolsEnabled
    val memoryEnabled: StateFlow<Boolean> = featureFlags.memoryEnabled
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _nanoAvailable = MutableStateFlow(onDeviceAvailability.isAvailableNow())
    val nanoAvailable: StateFlow<Boolean> = _nanoAvailable.asStateFlow()

    init {
        viewModelScope.launch { _nanoAvailable.value = onDeviceAvailability.refresh() }
    }

    fun setAi(enabled: Boolean) = featureFlags.setAiEnabled(enabled)
    fun setTools(enabled: Boolean) = featureFlags.setToolsEnabled(enabled)
    fun setMemory(enabled: Boolean) = featureFlags.setMemoryEnabled(enabled)
}
