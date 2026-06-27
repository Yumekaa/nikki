package app.lifelog.nikki.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable

enum class NikkiDestination(
    val label: String,
    val shortLabel: String
) {
    Today(label = "今日", shortLabel = "今"),
    History(label = "履歴", shortLabel = "履"),
    Summary(label = "サマリー", shortLabel = "要"),
    Settings(label = "設定", shortLabel = "設")
}

enum class NikkiBackAction {
    CloseHistoryDetail,
    CloseSummaryDetail,
    ExitApp
}

@Stable
class NikkiAppState(
    initialDestination: NikkiDestination = NikkiDestination.Today
) {
    var selectedDestination by mutableStateOf(initialDestination)
        private set

    fun navigateTo(destination: NikkiDestination) {
        selectedDestination = destination
    }

    fun resolveBackAction(
        isHistoryDetailVisible: Boolean,
        isSummaryDetailVisible: Boolean
    ): NikkiBackAction =
        when {
            selectedDestination == NikkiDestination.History && isHistoryDetailVisible ->
                NikkiBackAction.CloseHistoryDetail
            selectedDestination == NikkiDestination.Summary && isSummaryDetailVisible ->
                NikkiBackAction.CloseSummaryDetail
            else -> NikkiBackAction.ExitApp
        }

    companion object {
        val Saver: Saver<NikkiAppState, String> = Saver(
            save = { state -> state.selectedDestination.name },
            restore = { destinationName ->
                NikkiAppState(NikkiDestination.valueOf(destinationName))
            }
        )
    }
}

@Composable
fun rememberNikkiAppState(): NikkiAppState =
    rememberSaveable(saver = NikkiAppState.Saver) {
        NikkiAppState()
    }
