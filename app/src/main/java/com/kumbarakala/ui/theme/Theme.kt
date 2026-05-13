package com.kumbarakala.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── Light Color Scheme ───────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = SoftTerracotta,
    onPrimaryContainer = EarthBrown,
    secondary = ClayOrange,
    onSecondary = Color.White,
    secondaryContainer = WarmAmber,
    onSecondaryContainer = EarthBrown,
    tertiary = EarthBrown,
    onTertiary = Color.White,
    tertiaryContainer = ClayGold,
    onTertiaryContainer = DarkCharcoal,
    background = CreamWhite,
    onBackground = DarkCharcoal,
    surface = CreamWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SandBeige,
    onSurfaceVariant = EarthBrown,
    outline = ClayOrange,
    outlineVariant = WarmAmber,
    error = ErrorRed,
    onError = Color.White,
    inverseSurface = DarkCharcoal,
    inverseOnSurface = CreamWhite,
    inversePrimary = SoftTerracotta,
    surfaceTint = Terracotta
)

// ─── Dark Color Scheme ────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary = SoftTerracotta,
    onPrimary = DarkBackground,
    primaryContainer = Terracotta,
    onPrimaryContainer = SandBeige,
    secondary = ClayGold,
    onSecondary = DarkBackground,
    secondaryContainer = DeepClay,
    onSecondaryContainer = WarmAmber,
    tertiary = WarmAmber,
    onTertiary = DarkBackground,
    tertiaryContainer = EarthBrown,
    onTertiaryContainer = SandBeige,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkMuted,
    outline = DarkMuted,
    outlineVariant = DarkElevated,
    error = Color(0xFFFF6B6B),
    onError = DarkBackground,
    inverseSurface = SandBeige,
    inverseOnSurface = DarkCharcoal,
    inversePrimary = EarthBrown,
    surfaceTint = SoftTerracotta
)

// ─── Extended Colors ──────────────────────────────────────────────────────────
data class KumbaraExtendedColors(
    val whatsAppGreen: Color,
    val cardBackground: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val divider: Color,
    val textHint: Color,
    val heroOverlay: Color,
    val accentGold: Color
)

val LocalKumbaraColors = compositionLocalOf {
    KumbaraExtendedColors(
        whatsAppGreen = WhatsAppGreen,
        cardBackground = Color.White,
        shimmerBase = SandBeige,
        shimmerHighlight = CreamWhite,
        divider = WarmAmber,
        textHint = ClayOrange.copy(alpha = 0.5f),
        heroOverlay = BlackAlpha60,
        accentGold = SoftGold
    )
}

@Composable
fun KumbaraKalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val extendedColors = if (darkTheme) {
        KumbaraExtendedColors(
            whatsAppGreen = WhatsAppGreen,
            cardBackground = DarkCard,
            shimmerBase = DarkElevated,
            shimmerHighlight = DarkCard,
            divider = DarkElevated,
            textHint = DarkMuted,
            heroOverlay = Color.Black.copy(alpha = 0.7f),
            accentGold = SoftGold
        )
    } else {
        KumbaraExtendedColors(
            whatsAppGreen = WhatsAppGreen,
            cardBackground = Color.White,
            shimmerBase = SandBeige,
            shimmerHighlight = CreamWhite,
            divider = WarmAmber.copy(alpha = 0.3f),
            textHint = ClayOrange.copy(alpha = 0.5f),
            heroOverlay = BlackAlpha60,
            accentGold = SoftGold
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) DarkBackground.toArgb() else EarthBrown.toArgb()
            window.navigationBarColor = if (darkTheme) DarkBackground.toArgb() else CreamWhite.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalKumbaraColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
