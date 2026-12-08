package com.gagalimo.anifectus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorFFF9F5 = Color(0xFFFFF9F5)
private val ColorFFF4EC = Color(0xFFFFF4EC)
private val ColorF4E8DF = Color(0xFFF4E8DF)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryColor,
    onPrimary = SurfaceLight,
    primaryContainer = PrimaryLightColor,
    onPrimaryContainer = TextPrimary,
    secondary = SecondaryColor,
    onSecondary = SurfaceLight,
    secondaryContainer = SoftCream,
    onSecondaryContainer = TextPrimary,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = ColorFFF9F5,
    surfaceContainer = ColorFFF4EC,
    surfaceContainerHigh = SurfaceVariantLight,
    surfaceContainerHighest = ColorF4E8DF,
    outline = BorderSoft,
    outlineVariant = BorderPeach,
    error = StatusDanger,
    onError = SurfaceLight,
    errorContainer = StatusDangerLight,
    onErrorContainer = TextPrimary
)

val AnifectusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AnifectusMobileTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // The Anifectus design is light-only; dark system mode still uses the brand palette.
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        shapes = AnifectusShapes,
        content = content
    )
}
