package com.jaafersabah.tarjomaniran.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

// Persian Turquoise & Saffron Gold Luxury Palette
val PersianTealDark = Color(0xFF061417)
val PersianSurfaceDark = Color(0xFF0D2226)
val PersianCardDark = Color(0xFF132E34)
val PersianTurquoise = Color(0xFF14B8A6)
val PersianTurquoiseBright = Color(0xFF2DD4BF)
val SaffronGold = Color(0xFFF4C95D)
val SaffronGoldDeep = Color(0xFFD49B27)

val PersianBgLight = Color(0xFFF3F8F8)
val PersianSurfaceLight = Color(0xFFFFFFFF)
val PersianCardLight = Color(0xFFE7F3F3)
val PersianTealPrimaryLight = Color(0xFF0B6E72)

private val DarkColors = darkColorScheme(
    primary = PersianTurquoiseBright,
    onPrimary = Color(0xFF042628),
    primaryContainer = Color(0xFF0E4A4E),
    onPrimaryContainer = Color(0xFFB8F8F0),
    secondary = SaffronGold,
    onSecondary = Color(0xFF2B1E00),
    secondaryContainer = Color(0xFF3E2E08),
    onSecondaryContainer = Color(0xFFFFE7A8),
    tertiary = Color(0xFF67E8F9),
    background = PersianTealDark,
    onBackground = Color(0xFFEAF7F7),
    surface = PersianSurfaceDark,
    onSurface = Color(0xFFEAF7F7),
    surfaceVariant = PersianCardDark,
    onSurfaceVariant = Color(0xFFA7C7CB),
    outline = Color(0xFF254D54),
    error = Color(0xFFFF6B6B),
)

private val LightColors = lightColorScheme(
    primary = PersianTealPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF2F0),
    onPrimaryContainer = Color(0xFF053538),
    secondary = SaffronGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0C7),
    onSecondaryContainer = Color(0xFF3B2800),
    tertiary = Color(0xFF0E7490),
    background = PersianBgLight,
    onBackground = Color(0xFF0B2225),
    surface = PersianSurfaceLight,
    onSurface = Color(0xFF0B2225),
    surfaceVariant = PersianCardLight,
    onSurfaceVariant = Color(0xFF3F6165),
    outline = Color(0xFFBFD8DA),
    error = Color(0xFFD32F2F),
)

@Composable
fun TarjomanTheme(
    themeMode: String = "dark",
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    val typography = Typography(
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (24 * fontScale).sp,
            lineHeight = (34 * fontScale).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (20 * fontScale).sp,
            lineHeight = (29 * fontScale).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (16 * fontScale).sp,
            lineHeight = (24 * fontScale).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * fontScale).sp,
            lineHeight = (25 * fontScale).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * fontScale).sp,
            lineHeight = (21 * fontScale).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * fontScale).sp,
        ),
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColors else LightColors,
            typography = typography,
            content = content,
        )
    }
}
