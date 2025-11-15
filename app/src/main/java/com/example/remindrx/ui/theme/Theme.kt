package com.example.remindrx.ui.theme

import android.app.Activity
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
    primary = PrimaryTealLight, // Bright teal for visibility
    secondary = SecondaryBlueLight, // Bright blue for visibility
    tertiary = AccentOrangeLight, // Bright orange for visibility
    primaryContainer = PrimaryTealContainer, // Dark teal container
    secondaryContainer = SecondaryBlueContainer, // Dark blue container
    tertiaryContainer = AccentOrangeContainer, // Dark orange container
    background = Color(0xFF121212), // Deep dark background
    surface = Color(0xFF1E1E1E), // Dark surface
    surfaceVariant = Color(0xFF2C2C2C), // Slightly lighter surface variant
    onPrimary = Color(0xFF000000), // Black text on primary for contrast
    onSecondary = Color(0xFF000000), // Black text on secondary for contrast
    onTertiary = Color(0xFF000000), // Black text on tertiary for contrast
    onBackground = Color(0xFFE0E0E0), // Light gray text on dark background - high contrast
    onSurface = Color(0xFFE0E0E0), // Light gray text on dark surface - high contrast
    onSurfaceVariant = Color(0xFFB0B0B0), // Medium gray text on surface variant
    error = AlertRed, // Clear red for errors
    onError = Color.White // White text on error
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    secondary = SecondaryBlue,
    tertiary = AccentOrange,
    primaryContainer = PrimaryTealContainer,
    secondaryContainer = SecondaryBlueContainer,
    tertiaryContainer = AccentOrangeContainer,
    background = BackgroundWhite,
    surface = SurfaceWhite,
    surfaceVariant = SurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    error = AlertRed,
    onError = Color.White
)

@Composable
fun RemindRxTheme(
    darkTheme: Boolean = true, // Force dark theme
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disable dynamic colors for consistent dark theme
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
        shapes = RemindRxShapes,
        content = content
    )
}