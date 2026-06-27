package app.lifelog.nikki.ui.screen.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.lifelog.nikki.domain.model.LogDateDefaults
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import app.lifelog.nikki.ui.component.NikkiMessageBubble
import app.lifelog.nikki.ui.format.formatNikkiFullDate
import app.lifelog.nikki.ui.theme.LifeLogAppTheme
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayChatScreen(
    logDate: LocalDate = LocalDate.now(ZoneId.of(LogDateDefaults.DEFAULT_LOG_DATE_ZONE_ID)),
    messages: List<TodayChatMessageUi> = emptyList(),
    inputText: String,
    replyNotRequired: Boolean,
    aiErrorMessage: String?,
    isAiLoading: Boolean = false,
    onInputTextChange: (String) -> Unit,
    onReplyNotRequiredChange: (Boolean) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val messageListState = rememberLazyListState()

    LaunchedEffect(messages.size, isAiLoading) {
        if (messages.isNotEmpty() || isAiLoading) {
            val lastItemIndex = messages.size + if (isAiLoading) 2 else 1
            messageListState.animateScrollToItem(lastItemIndex)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "今日",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = logDate.formatNikkiFullDate(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            ChatInputBar(
                text = inputText,
                replyNotRequired = replyNotRequired,
                aiErrorMessage = aiErrorMessage,
                onTextChange = onInputTextChange,
                onReplyNotRequiredChange = onReplyNotRequiredChange,
                onSendClick = onSendClick
            )
        }
    ) { innerPadding ->
        if (messages.isEmpty()) {
            EmptyChatState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
            )
        } else {
            LazyColumn(
                state = messageListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                reverseLayout = false
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }
                items(
                    items = messages,
                    key = { it.id }
                ) { message ->
                    NikkiMessageBubble(message = message)
                }
                if (isAiLoading) {
                    item {
                        AiLoadingBubble()
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun EmptyChatState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "まだ今日のログはありません",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = "いま残したいことを短く書けます",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AiLoadingBubble(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "返答を考えています…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    replyNotRequired: Boolean,
    aiErrorMessage: String?,
    onTextChange: (String) -> Unit,
    onReplyNotRequiredChange: (Boolean) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (aiErrorMessage != null) {
                Text(
                    text = aiErrorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "返信不要",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (replyNotRequired) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Switch(
                        checked = replyNotRequired,
                        onCheckedChange = onReplyNotRequiredChange
                    )
                }
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = {
                        Text(text = "今日のこと")
                    },
                    minLines = 1,
                    maxLines = 4,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(8.dp)
                )
                Button(
                    enabled = text.isNotBlank(),
                    shape = RoundedCornerShape(8.dp),
                    onClick = onSendClick
                ) {
                    Text(
                        text = "送信",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayChatScreenEmptyPreview() {
    var inputText by remember { mutableStateOf("") }
    var replyNotRequired by remember { mutableStateOf(false) }

    LifeLogAppTheme {
        TodayChatScreen(
            logDate = LocalDate.parse("2026-04-27"),
            inputText = inputText,
            replyNotRequired = replyNotRequired,
            aiErrorMessage = null,
            onInputTextChange = { inputText = it },
            onReplyNotRequiredChange = { replyNotRequired = it },
            onSendClick = { inputText = "" }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayChatScreenMessagesPreview() {
    var inputText by remember { mutableStateOf("") }
    var replyNotRequired by remember { mutableStateOf(true) }

    LifeLogAppTheme {
        TodayChatScreen(
            logDate = LocalDate.parse("2026-04-27"),
            messages = listOf(
                TodayChatMessageUi(
                    id = "1",
                    role = TodayChatMessageRole.User,
                    text = "朝の散歩で少し気分が軽くなった。"
                ),
                TodayChatMessageUi(
                    id = "2",
                    role = TodayChatMessageRole.Assistant,
                    text = "いい始まりですね。あとで今日の小さな変化として見返せそうです。"
                )
            ),
            inputText = inputText,
            replyNotRequired = replyNotRequired,
            aiErrorMessage = "AI応答に失敗しました。ログは保存済みです。",
            onInputTextChange = { inputText = it },
            onReplyNotRequiredChange = { replyNotRequired = it },
            onSendClick = { inputText = "" }
        )
    }
}
