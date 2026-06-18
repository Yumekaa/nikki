package app.lifelog.nikki.ui.screen.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.lifelog.nikki.presentation.history.DateHistoryDetailUi
import app.lifelog.nikki.presentation.history.DateHistoryItemUi
import app.lifelog.nikki.presentation.history.TagGenerationUiState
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
        selectedItem = uiState.selectedItem,
        bulkTagGeneration = uiState.bulkTagGeneration,
        onDateSelected = viewModel::onDateSelected,
        onBackToList = viewModel::onBackToList,
        onGenerateTagsClick = viewModel::onGenerateTagsClick,
        onGenerateMissingTagsClick = viewModel::onGenerateMissingTagsClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateHistoryContent(
    items: List<DateHistoryItemUi>,
    selectedItem: DateHistoryDetailUi?,
    bulkTagGeneration: TagGenerationUiState,
    onDateSelected: (LocalDate) -> Unit,
    onBackToList: () -> Unit,
    onGenerateTagsClick: () -> Unit,
    onGenerateMissingTagsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (selectedItem != null) {
                        TextButton(onClick = onBackToList) {
                            Text(text = "戻る")
                        }
                    }
                },
                title = {
                    Text(
                        text = if (selectedItem == null) "履歴" else "履歴詳細",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (selectedItem != null) {
            DateHistoryDetailContent(
                selectedItem = selectedItem,
                onGenerateTagsClick = onGenerateTagsClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else if (items.isEmpty()) {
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
                item {
                    BulkTagGenerationPanel(
                        tagGeneration = bulkTagGeneration,
                        onGenerateMissingTagsClick = onGenerateMissingTagsClick
                    )
                }
                items(
                    items = items,
                    key = { it.logDate.toString() }
                ) { item ->
                    HistoryDateRow(
                        item = item,
                        onClick = { onDateSelected(item.logDate) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun BulkTagGenerationPanel(
    tagGeneration: TagGenerationUiState,
    onGenerateMissingTagsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.End
    ) {
        Button(
            onClick = onGenerateMissingTagsClick,
            enabled = !tagGeneration.isGenerating,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary
            )
        ) {
            Text(text = "未生成タグをまとめて生成する")
        }
        tagGeneration.message?.let { message ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (tagGeneration.isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (tagGeneration.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun DateHistoryDetailContent(
    selectedItem: DateHistoryDetailUi,
    onGenerateTagsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
        }
        item {
            Text(
                text = selectedItem.logDate.format(DateFormatter),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        item {
            HistoryTagGenerationPanel(
                selectedItem = selectedItem,
                onGenerateTagsClick = onGenerateTagsClick
            )
        }
        items(
            items = selectedItem.messages,
            key = { it.id }
        ) { message ->
            HistoryMessageBubble(message = message)
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HistoryTagGenerationPanel(
    selectedItem: DateHistoryDetailUi,
    onGenerateTagsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "タグ",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                onClick = onGenerateTagsClick,
                enabled = !selectedItem.tagGeneration.isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            ) {
                Text(text = "タグ生成する")
            }
        }
        if (selectedItem.tags.isNotEmpty()) {
            HistoryTagRow(tags = selectedItem.tags)
        } else {
            Text(
                text = "まだタグはありません",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        selectedItem.tagGeneration.message?.let { message ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedItem.tagGeneration.isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedItem.tagGeneration.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 0.dp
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
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.messageCount}件",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = item.previewText.ifBlank { "本文なし" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.tags.isNotEmpty()) {
                HistoryTagRow(tags = item.tags)
            }
        }
    }
}

@Composable
private fun HistoryTagRow(
    tags: List<String>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    text = tag,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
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
                    messageCount = 2,
                    tags = listOf("#散歩", "#気分")
                ),
                DateHistoryItemUi(
                    logDate = LocalDate.parse("2026-04-27"),
                    previewText = "朝の散歩で少し気分が軽くなった。",
                    messageCount = 1,
                    tags = listOf("#朝")
                )
            ),
            selectedItem = null,
            bulkTagGeneration = TagGenerationUiState(),
            onDateSelected = {},
            onBackToList = {},
            onGenerateTagsClick = {},
            onGenerateMissingTagsClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DateHistoryDetailContentPreview() {
    LifeLogAppTheme {
        DateHistoryContent(
            items = emptyList(),
            selectedItem = DateHistoryDetailUi(
                logDate = LocalDate.parse("2026-04-28"),
                messages = listOf(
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
                )
            ),
            bulkTagGeneration = TagGenerationUiState(),
            onDateSelected = {},
            onBackToList = {},
            onGenerateTagsClick = {},
            onGenerateMissingTagsClick = {}
        )
    }
}
