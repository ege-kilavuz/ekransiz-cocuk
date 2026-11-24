package com.minikkasif.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.minikkasif.app.data.AppState
import com.minikkasif.app.data.ThemeId

data class AppPalette(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val outline: Color,
    val isDark: Boolean
)

fun paletteFor(theme: ThemeId, highContrast: Boolean): AppPalette {
    val base = when (theme) {
        ThemeId.FOREST -> AppPalette(
            background = Color(0xFFF5F4ED),
            surface = Color(0xFFFFFEFA),
            surfaceVariant = Color(0xFFEFEEE5),
            onBackground = Color(0xFF252C24),
            onSurfaceVariant = Color(0xFF758071),
            primary = Color(0xFF557C50),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE6EEE0),
            onPrimaryContainer = Color(0xFF252C24),
            secondaryContainer = Color(0xFFFCF1D8),
            onSecondaryContainer = Color(0xFF252C24),
            outline = Color(0xFFE4E4DA),
            isDark = false
        )

        ThemeId.SKY -> AppPalette(
            background = Color(0xFFEEF7FF),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE3F1FF),
            onBackground = Color(0xFF173A55),
            onSurfaceVariant = Color(0xFF5D7E94),
            primary = Color(0xFF2387C7),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDFF1FF),
            onPrimaryContainer = Color(0xFF173A55),
            secondaryContainer = Color(0xFFFFF2CF),
            onSecondaryContainer = Color(0xFF4D3E12),
            outline = Color(0xFFCFE4F3),
            isDark = false
        )

        ThemeId.NIGHT -> AppPalette(
            background = Color(0xFF101A35),
            surface = Color(0xFF182548),
            surfaceVariant = Color(0xFF223156),
            onBackground = Color(0xFFF3F6FF),
            onSurfaceVariant = Color(0xFFAEBBE0),
            primary = Color(0xFFFFD166),
            onPrimary = Color(0xFF202A44),
            primaryContainer = Color(0xFF23345F),
            onPrimaryContainer = Color(0xFFF3F6FF),
            secondaryContainer = Color(0xFF2F3F68),
            onSecondaryContainer = Color(0xFFF3F6FF),
            outline = Color(0xFF34456F),
            isDark = true
        )

        ThemeId.CANDY -> AppPalette(
            background = Color(0xFFFFF3F8),
            surface = Color(0xFFFFFDFD),
            surfaceVariant = Color(0xFFFDEAF3),
            onBackground = Color(0xFF4A2740),
            onSurfaceVariant = Color(0xFF94617F),
            primary = Color(0xFFD95B9C),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFDE0EF),
            onPrimaryContainer = Color(0xFF4A2740),
            secondaryContainer = Color(0xFFFFF0F6),
            onSecondaryContainer = Color(0xFF4A2740),
            outline = Color(0xFFF6D7E6),
            isDark = false
        )

        ThemeId.OCEAN -> AppPalette(
            background = Color(0xFFEDFBF9),
            surface = Color(0xFFFDFFFF),
            surfaceVariant = Color(0xFFDFF5F1),
            onBackground = Color(0xFF17423F),
            onSurfaceVariant = Color(0xFF5B8B86),
            primary = Color(0xFF159C94),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD4F2EE),
            onPrimaryContainer = Color(0xFF17423F),
            secondaryContainer = Color(0xFFFFF0DC),
            onSecondaryContainer = Color(0xFF4A3517),
            outline = Color(0xFFC8E8E2),
            isDark = false
        )

        ThemeId.MONO -> AppPalette(
            background = Color(0xFFEEEEEE),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE6E6E6),
            onBackground = Color(0xFF111111),
            onSurfaceVariant = Color(0xFF606060),
            primary = Color(0xFF282828),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE5E5E5),
            onPrimaryContainer = Color(0xFF111111),
            secondaryContainer = Color(0xFFEEEEEE),
            onSecondaryContainer = Color(0xFF111111),
            outline = Color(0xFFD5D5D5),
            isDark = false
        )
    }

    if (!highContrast) return base
    return base.copy(
        background = Color.White,
        surface = Color.White,
        surfaceVariant = Color(0xFFF2F2F2),
        onBackground = Color.Black,
        onSurfaceVariant = Color(0xFF222222),
        primary = Color(0xFF005500),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE8F5E8),
        onPrimaryContainer = Color.Black,
        secondaryContainer = Color(0xFFF0F0F0),
        onSecondaryContainer = Color.Black,
        outline = Color.Black,
        isDark = false
    )
}

fun themeSwatch(theme: ThemeId): Pair<Color, Color> = when (theme) {
    ThemeId.FOREST -> Color(0xFFE6EEE0) to Color(0xFFF3C968)
    ThemeId.SKY -> Color(0xFFDFF1FF) to Color(0xFFFFC94D)
    ThemeId.NIGHT -> Color(0xFF182548) to Color(0xFFFFD166)
    ThemeId.CANDY -> Color(0xFFFDE0EF) to Color(0xFFF0A3C8)
    ThemeId.OCEAN -> Color(0xFFD4F2EE) to Color(0xFFFFB35C)
    ThemeId.MONO -> Color(0xFFE5E5E5) to Color(0xFFC8C8C8)
}

@Composable
fun EkransizTheme(state: AppState, content: @Composable () -> Unit) {
    val palette = paletteFor(state.theme, state.highContrast)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.primary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.secondaryContainer,
            onSecondaryContainer = palette.onSecondaryContainer,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onBackground,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.onSurfaceVariant,
            outline = palette.outline
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.onPrimaryContainer,
            secondary = palette.primary,
            onSecondary = palette.onPrimary,
            secondaryContainer = palette.secondaryContainer,
            onSecondaryContainer = palette.onSecondaryContainer,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onBackground,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.onSurfaceVariant,
            outline = palette.outline
        )
    }

    val density = LocalDensity.current
    val scale = (state.fontSize / 15f).coerceIn(0.85f, 1.5f)

    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * scale)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )

        val view = LocalView.current
        val context = LocalContext.current
        if (!view.isInEditMode) {
            SideEffect {
                val window = context.findActivity()?.window ?: return@SideEffect
                window.statusBarColor = palette.background.toArgb()
                window.navigationBarColor = palette.surface.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !palette.isDark
                    isAppearanceLightNavigationBars = !palette.isDark
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
