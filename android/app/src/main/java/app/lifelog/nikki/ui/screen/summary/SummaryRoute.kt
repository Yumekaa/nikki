package app.lifelog.nikki.ui.screen.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lifelog.nikki.presentation.summary.SummaryListViewModel

@Composable
fun SummaryRoute(
    viewModel: SummaryListViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SummaryScreen(
        items = uiState.items,
        selectedItem = uiState.selectedItem,
        summaryGeneration = uiState.summaryGeneration,
        onSummarySelected = viewModel::onSummarySelected,
        onBack = viewModel::onBackToList,
        onGenerateDailySummariesClick = viewModel::onGenerateDailySummariesClick,
        onGenerateWeeklySummaryClick = viewModel::onGenerateWeeklySummaryClick,
        onGenerateMonthlySummaryClick = viewModel::onGenerateMonthlySummaryClick,
        modifier = modifier
    )
}
