package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage

data class AutoBazarExtraColors(
  val cardBorder: Color,
  val subtleSurface: Color,
  val favoriteHeart: Color,
  val whatsappGreen: Color,
  val sponsoredStart: Color,
  val sponsoredEnd: Color,
  val realEstateAccent: Color,
  val iBazarAccent: Color,
  val heroStart: Color,
  val heroEnd: Color
)

private val LightExtraColors =
  AutoBazarExtraColors(
    cardBorder = BorderLight,
    subtleSurface = SurfaceSubtleLight,
    favoriteHeart = RoseFavorite,
    whatsappGreen = EmeraldWhatsApp,
    sponsoredStart = SponsoredAmber,
    sponsoredEnd = SponsoredCrimson,
    realEstateAccent = OrangeCategory,
    iBazarAccent = RoseFavorite,
    heroStart = BrandBlue700,
    heroEnd = BrandBlue500
  )

private val DarkExtraColors =
  AutoBazarExtraColors(
    cardBorder = BorderDark,
    subtleSurface = SurfaceSubtleDark,
    favoriteHeart = RoseFavorite,
    whatsappGreen = EmeraldWhatsApp,
    sponsoredStart = SponsoredAmber,
    sponsoredEnd = SponsoredCrimson,
    realEstateAccent = Color(0xFFFB923C),
    iBazarAccent = Color(0xFFFB7185),
    heroStart = BrandBlue900,
    heroEnd = BrandBlue600
  )

val LocalAutoBazarColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme =
  lightColorScheme(
    primary = BrandBlue600,
    onPrimary = Color.White,
    primaryContainer = BrandBlue50,
    onPrimaryContainer = BrandBlue700,
    secondary = BrandBlue500,
    onSecondary = Color.White,
    secondaryContainer = BrandBlue100,
    onSecondaryContainer = BrandBlue900,
    tertiary = EmeraldWhatsApp,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    error = RoseFavorite,
    errorContainer = RoseContainer,
    background = SurfaceCanvasLight,
    onBackground = InkPrimaryLight,
    surface = SurfaceCardLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceSubtleLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = BorderLight,
    outlineVariant = BorderLight
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = BrandBlue500,
    onPrimary = Color.White,
    primaryContainer = BrandBlue900,
    onPrimaryContainer = BrandBlue100,
    secondary = BrandBlue500,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtleDark,
    onSecondaryContainer = BrandBlue100,
    tertiary = EmeraldWhatsApp,
    onTertiary = Color.White,
    error = RoseFavorite,
    background = SurfaceCanvasDark,
    onBackground = InkPrimaryDark,
    surface = SurfaceCardDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SurfaceSubtleDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = BorderDark,
    outlineVariant = BorderDark
  )

private val AutoBazarShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
  )

object AutoBazarThemeTokens {
  val colors: AutoBazarExtraColors
    @Composable @ReadOnlyComposable get() = LocalAutoBazarColors.current
}

@Composable
fun AutoBazarTheme(
  language: AppLanguage = AppLanguage.EN,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

  CompositionLocalProvider(LocalAutoBazarColors provides extraColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = autoBazarTypography(language),
      shapes = AutoBazarShapes,
      content = content
    )
  }
}
