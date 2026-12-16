package com.kanapath.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Piplup Penguin Blue Palette (tuned for crisp contrast with white text)
val PiplupBlue = Color(0xFF0284C7)
val PiplupBlueShadow = Color(0xFF0369A1)
val PiplupCobalt = Color(0xFF2B59C3)
val PiplupCobaltShadow = Color(0xFF1D3E8F)
val GlacierBlue = Color(0xFF0891B2)
val GlacierBlueShadow = Color(0xFF0E7490)
val ArcticCyan = Color(0xFF38BDF8)

// Accent & Semantic Tokens
val BeakGold = Color(0xFFFFC800)
val BeakGoldShadow = Color(0xFFE5A500)
val BeakGoldTextLight = Color(0xFF946200)
val BeakGoldTextDark = Color(0xFFFFD84D)
val PiplupBlueTextLight = Color(0xFF0369A1)
val PiplupBlueTextDark = Color(0xFF56CCF8)
val CardinalRed = Color(0xFFFF4B4B)
val CardinalRedShadow = Color(0xFFEA2B2B)
val CardinalRedTextLight = Color(0xFFC81E1E)
val CardinalRedTextDark = Color(0xFFFF7A7A)
val FlameOrange = Color(0xFFD97706)

// Neutral Light & Dark Surfaces
val SnowWhite = Color(0xFFFFFFFF)
val PolarGray = Color(0xFFF5F8FA)
val SwanBorder = Color(0xFFE2E8F0)
val HareMuted = Color(0xFF64748B)
val EelInk = Color(0xFF1E293B)
val WolfSubtle = Color(0xFF475569)

val DarkCanvas = Color(0xFF0F1A24)
val DarkSurface = Color(0xFF172634)
val DarkBorder = Color(0xFF2B3F52)
val DarkDisabled = Color(0xFF223444)
val DarkInk = Color(0xFFF1F5F9)
val DarkSubtleInk = Color(0xFF94A3B8)

// Semantic Feedback Tints (Penguin Blue Success, Soft Red Error)
val SuccessBgLight = Color(0xFFDDF4FF)
val SuccessBgDark = Color(0xFF123244)
val ErrorBgLight = Color(0xFFFFDFE0)
val ErrorBgDark = Color(0xFF3E181B)
val SelectedBgLight = Color(0xFFE0F2FE)
val SelectedBgDark = Color(0xFF14354B)

@Immutable
data class PenguinExtendedColors(
    val cardBackground: Color,
    val cardBorder: Color,
    val cardShadow: Color,
    val recessedBackground: Color,
    val disabledContainer: Color,
    val disabledShadow: Color,
    val disabledContent: Color,
    val selectedBackground: Color,
    val successBannerBackground: Color,
    val errorBannerBackground: Color,
    val subtleText: Color,
    val accessibleBlueText: Color,
    val accessibleGoldText: Color,
    val accessibleRedText: Color,
    val isDark: Boolean
)

val LightPenguinExtendedColors = PenguinExtendedColors(
    cardBackground = SnowWhite,
    cardBorder = SwanBorder,
    cardShadow = SwanBorder,
    recessedBackground = PolarGray,
    disabledContainer = SwanBorder,
    disabledShadow = Color(0xFFCBD5E1),
    disabledContent = HareMuted,
    selectedBackground = SelectedBgLight,
    successBannerBackground = SuccessBgLight,
    errorBannerBackground = ErrorBgLight,
    subtleText = WolfSubtle,
    accessibleBlueText = PiplupBlueTextLight,
    accessibleGoldText = BeakGoldTextLight,
    accessibleRedText = CardinalRedTextLight,
    isDark = false
)

val DarkPenguinExtendedColors = PenguinExtendedColors(
    cardBackground = DarkSurface,
    cardBorder = DarkBorder,
    cardShadow = Color(0xFF0B141C),
    recessedBackground = Color(0xFF13202C),
    disabledContainer = DarkDisabled,
    disabledShadow = Color(0xFF172430),
    disabledContent = Color(0xFF8CA4B8),
    selectedBackground = SelectedBgDark,
    successBannerBackground = SuccessBgDark,
    errorBannerBackground = ErrorBgDark,
    subtleText = DarkSubtleInk,
    accessibleBlueText = PiplupBlueTextDark,
    accessibleGoldText = BeakGoldTextDark,
    accessibleRedText = CardinalRedTextDark,
    isDark = true
)

val LocalPenguinColors = staticCompositionLocalOf { LightPenguinExtendedColors }

private val PenguinLightColorScheme = lightColorScheme(
    primary = GlacierBlueShadow,
    onPrimary = SnowWhite,
    secondary = PiplupCobalt,
    onSecondary = SnowWhite,
    tertiary = BeakGold,
    onTertiary = EelInk,
    error = CardinalRed,
    onError = SnowWhite,
    background = SnowWhite,
    onBackground = EelInk,
    surface = SnowWhite,
    onSurface = EelInk,
    surfaceVariant = PolarGray,
    onSurfaceVariant = WolfSubtle,
    outline = SwanBorder
)

private val PenguinDarkColorScheme = darkColorScheme(
    primary = PiplupBlue,
    onPrimary = SnowWhite,
    secondary = ArcticCyan,
    onSecondary = DarkCanvas,
    tertiary = BeakGold,
    onTertiary = DarkCanvas,
    error = CardinalRed,
    onError = SnowWhite,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = Color(0xFF13202C),
    onSurfaceVariant = DarkSubtleInk,
    outline = DarkBorder
)

private val AppFontFamily = FontFamily.SansSerif

val KanaPathTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun KanaPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PenguinDarkColorScheme else PenguinLightColorScheme
    val extendedColors = if (darkTheme) DarkPenguinExtendedColors else LightPenguinExtendedColors

    CompositionLocalProvider(LocalPenguinColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KanaPathTypography,
            content = content
        )
    }
}
