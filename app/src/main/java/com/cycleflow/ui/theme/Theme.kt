package com.cycleflow.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Rose600,
    onPrimary = Color.White,
    primaryContainer = Rose100,
    onPrimaryContainer = Rose900,
    secondary = Purple500,
    onSecondary = Color.White,
    secondaryContainer = Purple100,
    onSecondaryContainer = Purple900,
    tertiary = Teal500,
    onTertiary = Color.White,
    tertiaryContainer = Teal100,
    onTertiaryContainer = Teal900,
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color.White,
    onErrorContainer = Color(0xFF410002),
    background = BackgroundLight,
    onBackground = Gray900,
    surface = SurfaceLight,
    onSurface = Gray900,
    surfaceVariant = Gray50,
    onSurfaceVariant = Gray600,
    outline = Gray300,
    outlineVariant = Gray200,
    inverseSurface = Gray800,
    inverseOnSurface = Gray100,
    inversePrimary = Rose200,
)

private val DarkColorScheme = darkColorScheme(
    primary = Rose300,
    onPrimary = Rose900,
    primaryContainer = Rose800,
    onPrimaryContainer = Rose100,
    secondary = Purple300,
    onSecondary = Purple900,
    secondaryContainer = Purple800,
    onSecondaryContainer = Purple100,
    tertiary = Teal300,
    onTertiary = Teal900,
    tertiaryContainer = Teal800,
    onTertiaryContainer = Teal100,
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
    background = BackgroundDark,
    onBackground = Gray100,
    surface = SurfaceDark,
    onSurface = Gray100,
    surfaceVariant = Gray800,
    onSurfaceVariant = Gray300,
    outline = Gray600,
    outlineVariant = Gray700,
    inverseSurface = Gray100,
    inverseOnSurface = Gray800,
    inversePrimary = Rose600,
)

@Composable
fun CycleFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
