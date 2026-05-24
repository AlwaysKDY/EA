package com.example.ea.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WarmLightColorScheme = lightColorScheme(
    primary = PeachPrimary,
    onPrimary = TextOnPrimary,
    primaryContainer = PeachPrimaryLight,
    onPrimaryContainer = TextPrimary,
    secondary = CoralSecondary,
    onSecondary = TextOnPrimary,
    secondaryContainer = SoftPink,
    onSecondaryContainer = TextPrimary,
    tertiary = SunshineYellow,
    onTertiary = TextPrimary,
    tertiaryContainer = LightPink,
    onTertiaryContainer = TextPrimary,
    background = WarmBackground,
    onBackground = TextPrimary,
    surface = WarmSurface,
    onSurface = TextPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = SoftPink,
    outlineVariant = DividerColor,
    error = Color(0xFFE57373),
    onError = Color.White,
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color(0xFFB71C1C),
)

val PetShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun EATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // 始终使用温馨暖色主题，不使用动态颜色
    val colorScheme = WarmLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PetShapes,
        content = content
    )
}