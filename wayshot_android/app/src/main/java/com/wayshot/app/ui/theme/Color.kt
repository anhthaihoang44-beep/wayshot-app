package com.wayshot.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Backgrounds
val BgDark = Color(0xFF0C0D12)
val BgCanvas = Color(0xFF000000)
val BgSurface = Color(0xFF141620)
val BgSurfaceElevated = Color(0xFF1C1E2B)
val BgSurfaceHover = Color(0xFF26293A)
val BgGlass = Color(0xCC141620)

// Borders
val BorderSubtle = Color(0x1FFFFFFF)
val BorderMedium = Color(0x33FFFFFF)
val BorderAccent = Color(0x66FF2D55)

// Cherry Red / Hot Pink Palette inspired by DigiCam / Aesthetic apps
val CherryPrimary = Color(0xFFFF2D55)
val CherryCrimson = Color(0xFFE11D48)
val CherryCoral = Color(0xFFFF6B81)
val CherryPeach = Color(0xFFFFA07A)
val RetroOrange = Color(0xFFFF7A00)
val FlashGlow = Color(0xFFFFE66D)

// Brand Gradients
val BrandGradient = Brush.horizontalGradient(
    listOf(Color(0xFFFF2D55), Color(0xFFE11D48))
)

val BrandGradientVertical = Brush.verticalGradient(
    listOf(Color(0xFFFF6B81), Color(0xFFE11D48))
)

val ProBadgeGradient = Brush.linearGradient(
    listOf(Color(0xFFFFDF00), Color(0xFFF59E0B))
)

// Legacy alias mappings for compatibility
val AccentPrimary = CherryPrimary
val AccentPink = CherryCoral
val AccentEmerald = Color(0xFF10B981)
val AccentAmber = RetroOrange
val AccentViolet = Color(0xFFA855F7)

// Text tokens
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA1A1AA)
val TextMuted = Color(0xFF71717A)
