package app.lifelog.nikki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import app.lifelog.nikki.app.DefaultNikkiAppContainer
import app.lifelog.nikki.ui.NikkiApp
import app.lifelog.nikki.ui.theme.LifeLogAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val appContainer by lazy {
        DefaultNikkiAppContainer(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            appContainer.seedDebugDemoData()
        }
        enableEdgeToEdge()
        setContent {
            LifeLogAppTheme {
                NikkiApp(container = appContainer)
            }
        }
    }
}
