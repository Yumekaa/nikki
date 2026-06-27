package app.lifelog.nikki.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lifelog.nikki.presentation.settings.SettingsViewModel

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        selectedChatPromptProfileId = uiState.selectedChatPromptProfileId,
        chatPromptProfiles = uiState.chatPromptProfiles,
        draftChatSystemPrompt = uiState.draftChatSystemPrompt,
        hasUnsavedChatSystemPrompt = uiState.hasUnsavedChatSystemPrompt,
        canSaveChatSystemPrompt = uiState.canSaveChatSystemPrompt,
        onChatPromptProfileSelected = viewModel::onChatPromptProfileSelected,
        onChatSystemPromptChange = viewModel::onChatSystemPromptChange,
        onResetChatSystemPromptClick = viewModel::onResetChatSystemPromptClick,
        onSaveChatSystemPromptClick = viewModel::onSaveChatSystemPromptClick,
        modifier = modifier
    )
}
