package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = SaffronPrimary,
    secondary = LuminousGold,
    tertiary = AmberWoodBorder,
    background = MahoganyBackground,
    surface = WalnutCard,
    onPrimary = MahoganyBackground,
    onSecondary = MahoganyBackground,
    onBackground = IvoryCream,
    onSurface = IvoryCream,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = VermilionPrimary,
    secondary = BurnishedGold,
    tertiary = WarmSandBorder,
    background = ParchmentBackground,
    surface = ParchmentCard,
    onPrimary = ParchmentCard,
    onSecondary = DeepEspresso,
    onBackground = DeepEspresso,
    onSurface = DeepEspresso,
  )

@Composable
fun SoldiersDuelTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
