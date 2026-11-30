package com.ekransizcocuk.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ---------------------------------------------------------------- palet

private val Teal = Color(0xFF0F766E)
private val MintBg = Color(0xFFEAF4F1)
private val Ink = Color(0xFF12302B)
private val Muted = Color(0xFF4F6E69)
private val Line = Color(0xFFD2E3DF)
private val Amber = Color(0xFFD97706)
private val Indigo = Color(0xFF4338CA)
private val IndigoBg = Color(0xFFECEBFB)

@Immutable
data class ExtraColors(
    val motorBg: Color,
    val motorFg: Color,
    val dilBg: Color,
    val dilFg: Color,
    val bilBg: Color,
    val bilFg: Color,
    val amber: Color,
    val onAmber: Color,
    val indigo: Color,
    val indigoBg: Color,
    val successBg: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val surfaceVariant: Color
)

private val LightExtra = ExtraColors(
    motorBg = Color(0xFFD5F0EA),
    motorFg = Color(0xFF0B5C55),
    dilBg = Color(0xFFE3E1FA),
    dilFg = Color(0xFF3730A3),
    bilBg = Color(0xFFFDEBC8),
    bilFg = Color(0xFF8A4B04),
    amber = Amber,
    onAmber = Color(0xFF1C1305),
    indigo = Indigo,
    indigoBg = IndigoBg,
    successBg = Color(0xFFDFF2EE),
    heroStart = Teal,
    heroMid = Color(0xFF2F5FB0),
    heroEnd = Indigo,
    surfaceVariant = Color(0xFFF4FAF8)
)

val LocalExtraColors = staticCompositionLocalOf { LightExtra }
private val DarkExtra = ExtraColors(
    motorBg = Color(0xFF17403B),
    motorFg = Color(0xFF7EE8D8),
    dilBg = Color(0xFF2A2956),
    dilFg = Color(0xFFC3BFFB),
    bilBg = Color(0xFF47320D),
    bilFg = Color(0xFFFBCB7A),
    amber = Color(0xFFF59E0B),
    onAmber = Color(0xFF1C1305),
    indigo = Color(0xFFA5A0F5),
    indigoBg = Color(0xFF25244A),
    successBg = Color(0xFF17332F),
    heroStart = Color(0xFF0F766E),
    heroMid = Color(0xFF264C8F),
    heroEnd = Color(0xFF3B34A8),
    surfaceVariant = Color(0xFF1B302D)
)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFF2EE),
    onPrimaryContainer = Color(0xFF0B5C55),
    secondary = Indigo,
    onSecondary = Color.White,
    background = MintBg,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF4FAF8),
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = Line,
    tertiary = Amber,
    onTertiary = Color(0xFF1C1305),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF06201C),
    primaryContainer = Color(0xFF17403B),
    onPrimaryContainer = Color(0xFF7EE8D8),
    secondary = Color(0xFFA5A0F5),
    onSecondary = Color(0xFF17163B),
    background = Color(0xFF0C1917),
    onBackground = Color(0xFFE5F2EF),
    surface = Color(0xFF162826),
    onSurface = Color(0xFFE5F2EF),
    surfaceVariant = Color(0xFF1B302D),
    onSurfaceVariant = Color(0xFF9CB8B2),
    outline = Color(0xFF2A423E),
    outlineVariant = Color(0xFF2A423E),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF1C1305),
    error = Color(0xFFF2B8B5)
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp
    )
)

private val AppShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(18),
    large = androidx.compose.foundation.shape.RoundedCornerShape(22),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28)
)

@Composable
fun EkransizCocukTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtraColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
