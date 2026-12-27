package com.pocketdnd.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val InstrumentDarkScheme = darkColorScheme(
    primary = SignalOrange,
    onPrimary = Obsidian,
    secondary = Chalk,
    onSecondary = Obsidian,
    tertiary = Stone,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = Chalk,
    surface = Obsidian,
    onSurface = Chalk,
    surfaceVariant = Recessed,
    onSurfaceVariant = Stone,
    outline = Hairline,
    outlineVariant = HairlineStrong,
    error = SignalOrange,
    onError = Obsidian
)

@Composable
fun PocketDNDTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Obsidian.toArgb()
            window.navigationBarColor = Obsidian.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = InstrumentDarkScheme,
        typography = Typography,
        content = content
    )
}
