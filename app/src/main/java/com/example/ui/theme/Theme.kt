package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ThemeMode(val key: String, val label: String) {
  SYSTEM("system", "System default"),
  LIGHT("light", "Light"),
  DARK("dark", "Dark");

  companion object {
    fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
  }
}

val CalcHubShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CalcHubTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  accentColor: AccentColorOption = AccentColorOption.OCEAN_BLUE,
  content: @Composable () -> Unit,
) {
  val darkTheme = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }

  val colorScheme = if (darkTheme) {
    darkColorScheme(
      primary = accentColor.primaryDark,
      onPrimary = accentColor.onPrimaryDark,
      primaryContainer = accentColor.primaryContainerDark,
      onPrimaryContainer = accentColor.onPrimaryContainerDark,
      secondary = DarkSurfaceContainer,
      onSecondary = DarkOnSurface,
      secondaryContainer = DarkSurfaceVariant,
      onSecondaryContainer = DarkOnSurface,
      tertiary = SemanticSuccess,
      background = DarkBackground,
      onBackground = DarkOnSurface,
      surface = DarkSurface,
      onSurface = DarkOnSurface,
      surfaceVariant = DarkSurfaceVariant,
      onSurfaceVariant = DarkOnSurfaceVariant,
      surfaceContainerLow = DarkSurface,
      surfaceContainer = DarkSurfaceVariant,
      surfaceContainerHigh = DarkSurfaceContainer,
      outline = DarkOutline,
      outlineVariant = DarkOutlineVariant,
      error = SemanticError,
    )
  } else {
    lightColorScheme(
      primary = accentColor.primaryLight,
      onPrimary = accentColor.onPrimaryLight,
      primaryContainer = accentColor.primaryContainerLight,
      onPrimaryContainer = accentColor.onPrimaryContainerLight,
      secondary = LightSurfaceContainer,
      onSecondary = LightOnSurface,
      secondaryContainer = LightSurfaceVariant,
      onSecondaryContainer = LightOnSurface,
      tertiary = SemanticSuccess,
      background = LightBackground,
      onBackground = LightOnSurface,
      surface = LightSurface,
      onSurface = LightOnSurface,
      surfaceVariant = LightSurfaceVariant,
      onSurfaceVariant = LightOnSurfaceVariant,
      surfaceContainerLow = LightSurface,
      surfaceContainer = LightSurfaceVariant,
      surfaceContainerHigh = LightSurfaceContainer,
      outline = LightOutline,
      outlineVariant = LightOutlineVariant,
      error = SemanticError,
    )
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CalcHubTypography,
    shapes = CalcHubShapes,
    content = content,
  )
}
