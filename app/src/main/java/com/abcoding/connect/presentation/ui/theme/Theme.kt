package com.abcoding.connect.presentation.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Every role is set, in both schemes. A role left out falls back to Material's baseline
// purple, which then turns up in whichever component happens to read it.
private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightSecondary,
    onTertiary = LightOnSecondary,
    tertiaryContainer = LightSecondaryContainer,
    onTertiaryContainer = LightOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    // Elevation tints surfaces toward surfaceTint. The surface colour itself keeps raised
    // cards and sheets neutral instead of washing them teal.
    surfaceTint = LightSurface,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Scrim,
    surfaceBright = LightSurface,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceDim = LightSurfaceDim,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkSecondary,
    onTertiary = DarkOnSecondary,
    tertiaryContainer = DarkSecondaryContainer,
    onTertiaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = DarkSurface,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Scrim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceDim = DarkSurface,
)

/** The colours Connect needs that Material's scheme has no role for. */
@Immutable
data class ConnectColors(
    val like: Color,
    val storyRingUnseen: List<Color>,
    val storyRingSeen: Color,
    val mediaScrim: Color,
    val mediaBackground: Color,
    val onMedia: Color,
)

private val LightConnectColors = ConnectColors(
    like = LikeCoral,
    storyRingUnseen = StoryRingUnseen,
    storyRingSeen = LightOutlineVariant,
    mediaScrim = MediaScrim,
    mediaBackground = MediaBackground,
    onMedia = OnMedia,
)

private val DarkConnectColors = LightConnectColors.copy(storyRingSeen = DarkOutlineVariant)

private val LocalConnectColors = staticCompositionLocalOf { LightConnectColors }
private val LocalUseDarkTheme = staticCompositionLocalOf { false }

object ConnectTheme {
    val colors: ConnectColors
        @Composable
        @ReadOnlyComposable
        get() = LocalConnectColors.current
}

/**
 * The app's one palette on every device. Wallpaper (dynamic) colour is deliberately off:
 * it replaced this whole scheme on Android 12+, so the app looked different on every
 * phone and nothing matched the teal accent.
 */
@Composable
fun ConnectTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // The bars are transparent (edge-to-edge), so the screen's own top colour runs
            // up behind the status bar; only the icons need to contrast with it.
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !useDarkTheme
                isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalConnectColors provides if (useDarkTheme) DarkConnectColors else LightConnectColors,
        LocalUseDarkTheme provides useDarkTheme,
    ) {
        MaterialTheme(
            colorScheme = if (useDarkTheme) DarkColors else LightColors,
            typography = typography,
            shapes = Shapes,
            content = content,
        )
    }
}

/**
 * Light status-bar icons for as long as the caller is on screen, for a screen whose top
 * edge is a photo rather than the theme background. Restores the theme's icons on exit.
 */
@Composable
fun StatusBarIconsOverMedia() {
    val view = LocalView.current
    val useDarkTheme = LocalUseDarkTheme.current
    if (view.isInEditMode) return
    DisposableEffect(view, useDarkTheme) {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = !useDarkTheme }
    }
}
