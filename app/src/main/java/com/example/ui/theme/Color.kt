package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class IndianThemeStyle(val displayName: String, val subtitle: String, val previewHex: Color) {
    SAFFRON_PEACOCK("Kashi Saffron", "Marigold orange & peacock teal", Color(0xFFE86A17)),
    JAIPUR_LOTUS("Jaipur Lotus", "Pink City rose & sandstone gold", Color(0xFFC23B5A)),
    MYSORE_SILK("Mysore Silk", "Royal mulberry & temple gold", Color(0xFF6D28D9)),
    KERALA_BACKWATERS("Kerala Palm", "Lush emerald & monsoon teal", Color(0xFF15803D))
}

// 1. Kashi Saffron & Peacock (Default)
val SaffronPrimary = Color(0xFFE86A17)
val SaffronContainer = Color(0xFFFFE5D0)
val OnSaffronContainer = Color(0xFF542100)
val PeacockSecondary = Color(0xFF0E7490)
val PeacockContainer = Color(0xFFCFFAFE)
val OnPeacockContainer = Color(0xFF083344)
val EmeraldTertiary = Color(0xFF15803D)
val EmeraldContainer = Color(0xFFDCFCE7)
val OnEmeraldContainer = Color(0xFF052E16)

// 2. Jaipur Lotus & Sandstone
val JaipurRosePrimary = Color(0xFFC23B5A)
val JaipurRoseContainer = Color(0xFFFFE4EA)
val OnJaipurRoseContainer = Color(0xFF590D22)
val SandstoneGoldSecondary = Color(0xFFB45309)
val SandstoneGoldContainer = Color(0xFFFEF3C7)
val OnSandstoneGoldContainer = Color(0xFF451A03)

// 3. Mysore Silk & Temple Gold
val MysorePurplePrimary = Color(0xFF6D28D9)
val MysorePurpleContainer = Color(0xFFEDE9FE)
val OnMysorePurpleContainer = Color(0xFF2E1065)
val TempleGoldSecondary = Color(0xFFD97706)
val TempleGoldContainer = Color(0xFFFEF3C7)
val OnTempleGoldContainer = Color(0xFF451A03)

// 4. Kerala Palm & Monsoon Teal
val KeralaEmeraldPrimary = Color(0xFF15803D)
val KeralaEmeraldContainer = Color(0xFFDCFCE7)
val OnKeralaEmeraldContainer = Color(0xFF052E16)
val MonsoonTealSecondary = Color(0xFF0F766E)
val MonsoonTealContainer = Color(0xFFCCFBF1)
val OnMonsoonTealContainer = Color(0xFF042F2E)

// Shared Warm Paper & Surfaces
val MarigoldGold = Color(0xFFF59E0B)
val CrimsonError = Color(0xFFDC2626)
val CrimsonSoft = Color(0xFFFEE2E2)

val CreamBackground = Color(0xFFFFFBF5)
val WarmSurface = Color(0xFFFFF8EE)
val WarmSurfaceVariant = Color(0xFFF5ECE0)
val InkOnLight = Color(0xFF1C1917)
val MutedInkOnLight = Color(0xFF57534E)
val WarmOutline = Color(0xFFE7DDD0)

// Dark Theme Tokens
val SaffronDark = Color(0xFFFFB68A)
val SaffronContainerDark = Color(0xFF733000)
val PeacockDark = Color(0xFF67E8F9)
val PeacockContainerDark = Color(0xFF164E63)
val EmeraldDark = Color(0xFF86EFAC)
val EmeraldContainerDark = Color(0xFF14532D)
val DarkBackground = Color(0xFF171310)
val DarkSurface = Color(0xFF211B16)
val DarkSurfaceVariant = Color(0xFF2E261F)
val InkOnDark = Color(0xFFFAF5EE)
val MutedInkOnDark = Color(0xFFD6CFC7)
val DarkOutline = Color(0xFF473C33)
