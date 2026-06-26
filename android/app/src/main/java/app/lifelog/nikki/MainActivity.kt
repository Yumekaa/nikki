package app.lifelog.nikki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import app.lifelog.nikki.BuildConfig
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.local.MIGRATION_1_2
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
import app.lifelog.nikki.presentation.chat.TodayChatViewModel
import app.lifelog.nikki.presentation.chat.TodayChatViewModelFactory
import app.lifelog.nikki.presentation.history.DateHistoryViewModel
import app.lifelog.nikki.presentation.history.DateHistoryViewModelFactory
import app.lifelog.nikki.presentation.settings.SettingsViewModel
import app.lifelog.nikki.presentation.settings.SettingsViewModelFactory
import app.lifelog.nikki.presentation.summary.SummaryListViewModel
import app.lifelog.nikki.presentation.summary.SummaryListViewModelFactory
import app.lifelog.nikki.domain.usecase.BuildChatContextUseCase
import app.lifelog.nikki.domain.usecase.GenerateDailySummaryUseCase
import app.lifelog.nikki.domain.usecase.GenerateDailySummariesWithTagsUseCase
import app.lifelog.nikki.domain.usecase.GenerateMonthlySummaryUseCase
import app.lifelog.nikki.domain.usecase.GenerateWeeklySummaryUseCase
import app.lifelog.nikki.ui.screen.chat.TodayChatScreen
import app.lifelog.nikki.ui.screen.history.DateHistoryScreen
import app.lifelog.nikki.ui.screen.settings.SettingsScreen
import app.lifelog.nikki.ui.screen.summary.SummaryListScreen
import app.lifelog.nikki.ui.theme.LifeLogAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val database: NikkiDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            NikkiDatabase::class.java,
            NikkiDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2)
            // サマリーのbody列廃止に伴うスキーマ変更。既存データは破棄してよい方針のため
            // マイグレーション未定義時は破壊的に再作成する。
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    private val messageRepository: RoomMessageRepository by lazy {
        RoomMessageRepository(
            dailyThreadDao = database.dailyThreadDao(),
            messageDao = database.messageDao()
        )
    }

    private val summaryRepository: RoomSummaryRepository by lazy {
        RoomSummaryRepository(summaryDao = database.summaryDao())
    }

    private val summaryMetricRepository: RoomSummaryMetricRepository by lazy {
        RoomSummaryMetricRepository(summaryMetricDao = database.summaryMetricDao())
    }

    private val summarySectionRepository: RoomSummarySectionRepository by lazy {
        RoomSummarySectionRepository(summarySectionDao = database.summarySectionDao())
    }

    private val tagRepository: RoomTagRepository by lazy {
        RoomTagRepository(
            tagDao = database.tagDao(),
            messageTagDao = database.messageTagDao()
        )
    }

    private val aiChatRepository: RemoteAiChatRepository? by lazy {
        BuildConfig.NIKKI_API_BASE_URL
            .takeIf { it.isNotBlank() }
            ?.let { baseUrl -> RemoteAiChatRepository(baseUrl) }
    }

    private val tagGenerationRepository: RemoteTagGenerationRepository? by lazy {
        BuildConfig.NIKKI_API_BASE_URL
            .takeIf { it.isNotBlank() }
            ?.let { baseUrl -> RemoteTagGenerationRepository(baseUrl) }
    }

    private val summaryGenerationRepository: RemoteSummaryGenerationRepository? by lazy {
        BuildConfig.NIKKI_API_BASE_URL
            .takeIf { it.isNotBlank() }
            ?.let { baseUrl -> RemoteSummaryGenerationRepository(baseUrl) }
    }

    private val promptProfileRepository: SharedPreferencesPromptProfileRepository by lazy {
        SharedPreferencesPromptProfileRepository(applicationContext)
    }

    private val generateDailySummaryUseCase: GenerateDailySummaryUseCase by lazy {
        GenerateDailySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val generateDailySummariesWithTagsUseCase: GenerateDailySummariesWithTagsUseCase by lazy {
        GenerateDailySummariesWithTagsUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            tagRepository = tagRepository,
            tagGenerationRepository = tagGenerationRepository,
            generateDailySummaryUseCase = generateDailySummaryUseCase
        )
    }

    private val generateWeeklySummaryUseCase: GenerateWeeklySummaryUseCase by lazy {
        GenerateWeeklySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val generateMonthlySummaryUseCase: GenerateMonthlySummaryUseCase by lazy {
        GenerateMonthlySummaryUseCase(
            messageRepository = messageRepository,
            summaryRepository = summaryRepository,
            summaryGenerationRepository = summaryGenerationRepository,
            summaryMetricRepository = summaryMetricRepository,
            summarySectionRepository = summarySectionRepository,
            tagRepository = tagRepository
        )
    }

    private val buildChatContextUseCase: BuildChatContextUseCase by lazy {
        BuildChatContextUseCase(
            summaryRepository = summaryRepository,
            tagRepository = tagRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            DebugDemoDataSeeder.seed(database)
        }
        enableEdgeToEdge()
        setContent {
            LifeLogAppTheme {
                val todayChatViewModel: TodayChatViewModel = viewModel(
                    factory = TodayChatViewModelFactory(
                        messageRepository = messageRepository,
                        promptProfileRepository = promptProfileRepository,
                        aiChatRepository = aiChatRepository,
                        buildChatContextUseCase = buildChatContextUseCase
                    )
                )
                val dateHistoryViewModel: DateHistoryViewModel = viewModel(
                    factory = DateHistoryViewModelFactory(
                        messageRepository = messageRepository,
                        tagRepository = tagRepository,
                        tagGenerationRepository = tagGenerationRepository
                    )
                )
                val summaryListViewModel: SummaryListViewModel = viewModel(
                    factory = SummaryListViewModelFactory(
                        summaryRepository = summaryRepository,
                        summaryMetricRepository = summaryMetricRepository,
                        summarySectionRepository = summarySectionRepository,
                        generateDailySummariesWithTagsUseCase = generateDailySummariesWithTagsUseCase,
                        generateWeeklySummaryUseCase = generateWeeklySummaryUseCase,
                        generateMonthlySummaryUseCase = generateMonthlySummaryUseCase
                    )
                )
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModelFactory(
                        promptProfileRepository = promptProfileRepository
                    )
                )

                NikkiApp(
                    todayChatViewModel = todayChatViewModel,
                    dateHistoryViewModel = dateHistoryViewModel,
                    summaryListViewModel = summaryListViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

private enum class NikkiDestination(
    val label: String,
    val shortLabel: String
) {
    Today(label = "今日", shortLabel = "今"),
    History(label = "履歴", shortLabel = "履"),
    Summary(label = "サマリー", shortLabel = "要"),
    Settings(label = "設定", shortLabel = "設")
}

@Composable
private fun NikkiApp(
    todayChatViewModel: TodayChatViewModel,
    dateHistoryViewModel: DateHistoryViewModel,
    summaryListViewModel: SummaryListViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    var selectedDestination by rememberSaveable {
        mutableStateOf(NikkiDestination.Today)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NikkiDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = selectedDestination == destination,
                        onClick = { selectedDestination = destination },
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
        when (selectedDestination) {
            NikkiDestination.Today -> TodayChatScreen(
                viewModel = todayChatViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            NikkiDestination.History -> DateHistoryScreen(
                viewModel = dateHistoryViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            NikkiDestination.Summary -> SummaryListScreen(
                viewModel = summaryListViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            NikkiDestination.Settings -> SettingsScreen(
                viewModel = settingsViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}
