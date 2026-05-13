package com.kumbarakala.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ─── Primary Palette ──────────────────────────────────────────────────────────
val Terracotta        = Color(0xFFB85C38)
val ClayOrange        = Color(0xFFC97B63)
val SandBeige         = Color(0xFFF5E6D3)
val EarthBrown        = Color(0xFF6B4226)
val CreamWhite        = Color(0xFFFFF8F0)
val DarkCharcoal      = Color(0xFF2E2E2E)

// ─── Extended Palette ─────────────────────────────────────────────────────────
val ClayGold          = Color(0xFFD4A574)
val WarmAmber         = Color(0xFFE8C4A0)
val DeepClay          = Color(0xFF8B4513)
val SoftTerracotta    = Color(0xFFD4896B)
val MutedSage         = Color(0xFF7A8B6F)
val HeritageTeal      = Color(0xFF3D7A7A)
val WhatsAppGreen     = Color(0xFF25D366)
val SoftGold          = Color(0xFFDAA520)
val ErrorRed          = Color(0xFFCC3333)
val SuccessGreen      = Color(0xFF4A7C59)

// ─── Dark Mode Colors ─────────────────────────────────────────────────────────
val DarkSurface       = Color(0xFF1A1210)
val DarkBackground    = Color(0xFF0F0D0B)
val DarkCard          = Color(0xFF2A2220)
val DarkElevated      = Color(0xFF352D2A)
val DarkOnSurface     = Color(0xFFE8D5C4)
val DarkMuted         = Color(0xFF8A7A6E)

// ─── Transparency Variants ────────────────────────────────────────────────────
val TerracottaAlpha20 = Terracotta.copy(alpha = 0.2f)
val TerracottaAlpha10 = Terracotta.copy(alpha = 0.1f)
val EarthBrownAlpha50 = EarthBrown.copy(alpha = 0.5f)
val BlackAlpha60      = Color.Black.copy(alpha = 0.6f)
val BlackAlpha30      = Color.Black.copy(alpha = 0.3f)
val WhiteAlpha80      = Color.White.copy(alpha = 0.8f)
val WhiteAlpha50      = Color.White.copy(alpha = 0.5f)

// ─── Gradient Brushes ─────────────────────────────────────────────────────────
val TerracottaGradient = Brush.linearGradient(
    colors = listOf(Terracotta, ClayOrange)
)

val TerracottaVerticalGradient = Brush.verticalGradient(
    colors = listOf(Terracotta, ClayOrange)
)

val EarthGradient = Brush.linearGradient(
    colors = listOf(EarthBrown, Terracotta)
)

val EarthVerticalGradient = Brush.verticalGradient(
    colors = listOf(EarthBrown, Terracotta)
)

val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(CreamWhite, SandBeige)
)

val CardOverlayGradient = Brush.verticalGradient(
    colors = listOf(Color.Transparent, BlackAlpha30, BlackAlpha60),
    startY = 100f
)

val SplashGradient = Brush.verticalGradient(
    colors = listOf(EarthBrown, Terracotta, ClayOrange)
)

val DarkBackgroundGradient = Brush.verticalGradient(
    colors = listOf(DarkBackground, DarkSurface)
)
