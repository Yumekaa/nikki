package app.lifelog.nikki.domain.repository

import kotlinx.coroutines.flow.Flow

interface PromptProfileRepository {
    fun observeSelectedChatPromptProfileId(): Flow<String>

    suspend fun saveSelectedChatPromptProfileId(promptProfileId: String)
}
