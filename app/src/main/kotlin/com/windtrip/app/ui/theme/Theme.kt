package com.windtrip.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalWindColors = staticCompositionLocalOf { windTokensFor(AppThemeMode.WIND_BREEZE) }

val WindColors: WindColorTokens
  @Composable
  get() = LocalWindColors.current

@Composable
fun WindTripTheme(
  themeMode: AppThemeMode = AppThemeMode.WIND_BREEZE,
  content: @Composable () -> Unit,
) {
  val tokens = windTokensFor(themeMode)
  val colorScheme = if (tokens.isDark) {
    darkColorScheme(
      primary = tokens.primary,
      onPrimary = Color(0xFF071B33),
      primaryContainer = tokens.primarySoft,
      onPrimaryContainer = tokens.textPrimary,
      secondary = tokens.scenicAccent,
      onSecondary = Color(0xFF05241B),
      tertiary = tokens.hotelAccent,
      background = tokens.bgTop,
      onBackground = tokens.textPrimary,
      surface = tokens.surfaceSolid,
      onSurface = tokens.textPrimary,
      surfaceVariant = tokens.surfaceSoft,
      onSurfaceVariant = tokens.textSecondary,
      outline = tokens.border,
      error = tokens.danger,
      onError = Color.White,
    )
  } else {
    lightColorScheme(
      primary = tokens.primary,
      onPrimary = Color.White,
      primaryContainer = tokens.primarySoft,
      onPrimaryContainer = tokens.primaryDark,
      secondary = tokens.transitAccent,
      onSecondary = Color.White,
      tertiary = tokens.hotelAccent,
      background = tokens.bgMid,
      onBackground = tokens.textPrimary,
      surface = tokens.surfaceSolid,
      onSurface = tokens.textPrimary,
      surfaceVariant = tokens.surfaceSoft,
      onSurfaceVariant = tokens.textSecondary,
      outline = tokens.border,
      error = tokens.danger,
      onError = Color.White,
    )
  }

  CompositionLocalProvider(LocalWindColors provides tokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = WindTypography,
      content = content,
    )
  }
}
