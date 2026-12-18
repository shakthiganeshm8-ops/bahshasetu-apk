package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun lightSchemeFor(style: IndianThemeStyle): ColorScheme = when (style) {
    IndianThemeStyle.SAFFRON_PEACOCK -> lightColorScheme(
        primary = SaffronPrimary,
        onPrimary = Color.White,
        primaryContainer = SaffronContainer,
        onPrimaryContainer = OnSaffronContainer,
        secondary = PeacockSecondary,
        onSecondary = Color.White,
        secondaryContainer = PeacockContainer,
        onSecondaryContainer = OnPeacockContainer,
        tertiary = EmeraldTertiary,
        onTertiary = Color.White,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = OnEmeraldContainer,
        background = CreamBackground,
        onBackground = InkOnLight,
        surface = WarmSurface,
        onSurface = InkOnLight,
        surfaceVariant = WarmSurfaceVariant,
        onSurfaceVariant = MutedInkOnLight,
        outline = WarmOutline,
        error = CrimsonError,
        onError = Color.White,
        errorContainer = CrimsonSoft,
        onErrorContainer = Color(0xFF7F1D1D)
    )
    IndianThemeStyle.JAIPUR_LOTUS -> lightColorScheme(
        primary = JaipurRosePrimary,
        onPrimary = Color.White,
        primaryContainer = JaipurRoseContainer,
        onPrimaryContainer = OnJaipurRoseContainer,
        secondary = SandstoneGoldSecondary,
        onSecondary = Color.White,
        secondaryContainer = SandstoneGoldContainer,
        onSecondaryContainer = OnSandstoneGoldContainer,
        tertiary = EmeraldTertiary,
        onTertiary = Color.White,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = OnEmeraldContainer,
        background = Color(0xFFFFF8F9),
        onBackground = InkOnLight,
        surface = Color(0xFFFFF3F5),
        onSurface = InkOnLight,
        surfaceVariant = Color(0xFFF7E7EB),
        onSurfaceVariant = MutedInkOnLight,
        outline = Color(0xFFEDD4DA),
        error = CrimsonError,
        onError = Color.White,
        errorContainer = CrimsonSoft,
        onErrorContainer = Color(0xFF7F1D1D)
    )
    IndianThemeStyle.MYSORE_SILK -> lightColorScheme(
        primary = MysorePurplePrimary,
        onPrimary = Color.White,
        primaryContainer = MysorePurpleContainer,
        onPrimaryContainer = OnMysorePurpleContainer,
        secondary = TempleGoldSecondary,
        onSecondary = Color.White,
        secondaryContainer = TempleGoldContainer,
        onSecondaryContainer = OnTempleGoldContainer,
        tertiary = EmeraldTertiary,
        onTertiary = Color.White,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = OnEmeraldContainer,
        background = Color(0xFFFCF9FF),
        onBackground = InkOnLight,
        surface = Color(0xFFF8F4FF),
        onSurface = InkOnLight,
        surfaceVariant = Color(0xFFEFE8FB),
        onSurfaceVariant = MutedInkOnLight,
        outline = Color(0xFFE2D7F4),
        error = CrimsonError,
        onError = Color.White,
        errorContainer = CrimsonSoft,
        onErrorContainer = Color(0xFF7F1D1D)
    )
    IndianThemeStyle.KERALA_BACKWATERS -> lightColorScheme(
        primary = KeralaEmeraldPrimary,
        onPrimary = Color.White,
        primaryContainer = KeralaEmeraldContainer,
        onPrimaryContainer = OnKeralaEmeraldContainer,
        secondary = MonsoonTealSecondary,
        onSecondary = Color.White,
        secondaryContainer = MonsoonTealContainer,
        onSecondaryContainer = OnMonsoonTealContainer,
        tertiary = SaffronPrimary,
        onTertiary = Color.White,
        tertiaryContainer = SaffronContainer,
        onTertiaryContainer = OnSaffronContainer,
        background = Color(0xFFF8FCF9),
        onBackground = InkOnLight,
        surface = Color(0xFFF1F9F4),
        onSurface = InkOnLight,
        surfaceVariant = Color(0xFFE4F2E9),
        onSurfaceVariant = MutedInkOnLight,
        outline = Color(0xFFCDE3D5),
        error = CrimsonError,
        onError = Color.White,
        errorContainer = CrimsonSoft,
        onErrorContainer = Color(0xFF7F1D1D)
    )
}

