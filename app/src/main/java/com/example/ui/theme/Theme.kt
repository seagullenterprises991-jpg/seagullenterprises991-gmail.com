package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = NavyTint,
    onPrimaryContainer = NavyDeep,
    secondary = GoldBullion,
    onSecondary = NavyDeep,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = GoldDeep,
    tertiary = InfoBlue,
    onTertiary = PureWhite,
    tertiaryContainer = InfoContainer,
    onTertiaryContainer = NavyDeep,
    background = IvoryCanvas,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = SlateText,
    outline = SlateBorder,
    outlineVariant = NavyTint,
    error = DangerRed,
    onError = PureWhite,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyRoyal,
    onPrimaryContainer = PureWhite,
    secondary = GoldBullion,
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF3E3008),
    onSecondaryContainer = GoldBright,
    tertiary = Color(0xFF81B9F5),
    onTertiary = NavyDeep,
    tertiaryContainer = Color(0xFF15365C),
    onTertiaryContainer = DarkTextPrimary,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1A3256),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SeagullFinanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
