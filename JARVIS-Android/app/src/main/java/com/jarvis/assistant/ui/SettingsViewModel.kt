package com.jarvis.assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.local.datastore.AppSettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            collectSettings()
        }
    }

    private suspend fun collectSettings() {
        _uiState.value = SettingsUiState.Success(
            provider = AppSettingsStore.DEFAULT_PROVIDER,
            model = AppSettingsStore.DEFAULT_MODEL,
            offlineMode = false,
            wakeWordEnabled = true,
            darkTheme = true,
        )
    }

    fun updateUiState(state: SettingsUiState) {
        _uiState.value = state
    }
}

sealed class SettingsUiState {
    object Loading : SettingsUiState()
    data class Success(
        val provider: String,
        val model: String,
        val offlineMode: Boolean,
        val wakeWordEnabled: Boolean,
        val darkTheme: Boolean,
    ) : SettingsUiState()
}
