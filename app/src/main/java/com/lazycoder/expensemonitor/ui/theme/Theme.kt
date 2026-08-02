package com.lazycoder.expensemonitor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val income: Color,
    val expense: Color,
    val backgroundTop: Color,
    val surfaceSecondary: Color
)

private data class ThemePalette(
    val accent: Color,
    val onAccent: Color,
    val background: Color,
    val backgroundTop: Color,
    val surface: Color,
    val surfaceSecondary: Color
)

// Neutral text/icon colors for body content — iOS's theme model doesn't define these
// directly (it only specifies accent/income/expense/background/backgroundTop/surface/
// surfaceSecondary), so these are the one deliberately invented piece of this mapping.
// Chosen close to Apple's own label/secondaryLabel system grays rather than any
// Material baseline color, so they read naturally against both presets.
private val OnNeutralLight = Color(0xFF1A1A1A)
private val OnNeutralDark = Color(0xFFF2F2F2)
private val OnSurfaceVariantLight = Color(0xFF6C6C70)
private val OnSurfaceVariantDark = Color(0xFFAEAEB2)
private val OutlineLight = Color(0xFFC4C4C6)
private val OutlineVariantLight = Color(0xFFE2E2E4)
private val OutlineDark = Color(0xFF8E8E93)
private val OutlineVariantDark = Color(0xFF48484A)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        income = SemanticIncomeGreen,
        expense = SemanticExpenseRed,
        backgroundTop = MidnightBackgroundTopLight,
        surfaceSecondary = MidnightSurfaceSecondaryLight
    )
}

@Composable
fun ExpenseMonitorTheme(
    themePreset: AppThemePreset = AppThemePreset.MIDNIGHT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = paletteFor(themePreset, darkTheme)
    val colorScheme = buildColorScheme(palette, darkTheme)

    val appColors = AppColors(
        income = SemanticIncomeGreen,
        expense = SemanticExpenseRed,
        backgroundTop = palette.backgroundTop,
        surfaceSecondary = palette.surfaceSecondary
    )

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/** Every Material3 color role is specified explicitly — not just the handful this app
 * visibly uses today. `lightColorScheme()`/`darkColorScheme()` silently fill any
 * unspecified parameter with Material's own baseline (purple-tinted) default; since
 * this app matches an external iOS design system rather than generating Material's own
 * aesthetic from a seed color, a complete explicit mapping is the only way to guarantee
 * every component — Card, NavigationBar, AlertDialog, OutlinedTextField borders,
 * chip/badge containers, error states — consistently reflects Midnight/Noir instead of
 * randomly falling through to Material's defaults for whichever role a given component
 * happens to read. */
private fun buildColorScheme(palette: ThemePalette, darkTheme: Boolean): ColorScheme {
    val onNeutral = if (darkTheme) OnNeutralDark else OnNeutralLight
    val onSurfaceVariant = if (darkTheme) OnSurfaceVariantDark else OnSurfaceVariantLight
    val outline = if (darkTheme) OutlineDark else OutlineLight
    val outlineVariant = if (darkTheme) OutlineVariantDark else OutlineVariantLight
    // Snackbar-only roles this app never actually renders (no Snackbar usage exists) —
    // filled with a principled "opposite tone" rather than left at Material's default.
    val inverseSurface = if (darkTheme) OnNeutralLight else OnNeutralDark
    val inverseOnSurface = if (darkTheme) OnNeutralDark else OnNeutralLight

    val builder = if (darkTheme) ::darkColorScheme else ::lightColorScheme

    return builder(
        // Primary — the app's one accent color. Secondary/tertiary have no iOS
        // equivalent, so they alias primary rather than drifting to Material's own
        // purple/teal defaults.
        palette.accent, // primary
        palette.onAccent, // onPrimary
        palette.surfaceSecondary, // primaryContainer
        palette.accent, // onPrimaryContainer
        palette.accent, // inversePrimary
        palette.accent, // secondary
        palette.onAccent, // onSecondary
        palette.surfaceSecondary, // secondaryContainer — the icon-badge fill (CategoryIconBadge, avatars)
        palette.accent, // onSecondaryContainer — icon-badge glyph tint, so icons read as accent-colored
        palette.accent, // tertiary
        palette.onAccent, // onTertiary
        palette.surfaceSecondary, // tertiaryContainer
        palette.accent, // onTertiaryContainer
        palette.background, // background
        onNeutral, // onBackground
        palette.surface, // surface
        onNeutral, // onSurface
        palette.surfaceSecondary, // surfaceVariant
        onSurfaceVariant, // onSurfaceVariant
        SemanticExpenseRed, // surfaceTint — subtle, only affects elevation-overlay tinting
        inverseSurface, // inverseSurface
        inverseOnSurface, // inverseOnSurface
        SemanticExpenseRed, // error — this app's own red, so any Material-internal error state matches
        Color(0xFFFFFFFF), // onError
        palette.surfaceSecondary, // errorContainer
        SemanticExpenseRed, // onErrorContainer
        outline,
        outlineVariant,
        Color(0xFF000000), // scrim — always black regardless of theme, per Material convention
        palette.surface, // surfaceBright — iOS has no brighter-than-surface tone
        palette.surface, // surfaceContainer
        palette.surface, // surfaceContainerHigh
        palette.surface, // surfaceContainerHighest
        palette.surface, // surfaceContainerLow
        palette.surface, // surfaceContainerLowest
        palette.surfaceSecondary // surfaceDim — iOS has no dimmer-than-surface tone
    )
}

private fun paletteFor(preset: AppThemePreset, darkTheme: Boolean): ThemePalette = when (preset) {
    AppThemePreset.MIDNIGHT -> if (darkTheme) {
        ThemePalette(
            accent = MidnightAccentDark,
            onAccent = Color(0xFF000000), // orange accent — black reads far better than white on it
            background = MidnightBackgroundDark,
            backgroundTop = MidnightBackgroundTopDark,
            surface = MidnightSurfaceDark,
            surfaceSecondary = MidnightSurfaceSecondaryDark
        )
    } else {
        ThemePalette(
            accent = MidnightAccentLight,
            onAccent = Color(0xFFFFFFFF),
            background = MidnightBackgroundLight,
            backgroundTop = MidnightBackgroundTopLight,
            surface = MidnightSurfaceLight,
            surfaceSecondary = MidnightSurfaceSecondaryLight
        )
    }
    AppThemePreset.NOIR -> if (darkTheme) {
        ThemePalette(
            accent = NoirAccentDark,
            onAccent = Color(0xFF000000), // white accent — black text/icons on top
            background = NoirBackgroundDark,
            backgroundTop = NoirBackgroundTopDark,
            surface = NoirSurfaceDark,
            surfaceSecondary = NoirSurfaceSecondaryDark
        )
    } else {
        ThemePalette(
            accent = NoirAccentLight,
            onAccent = Color(0xFFFFFFFF), // black accent — white text/icons on top
            background = NoirBackgroundLight,
            backgroundTop = NoirBackgroundTopLight,
            surface = NoirSurfaceLight,
            surfaceSecondary = NoirSurfaceSecondaryLight
        )
    }
}
