package app.lifelog.nikki.presentation.settings

import app.lifelog.nikki.domain.model.PromptProfile
import app.lifelog.nikki.domain.model.PromptProfiles

data class SettingsUiState(
    val selectedChatPromptProfileId: String = PromptProfiles.ChatFriendlyDefault.id,
    val chatPromptProfiles: List<PromptProfile> = PromptProfiles.ChatProfiles,
    val chatSystemPrompt: String = PromptProfiles.DefaultChatSystemPrompt
)
