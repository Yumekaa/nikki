package app.lifelog.nikki.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import app.lifelog.nikki.app.NikkiAppContainer
import app.lifelog.nikki.presentation.chat.TodayChatViewModel
import app.lifelog.nikki.presentation.history.DateHistoryViewModel
import app.lifelog.nikki.presentation.settings.SettingsViewModel
import app.lifelog.nikki.presentation.summary.SummaryListViewModel
import app.lifelog.nikki.ui.navigation.NikkiAppState
import app.lifelog.nikki.ui.navigation.NikkiBackAction
import app.lifelog.nikki.ui.navigation.NikkiDestination
import app.lifelog.nikki.ui.navigation.rememberNikkiAppState
import app.lifelog.nikki.ui.screen.chat.TodayChatScreen
import app.lifelog.nikki.ui.screen.history.DateHistoryScreen
import app.lifelog.nikki.ui.screen.settings.SettingsScreen
import app.lifelog.nikki.ui.screen.summary.SummaryListScreen

@Composable
fun NikkiApp(
    container: NikkiAppContainer,
    modifier: Modifier = Modifier,
    appState: NikkiAppState = rememberNikkiAppState()
) {
    val todayChatViewModel: TodayChatViewModel = viewModel(
        factory = container.todayChatViewModelFactory
    )
    val dateHistoryViewModel: DateHistoryViewModel = viewModel(
        factory = container.dateHistoryViewModelFactory
    )
    val summaryListViewModel: SummaryListViewModel = viewModel(
        factory = container.summaryListViewModelFactory
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = container.settingsViewModelFactory
    )

    NikkiAppContent(
        appState = appState,
        todayChatViewModel = todayChatViewModel,
        dateHistoryViewModel = dateHistoryViewModel,
        summaryListViewModel = summaryListViewModel,
        settingsViewModel = settingsViewModel,
        modifier = modifier
    )
}

@Composable
fun NikkiAppContent(
    appState: NikkiAppState,
    todayChatViewModel: TodayChatViewModel,
    dateHistoryViewModel: DateHistoryViewModel,
    summaryListViewModel: SummaryListViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val historyUiState by dateHistoryViewModel.uiState.collectAsState()
    val summaryUiState by summaryListViewModel.uiState.collectAsState()
    val backAction = appState.resolveBackAction(
        isHistoryDetailVisible = historyUiState.selectedItem != null,
        isSummaryDetailVisible = summaryUiState.selectedItem != null
    )

    BackHandler(enabled = backAction != NikkiBackAction.ExitApp) {
        when (backAction) {
            NikkiBackAction.CloseHistoryDetail -> dateHistoryViewModel.onBackToList()
            NikkiBackAction.CloseSummaryDetail -> summaryListViewModel.onBackToList()
            NikkiBackAction.ExitApp -> Unit
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NikkiDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = appState.selectedDestination == destination,
                        onClick = { appState.navigateTo(destination) },
                        icon = {
                            Text(text = destination.shortLabel)
                        },
                        label = {
                            Text(text = destination.label)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (appState.selectedDestination) {
            NikkiDestination.Today -> TodayChatScreen(
                viewModel = todayChatViewModel,
                modifier = screenModifier
            )
            NikkiDestination.History -> DateHistoryScreen(
                viewModel = dateHistoryViewModel,
                modifier = screenModifier
            )
            NikkiDestination.Summary -> SummaryListScreen(
                viewModel = summaryListViewModel,
                modifier = screenModifier
            )
            NikkiDestination.Settings -> SettingsScreen(
                viewModel = settingsViewModel,
                modifier = screenModifier
            )
        }
    }
}
