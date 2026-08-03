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
    val surfaceSecondary: Color,
    val income: Color,
    val expense: Color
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

// Per-theme income/expense pairs — fully derived per preset, not a shared default. Every
// theme gets its own green/red hue-nudged to harmonize with that theme's specific accent/
// mood (not just contrast-patched where a clash happened to exist), while every value
// stays unambiguously "green = income" / "red = expense" — hue shifts are kept subtle
// enough that the semantic meaning never gets lost. Dark-mode values are also brightened
// per preset's own dark-surface luminance (near-black presets need less lift than Slate's
// medium-luminance blue-gray surface, for example).
private val MidnightIncomeLight = Color(0xFF43A047) // fresh grass green — complements Midnight's purple accent
private val MidnightExpenseLight = Color(0xFFD32F2F)
private val MidnightIncomeDark = Color(0xFF66BB6A)
private val MidnightExpenseDark = Color(0xFFFF5252) // coral-red, kept clearly distinct from the orange accent

private val NoirIncomeLight = Color(0xFF2E7D32) // Noir's whole identity is starkness, so its pair stays the
private val NoirExpenseLight = Color(0xFFC62828) // most neutral/textbook green-red of all six presets
private val NoirIncomeDark = Color(0xFF4CAF50)
private val NoirExpenseDark = Color(0xFFF44336)

private val DuskIncomeLight = Color(0xFF33691E) // deep olive-green — earthier, matches Dusk's vintage cream/navy
private val DuskExpenseLight = Color(0xFFB71C1C) // deep brick red
private val DuskIncomeDark = Color(0xFF6FCF7F)
private val DuskExpenseDark = Color(0xFFFF6B6B)

private val SlateIncomeLight = Color(0xFF2E8B77) // teal-leaning green — ties into Slate's cool blue-gray family
private val SlateExpenseLight = Color(0xFFC62828) // kept vivid so it still pops against the muted palette
private val SlateIncomeDark = Color(0xFF4DB6AC) // teal-green, same cool-family nudge as the light value
private val SlateExpenseDark = Color(0xFFFF8A80)

private val SageIncomeLight = Color(0xFF7CB342) // lime-leaning green — deliberately NOT forest-green, so it
private val SageExpenseLight = Color(0xFFC62828) // reads as "an amount" rather than blending into Sage's own green
private val SageIncomeDark = Color(0xFFB9F6CA)
private val SageExpenseDark = Color(0xFFFF8A80)

private val LagoonIncomeLight = Color(0xFF388E3C) // pure grass green — deliberately NOT teal, so it doesn't
private val LagoonExpenseLight = Color(0xFFD32F2F) // read as just another shade of Lagoon's own teal accent
private val LagoonIncomeDark = Color(0xFF81C784)
private val LagoonExpenseDark = Color(0xFFFF6E6E)