private fun darkSchemeFor(style: IndianThemeStyle): ColorScheme = when (style) {
    IndianThemeStyle.SAFFRON_PEACOCK -> darkColorScheme(
        primary = SaffronDark,
        onPrimary = Color(0xFF471B00),
        primaryContainer = SaffronContainerDark,
        onPrimaryContainer = Color(0xFFFFDCC7),
        secondary = PeacockDark,
        onSecondary = Color(0xFF003642),
        secondaryContainer = PeacockContainerDark,
        onSecondaryContainer = Color(0xFFBAF2FF),
        tertiary = EmeraldDark,
        onTertiary = Color(0xFF003917),
        tertiaryContainer = EmeraldContainerDark,
        onTertiaryContainer = Color(0xFFC4FCD3),
        background = DarkBackground,
        onBackground = InkOnDark,
        surface = DarkSurface,
        onSurface = InkOnDark,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = MutedInkOnDark,
        outline = DarkOutline,
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2)
    )
    IndianThemeStyle.JAIPUR_LOTUS -> darkColorScheme(
        primary = Color(0xFFFFB2C1),
        onPrimary = Color(0xFF5E1127),
        primaryContainer = Color(0xFF831838),
        onPrimaryContainer = Color(0xFFFFD9E0),
        secondary = Color(0xFFFCD34D),
        onSecondary = Color(0xFF422006),
        secondaryContainer = Color(0xFF78350F),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = EmeraldDark,
        onTertiary = Color(0xFF003917),
        tertiaryContainer = EmeraldContainerDark,
        onTertiaryContainer = Color(0xFFC4FCD3),
        background = Color(0xFF1A1215),
        onBackground = InkOnDark,
        surface = Color(0xFF24191D),
        onSurface = InkOnDark,
        surfaceVariant = Color(0xFF332329),
        onSurfaceVariant = MutedInkOnDark,
        outline = Color(0xFF4D373F),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2)
    )
    IndianThemeStyle.MYSORE_SILK -> darkColorScheme(
        primary = Color(0xFFC4B5FD),
        onPrimary = Color(0xFF2E1065),
        primaryContainer = Color(0xFF4C1D95),
        onPrimaryContainer = Color(0xFFEDE9FE),
        secondary = Color(0xFFFCD34D),
        onSecondary = Color(0xFF422006),
        secondaryContainer = Color(0xFF78350F),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = EmeraldDark,
        onTertiary = Color(0xFF003917),
        tertiaryContainer = EmeraldContainerDark,
        onTertiaryContainer = Color(0xFFC4FCD3),
        background = Color(0xFF15121D),
        onBackground = InkOnDark,
        surface = Color(0xFF1E1A29),
        onSurface = InkOnDark,
        surfaceVariant = Color(0xFF2B253A),
        onSurfaceVariant = MutedInkOnDark,
        outline = Color(0xFF443B59),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2)
    )
    IndianThemeStyle.KERALA_BACKWATERS -> darkColorScheme(
        primary = EmeraldDark,
        onPrimary = Color(0xFF003917),
        primaryContainer = EmeraldContainerDark,
        onPrimaryContainer = Color(0xFFC4FCD3),
        secondary = Color(0xFF5EEAD4),
        onSecondary = Color(0xFF042F2E),
        secondaryContainer = Color(0xFF115E59),
        onSecondaryContainer = Color(0xFFCCFBF1),
        tertiary = SaffronDark,
        onTertiary = Color(0xFF471B00),
        tertiaryContainer = SaffronContainerDark,
        onTertiaryContainer = Color(0xFFFFDCC7),
        background = Color(0xFF101813),
        onBackground = InkOnDark,
        surface = Color(0xFF17221B),
        onSurface = InkOnDark,
        surfaceVariant = Color(0xFF223128),
        onSurfaceVariant = MutedInkOnDark,
        outline = Color(0xFF364B3E),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2)
    )
}

val BhashaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BhashaSetuTheme(
    themeStyle: IndianThemeStyle = IndianThemeStyle.SAFFRON_PEACOCK,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) darkSchemeFor(themeStyle) else lightSchemeFor(themeStyle)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BhashaShapes,
        content = content
    )
}
