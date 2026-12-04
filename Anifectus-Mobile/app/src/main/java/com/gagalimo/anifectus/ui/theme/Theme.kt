package com.gagalimo.anifectus.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryColor,
    onPrimary = SurfaceLight,
    primaryContainer = PrimaryDarkColor,
    secondary = SoftPeach,
    onSecondary = TextPrimary,
    background = Color(0xFF1C1917),
    surface = Color(0xFF292524),
    onBackground = SurfaceLight,
    onSurface = SurfaceLight
)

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
    surface = SurfaceLight,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = SoftPeach,
    outlineVariant = Color(0xFFF2E5DC)
)

@Composable
fun AnifectusMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Brand colors must win over Android 12 dynamic colors to match the design.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
