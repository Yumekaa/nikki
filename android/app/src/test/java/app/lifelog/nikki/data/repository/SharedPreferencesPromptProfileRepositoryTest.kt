package app.lifelog.nikki.data.repository

import androidx.test.core.app.ApplicationProvider
import app.lifelog.nikki.domain.model.PromptProfileId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharedPreferencesPromptProfileRepositoryTest {
    @Before
    fun clearPreferences() {
        ApplicationProvider
            .getApplicationContext<android.content.Context>()
            .getSharedPreferences("nikki_prompt_profile_settings", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun observeSelectedChatPromptProfileId_returnsDefaultWhenNotSaved() = runBlocking {
        val repository = createRepository()

        val promptProfileId = repository.observeSelectedChatPromptProfileId().first()

        assertEquals(PromptProfileId.CHAT_FRIENDLY_DEFAULT, promptProfileId)
    }

    @Test
    fun saveSelectedChatPromptProfileId_persistsSelectedProfile() = runBlocking {
        val repository = createRepository()

        repository.saveSelectedChatPromptProfileId(PromptProfileId.CHAT_CALM_LISTENER)

        val recreatedRepository = createRepository()
        val promptProfileId = recreatedRepository.observeSelectedChatPromptProfileId().first()

        assertEquals(PromptProfileId.CHAT_CALM_LISTENER, promptProfileId)
    }

    @Test
    fun saveSelectedChatPromptProfileId_normalizesUnknownProfileToDefault() = runBlocking {
        val repository = createRepository()

        repository.saveSelectedChatPromptProfileId("unknown-profile")

        val promptProfileId = repository.observeSelectedChatPromptProfileId().first()

        assertEquals(PromptProfileId.CHAT_FRIENDLY_DEFAULT, promptProfileId)
    }

    private fun createRepository(): SharedPreferencesPromptProfileRepository =
        SharedPreferencesPromptProfileRepository(ApplicationProvider.getApplicationContext())
}
