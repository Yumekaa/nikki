package app.lifelog.nikki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.lifelog.nikki.ui.screen.chat.TodayChatScreen
import app.lifelog.nikki.ui.theme.LifeLogAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifeLogAppTheme {
                TodayChatScreen()
            }
        }
    }
}
