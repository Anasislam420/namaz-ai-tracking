package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

object SalahSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object SalahRadius {
    val pill = RoundedCornerShape(50)
    val chip = RoundedCornerShape(14.dp)
    val inner = RoundedCornerShape(16.dp)
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val card = RoundedCornerShape(24.dp)
}

@Immutable
data class SalahExtendedColors(
    val isDark: Boolean,
    val surfaceLevel1: Color,
    val surfaceLevel2: Color,
    val surfaceLevel3: Color,
    val cardBorder: Color,
    val paperCard: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val goldHighlight: Color,
    val goldSoftContainer: Color,
    val statusDone: Color,
    val statusJamaat: Color,
    val statusQada: Color,
    val statusMissed: Color,
    val statusPending: Color,
    val statusNafl: Color
)

private val LightExtendedColors = SalahExtendedColors(
    isDark = false,
    surfaceLevel1 = SoftWhiteSurface,
    surfaceLevel2 = SoftWarmSurface,
    surfaceLevel3 = Color(0xFFE7E4D8),
    cardBorder = LightBorder,
    paperCard = WarmPaperSurface,
    heroGradientStart = EmeraldDeep,
    heroGradientEnd = NavyMidnight,
    goldHighlight = GoldAccent,
    goldSoftContainer = GoldLight.copy(alpha = 0.55f),
    statusDone = StatusCompleted,
    statusJamaat = StatusJamaat,
    statusQada = StatusQada,
    statusMissed = StatusMissed,
    statusPending = StatusPending,
    statusNafl = StatusNafl
)

private val DarkExtendedColors = SalahExtendedColors(
    isDark = true,
    surfaceLevel1 = NavySurfaceL1,
    surfaceLevel2 = NavySurfaceL2,
    surfaceLevel3 = NavySurfaceL3,
    cardBorder = NavyBorder,
    paperCard = NavySurfaceL2,
    heroGradientStart = EmeraldDeep,
    heroGradientEnd = NavyMidnight,
    goldHighlight = GoldBright,
    goldSoftContainer = GoldMutedDark,
    statusDone = StatusCompletedDark,
    statusJamaat = StatusJamaatDark,
    statusQada = StatusQadaDark,
    statusMissed = StatusMissedDark,
    statusPending = StatusPendingDark,
    statusNafl = StatusNaflDark
)

private val RoyalEmeraldExtendedColors = SalahExtendedColors(
    isDark = true,
    surfaceLevel1 = EmeraldSurfaceL1,
    surfaceLevel2 = EmeraldSurfaceL2,
    surfaceLevel3 = EmeraldSurfaceL3,
    cardBorder = EmeraldBorder,
    paperCard = EmeraldSurfaceL2,
    heroGradientStart = Color(0xFF0A4E3A),
    heroGradientEnd = EmeraldCanvas,
    goldHighlight = GoldBright,
    goldSoftContainer = GoldMutedDark,
    statusDone = StatusCompletedDark,
    statusJamaat = StatusJamaatDark,
    statusQada = StatusQadaDark,
    statusMissed = StatusMissedDark,
    statusPending = StatusPendingDark,
    statusNafl = StatusNaflDark
)

val LocalSalahColors = staticCompositionLocalOf { LightExtendedColors }

private val LightSalahColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SoftWhiteSurface,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = SoftWhiteSurface,
    secondaryContainer = GoldLight,
    onSecondaryContainer = NavyMidnight,
    tertiary = NavySurfaceL2,
    onTertiary = TextLightPrimary,
    background = IvoryBackground,
    onBackground = TextDarkPrimary,
    surface = SoftWhiteSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = SoftWarmSurface,
    onSurfaceVariant = TextDarkSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFD5D2C6),
    error = ErrorCrimson,
    onError = SoftWhiteSurface,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorContainerDark
)

private val DarkSalahColorScheme = darkColorScheme(
    primary = EmeraldVibrant,
    onPrimary = NavyMidnight,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldSoft,
    secondary = GoldBright,
    onSecondary = NavyMidnight,
    secondaryContainer = GoldMutedDark,
    onSecondaryContainer = GoldLight,
    tertiary = StatusNaflDark,
    onTertiary = NavyMidnight,
    background = NavyMidnight,
    onBackground = TextLightPrimary,
    surface = NavySurfaceL1,
    onSurface = TextLightPrimary,
    surfaceVariant = NavySurfaceL2,
    onSurfaceVariant = TextLightSecondary,
    outline = NavyBorder,
    outlineVariant = NavySurfaceL3,
    error = StatusMissedDark,
    onError = NavyMidnight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val CustomEmeraldColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = EmeraldCanvas,
    primaryContainer = EmeraldSurfaceL2,
    onPrimaryContainer = GoldLight,
    secondary = EmeraldVibrant,
    onSecondary = EmeraldCanvas,
    secondaryContainer = EmeraldSurfaceL3,
    onSecondaryContainer = EmeraldSoft,
    tertiary = GoldLight,
    onTertiary = EmeraldCanvas,
    background = EmeraldCanvas,
    onBackground = TextLightPrimary,
    surface = EmeraldSurfaceL1,
    onSurface = TextLightPrimary,
    surfaceVariant = EmeraldSurfaceL2,
    onSurfaceVariant = Color(0xFFA9D6C5),
    outline = EmeraldBorder,
    outlineVariant = EmeraldSurfaceL3,
    error = StatusMissedDark,
    onError = EmeraldCanvas,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val SalahShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object SalahTheme {
    val colors: SalahExtendedColors
        @Composable get() = LocalSalahColors.current
}

@Composable
fun SalahTrackTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isBengali: Boolean = true,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val (colorScheme, extended) = when (themeMode) {
        ThemeMode.LIGHT -> LightSalahColorScheme to LightExtendedColors
        ThemeMode.DARK -> DarkSalahColorScheme to DarkExtendedColors
        ThemeMode.EMERALD_CUSTOM -> CustomEmeraldColorScheme to RoyalEmeraldExtendedColors
        ThemeMode.SYSTEM -> if (systemDark) {
            DarkSalahColorScheme to DarkExtendedColors
        } else {
            LightSalahColorScheme to LightExtendedColors
        }
    }

    CompositionLocalProvider(LocalSalahColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildSalahTypography(isBengali = isBengali, fontScale = fontScale),
            shapes = SalahShapes,
            content = content
        )
    }
}