private val OnyxIncomeLight = Color(0xFF1B5E20) // deep emerald/wine — rich, premium tones matching the black+gold mood
private val OnyxExpenseLight = Color(0xFF9A1B1B)
private val OnyxIncomeDark = Color(0xFF2ECC71)
private val OnyxExpenseDark = Color(0xFFE53935)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        income = MidnightIncomeLight,
        expense = MidnightExpenseLight,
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
        income = palette.income,
        expense = palette.expense,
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
        palette.expense, // surfaceTint — subtle, only affects elevation-overlay tinting
        inverseSurface, // inverseSurface
        inverseOnSurface, // inverseOnSurface
        palette.expense, // error — now the same per-theme red used for expense amounts
        Color(0xFFFFFFFF), // onError
        palette.surfaceSecondary, // errorContainer
        palette.expense, // onErrorContainer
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
            surfaceSecondary = MidnightSurfaceSecondaryDark,
            income = MidnightIncomeDark,
            expense = MidnightExpenseDark
        )
    } else {
        ThemePalette(
            accent = MidnightAccentLight,
            onAccent = Color(0xFFFFFFFF),
            background = MidnightBackgroundLight,
            backgroundTop = MidnightBackgroundTopLight,
            surface = MidnightSurfaceLight,
            surfaceSecondary = MidnightSurfaceSecondaryLight,
            income = MidnightIncomeLight,
            expense = MidnightExpenseLight
        )
    }
    AppThemePreset.NOIR -> if (darkTheme) {
        ThemePalette(
            accent = NoirAccentDark,
            onAccent = Color(0xFF000000), // white accent — black text/icons on top
            background = NoirBackgroundDark,
            backgroundTop = NoirBackgroundTopDark,
            surface = NoirSurfaceDark,
            surfaceSecondary = NoirSurfaceSecondaryDark,
            income = NoirIncomeDark,
            expense = NoirExpenseDark
        )
    } else {
        ThemePalette(
            accent = NoirAccentLight,
            onAccent = Color(0xFFFFFFFF), // black accent — white text/icons on top
            background = NoirBackgroundLight,
            backgroundTop = NoirBackgroundTopLight,
            surface = NoirSurfaceLight,
            surfaceSecondary = NoirSurfaceSecondaryLight,
            income = NoirIncomeLight,
            expense = NoirExpenseLight
        )
    }
    AppThemePreset.DUSK -> if (darkTheme) {
        ThemePalette(
            accent = DuskAccentDark,
            onAccent = Color(0xFF000000), // cream accent — black reads better than white on it
            background = DuskBackgroundDark,
            backgroundTop = DuskBackgroundTopDark,
            surface = DuskSurfaceDark,
            surfaceSecondary = DuskSurfaceSecondaryDark,
            income = DuskIncomeDark,
            expense = DuskExpenseDark
        )
    } else {
        ThemePalette(
            accent = DuskAccentLight,
            onAccent = Color(0xFFFFFFFF), // dark navy accent — white text/icons on top
            background = DuskBackgroundLight,
            backgroundTop = DuskBackgroundTopLight,
            surface = DuskSurfaceLight,
            surfaceSecondary = DuskSurfaceSecondaryLight,
            income = DuskIncomeLight,
            expense = DuskExpenseLight
        )
    }
    AppThemePreset.SLATE -> if (darkTheme) {
        ThemePalette(
            accent = SlateAccentDark,
            onAccent = Color(0xFF000000), // pale blue accent — black reads better than white on it
            background = SlateBackgroundDark,
            backgroundTop = SlateBackgroundTopDark,
            surface = SlateSurfaceDark,
            surfaceSecondary = SlateSurfaceSecondaryDark,
            income = SlateIncomeDark,
            expense = SlateExpenseDark
        )
    } else {
        ThemePalette(
            accent = SlateAccentLight,
            onAccent = Color(0xFFFFFFFF), // dark navy accent — white text/icons on top
            background = SlateBackgroundLight,
            backgroundTop = SlateBackgroundTopLight,
            surface = SlateSurfaceLight,
            surfaceSecondary = SlateSurfaceSecondaryLight,
            income = SlateIncomeLight,
            expense = SlateExpenseLight
        )
    }
    AppThemePreset.SAGE -> if (darkTheme) {
        ThemePalette(
            accent = SageAccentDark,
            onAccent = Color(0xFF000000), // mid-tone green accent — black reads far better than white on it
            background = SageBackgroundDark,
            backgroundTop = SageBackgroundTopDark,
            surface = SageSurfaceDark,
            surfaceSecondary = SageSurfaceSecondaryDark,
            income = SageIncomeDark,
            expense = SageExpenseDark
        )
    } else {
        ThemePalette(
            accent = SageAccentLight,
            onAccent = Color(0xFFFFFFFF), // dark charcoal accent — white text/icons on top
            background = SageBackgroundLight,
            backgroundTop = SageBackgroundTopLight,
            surface = SageSurfaceLight,
            surfaceSecondary = SageSurfaceSecondaryLight,
            income = SageIncomeLight,
            expense = SageExpenseLight
        )
    }
    // Accent deliberately does NOT flip between modes here, unlike Dusk/Slate/Sage —
    // this palette gives a genuine standalone accent (teal), not just a darkest/lightest
    // swatch pressed into service as one.
    AppThemePreset.LAGOON -> if (darkTheme) {
        ThemePalette(
            accent = LagoonAccent,
            onAccent = Color(0xFF000000), // mid-tone teal — black reads far better than white on it
            background = LagoonBackgroundDark,
            backgroundTop = LagoonBackgroundTopDark,
            surface = LagoonSurfaceDark,
            surfaceSecondary = LagoonSurfaceSecondaryDark,
            income = LagoonIncomeDark,
            expense = LagoonExpenseDark
        )
    } else {
        ThemePalette(
            accent = LagoonAccent,
            onAccent = Color(0xFF000000),
            background = LagoonBackgroundLight,
            backgroundTop = LagoonBackgroundTopLight,
            surface = LagoonSurfaceLight,
            surfaceSecondary = LagoonSurfaceSecondaryLight,
            income = LagoonIncomeLight,
            expense = LagoonExpenseLight
        )
    }
    AppThemePreset.ONYX -> if (darkTheme) {
        ThemePalette(
            accent = OnyxAccentDark,
            onAccent = Color(0xFF000000), // bright gold accent — black reads far better than white on it
            background = OnyxBackgroundDark,
            backgroundTop = OnyxBackgroundTopDark,
            surface = OnyxSurfaceDark,
            surfaceSecondary = OnyxSurfaceSecondaryDark,
            income = OnyxIncomeDark,
            expense = OnyxExpenseDark
        )
    } else {
        ThemePalette(
            accent = OnyxAccentLight,
            onAccent = Color(0xFFFFFFFF), // deep bronze accent — white text/icons on top
            background = OnyxBackgroundLight,
            backgroundTop = OnyxBackgroundTopLight,
            surface = OnyxSurfaceLight,
            surfaceSecondary = OnyxSurfaceSecondaryLight,
            income = OnyxIncomeLight,
            expense = OnyxExpenseLight
        )
    }
}
