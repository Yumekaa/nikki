package app.lifelog.nikki.app

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import app.lifelog.nikki.BuildConfig
import app.lifelog.nikki.data.local.MIGRATION_1_2
import app.lifelog.nikki.data.local.MIGRATION_2_3
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.repository.RemoteAiChatRepository
import app.lifelog.nikki.data.repository.RemoteSummaryGenerationRepository
import app.lifelog.nikki.data.repository.RemoteTagGenerationRepository
import app.lifelog.nikki.data.repository.RoomMessageRepository
import app.lifelog.nikki.data.repository.RoomSummaryMetricRepository
import app.lifelog.nikki.data.repository.RoomSummaryRepository
import app.lifelog.nikki.data.repository.RoomSummarySectionRepository
import app.lifelog.nikki.data.repository.RoomTagRepository
import app.lifelog.nikki.data.repository.SharedPreferencesPromptProfileRepository
import app.lifelog.nikki.debug.DebugDemoDataSeeder
import app.lifelog.nikki.domain.usecase.BuildChatContextUseCase
import app.lifelog.nikki.domain.usecase.GenerateDailySummariesWithTagsUseCase
import app.lifelog.nikki.domain.usecase.GenerateDailySummaryUseCase
import app.lifelog.nikki.domain.usecase.GenerateMonthlySummaryUseCase
import app.lifelog.nikki.domain.usecase.GenerateRecentMissingTagsUseCase
import app.lifelog.nikki.domain.usecase.GenerateTagsForLogDateUseCase
import app.lifelog.nikki.domain.usecase.GenerateWeeklySummaryUseCase
import app.lifelog.nikki.domain.usecase.SendChatMessageUseCase
import app.lifelog.nikki.presentation.chat.TodayChatViewModelFactory
import app.lifelog.nikki.presentation.history.DateHistoryViewModelFactory
import app.lifelog.nikki.presentation.settings.SettingsViewModelFactory
import app.lifelog.nikki.presentation.summary.SummaryListViewModelFactory

interface NikkiAppContainer {
    val todayChatViewModelFactory: ViewModelProvider.Factory
    val dateHistoryViewModelFactory: ViewModelProvider.Factory
    val summaryListViewModelFactory: ViewModelProvider.Factory
    val settingsViewModelFactory: ViewModelProvider.Factory

    suspend fun seedDebugDemoData()
}

class DefaultNikkiAppContainer(
    context: Context
) : NikkiAppContainer {
    private val applicationContext = context.applicationContext

    private val database: NikkiDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            NikkiDatabase::class.java,
            NikkiDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    private val messageRepository by lazy {
        RoomMessageRepository(
            dailyThreadDao = database.dailyThreadDao(),
            messageDao = database.messageDao()
        )
    }

    private val summaryRepository by lazy {
        RoomSummaryRepository(summaryDao = database.summaryDao())
    }

    private val summaryMetricRepository by lazy {
        RoomSummaryMetricRepository(summaryMetricDao = database.summaryMetricDao())
    }

    private val summarySectionRepository by lazy {
        RoomSummarySectionRepository(summarySectionDao = database.summarySectionDao())
    }

    private val tagRepository by lazy {
        RoomTagRepository(
            tagDao = database.tagDao(),
            messageTagDao = database.messageTagDao()
        )
    }

    private val promptProfileRepository by lazy {
        SharedPreferencesPromptProfileRepository(applicationContext)
    }

    private val aiChatRepository by lazy {
        createRemoteRepository(::RemoteAiChatRepository)
    }

    private val tagGenerationRepository by lazy {
        createRemoteRepository(::RemoteTagGenerationRepository)
    }

    private val summaryGenerationRepository by lazy {
        createRemoteRepository(::RemoteSummaryGenerationRepository)
    }

    private val generateDailySummaryUseCase by lazy {
        GenerateDailySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val generateDailySummariesWithTagsUseCase by lazy {
        GenerateDailySummariesWithTagsUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            tagRepository = tagRepository,
            tagGenerationRepository = tagGenerationRepository,
            generateDailySummaryUseCase = generateDailySummaryUseCase
        )
    }

    private val generateWeeklySummaryUseCase by lazy {
        GenerateWeeklySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val generateMonthlySummaryUseCase by lazy {
        GenerateMonthlySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val buildChatContextUseCase by lazy {
        BuildChatContextUseCase(
            summaryRepository = summaryRepository,
            tagRepository = tagRepository
        )
    }

    private val sendChatMessageUseCase by lazy {
        SendChatMessageUseCase(
            messageRepository,
            promptProfileRepository,
            aiChatRepository,
            buildChatContextUseCase
        )
    }

    private val generateTagsForLogDateUseCase by lazy {
        GenerateTagsForLogDateUseCase(messageRepository, tagRepository, tagGenerationRepository)
    }

    private val generateRecentMissingTagsUseCase by lazy {
        GenerateRecentMissingTagsUseCase(
            messageRepository,
            tagRepository,
            generateTagsForLogDateUseCase
        )
    }

    override val todayChatViewModelFactory: ViewModelProvider.Factory by lazy {
        TodayChatViewModelFactory(
            messageRepository = messageRepository,
            sendChatMessageUseCase = sendChatMessageUseCase
        )
    }

    override val dateHistoryViewModelFactory: ViewModelProvider.Factory by lazy {
        DateHistoryViewModelFactory(
            messageRepository = messageRepository,
            tagRepository = tagRepository,
            generateTagsForLogDateUseCase = generateTagsForLogDateUseCase,
            generateRecentMissingTagsUseCase = generateRecentMissingTagsUseCase
        )
    }

    override val summaryListViewModelFactory: ViewModelProvider.Factory by lazy {
        SummaryListViewModelFactory(
            summaryRepository = summaryRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            generateDailySummariesWithTagsUseCase = generateDailySummariesWithTagsUseCase,
            generateWeeklySummaryUseCase = generateWeeklySummaryUseCase,
            generateMonthlySummaryUseCase = generateMonthlySummaryUseCase
        )
    }

    override val settingsViewModelFactory: ViewModelProvider.Factory by lazy {
        SettingsViewModelFactory(promptProfileRepository = promptProfileRepository)
    }

    override suspend fun seedDebugDemoData() {
        DebugDemoDataSeeder.seed(database)
    }

    private fun <T> createRemoteRepository(factory: (String) -> T): T? =
        BuildConfig.NIKKI_API_BASE_URL
            .takeIf(String::isNotBlank)
            ?.let(factory)
}
