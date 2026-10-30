package com.diettracker.app.ui.theme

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
    primary = vertSauge,
    onPrimary = fondSombre,
    secondary = vertSauge,
    background = fondSombre,
    onBackground = Color.White,
    surface = Color(0xFF1C2B23),
    onSurface = Color.White,
    surfaceContainerHighest = Color(0xFF35483B)
)

private val LightColorScheme = lightColorScheme(
    primary = vertFonce,
    secondary = vertSauge,
    background = Color.White,
    onPrimary = Color.White,
    onBackground = vertFonce,
    surface = Color.White,
    onSurface = vertFonce,
    surfaceContainerHighest = Color(0xFFE3EAE2)
)

@Composable
fun DietTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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