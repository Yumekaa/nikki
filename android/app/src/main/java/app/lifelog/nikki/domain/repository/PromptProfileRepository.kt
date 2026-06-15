package app.lifelog.nikki.domain.repository

import kotlinx.coroutines.flow.Flow

interface PromptProfileRepository {
    fun observeSelectedChatPromptProfileId(): Flow<String>

    fun observeChatSystemPrompt(): Flow<String>

    suspend fun saveSelectedChatPromptProfileId(promptProfileId: String)

    suspend fun saveChatSystemPrompt(systemPrompt: String)
}
