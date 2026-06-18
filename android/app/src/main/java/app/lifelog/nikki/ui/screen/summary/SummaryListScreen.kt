package app.lifelog.nikki.ui.screen.summary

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.lifelog.nikki.presentation.summary.SummaryGenerationUiState
import app.lifelog.nikki.presentation.summary.SummaryListItemUi
import app.lifelog.nikki.presentation.summary.SummaryListViewModel
import app.lifelog.nikki.presentation.summary.SummaryMetricGroupUi
import app.lifelog.nikki.presentation.summary.SummaryMetricItemUi
import app.lifelog.nikki.presentation.summary.SummarySectionUi
import app.lifelog.nikki.ui.theme.LifeLogAppTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryListScreen(
    viewModel: SummaryListViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedItem = uiState.selectedItem

    if (selectedItem == null) {
        SummaryListContent(
            items = uiState.items,
            summaryGeneration = uiState.summaryGeneration,
            onSummarySelected = viewModel::onSummarySelected,
            onGenerateDailySummariesClick = viewModel::onGenerateDailySummariesClick,
            onGenerateWeeklySummaryClick = viewModel::onGenerateWeeklySummaryClick,
            onGenerateMonthlySummaryClick = viewModel::onGenerateMonthlySummaryClick,
            modifier = modifier
        )
    } else {
        SummaryDetailContent(
            item = selectedItem,
            onBack = viewModel::onBackToList,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryListContent(
    items: List<SummaryListItemUi>,
    summaryGeneration: SummaryGenerationUiState,
    onSummarySelected: (String) -> Unit,
    onGenerateDailySummariesClick: () -> Unit,
    onGenerateWeeklySummaryClick: () -> Unit,
    onGenerateMonthlySummaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isGenerationMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "サマリー",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    Box {
                        Button(
                            onClick = { isGenerationMenuExpanded = true },
                            enabled = !summaryGeneration.isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        ) {
                            Text(text = "サマリー生成する")
                        }
                        DropdownMenu(
                            expanded = isGenerationMenuExpanded,
                            onDismissRequest = { isGenerationMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(text = "日次サマリー生成する") },
                                onClick = {
                                    isGenerationMenuExpanded = false
                                    onGenerateDailySummariesClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(text = "週次サマリー生成する") },
                                onClick = {
                                    isGenerationMenuExpanded = false
                                    onGenerateWeeklySummaryClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(text = "月次サマリー生成する") },
                                onClick = {
                                    isGenerationMenuExpanded = false
                                    onGenerateMonthlySummaryClick()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SummaryGenerationStatus(
                summaryGeneration = summaryGeneration,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (items.isEmpty()) {
                EmptySummaryState(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    items(
                        items = items,
                        key = { it.id }
                    ) { item ->
                        SummaryRow(
                            item = item,
                            onClick = { onSummarySelected(item.id) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryGenerationStatus(
    summaryGeneration: SummaryGenerationUiState,
    modifier: Modifier = Modifier
) {
    summaryGeneration.message?.let { message ->
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (summaryGeneration.isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (summaryGeneration.isError) {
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
private fun EmptySummaryState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "まだサマリーはありません",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryRow(
    item: SummaryListItemUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.periodStartLogDate.format(DateFormatter),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.summaryTypeLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.bodyPreview.ifBlank { "本文なし" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.aiComment.isNullOrBlank()) {
                Text(
                    text = item.aiComment,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryDetailContent(
    item: SummaryListItemUi,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "サマリー詳細",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = "戻る")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.periodStartLogDate.format(DateFormatter),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = item.summaryTypeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                DetailSection(
                    title = "本文",
                    body = item.body.ifBlank { "本文なし" }
                )
            }
            item {
                DetailSection(
                    title = "AIコメント",
                    body = item.aiComment?.takeIf { it.isNotBlank() } ?: "コメントなし"
                )
            }
            if (item.sections.isNotEmpty()) {
                item {
                    SummarySections(sections = item.sections)
                }
            }
            item {
                SummaryMetricSection(
                    metricGroups = item.metrics
                )
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SummarySections(
    sections: List<SummarySectionUi>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        sections.forEach { section ->
            DetailSection(
                title = section.title,
                body = section.body
            )
        }
    }
}

@Composable
private fun SummaryMetricSection(
    metricGroups: List<SummaryMetricGroupUi>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "集計",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (metricGroups.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp),
                tonalElevation = 1.dp
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    text = "集計はまだありません",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            metricGroups.forEach { group ->
                MetricGroupBlock(group = group)
            }
        }
    }
}

@Composable
private fun MetricGroupBlock(
    group: SummaryMetricGroupUi,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            group.items.forEach { item ->
                MetricRow(item = item)
            }
        }
    }
}

@Composable
private fun MetricRow(
    item: SummaryMetricItemUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = item.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            modifier = Modifier.padding(start = 12.dp),
            text = item.valueText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DetailSection(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(8.dp),
            tonalElevation = 1.dp
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private val DateFormatter: DateTimeFormatter = DateTimeFormatter
    .ofPattern("yyyy年M月d日 EEEE", Locale.JAPAN)

@Preview(showBackground = true)
@Composable
private fun SummaryListContentPreview() {
    LifeLogAppTheme {
        SummaryListContent(
            items = listOf(
                SummaryListItemUi(
                    id = "summary-1",
                    summaryType = "daily",
                    summaryTypeLabel = "日次サマリー",
                    periodStartLogDate = LocalDate.parse("2026-04-27"),
                    periodEndLogDate = LocalDate.parse("2026-04-27"),
                    bodyPreview = "この日のログ: 朝の散歩で少し気分が軽くなった。",
                    body = "この日のログ: 朝の散歩で少し気分が軽くなった。",
                    aiComment = "小さな変化が残っている日です。",
                    metrics = listOf(
                        SummaryMetricGroupUi(
                            title = "タグ",
                            items = listOf(
                                SummaryMetricItemUi(label = "#散歩", valueText = "2"),
                                SummaryMetricItemUi(label = "#気分転換", valueText = "1")
                            )
                        )
                    )
                )
            ),
            summaryGeneration = SummaryGenerationUiState(),
            onSummarySelected = {},
            onGenerateDailySummariesClick = {},
            onGenerateWeeklySummaryClick = {},
            onGenerateMonthlySummaryClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SummaryDetailContentPreview() {
    LifeLogAppTheme {
        SummaryDetailContent(
            item = SummaryListItemUi(
                id = "summary-1",
                summaryType = "daily",
                summaryTypeLabel = "日次サマリー",
                periodStartLogDate = LocalDate.parse("2026-04-27"),
                periodEndLogDate = LocalDate.parse("2026-04-27"),
                bodyPreview = "この日のログ: 朝の散歩で少し気分が軽くなった。",
                body = "この日のログ:\n- 朝の散歩で少し気分が軽くなった。",
                aiComment = "小さな変化が残っている日です。",
                metrics = listOf(
                    SummaryMetricGroupUi(
                        title = "タグ",
                        items = listOf(
                            SummaryMetricItemUi(label = "#散歩", valueText = "2"),
                            SummaryMetricItemUi(label = "#気分転換", valueText = "1")
                        )
                    )
                )
            ),
            onBack = {}
        )
    }
}
