package app.lifelog.nikki.ui.screen.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lifelog.nikki.presentation.chat.TodayChatViewModel

@Composable
fun TodayChatRoute(
    viewModel: TodayChatViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TodayChatScreen(
        logDate = uiState.logDate,
        messages = uiState.messages,
        inputText = uiState.inputText,
        replyNotRequired = uiState.replyNotRequired,
        aiErrorMessage = uiState.aiErrorMessage,
        isAiLoading = uiState.isAiLoading,
        onInputTextChange = viewModel::onInputTextChange,
        onReplyNotRequiredChange = viewModel::onReplyNotRequiredChange,
        onSendClick = viewModel::onSendClick,
        modifier = modifier
    )
}
