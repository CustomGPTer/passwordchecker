// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import uk.jj.passwordchecker.R

enum class ThemeMode { SYSTEM, DARK, LIGHT }

/** The aurora colours: electric blue, violet and teal, with red-to-teal for strength. */
object Brand {
    val Blue = Color(0xFF5B8CFF)
    val Violet = Color(0xFF9B6BFF)
    val Teal = Color(0xFF22D3B6)
    val Night = Color(0xFF070B18)
    val Aurora = listOf(Blue, Violet, Teal)
    val auroraH get() = Brush.horizontalGradient(listOf(Blue, Violet, Teal))
    val auroraD get() = Brush.linearGradient(listOf(Blue, Violet))

    /** Very weak, Weak, Fair, Strong, Very strong. */
    val Strength = listOf(Color(0xFFFF5470), Color(0xFFFF8A3D), Color(0xFFFFC23D), Color(0xFF4ADE80), Color(0xFF22D3B6))
    /** The same colours, deeper, for light backgrounds. */
    val StrengthLight = listOf(Color(0xFFBE123C), Color(0xFFC2410C), Color(0xFFA16207), Color(0xFF15803D), Color(0xFF0F766E))
}

@Immutable
data class Palette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHi: Color,
    val stroke: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val glowA: Color,
    val glowB: Color,
    val strength: List<Color>,
) {
    fun level(i: Int) = strength[i.coerceIn(0, 4)]

    /** A bright brand colour used for text or icons: in the light theme, a deeper shade that stays readable on white (4.5:1 or better). */
    fun deep(c: Color): Color = if (dark) c else LIGHT_INK[c] ?: c

    private companion object {
        val LIGHT_INK = mapOf(
            Brand.Blue to Color(0xFF2F5FD0), Color(0xFF5BA8FF) to Color(0xFF2F5FD0), Color(0xFF6E9BFF) to Color(0xFF2F5FD0),
            Brand.Violet to Color(0xFF6D28D9),
            Brand.Teal to Color(0xFF0F766E), Color(0xFF3FE0B0) to Color(0xFF0F766E),
            Color(0xFF4ADE80) to Color(0xFF15803D), Color(0xFFFF8A3D) to Color(0xFFC2410C),
        )
    }
}

val DarkPalette = Palette(
    dark = true, bg = Brand.Night, surface = Color(0xFF0E1430), surfaceHi = Color(0xFF161E42), stroke = Color(0x22FFFFFF),
    ink = Color(0xFFEEF2FF), inkSoft = Color(0xFFA7B0D6), inkFaint = Color(0xFF6C769F),
    glowA = Color(0xFF2448B8), glowB = Color(0xFF5A2BB0), strength = Brand.Strength,
)
val LightPalette = Palette(
    dark = false, bg = Color(0xFFF3F5FC), surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFEBEFFA), stroke = Color(0x1A1B2242),
    ink = Color(0xFF0C1230), inkSoft = Color(0xFF4A5378), inkFaint = Color(0xFF8A91AE),
    glowA = Color(0xFFCFDCFF), glowB = Color(0xFFE3D6FF), strength = Brand.StrengthLight,
)

val LocalPalette = staticCompositionLocalOf { DarkPalette }
val LocalMotion = staticCompositionLocalOf { true }

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun manrope(w: Int) = Font(R.font.manrope, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Manrope = FontFamily(manrope(400), manrope(500), manrope(600), manrope(700), manrope(800))

private fun typography(): Typography {
    val base = Typography()
    fun TextStyle.m(w: FontWeight, ls: Float = 0f) = copy(fontFamily = Manrope, fontWeight = w, letterSpacing = Str.spacing(ls).sp)
    return base.copy(
        displayLarge = base.displayLarge.m(FontWeight.ExtraBold, -1f),
        displayMedium = base.displayMedium.m(FontWeight.ExtraBold, -0.8f),
        displaySmall = base.displaySmall.m(FontWeight.ExtraBold, -0.5f),
        headlineLarge = base.headlineLarge.m(FontWeight.ExtraBold, -0.6f),
        headlineMedium = base.headlineMedium.m(FontWeight.ExtraBold, -0.4f),
        headlineSmall = base.headlineSmall.m(FontWeight.Bold, -0.2f),
        titleLarge = base.titleLarge.m(FontWeight.ExtraBold, -0.2f),
        titleMedium = base.titleMedium.m(FontWeight.Bold),
        titleSmall = base.titleSmall.m(FontWeight.Bold),
        bodyLarge = base.bodyLarge.m(FontWeight.Medium),
        bodyMedium = base.bodyMedium.m(FontWeight.Medium),
        bodySmall = base.bodySmall.m(FontWeight.Medium),
        labelLarge = base.labelLarge.m(FontWeight.Bold),
        labelMedium = base.labelMedium.m(FontWeight.Bold),
        labelSmall = base.labelSmall.m(FontWeight.Bold, 0.4f),
    )
}

@Composable
fun CheckerTheme(mode: ThemeMode = ThemeMode.SYSTEM, motion: Boolean = true, content: @Composable () -> Unit) {
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.DARK -> true; ThemeMode.LIGHT -> false }
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) darkColorScheme(
        primary = Brand.Blue, onPrimary = Color.White, secondary = Brand.Violet, tertiary = Brand.Teal, background = p.bg, surface = p.surface,
        onBackground = p.ink, onSurface = p.ink, surfaceVariant = p.surfaceHi, onSurfaceVariant = p.inkSoft, outline = p.stroke,
        surfaceContainer = p.surface, surfaceContainerHigh = p.surfaceHi, surfaceContainerHighest = p.surfaceHi, surfaceContainerLow = p.surface,
    ) else lightColorScheme(
        primary = Color(0xFF3563E9), onPrimary = Color.White, secondary = Color(0xFF7344E0), tertiary = Color(0xFF0D9488), background = p.bg, surface = p.surface,
        onBackground = p.ink, onSurface = p.ink, surfaceVariant = p.surfaceHi, onSurfaceVariant = p.inkSoft, outline = p.stroke,
        surfaceContainer = p.surface, surfaceContainerHigh = p.surfaceHi, surfaceContainerHighest = p.surfaceHi, surfaceContainerLow = p.surface,
    )
    CompositionLocalProvider(LocalPalette provides p, LocalMotion provides motion) {
        MaterialTheme(colorScheme = scheme, typography = typography(), content = content)
    }
}
