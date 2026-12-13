package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ApexDarkColorScheme =
  darkColorScheme(
    primary = PitchEmerald,
    onPrimary = ObsidianBg,
    primaryContainer = PitchEmeraldContainer,
    onPrimaryContainer = PitchEmeraldBright,
    secondary = ChampionshipGold,
    onSecondary = ObsidianBg,
    secondaryContainer = ChampionshipGoldContainer,
    onSecondaryContainer = ChampionshipGoldBright,
    tertiary = ElectricCyan,
    onTertiary = ObsidianBg,
    tertiaryContainer = ElectricCyanContainer,
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateElevated,
    surfaceContainerHigh = Color(0xFF202C3A),
    surfaceContainerHighest = Color(0xFF273545),
    outline = SlateOutline,
    outlineVariant = Color(0xFF1E2936),
    error = CrimsonLoss,
    onError = Color.White,
    errorContainer = CrimsonLossContainer,
    onErrorContainer = Color(0xFFFCA5A5),
  )

private val ApexLightColorScheme =
  lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = GoldLightContainer,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = IvoryBg,
    onBackground = TextPrimaryLight,
    surface = CrispSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = CrispElevated,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = CrispSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = CrispElevated,
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFD8E2EC),
    outline = CrispOutline,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
  )

val ApexShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun ApexOddsTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) ApexDarkColorScheme else ApexLightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = ApexTypography,
    shapes = ApexShapes,
    content = content,
  )
}
