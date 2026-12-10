package com.abcoding.connect.presentation.ui.theme

import androidx.compose.ui.graphics.Color

// Connect is a neutral, editorial UI with one accent: teal. Everything here is a named
// token; screens read colours through MaterialTheme.colorScheme or ConnectTheme.colors,
// never from this file directly.
//
// Teal is two tones of the same hue (187°). #109AAD is the brand teal and is the dark
// theme's primary. On white it only reaches 3.4:1 — too low for a button label or a
// link — so the light theme uses the deeper #0D7887 (5.2:1), the way Material's tonal
// palettes pick a darker tone for light surfaces.

val TealBrand = Color(0xFF109AAD)
val TealDeep = Color(0xFF0D7887)
val TealBright = Color(0xFF5ED3E4)

/** Text and icons on light surfaces, and the dark theme's background. One ink, both ways. */
val Ink = Color(0xFF111110)
val Paper = Color(0xFFFFFFFF)

// ---- Light ----------------------------------------------------------------------------

val LightPrimary = TealDeep
val LightOnPrimary = Paper
val LightPrimaryContainer = Color(0xFFCDEFF4)
val LightOnPrimaryContainer = Color(0xFF00363D)
val LightSecondary = Color(0xFF4F5B5D)
val LightOnSecondary = Paper
val LightSecondaryContainer = Color(0xFFE3E9EA)
val LightOnSecondaryContainer = Color(0xFF0C1F22)
val LightError = Color(0xFFBA1A1A)
val LightOnError = Paper
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)
val LightBackground = Paper
val LightOnBackground = Ink
val LightSurface = Paper
val LightOnSurface = Ink
val LightSurfaceVariant = Color(0xFFF1F2F2)
val LightOnSurfaceVariant = Color(0xFF5F6364)
val LightSurfaceContainerLowest = Paper
val LightSurfaceContainerLow = Color(0xFFF8F8F8)
val LightSurfaceContainer = Color(0xFFF3F3F3)
val LightSurfaceContainerHigh = Color(0xFFEDEEEE)
val LightSurfaceContainerHighest = Color(0xFFE7E8E8)
val LightSurfaceDim = Color(0xFFDEDFDF)
val LightOutline = Color(0xFF7A7F80)
val LightOutlineVariant = Color(0xFFE2E4E4)
val LightInverseSurface = Color(0xFF2A2A29)
val LightInverseOnSurface = Color(0xFFF2F2F0)
val LightInversePrimary = TealBright

// ---- Dark -----------------------------------------------------------------------------

val DarkPrimary = TealBrand
/** Ink, not white: white on #109AAD is 3.4:1, ink is 5.6:1. */
val DarkOnPrimary = Ink
val DarkPrimaryContainer = Color(0xFF004C56)
val DarkOnPrimaryContainer = Color(0xFFB8EEF6)
val DarkSecondary = Color(0xFFB3C4C7)
val DarkOnSecondary = Color(0xFF1E3134)
val DarkSecondaryContainer = Color(0xFF2E3A3C)
val DarkOnSecondaryContainer = Color(0xFFD2E3E6)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = Ink
val DarkOnBackground = Color(0xFFEDEDEB)
val DarkSurface = Ink
val DarkOnSurface = DarkOnBackground
val DarkSurfaceVariant = Color(0xFF262726)
val DarkOnSurfaceVariant = Color(0xFFA5A9AA)
val DarkSurfaceContainerLowest = Color(0xFF0B0B0A)
val DarkSurfaceContainerLow = Color(0xFF181817)
val DarkSurfaceContainer = Color(0xFF1D1D1C)
val DarkSurfaceContainerHigh = Color(0xFF242423)
val DarkSurfaceContainerHighest = Color(0xFF2D2D2C)
val DarkSurfaceBright = Color(0xFF373735)
val DarkOutline = Color(0xFF858A8B)
val DarkOutlineVariant = Color(0xFF303231)
val DarkInverseSurface = DarkOnBackground
val DarkInverseOnSurface = Color(0xFF2A2A29)
val DarkInversePrimary = TealDeep

val Scrim = Color(0xFF000000)

// ---- Roles Material has no slot for ----------------------------------------------------

/** A liked heart. The same coral in both themes: it is a state, not a surface. */
val LikeCoral = Color(0xFFFF5E62)

/** An unseen story's ring, teal end to end so it reads as the app's accent. */
val StoryRingUnseen = listOf(TealBright, TealBrand, TealDeep)

/** Over photos, where the theme does not apply: darkens the edge that carries icons. */
val MediaScrim = Color.Black.copy(alpha = 0.55f)

/** Behind a full-screen photo (a story), in both themes: the photo is the content. */
val MediaBackground = Color.Black

/** Text and icons drawn straight on a photo or on [MediaBackground]. */
val OnMedia = Color.White
