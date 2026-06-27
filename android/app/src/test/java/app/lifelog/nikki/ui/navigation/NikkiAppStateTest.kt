package app.lifelog.nikki.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class NikkiAppStateTest {
    @Test
    fun `navigateTo changes selected destination`() {
        val state = NikkiAppState()

        state.navigateTo(NikkiDestination.Summary)

        assertEquals(NikkiDestination.Summary, state.selectedDestination)
    }

    @Test
    fun `saver restores selected destination`() {
        val restoredState = NikkiAppState.Saver.restore(NikkiDestination.Settings.name)

        assertEquals(NikkiDestination.Settings, restoredState?.selectedDestination)
    }

    @Test
    fun `back closes history detail when history detail is visible`() {
        val state = NikkiAppState(NikkiDestination.History)

        val action = state.resolveBackAction(
            isHistoryDetailVisible = true,
            isSummaryDetailVisible = false
        )

        assertEquals(NikkiBackAction.CloseHistoryDetail, action)
    }

    @Test
    fun `back closes summary detail when summary detail is visible`() {
        val state = NikkiAppState(NikkiDestination.Summary)

        val action = state.resolveBackAction(
            isHistoryDetailVisible = false,
            isSummaryDetailVisible = true
        )

        assertEquals(NikkiBackAction.CloseSummaryDetail, action)
    }

    @Test
    fun `back exits app when current destination has no detail`() {
        val state = NikkiAppState(NikkiDestination.Today)

        val action = state.resolveBackAction(
            isHistoryDetailVisible = true,
            isSummaryDetailVisible = true
        )

        assertEquals(NikkiBackAction.ExitApp, action)
    }
}
