package app.lifelog.nikki.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.lifelog.nikki.domain.model.PromptProfiles
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val promptProfileRepository: PromptProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        viewModelScope.launch {
            promptProfileRepository.observeSelectedChatPromptProfileId().collect { promptProfileId ->
                _uiState.update { state ->
                    state.copy(selectedChatPromptProfileId = promptProfileId)
                }
            }
        }
        viewModelScope.launch {
            promptProfileRepository.observeChatSystemPrompt().collect { systemPrompt ->
                _uiState.update { state ->
                    state.copy(chatSystemPrompt = systemPrompt)
                }
            }
        }
    }

    fun onChatPromptProfileSelected(promptProfileId: String) {
        viewModelScope.launch {
            promptProfileRepository.saveSelectedChatPromptProfileId(promptProfileId)
        }
    }

    fun onChatSystemPromptChange(systemPrompt: String) {
        viewModelScope.launch {
            promptProfileRepository.saveChatSystemPrompt(systemPrompt)
        }
    }

    fun onResetChatSystemPromptClick() {
        viewModelScope.launch {
            promptProfileRepository.saveChatSystemPrompt(PromptProfiles.DefaultChatSystemPrompt)
        }
    }
}

class SettingsViewModelFactory(
    private val promptProfileRepository: PromptProfileRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(
                promptProfileRepository = promptProfileRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
