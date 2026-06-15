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

    override fun observeSelectedChatPromptProfileId(): Flow<String> =
        selectedChatPromptProfileId

    override suspend fun saveSelectedChatPromptProfileId(promptProfileId: String) {
        val normalizedPromptProfileId = PromptProfiles.findChatProfile(promptProfileId).id
        sharedPreferences
            .edit()
            .putString(KEY_SELECTED_CHAT_PROMPT_PROFILE_ID, normalizedPromptProfileId)
            .apply()
        selectedChatPromptProfileId.value = normalizedPromptProfileId
    }

    private fun readSelectedChatPromptProfileId(): String {
        val savedPromptProfileId = sharedPreferences.getString(
            KEY_SELECTED_CHAT_PROMPT_PROFILE_ID,
            PromptProfileId.CHAT_FRIENDLY_DEFAULT
        ) ?: PromptProfileId.CHAT_FRIENDLY_DEFAULT

        return PromptProfiles.findChatProfile(savedPromptProfileId).id
    }

    private companion object {
        const val SHARED_PREFERENCES_NAME = "nikki_prompt_profile_settings"
        const val KEY_SELECTED_CHAT_PROMPT_PROFILE_ID = "selected_chat_prompt_profile_id"
    }
}
