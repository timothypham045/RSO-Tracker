package com.example.campusconnect.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Colors used when the device is in dark mode
private val DarkColorScheme = darkColorScheme(
    primary = LightCardinal,
    onPrimary = DarkCardinal,
    primaryContainer = DarkCardinal,
    onPrimaryContainer = CampusWhite,
    secondary = LightGray,
    onSecondary = CampusBlack,
    secondaryContainer = DarkGray,
    onSecondaryContainer = CampusWhite,
    tertiary = LightCardinal,
    onTertiary = CampusBlack,
    background = CampusBlack,
    onBackground = CampusWhite,
    surface = DarkGray,
    surfaceContainerLowest = CampusBlack,
    surfaceContainerLow = DarkGray,
    surfaceContainer = DarkGray,
    surfaceContainerHigh = DarkGray,
    surfaceContainerHighest = DarkGray,
    outlineVariant = LightGray,
    onSurface = CampusWhite,
    surfaceVariant = DarkGray,
    onSurfaceVariant = LightGray,
    outline = LightGray
)

// Colors used when the device is in light mode
private val LightColorScheme = lightColorScheme(
    primary = CardinalRed,
    onPrimary = CampusWhite,
    primaryContainer = LightCardinal,
    onPrimaryContainer = DarkCardinal,
    secondary = DarkCardinal,
    onSecondary = CampusWhite,
    secondaryContainer = LightGray,
    onSecondaryContainer = CampusBlack,
    tertiary = CampusBlack,
    onTertiary = CampusWhite,
    background = CampusGray,
    onBackground = CampusBlack,
    surface = CampusWhite,
    surfaceContainerLowest = CampusWhite,
    surfaceContainerLow = CampusWhite,
    surfaceContainer = CampusGray,
    surfaceContainerHigh = LightGray,
    surfaceContainerHighest = LightGray,
    outlineVariant = LightGray,
    onSurface = CampusBlack,
    surfaceVariant = CampusGray,
    onSurfaceVariant = CampusBlack,
    outline = DarkGray
)

@Composable
fun CampusConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Select the theme based on device settings
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}