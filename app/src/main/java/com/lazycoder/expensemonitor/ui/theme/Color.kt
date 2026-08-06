package com.lazycoder.expensemonitor.ui.theme

import androidx.compose.ui.graphics.Color

// Midnight (default) — dark mode is the exact value from the iOS app's Theme.midnight
// definition (the app's formal brand color, #FF6B35). Light mode deliberately diverges
// from iOS here: it used to mirror iOS's purple light accent, but that made Midnight's
// own light/dark modes show two unrelated brand colors. Light mode now pairs the same
// orange with a warm off-white background instead — the old purple pairing lives on as
// its own separate "Violet" preset below. Dark mode's backgroundTop equals background
// exactly (no gradient in dark), only light mode has a real gradient wash.
val MidnightAccentLight = Color(0xFFFF6B35)
val MidnightAccentDark = Color(0xFFFF6B35)
val MidnightBackgroundLight = Color(0xFFFFFFFF)
val MidnightBackgroundTopLight = Color(0xFFFFE8DC)
val MidnightSurfaceLight = Color(0xFFFFFFFF)
val MidnightSurfaceSecondaryLight = Color(0xFFF5EDE8)
val MidnightBackgroundDark = Color(0xFF0D0D0F)
val MidnightBackgroundTopDark = Color(0xFF0D0D0F)
val MidnightSurfaceDark = Color(0xFF1C1C1E)
val MidnightSurfaceSecondaryDark = Color(0xFF2C2C2E)

// Violet — the light-mode pairing this app's Midnight preset used to have, now split
// into its own standalone theme (see note above) rather than deleted. Light mode is an
// exact carry-over of the old Midnight light values. Dark mode is new: a plain
// near-black surface would make this same medium-saturation purple read muddy/low-
// contrast, so dark mode lifts to a brighter lavender on a purple-tinted near-black,
// the same "brighten for dark mode" move Onyx's gold/bronze pair already makes.
val VioletAccentLight = Color(0xFF5B4B94)
val VioletAccentDark = Color(0xFFA78BFA)
val VioletBackgroundLight = Color(0xFFF4F2FB)
val VioletBackgroundTopLight = Color(0xFFE3DEFA)
val VioletSurfaceLight = Color(0xFFFFFFFF)
val VioletSurfaceSecondaryLight = Color(0xFFECE9F7)
val VioletBackgroundDark = Color(0xFF15111F)
val VioletBackgroundTopDark = Color(0xFF15111F)
val VioletSurfaceDark = Color(0xFF211B33)
val VioletSurfaceSecondaryDark = Color(0xFF2E2647)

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

// Dusk — a Color Hunt palette (#111844 / #4B5694 / #7288AE / #EAE0CF) mapped onto this
// app's theme shape. Dark mode's backgroundTop equals background (no gradient), only
// light mode has a real gradient wash, matching the other presets' convention.
val DuskAccentLight = Color(0xFF111844)
val DuskBackgroundLight = Color(0xFFEAE0CF)
val DuskBackgroundTopLight = Color(0xFFD2D5E4)
val DuskSurfaceLight = Color(0xFFFFFFFF)
val DuskSurfaceSecondaryLight = Color(0xFFE3E7EF)
val DuskAccentDark = Color(0xFFEAE0CF)
val DuskBackgroundDark = Color(0xFF111844)
val DuskBackgroundTopDark = Color(0xFF111844)
val DuskSurfaceDark = Color(0xFF292F57)
val DuskSurfaceSecondaryDark = Color(0xFF323B6E)

// Lagoon — a Color Hunt palette (#222831 / #393E46 / #00ADB5 / #EEEEEE) mapped onto this
// app's theme shape. Unlike Dusk, this palette gives a genuine standalone
// accent (the teal) separate from its dark/light tones, so the accent stays the same
// teal in both modes rather than flipping between the darkest/lightest swatch.
val LagoonAccent = Color(0xFF00ADB5)
val LagoonBackgroundLight = Color(0xFFEEEEEE)
val LagoonBackgroundTopLight = Color(0xFFD9F3F4)
val LagoonSurfaceLight = Color(0xFFFFFFFF)
val LagoonSurfaceSecondaryLight = Color(0xFFE1E2E3)
val LagoonBackgroundDark = Color(0xFF222831)
val LagoonBackgroundTopDark = Color(0xFF222831)
val LagoonSurfaceDark = Color(0xFF393E46)
val LagoonSurfaceSecondaryDark = Color(0xFF6B6E74)

// Onyx — dark mode is built directly from a user-supplied 4-swatch near-black palette
// (#0f0f10 / #070707 / #1d1d1f / #000000); none of those four are light enough for a
// light mode, so light mode is a generated complement instead, not derived from the
// swatches. Neither given palette nor the generated one included an accent bright enough
// to work as an interactive color, so accent is a chosen gold/bronze pair — bright gold
// against the void-black dark mode, a deeper bronze (same family, dark enough to contrast
// on light surfaces) for light mode.
val OnyxAccentLight = Color(0xFF7A5900)
val OnyxBackgroundLight = Color(0xFFF5F5F5)
val OnyxBackgroundTopLight = Color(0xFFFFF6E0)
val OnyxSurfaceLight = Color(0xFFFFFFFF)
val OnyxSurfaceSecondaryLight = Color(0xFFECECEC)
val OnyxAccentDark = Color(0xFFFFB300)
val OnyxBackgroundDark = Color(0xFF000000)
val OnyxBackgroundTopDark = Color(0xFF000000)
val OnyxSurfaceDark = Color(0xFF0F0F10)
val OnyxSurfaceSecondaryDark = Color(0xFF1D1D1F)
