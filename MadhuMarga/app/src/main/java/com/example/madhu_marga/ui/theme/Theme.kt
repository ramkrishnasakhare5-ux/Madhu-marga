package com.example.madhu_marga.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val HoneyColorScheme = lightColorScheme(
    primary = HoneyAmber,
    onPrimary = BeeBlack,
    primaryContainer = HoneyLight,
    onPrimaryContainer = HoneyDeep,
    secondary = HiveWood,
    onSecondary = SurfaceWhite,
    secondaryContainer = CardBackground,
    onSecondaryContainer = HiveBrown,
    tertiary = NatureGreen,
    onTertiary = SurfaceWhite,
    background = HoneyPale,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary,
    error = AlertRed,
)

@Composable
fun MadhuMargaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HoneyColorScheme,
        typography = Typography,
        content = content
    )
}
