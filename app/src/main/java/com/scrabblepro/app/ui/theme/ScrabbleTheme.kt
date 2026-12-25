package com.scrabblepro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ScrabbleColors {
    // Core board-inspired minimalist palette
    val CreamBackground = Color(0xFFF8F6F0)
    val CardWhite = Color(0xFFFFFFFF)
    val WarmSurface = Color(0xFFF2EFE7)
    val WarmBorder = Color(0xFFE7E2D8)
    val SubtleDivider = Color(0xFFEDE9E0)

    // Amber / Wood accents
    val AmberWood = Color(0xFFF59E0B)
    val AmberWoodDark = Color(0xFFD97706)
    val AmberWoodDeep = Color(0xFFB45309)
    val AmberSoftBg = Color(0xFFFEF3C7)
    val AmberSoftBorder = Color(0xFFFDE68A)

    // Stone / Ink text hierarchy
    val StoneDark = Color(0xFF1C1917)
    val StoneSecondary = Color(0xFF57534E)
    val StoneMuted = Color(0xFF78716C)
    val StoneDisabled = Color(0xFFA8A29E)

    // Interactive tile multiplier colors
    val TileNormalBg = Color(0xFFECE9E2)
    val TileNormalBorder = Color(0xFFD6D1C7)
    val TileNormalBevel = Color(0xFFC8C2B6)

    val DoubleLetterBg = Color(0xFFDBEAFE)
    val DoubleLetterBorder = Color(0xFF2563EB)
    val DoubleLetterText = Color(0xFF1E3A8A)
    val DoubleLetterBevel = Color(0xFF93C5FD)

    val TripleLetterBg = Color(0xFFFEE2E2)
    val TripleLetterBorder = Color(0xFFDC2626)
    val TripleLetterText = Color(0xFF991B1B)
    val TripleLetterBevel = Color(0xFFFCA5A5)

    val WildcardBg = Color(0xFFFAF8F4)
    val WildcardDash = Color(0xFF78716C)
    val WildcardText = Color(0xFF57534E)

    // Semantic feedback
    val Danger = Color(0xFFDC2626)
    val DangerSoft = Color(0xFFFEF2F2)
    val DangerBorder = Color(0xFFFECACA)
    val Success = Color(0xFF15803D)
    val SuccessSoft = Color(0xFFDCFCE7)

    // Curated warm avatar colors
    val AvatarColors = listOf(
        Color(0xFFD97706), // Warm Amber
        Color(0xFF0F766E), // Deep Teal
        Color(0xFF4338CA), // Classic Indigo
        Color(0xFFC2410C), // Terracotta
        Color(0xFF6D28D9), // Royal Plum
        Color(0xFF334155)  // Slate Ink
    )
}

private val ScrabbleLightColorScheme = lightColorScheme(
    primary = ScrabbleColors.AmberWood,
    onPrimary = Color.White,
    primaryContainer = ScrabbleColors.AmberSoftBg,
    onPrimaryContainer = ScrabbleColors.StoneDark,
    secondary = ScrabbleColors.StoneDark,
    onSecondary = Color.White,
    secondaryContainer = ScrabbleColors.WarmSurface,
    onSecondaryContainer = ScrabbleColors.StoneDark,
    background = ScrabbleColors.CreamBackground,
    onBackground = ScrabbleColors.StoneDark,
    surface = ScrabbleColors.CardWhite,
    onSurface = ScrabbleColors.StoneDark,
    surfaceVariant = ScrabbleColors.WarmSurface,
    onSurfaceVariant = ScrabbleColors.StoneSecondary,
    outline = ScrabbleColors.WarmBorder,
    error = ScrabbleColors.Danger,
    onError = Color.White
)

private val ScrabbleTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 42.sp,
        lineHeight = 46.sp,
        letterSpacing = (-1.2).sp,
        color = ScrabbleColors.StoneDark
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp,
        color = ScrabbleColors.StoneDark
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        color = ScrabbleColors.StoneDark
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = ScrabbleColors.StoneDark
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = ScrabbleColors.StoneDark
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = ScrabbleColors.StoneSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = ScrabbleColors.StoneDark
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        color = ScrabbleColors.StoneMuted
    )
)

@Composable
fun ScrabbleProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ScrabbleLightColorScheme,
        typography = ScrabbleTypography,
        content = content
    )
}
