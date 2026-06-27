package app.lifelog.nikki.ui.screen.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lifelog.nikki.presentation.history.DateHistoryViewModel

@Composable
fun DateHistoryRoute(
    viewModel: DateHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DateHistoryScreen(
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
