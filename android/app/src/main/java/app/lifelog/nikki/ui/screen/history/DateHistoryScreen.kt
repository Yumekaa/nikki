package app.lifelog.nikki.ui.screen.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.lifelog.nikki.presentation.chat.TodayChatMessageRole
import app.lifelog.nikki.presentation.chat.TodayChatMessageUi
import app.lifelog.nikki.presentation.history.DateHistoryItemUi
import app.lifelog.nikki.presentation.history.DateHistoryViewModel
import app.lifelog.nikki.ui.theme.LifeLogAppTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateHistoryScreen(
    viewModel: DateHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    DateHistoryContent(
        items = uiState.items,
        selectedLogDate = uiState.selectedLogDate,
        selectedMessages = uiState.selectedMessages,
        onDateSelected = viewModel::onDateSelected,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateHistoryContent(
    items: List<DateHistoryItemUi>,
    selectedLogDate: LocalDate?,
    selectedMessages: List<TodayChatMessageUi>,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "履歴",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            EmptyHistoryState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }
                items(
                    items = items,
                    key = { it.logDate.toString() }
                ) { item ->
                    HistoryDateRow(
                        item = item,
                        selected = item.logDate == selectedLogDate,
                        onClick = { onDateSelected(item.logDate) }
                    )
                }
                if (selectedLogDate != null) {
                    item {
                        Text(
                            modifier = Modifier.padding(top = 10.dp),
                            text = selectedLogDate.format(DateFormatter),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    items(
                        items = selectedMessages,
                        key = { it.id }
                    ) { message ->
                        HistoryMessageBubble(message = message)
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
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "まだ履歴はありません",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HistoryDateRow(
    item: DateHistoryItemUi,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = if (selected) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.logDate.format(DateFormatter),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = contentColor
                )
                Text(
                    text = "${item.messageCount}件",
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor
                )
            }
            Text(
                text = item.previewText.ifBlank { "本文なし" },
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HistoryMessageBubble(
    message: TodayChatMessageUi,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == TodayChatMessageRole.User
    val bubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 304.dp),
            color = bubbleColor,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor
            )
        }
    }
}

private val DateFormatter: DateTimeFormatter = DateTimeFormatter
    .ofPattern("yyyy年M月d日 EEEE", Locale.JAPAN)

@Preview(showBackground = true)
@Composable
private fun DateHistoryContentPreview() {
    LifeLogAppTheme {
        DateHistoryContent(
            items = listOf(
                DateHistoryItemUi(
                    logDate = LocalDate.parse("2026-04-28"),
                    previewText = "昼に少し散歩した。",
                    messageCount = 2
                ),
                DateHistoryItemUi(
                    logDate = LocalDate.parse("2026-04-27"),
                    previewText = "朝の散歩で少し気分が軽くなった。",
                    messageCount = 1
                )
            ),
            selectedLogDate = LocalDate.parse("2026-04-28"),
            selectedMessages = listOf(
                TodayChatMessageUi(
                    id = "1",
                    role = TodayChatMessageRole.User,
                    text = "昼に少し散歩した。"
                ),
                TodayChatMessageUi(
                    id = "2",
                    role = TodayChatMessageRole.Assistant,
                    text = "外に出られたことを今日の小さな進展として残しておきます。"
                )
            ),
            onDateSelected = {}
        )
    }
}
