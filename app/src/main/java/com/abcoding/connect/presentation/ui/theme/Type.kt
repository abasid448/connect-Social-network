package com.abcoding.connect.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.abcoding.connect.R

/** Outfit, bundled (SIL OFL 1.1 — see licenses/Outfit-OFL.txt). */
val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
)

private val Baseline = Typography()

/**
 * Material 3's type scale — its sizes and line heights — set in Outfit.
 *
 * Every one of the fifteen styles is set. The previous scale set five, and every other
 * style (headlineMedium on Login, labelSmall in the text fields, bodySmall under them)
 * silently fell back to Roboto, which is why screens mixed two typefaces.
 *
 * Outfit is a wide geometric face, so body and label tracking is tighter than Material's
 * Roboto-tuned defaults, and titles and headlines carry SemiBold to hold their rank over
 * body text without growing.
 */
val typography = Typography(
    displayLarge = Baseline.displayLarge.copy(fontFamily = Outfit),
    displayMedium = Baseline.displayMedium.copy(fontFamily = Outfit),
    displaySmall = Baseline.displaySmall.copy(fontFamily = Outfit),
    headlineLarge = Baseline.headlineLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineMedium = Baseline.headlineMedium.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    headlineSmall = Baseline.headlineSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleLarge = Baseline.titleLarge.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    titleMedium = Baseline.titleMedium.copy(
        fontFamily = Outfit, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp,
    ),
    titleSmall = Baseline.titleSmall.copy(fontFamily = Outfit, fontWeight = FontWeight.SemiBold),
    bodyLarge = Baseline.bodyLarge.copy(fontFamily = Outfit, letterSpacing = 0.15.sp),
    bodyMedium = Baseline.bodyMedium.copy(fontFamily = Outfit, letterSpacing = 0.1.sp),
    bodySmall = Baseline.bodySmall.copy(fontFamily = Outfit, letterSpacing = 0.2.sp),
    labelLarge = Baseline.labelLarge.copy(fontFamily = Outfit),
    labelMedium = Baseline.labelMedium.copy(fontFamily = Outfit, letterSpacing = 0.3.sp),
    labelSmall = Baseline.labelSmall.copy(fontFamily = Outfit, letterSpacing = 0.3.sp),
)

/** The "Connect" wordmark over the feed: headlineMedium, heavier and set tight. */
val WordmarkStyle: TextStyle = typography.headlineMedium.copy(
    fontWeight = FontWeight.Bold,
    letterSpacing = (-0.5).sp,
)
