package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = DarkSagePrimary,
  onPrimary = DarkSageOnPrimary,
  primaryContainer = DarkSagePrimaryContainer,
  onPrimaryContainer = DarkSageOnPrimaryContainer,
  secondary = DarkTerracottaSecondary,
  onSecondary = DarkTerracottaOnSecondary,
  secondaryContainer = DarkTerracottaSecondaryContainer,
  onSecondaryContainer = DarkTerracottaOnSecondaryContainer,
  tertiary = DarkSunlitTertiary,
  onTertiary = DarkSunlitOnTertiary,
  tertiaryContainer = DarkSunlitTertiaryContainer,
  onTertiaryContainer = DarkSunlitOnTertiaryContainer,
  background = NightMossBackground,
  onBackground = NightMossOnBackground,
  surface = NightMossSurface,
  onSurface = NightMossOnSurface,
  surfaceVariant = NightMossSurfaceVariant,
  onSurfaceVariant = NightMossOnSurfaceVariant,
  surfaceContainerLow = NightMossSurfaceContainerLow,
  surfaceContainer = NightMossSurfaceContainer,
  surfaceContainerHigh = NightMossSurfaceContainerHigh,
  outline = NightMossOutline,
  outlineVariant = NightMossOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
  primary = ForestPrimary,
  onPrimary = ForestOnPrimary,
  primaryContainer = ForestPrimaryContainer,
  onPrimaryContainer = ForestOnPrimaryContainer,
  secondary = TerracottaSecondary,
  onSecondary = TerracottaOnSecondary,
  secondaryContainer = TerracottaSecondaryContainer,
  onSecondaryContainer = TerracottaOnSecondaryContainer,
  tertiary = SunlitTertiary,
  onTertiary = SunlitOnTertiary,
  tertiaryContainer = SunlitTertiaryContainer,
  onTertiaryContainer = SunlitOnTertiaryContainer,
  background = CreamBackground,
  onBackground = CreamOnBackground,
  surface = CreamSurface,
  onSurface = CreamOnSurface,
  surfaceVariant = CreamSurfaceVariant,
  onSurfaceVariant = CreamOnSurfaceVariant,
  surfaceContainerLow = CreamSurfaceContainerLow,
  surfaceContainer = CreamSurfaceContainer,
  surfaceContainerHigh = CreamSurfaceContainerHigh,
  outline = CreamOutline,
  outlineVariant = CreamOutlineVariant,
)

@Composable
fun HabitGardenTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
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
    content = content,
  )
}
