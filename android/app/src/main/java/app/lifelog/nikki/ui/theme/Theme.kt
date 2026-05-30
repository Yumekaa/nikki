package app.lifelog.nikki.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NikkiDarkForest,
    onPrimary = Color(0xFF00382E),
    secondary = NikkiDarkSage,
    onSecondary = Color(0xFF263422),
    tertiary = NikkiDarkSky,
    onTertiary = Color(0xFF17324D),
    background = NikkiDarkPaper,
    onBackground = NikkiDarkInk,
    surface = NikkiDarkSurface,
    onSurface = NikkiDarkInk,
    surfaceVariant = Color(0xFF3F484B),
    onSurfaceVariant = Color(0xFFC0C8CB),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val LightColorScheme = lightColorScheme(
    primary = NikkiForest,
    onPrimary = Color.White,
    secondary = NikkiSage,
    onSecondary = Color.White,
    tertiary = NikkiSky,
    onTertiary = Color.White,
    background = NikkiPaper,
    onBackground = NikkiInk,
    surface = Color.White,
    onSurface = NikkiInk,
    surfaceVariant = NikkiMist,
    onSurfaceVariant = Color(0xFF424A4D),
    error = NikkiWarning,
    onError = Color.White
)

@Composable
fun LifeLogAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
