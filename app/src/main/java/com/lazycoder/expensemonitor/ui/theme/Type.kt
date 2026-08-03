package com.lazycoder.expensemonitor.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lazycoder.expensemonitor.R

// Both are variable-axis fonts (single .ttf covering every weight), bundled under
// res/font/ rather than fetched via Compose's downloadable-fonts API — that API needs a
// live network call and Google Play Services on first use, which conflicts with this
// app's zero-network-permission, fully-offline design.
@OptIn(ExperimentalTextApi::class)
private fun spaceGrotesk(weight: Int, fontWeight: FontWeight) = Font(
    resId = R.font.space_grotesk_variable,
    weight = fontWeight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

private val SpaceGroteskFamily = FontFamily(
    spaceGrotesk(400, FontWeight.Normal),
    spaceGrotesk(500, FontWeight.Medium),
    spaceGrotesk(600, FontWeight.SemiBold),
    spaceGrotesk(700, FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
private fun inter(weight: Int, fontWeight: FontWeight) = Font(
    resId = R.font.inter_variable,
    weight = fontWeight,
    variationSettings = FontVariation.Settings(
        FontVariation.opticalSizing(14.sp),
        FontVariation.weight(weight)
    )
)

private val InterFamily = FontFamily(
    inter(400, FontWeight.Normal),
    inter(500, FontWeight.Medium),
    inter(600, FontWeight.SemiBold),
    inter(700, FontWeight.Bold)
)

// Space Grotesk for display/headline/title (numbers, screen titles — where character
// matters), Inter for body/label (everyday reading text — where legibility matters).
// Every other value (size/lineHeight/letterSpacing/weight) stays Material3's own baseline
// default; only fontFamily changes.
private val baseline = Typography()

val Typography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = SpaceGroteskFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = SpaceGroteskFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = SpaceGroteskFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = SpaceGroteskFamily),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = SpaceGroteskFamily),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = SpaceGroteskFamily),
    titleLarge = baseline.titleLarge.copy(fontFamily = SpaceGroteskFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = SpaceGroteskFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = SpaceGroteskFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = InterFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = InterFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = InterFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = InterFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = InterFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = InterFamily)
)
