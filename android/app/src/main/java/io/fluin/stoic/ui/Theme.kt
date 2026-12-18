package io.fluin.stoic.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import io.fluin.stoic.R

// Type and colors follow fluin.io (web/src/styles.scss mirrors the same values).

private fun variable(res: Int, weight: FontWeight, style: FontStyle = FontStyle.Normal) =
    Font(res, weight, style, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

/** The interface and headings. */
val Montserrat = FontFamily(
    variable(R.font.montserrat, FontWeight.Normal),
    variable(R.font.montserrat, FontWeight.Bold),
)

/** Long-form reading. */
val SourceSerif = FontFamily(
    variable(R.font.source_serif_4, FontWeight.Normal),
    variable(R.font.source_serif_4, FontWeight.Bold),
    variable(R.font.source_serif_4_italic, FontWeight.Normal, FontStyle.Italic),
    variable(R.font.source_serif_4_italic, FontWeight.Bold, FontStyle.Italic),
)

/** ISO dates. */
val RobotoMono = FontFamily(variable(R.font.roboto_mono, FontWeight.Normal))

/** The charcoal bar fluin.io uses for its header and footer, in both themes. */
@Immutable
data class BarColors(val background: Color, val content: Color, val mutedContent: Color)

val LocalBarColors = staticCompositionLocalOf {
    BarColors(Color(0xFF2A2F33), Color(0xF2FFFFFF), Color(0xCCFFFFFF))
}

private val LightBar = BarColors(Color(0xFF2A2F33), Color(0xF2FFFFFF), Color(0xCCFFFFFF))
private val DarkBar = BarColors(Color(0xFF0B0D0F), Color(0xF2FFFFFF), Color(0xCCFFFFFF))

private val Light = lightColorScheme(
    primary = Color(0xFF005A8C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EAF7),
    onPrimaryContainer = Color(0xFF003B5C),
    secondary = Color(0xFF59626D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E7EB),
    onSecondaryContainer = Color(0xFF383F49),
    tertiary = Color(0xFF4F565C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE4E7EB),
    onTertiaryContainer = Color(0xFF2A2F33),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF383F49),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF383F49),
    surfaceVariant = Color(0xFFEBEDEF),
    onSurfaceVariant = Color(0xFF59626D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F8F9),
    surfaceContainer = Color(0xFFF1F2F4),
    surfaceContainerHigh = Color(0xFFEBEDEF),
    surfaceContainerHighest = Color(0xFFE4E7EB),
    outline = Color(0xFF8A929B),
    outlineVariant = Color(0x1A000000),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF7CC4FF),
    onPrimary = Color(0xFF15181B),
    primaryContainer = Color(0xFF003B5C),
    onPrimaryContainer = Color(0xFFB3DBFF),
    secondary = Color(0xFFA3ACB6),
    onSecondary = Color(0xFF15181B),
    secondaryContainer = Color(0xFF2B3035),
    onSecondaryContainer = Color(0xFFDDE1E6),
    tertiary = Color(0xFFA3ACB6),
    onTertiary = Color(0xFF15181B),
    tertiaryContainer = Color(0xFF2B3035),
    onTertiaryContainer = Color(0xFFDDE1E6),
    background = Color(0xFF15181B),
    onBackground = Color(0xFFDDE1E6),
    surface = Color(0xFF15181B),
    onSurface = Color(0xFFDDE1E6),
    surfaceVariant = Color(0xFF1F2428),
    onSurfaceVariant = Color(0xFFA3ACB6),
    surfaceContainerLowest = Color(0xFF0B0D0F),
    surfaceContainerLow = Color(0xFF1A1E21),
    surfaceContainer = Color(0xFF1F2428),
    surfaceContainerHigh = Color(0xFF252A2F),
    surfaceContainerHighest = Color(0xFF2B3035),
    outline = Color(0xFF6B737C),
    outlineVariant = Color(0x24FFFFFF),
)

private fun Typography.withFamily(family: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = family)
    return copy(
        displayLarge = displayLarge.f(), displayMedium = displayMedium.f(), displaySmall = displaySmall.f(),
        headlineLarge = headlineLarge.f(), headlineMedium = headlineMedium.f(), headlineSmall = headlineSmall.f(),
        titleLarge = titleLarge.f(), titleMedium = titleMedium.f(), titleSmall = titleSmall.f(),
        bodyLarge = bodyLarge.f(), bodyMedium = bodyMedium.f(), bodySmall = bodySmall.f(),
        labelLarge = labelLarge.f(), labelMedium = labelMedium.f(), labelSmall = labelSmall.f(),
    )
}

private val StoicTypography = Typography().withFamily(Montserrat)

@Composable
fun StoicTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    androidx.compose.runtime.CompositionLocalProvider(LocalBarColors provides if (dark) DarkBar else LightBar) {
        MaterialTheme(
            colorScheme = if (dark) Dark else Light,
            typography = StoicTypography,
            content = content,
        )
    }
}
