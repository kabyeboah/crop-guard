package com.cropguard.ai.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Root Jetpack Compose Material 3 theme for CropGuard AI.
 */
private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = CropGuardColors.Primary,
    onPrimary = CropGuardColors.OnBackground,
    primaryContainer = CropGuardColors.PrimaryLight,
    onPrimaryContainer = CropGuardColors.OnBackground,
    secondary = CropGuardColors.Accent,
    onSecondary = CropGuardColors.Background,
    background = CropGuardColors.Background,
    onBackground = CropGuardColors.OnBackground,
    surface = CropGuardColors.Surface,
    onSurface = CropGuardColors.OnBackground,
    error = CropGuardColors.Error
)

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = CropGuardColors.Primary,
    onPrimary = CropGuardColors.OnBackground,
    primaryContainer = CropGuardColors.PrimaryLight,
    onPrimaryContainer = CropGuardColors.OnBackground,
    secondary = CropGuardColors.Accent,
    onSecondary = CropGuardColors.Background,
    background = androidx.compose.ui.graphics.Color(0xFFF4F8F4),
    onBackground = androidx.compose.ui.graphics.Color(0xFF162318),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurface = androidx.compose.ui.graphics.Color(0xFF162318),
    error = CropGuardColors.Error
)

@Composable
fun CropGuardTheme(
    darkTheme: Boolean = true,
    fontScalePercent: Int = 100,
    highContrastEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val colorScheme = if (highContrastEnabled) {
        if (darkTheme) {
            baseScheme.copy(
                primary = Color(0xFFFFFFFF),
                onPrimary = Color(0xFF000000),
                background = Color(0xFF000000),
                onBackground = Color(0xFFFFFFFF),
                surface = Color(0xFF0A0A0A),
                onSurface = Color(0xFFFFFFFF),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF000000)
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF000000),
                onPrimary = Color(0xFFFFFFFF),
                background = Color(0xFFFFFFFF),
                onBackground = Color(0xFF000000),
                surface = Color(0xFFF0F0F0),
                onSurface = Color(0xFF000000),
                error = Color(0xFFB00020),
                onError = Color(0xFFFFFFFF)
            )
        }
    } else {
        baseScheme
    }

    val density = LocalDensity.current
    val scale = fontScalePercent.coerceIn(85, 130) / 100f
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density * scale,
            fontScale = density.fontScale * scale
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CropGuardTypography,
            shapes = CropGuardShapes,
            content = content
        )
    }
}

