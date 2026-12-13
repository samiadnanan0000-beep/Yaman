package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BustanTeal,
    onPrimary = Color.White,
    primaryContainer = BustanTealLight,
    onPrimaryContainer = BustanTealDark,
    secondary = ApricotOrange,
    onSecondary = Color.White,
    secondaryContainer = ApricotOrangeLight,
    onSecondaryContainer = InkCharcoal,
    tertiary = StorybookPurple,
    onTertiary = Color.White,
    tertiaryContainer = StorybookPurpleLight,
    onTertiaryContainer = InkCharcoal,
    background = SunlitCream,
    onBackground = InkCharcoal,
    surface = WarmPaper,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSand,
    onSurfaceVariant = InkMuted,
    outline = SoftOutline,
    error = CoralBerry,
    onError = Color.White,
    errorContainer = CoralBerryLight,
    onErrorContainer = InkCharcoal
)

private val DarkColorScheme = darkColorScheme(
    primary = BustanTealLight,
    onPrimary = BustanTealDark,
    primaryContainer = BustanTealDark,
    onPrimaryContainer = BustanTealLight,
    secondary = ApricotOrangeLight,
    onSecondary = InkCharcoal,
    secondaryContainer = Color(0xFF4E3410),
    onSecondaryContainer = ApricotOrangeLight,
    tertiary = StorybookPurpleLight,
    onTertiary = InkCharcoal,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB7C4CB),
    outline = Color(0xFF394B55),
    error = CoralBerryLight,
    onError = InkCharcoal
)

val BustanShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun BustanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = BustanShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    BustanTheme(darkTheme = darkTheme, content = content)
}
