package com.prometheus.promittere.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

private val PromittereDarkColorScheme = darkColorScheme(
    primary = PromittereDarkInk,
    onPrimary = PromittereDarkBg,
    secondary = PromittereDarkMuted,
    background = PromittereDarkBg,
    surface = PromittereDarkSurface,
    onBackground = PromittereDarkInk,
    onSurface = PromittereDarkInk,
    outline = PromittereDarkEdge,
    primaryContainer = PromittereAccent,
    onPrimaryContainer = PromittereDarkInk,
    error = PromittereError
)

private val PromittereLightColorScheme = lightColorScheme(
    primary = PromittereInk,
    onPrimary = PromitterePaper,
    secondary = PromittereSlate,
    background = PromitterePaper,
    surface = PromitterePaperSurface,
    onBackground = PromittereInk,
    onSurface = PromittereInk,
    outline = PromittereSlate,
    primaryContainer = PromittereAccent,
    onPrimaryContainer = PromitterePaper,
    error = PromittereError
)

@Composable
fun PromittereTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PromittereDarkColorScheme else PromittereLightColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            
            val controller = WindowInsetsControllerCompat(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
