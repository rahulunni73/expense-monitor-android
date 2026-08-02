package com.lazycoder.expensemonitor.ui.theme

import androidx.compose.ui.graphics.Color

// Midnight (default) — exact values from the iOS app's Theme.midnight definition.
// Note: dark mode's backgroundTop equals background exactly (no gradient in dark), only
// light mode has a real lavender gradient.
val MidnightAccentLight = Color(0xFF5B4B94)
val MidnightAccentDark = Color(0xFFFF6B35)
val MidnightBackgroundLight = Color(0xFFF4F2FB)
val MidnightBackgroundTopLight = Color(0xFFE3DEFA)
val MidnightSurfaceLight = Color(0xFFFFFFFF)
val MidnightSurfaceSecondaryLight = Color(0xFFECE9F7)
val MidnightBackgroundDark = Color(0xFF0D0D0F)
val MidnightBackgroundTopDark = Color(0xFF0D0D0F)
val MidnightSurfaceDark = Color(0xFF1C1C1E)
val MidnightSurfaceSecondaryDark = Color(0xFF2C2C2E)

// Noir — exact values from the iOS app's Theme.noir definition. background and
// backgroundTop are identical in both modes — Noir has no gradient at all, in either
// light or dark.
val NoirAccentLight = Color(0xFF000000)
val NoirBackgroundLight = Color(0xFFFFFFFF)
val NoirBackgroundTopLight = Color(0xFFFFFFFF)
val NoirSurfaceLight = Color(0xFFFFFFFF)
val NoirSurfaceSecondaryLight = Color(0xFFF2F2F2)
val NoirAccentDark = Color(0xFFFFFFFF)
val NoirBackgroundDark = Color(0xFF000000)
val NoirBackgroundTopDark = Color(0xFF000000)
val NoirSurfaceDark = Color(0xFF1A1A1A)
val NoirSurfaceSecondaryDark = Color(0xFF262626)

// Same income/expense semantics across both presets and both modes — spec's Theming
// section doesn't call out different hex values per preset the way it does for accent.
val SemanticIncomeGreen = Color(0xFF2E7D32)
val SemanticExpenseRed = Color(0xFFC62828)
