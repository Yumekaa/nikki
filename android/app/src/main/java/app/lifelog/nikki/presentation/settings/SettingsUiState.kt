package app.lifelog.nikki.presentation.settings

import app.lifelog.nikki.domain.model.PromptProfile
import app.lifelog.nikki.domain.model.PromptProfiles

data class SettingsUiState(
    val selectedChatPromptProfileId: String = PromptProfiles.ChatFriendlyDefault.id,
    val chatPromptProfiles: List<PromptProfile> = PromptProfiles.ChatProfiles,
    val savedChatSystemPrompt: String = PromptProfiles.DefaultChatSystemPrompt,
    val draftChatSystemPrompt: String = PromptProfiles.DefaultChatSystemPrompt
) {
    val hasUnsavedChatSystemPrompt: Boolean =
        draftChatSystemPrompt != savedChatSystemPrompt

    val canSaveChatSystemPrompt: Boolean =
        hasUnsavedChatSystemPrompt && draftChatSystemPrompt.isNotBlank()
}
