package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Default Red Dashain Theme
private val DashainRedColorScheme = darkColorScheme(
    primary = KathmanduCrimson,
    onPrimary = Color.White,
    secondary = RhododendronGreen,
    onSecondary = Color.White,
    tertiary = TiharMarigold,
    background = HimalayaSlateDark,
    onBackground = Color.White,
    surface = HimalayaSlateLight,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF243042),
    onSurfaceVariant = Color(0xFFE0E0E0)
)

// Gold Tihar Lights Theme
private val TiharLightsColorScheme = darkColorScheme(
    primary = TiharMarigold,
    onPrimary = HimalayaSlateDark,
    secondary = ButterLampOrange,
    onSecondary = Color.White,
    tertiary = GoldenPinnacle,
    background = HimalayaSlateDark,
    onBackground = Color.White,
    surface = HimalayaSlateLight,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2A241F),
    onSurfaceVariant = Color(0xFFFFECB3)
)

// Holi Splash Pastel Theme
private val HoliSplashColorScheme = darkColorScheme(
    primary = MtEverestBlue,
    onPrimary = Color.White,
    secondary = Color(0xFFE91E63), // Splash Pink
    onSecondary = Color.White,
    tertiary = Color(0xFFCDDC39), // Splash Lime
    background = HimalayaSlateDark,
    onBackground = Color.White,
    surface = HimalayaSlateLight,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1B2E3C),
    onSurfaceVariant = Color(0xFFE0F7FA)
)

// Dhaka Geometric Theme
private val DhakaClassicColorScheme = darkColorScheme(
    primary = KathmanduCrimson,
    onPrimary = Color.White,
    secondary = CharcoalWood,
    onSecondary = Color.White,
    tertiary = DhakaWhite,
    background = Color(0xFF1F1212), // Deep terra-cotta earthen dark
    onBackground = Color.White,
    surface = Color(0xFF331D1D),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF422626),
    onSurfaceVariant = Color(0xFFFFCDD2)
)

@Composable
fun MyApplicationTheme(
    selectedTheme: String = "dashain_red",
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when (selectedTheme) {
        "tihar_lights" -> TiharLightsColorScheme
        "holi_splash" -> HoliSplashColorScheme
        "dhaka_classic" -> DhakaClassicColorScheme
        else -> DashainRedColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
