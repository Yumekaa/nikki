package app.lifelog.nikki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import app.lifelog.nikki.data.local.NikkiDatabase
import app.lifelog.nikki.data.repository.RoomMessageRepository
import app.lifelog.nikki.presentation.chat.TodayChatViewModel
import app.lifelog.nikki.presentation.chat.TodayChatViewModelFactory
import app.lifelog.nikki.ui.screen.chat.TodayChatScreen
import app.lifelog.nikki.ui.theme.LifeLogAppTheme

class MainActivity : ComponentActivity() {
    private val database: NikkiDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            NikkiDatabase::class.java,
            NikkiDatabase.DATABASE_NAME
        ).build()
    }

    private val messageRepository: RoomMessageRepository by lazy {
        RoomMessageRepository(
            dailyThreadDao = database.dailyThreadDao(),
            messageDao = database.messageDao()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifeLogAppTheme {
                val viewModel: TodayChatViewModel = viewModel(
                    factory = TodayChatViewModelFactory(messageRepository)
                )
                TodayChatScreen(viewModel = viewModel)
            }
        }
    }
}
