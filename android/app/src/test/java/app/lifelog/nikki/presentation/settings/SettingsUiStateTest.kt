package app.lifelog.nikki.presentation.settings

import app.lifelog.nikki.domain.model.PromptProfiles
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsUiStateTest {
    @Test
    fun hasUnsavedChatSystemPrompt_isFalseWhenDraftMatchesSaved() {
        val state = SettingsUiState(
            savedChatSystemPrompt = "保存済み",
            draftChatSystemPrompt = "保存済み"
        )

        assertFalse(state.hasUnsavedChatSystemPrompt)
        assertFalse(state.canSaveChatSystemPrompt)
    }

    @Test
    fun canSaveChatSystemPrompt_isTrueWhenDraftDiffersAndIsNotBlank() {
        val state = SettingsUiState(
            savedChatSystemPrompt = PromptProfiles.DefaultChatSystemPrompt,
            draftChatSystemPrompt = "新しい基本方針"
        )

        assertTrue(state.hasUnsavedChatSystemPrompt)
        assertTrue(state.canSaveChatSystemPrompt)
    }

    @Test
    fun canSaveChatSystemPrompt_isFalseWhenDraftIsBlank() {
        val state = SettingsUiState(
            savedChatSystemPrompt = PromptProfiles.DefaultChatSystemPrompt,
            draftChatSystemPrompt = " "
        )

        assertTrue(state.hasUnsavedChatSystemPrompt)
        assertFalse(state.canSaveChatSystemPrompt)
    }
}
