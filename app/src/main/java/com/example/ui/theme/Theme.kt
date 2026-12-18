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

private val LightColors = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = IndigoSecondary,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = OnIndigoContainer,
    tertiary = PeacockTertiary,
    onTertiary = Color.White,
    tertiaryContainer = PeacockContainer,
    onTertiaryContainer = OnPeacockContainer,
    background = WarmIvoryBackground,
    onBackground = Color(0xFF1F1B18),
    surface = WarmSurface,
    onSurface = Color(0xFF1F1B18),
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = Color(0xFF4F463E),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = SemanticError,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = DarkSaffronPrimary,
    onPrimary = Color(0xFF4F1D00),
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = SaffronContainer,
    secondary = DarkIndigoSecondary,
    onSecondary = Color(0xFF0A2444),
    secondaryContainer = DarkIndigoContainer,
    onSecondaryContainer = IndigoContainer,
    tertiary = DarkPeacockTertiary,
    onTertiary = Color(0xFF00382C),
    tertiaryContainer = DarkPeacockContainer,
    onTertiaryContainer = PeacockContainer,
    background = DarkBackground,
    onBackground = Color(0xFFF3EDE7),
    surface = DarkSurface,
    onSurface = Color(0xFFF3EDE7),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD0C4B9),
    outline = Color(0xFF9A8E83),
    outlineVariant = Color(0xFF4A433D),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val ApnaBharatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApnaBharatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ApnaBharatTypography,
        shapes = ApnaBharatShapes,
        content = content
    )
}
