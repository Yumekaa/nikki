package app.lifelog.nikki.data.repository

import android.content.Context
import app.lifelog.nikki.domain.model.PromptProfileId
import app.lifelog.nikki.domain.model.PromptProfiles
import app.lifelog.nikki.domain.repository.PromptProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class SharedPreferencesPromptProfileRepository(
    context: Context
) : PromptProfileRepository {
    private val sharedPreferences = context.getSharedPreferences(
        SHARED_PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val selectedChatPromptProfileId = MutableStateFlow(
        readSelectedChatPromptProfileId()
    )
    private val chatSystemPrompt = MutableStateFlow(
        readChatSystemPrompt()
    )

    override fun observeSelectedChatPromptProfileId(): Flow<String> =
        selectedChatPromptProfileId

    override fun observeChatSystemPrompt(): Flow<String> = chatSystemPrompt

    override suspend fun saveSelectedChatPromptProfileId(promptProfileId: String) {
        val normalizedPromptProfileId = PromptProfiles.findChatProfile(promptProfileId).id
        sharedPreferences
            .edit()
            .putString(KEY_SELECTED_CHAT_PROMPT_PROFILE_ID, normalizedPromptProfileId)
            .apply()
        selectedChatPromptProfileId.value = normalizedPromptProfileId
    }

    override suspend fun saveChatSystemPrompt(systemPrompt: String) {
        val normalizedSystemPrompt = systemPrompt.trim()
        sharedPreferences
            .edit()
            .putString(KEY_CHAT_SYSTEM_PROMPT, normalizedSystemPrompt)
            .apply()
        chatSystemPrompt.value = normalizedSystemPrompt
    }

    private fun readSelectedChatPromptProfileId(): String {
        val savedPromptProfileId = sharedPreferences.getString(
            KEY_SELECTED_CHAT_PROMPT_PROFILE_ID,
            PromptProfileId.CHAT_FRIENDLY_DEFAULT
        ) ?: PromptProfileId.CHAT_FRIENDLY_DEFAULT

        return PromptProfiles.findChatProfile(savedPromptProfileId).id
    }

    private fun readChatSystemPrompt(): String {
        return sharedPreferences.getString(
            KEY_CHAT_SYSTEM_PROMPT,
            PromptProfiles.DefaultChatSystemPrompt
        )?.takeIf { it.isNotBlank() } ?: PromptProfiles.DefaultChatSystemPrompt
    }

    private companion object {
        const val SHARED_PREFERENCES_NAME = "nikki_prompt_profile_settings"
        const val KEY_SELECTED_CHAT_PROMPT_PROFILE_ID = "selected_chat_prompt_profile_id"
        const val KEY_CHAT_SYSTEM_PROMPT = "chat_system_prompt"
    }
}
