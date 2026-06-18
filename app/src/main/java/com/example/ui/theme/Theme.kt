package com.example.ui.theme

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


private val DarkColorScheme =
  darkColorScheme(
    primary = ElegantPrimaryPurple,
    onPrimary = ElegantOnPrimary,
    primaryContainer = ElegantPrimaryContainer,
    onPrimaryContainer = ElegantOnPrimaryContainer,
    secondary = ElegantSecondaryVariant,
    onSecondary = ElegantOnSecondary,
    background = ElegantBackground,
    onBackground = ElegantTextOnDark,
    surface = ElegantSurface,
    onSurface = ElegantTextOnDark,
    surfaceVariant = ElegantSecondaryVariant,
    onSurfaceVariant = ElegantOnSecondary,
    outline = ElegantBorderOutline,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
  )

private val LightColorScheme = DarkColorScheme // Default light mode to Elegant Dark to match requirements gracefully

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true to enforce the Elegant Dark aesthetic
  dynamicColor: Boolean = false, // Disable dynamic developer colors to preserve custom theme
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme


  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
