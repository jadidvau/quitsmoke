package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class QuitSmokeColors(
    val isDark: Boolean,
    val background: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val ink: Color,
    val muted: Color,
    val subtleSurface: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val terracotta: Color,
    val terracottaSoft: Color,
    val slate: Color,
    val slateSoft: Color
)

private val LightQuitSmokeColors = QuitSmokeColors(
    isDark = false,
    background = AlabasterBg,
    card = CardLight,
    cardElevated = CardElevatedLight,
    border = BorderLight,
    ink = InkLight,
    muted = MutedLight,
    subtleSurface = SubtleSurfaceLight,
    emerald = ForestEmerald,
    emeraldSoft = ForestEmeraldSoftLight,
    terracotta = TerracottaAmber,
    terracottaSoft = TerracottaSoftLight,
    slate = NeutralSlate,
    slateSoft = NeutralSlateSoftLight
)

private val DarkQuitSmokeColors = QuitSmokeColors(
    isDark = true,
    background = CharcoalBg,
    card = CardDark,
    cardElevated = CardElevatedDark,
    border = BorderDark,
    ink = InkDark,
    muted = MutedDark,
    subtleSurface = SubtleSurfaceDark,
    emerald = ForestEmeraldBright,
    emeraldSoft = ForestEmeraldSoftDark,
    terracotta = TerracottaBright,
    terracottaSoft = TerracottaSoftDark,
    slate = Color(0xFF9AA7B8),
    slateSoft = NeutralSlateSoftDark
)

val LocalQuitSmokeColors = staticCompositionLocalOf { LightQuitSmokeColors }

private val LightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = Color.White,
    primaryContainer = ForestEmeraldSoftLight,
    onPrimaryContainer = ForestEmerald,
    secondary = TerracottaAmber,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoftLight,
    onSecondaryContainer = TerracottaAmber,
    tertiary = NeutralSlate,
    background = AlabasterBg,
    onBackground = InkLight,
    surface = CardLight,
    onSurface = InkLight,
    surfaceVariant = SubtleSurfaceLight,
    onSurfaceVariant = MutedLight,
    outline = BorderLight,
    outlineVariant = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestEmeraldBright,
    onPrimary = Color(0xFF0E1D17),
    primaryContainer = ForestEmeraldSoftDark,
    onPrimaryContainer = Color(0xFF9CD4BE),
    secondary = TerracottaBright,
    onSecondary = Color(0xFF28160A),
    secondaryContainer = TerracottaSoftDark,
    onSecondaryContainer = Color(0xFFF0B78E),
    tertiary = Color(0xFF9AA7B8),
    background = CharcoalBg,
    onBackground = InkDark,
    surface = CardDark,
    onSurface = InkDark,
    surfaceVariant = SubtleSurfaceDark,
    onSurfaceVariant = MutedDark,
    outline = BorderDark,
    outlineVariant = BorderDark
)

private val QuitSmokeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun QuitSmokeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkQuitSmokeColors else LightQuitSmokeColors
    val typography = buildAppTypography(isBengali = isBengali)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalQuitSmokeColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = QuitSmokeShapes,
            content = content
        )
    }
}
