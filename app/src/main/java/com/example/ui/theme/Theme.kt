package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PulseDarkColorScheme = darkColorScheme(
  primary = NeonCoral,
  onPrimary = Color.White,
  primaryContainer = Color(0xFF421024),
  onPrimaryContainer = NeonCoralLight,
  secondary = ElectricCyan,
  onSecondary = Color(0xFF002026),
  secondaryContainer = Color(0xFF0B2F3B),
  onSecondaryContainer = ElectricCyan,
  tertiary = VipGold,
  onTertiary = Color(0xFF281C00),
  tertiaryContainer = Color(0xFF3A2C00),
  onTertiaryContainer = VipGold,
  background = DarkBg,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceMuted,
  outline = DarkOutline,
  error = Color(0xFFFF5252),
  onError = Color.White,
)

private val PulseLightColorScheme = lightColorScheme(
  primary = LightCoral,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFFD9E2),
  onPrimaryContainer = Color(0xFF680020),
  secondary = LightCyan,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD1F5FF),
  onSecondaryContainer = Color(0xFF003544),
  tertiary = LightGold,
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFFFECC2),
  onTertiaryContainer = Color(0xFF3B2900),
  background = LightBg,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceMuted,
  outline = LightOutline,
  error = Color(0xFFD32F2F),
  onError = Color.White,
)

val PulseShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) PulseDarkColorScheme else PulseLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = PulseShapes,
    content = content,
  )
}
