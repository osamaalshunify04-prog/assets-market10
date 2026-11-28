package com.assetsmarket.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val MarketGold = Color(0xFFD7AE52)
val MarketDarkRed = Color(0xFF6B2028)
val MarketBackground = Color(0xFF090909)
val MarketSurface = Color(0xFF171715)
val MarketMuted = Color(0xFFAAA49A)

val MarketColorScheme = darkColorScheme(
    primary = MarketGold,
    onPrimary = Color(0xFF171208),
    secondary = MarketDarkRed,
    onSecondary = Color.White,
    background = MarketBackground,
    onBackground = Color(0xFFF4F0E8),
    surface = MarketSurface,
    onSurface = Color(0xFFF4F0E8),
    surfaceVariant = Color(0xFF272522),
    onSurfaceVariant = MarketMuted
)
