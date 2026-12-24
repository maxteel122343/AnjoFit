package com.example.ui.theme

import android.app.Activity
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
data class AnjoFitAccentColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val rose: Color,
    val roseContainer: Color,
    val onRoseContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val cardBorder: Color,
    val elevatedSurface: Color
)

private val LightAccentColors = AnjoFitAccentColors(
    gold = AngelGold,
    goldContainer = AngelGoldSoft,
    onGoldContainer = Color(0xFF714C00),
    rose = EmotionalRose,
    roseContainer = EmotionalRoseSoft,
    onRoseContainer = Color(0xFF9D174D),
    success = SuccessGreen,
    successContainer = SuccessGreenContainer,
    onSuccessContainer = Color(0xFF065F46),
    cardBorder = LightOutline,
    elevatedSurface = LightSurface
)

private val DarkAccentColors = AnjoFitAccentColors(
    gold = AngelGoldBright,
    goldContainer = AngelGoldDarkContainer,
    onGoldContainer = Color(0xFFFDE68A),
    rose = Color(0xFFF472B6),
    roseContainer = EmotionalRoseDarkContainer,
    onRoseContainer = Color(0xFFFBCFE8),
    success = Color(0xFF34D399),
    successContainer = SuccessGreenDarkContainer,
    onSuccessContainer = Color(0xFFA7F3D0),
    cardBorder = DarkOutline,
    elevatedSurface = DarkSurfaceVariant
)

val LocalAnjoFitColors = staticCompositionLocalOf { LightAccentColors }

private val AnjoFitLightColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = VioletSoftContainer,
    onPrimaryContainer = VioletOnContainer,
    secondary = AngelGold,
    onSecondary = Color.White,
    secondaryContainer = AngelGoldSoft,
    onSecondaryContainer = Color(0xFF714C00),
    tertiary = EmotionalRose,
    onTertiary = Color.White,
    tertiaryContainer = EmotionalRoseSoft,
    onTertiaryContainer = Color(0xFF9D174D),
    background = LightBackground,
    onBackground = LightInk,
    surface = LightBackground,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurface,
    surfaceContainer = Color(0xFFF4F1FA),
    surfaceContainerHigh = Color(0xFFEDE9F6),
    surfaceContainerHighest = Color(0xFFE6E0F2),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = Color(0xFF991B1B)
)

private val AnjoFitDarkColorScheme = darkColorScheme(
    primary = LavenderDarkPrimary,
    onPrimary = Color(0xFF1F1147),
    primaryContainer = LavenderDarkContainer,
    onPrimaryContainer = LavenderOnDarkContainer,
    secondary = AngelGoldBright,
    onSecondary = Color(0xFF2B1D00),
    secondaryContainer = AngelGoldDarkContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFFF472B6),
    onTertiary = Color(0xFF4A0D2B),
    tertiaryContainer = EmotionalRoseDarkContainer,
    onTertiaryContainer = Color(0xFFFBCFE8),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = Color(0xFF0A0810),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkCardSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = Color(0xFF2E2844),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorRedDarkContainer,
    onErrorContainer = Color(0xFFFECACA)
)

val AnjoFitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AnjoFitTheme(
    darkTheme: Boolean = false,
    accentOverride: String = "purple",
    content: @Composable () -> Unit
) {
    val baseScheme = if (darkTheme) AnjoFitDarkColorScheme else AnjoFitLightColorScheme
    val colorScheme = when (accentOverride) {
        "pink" -> baseScheme.copy(
            primary = if (darkTheme) Color(0xFFF472B6) else EmotionalRose,
            primaryContainer = if (darkTheme) EmotionalRoseDarkContainer else EmotionalRoseSoft,
            onPrimaryContainer = if (darkTheme) Color(0xFFFBCFE8) else Color(0xFF9D174D)
        )
        "gold" -> baseScheme.copy(
            primary = if (darkTheme) AngelGoldBright else AngelGold,
            primaryContainer = if (darkTheme) AngelGoldDarkContainer else AngelGoldSoft,
            onPrimaryContainer = if (darkTheme) Color(0xFFFDE68A) else Color(0xFF714C00)
        )
        else -> baseScheme
    }

    val accentColors = if (darkTheme) DarkAccentColors else LightAccentColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAnjoFitColors provides accentColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AnjoFitTypography,
            shapes = AnjoFitShapes,
            content = content
        )
    }
}
