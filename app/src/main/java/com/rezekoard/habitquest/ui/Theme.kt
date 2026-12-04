package com.rezekoard.habitquest.ui

import android.app.Activity
import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.rezekoard.habitquest.R

enum class ThemeMode(val label: String) { SYSTEM("Ikuti perangkat"), LIGHT("Terang"), DARK("Gelap") }

@Immutable
internal data class Palette(
    val isDark: Boolean,
    val forest: Color, val onForest: Color, val deepForest: Color, val softGreen: Color, val onSoftGreen: Color,
    val canvas: Color, val card: Color, val ink: Color, val muted: Color, val hairline: Color, val fieldBorder: Color, val dash: Color,
    val completeDay: Color, val missedDay: Color, val sunSoft: Color, val onSunSoft: Color, val archivedTint: Color,
)

private val LightPalette = Palette(
    isDark = false,
    forest = Color(0xFF1F6B45), onForest = Color.White, deepForest = Color(0xFF123D29), softGreen = Color(0xFFE0F0E0), onSoftGreen = Color(0xFF174F33),
    canvas = Color(0xFFF3F7EF), card = Color.White, ink = Color(0xFF17301F), muted = Color(0xFF55675A), hairline = Color(0xFFDFE8DA), fieldBorder = Color(0xFFC9D8C6), dash = Color(0xFFA9BFA8),
    completeDay = Color(0xFFDCEFD9), missedDay = Color(0xFF8A9A8D), sunSoft = Color(0xFFFDF0CF), onSunSoft = Color(0xFF6B4700), archivedTint = Color(0xFFE9EEE7),
)
private val DarkPalette = Palette(
    isDark = true,
    forest = Color(0xFF8FDBA8), onForest = Color(0xFF0B2416), deepForest = Color(0xFF1A3B2A), softGreen = Color(0xFF1F3A2A), onSoftGreen = Color(0xFFBFEBCD),
    canvas = Color(0xFF0F1B14), card = Color(0xFF16241B), ink = Color(0xFFE9F2E8), muted = Color(0xFFA3B5A6), hairline = Color(0xFF2A3D30), fieldBorder = Color(0xFF41594A), dash = Color(0xFF4A6653),
    completeDay = Color(0xFF1F3A2A), missedDay = Color(0xFF7D9182), sunSoft = Color(0xFF4A3A12), onSunSoft = Color(0xFFFFD57A), archivedTint = Color(0xFF26352B),
)
internal val LocalPalette = staticCompositionLocalOf { LightPalette }

internal val Forest: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.forest
internal val OnForest: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onForest
internal val DeepForest: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.deepForest
internal val SoftGreen: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.softGreen
internal val OnSoftGreen: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onSoftGreen
internal val Canvas: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.canvas
internal val Ink: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.ink
internal val Muted: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.muted
internal val Hairline: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.hairline
internal val FieldBorder: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.fieldBorder
internal val CompleteDay: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.completeDay
internal val SunSoft: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.sunSoft
internal val OnSunSoft: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.onSunSoft
internal val ArchivedTint: Color @Composable @ReadOnlyComposable get() = LocalPalette.current.archivedTint

// The garden, its plants, and sunlight look the same by day and by night.
internal val OnGarden = Color(0xFFF1F7EC)
internal val GardenMuted = Color(0xFFC4D8C6)
internal val GardenSoil = Color(0xFF2C5A41)
internal val Leaf = Color(0xFFA5D678)
internal val OnLeaf = Color(0xFF12301F)
/** Sunlight is reserved for XP, levels, and things that need attention. */
internal val Sun = Color(0xFFF5B83D)
internal val OnSun = Color(0xFF3B2500)

internal data class CategoryStyle(@param:DrawableRes val icon: Int, val tint: Color, val color: Color)

@Composable
@ReadOnlyComposable
internal fun categoryStyle(category: String): CategoryStyle {
    val dark = LocalPalette.current.isDark
    return when (category) {
        "Olahraga" -> CategoryStyle(R.drawable.ic_workout, if (dark) Color(0xFF3A2A1A) else Color(0xFFFDEBD8), if (dark) Color(0xFFFFB77A) else Color(0xFFA34A08))
        "Belajar" -> CategoryStyle(R.drawable.ic_book, if (dark) Color(0xFF1B2F45) else Color(0xFFE1EDFA), if (dark) Color(0xFF9CC8F5) else Color(0xFF1E5FA8))
        "Kreativitas" -> CategoryStyle(R.drawable.ic_content, if (dark) Color(0xFF33233F) else Color(0xFFF1E6F8), if (dark) Color(0xFFDDB0F2) else Color(0xFF7A3FA0))
        else -> CategoryStyle(R.drawable.ic_sprout, SoftGreen, Forest)
    }
}

private fun textStyle(weight: FontWeight, size: Int, line: Int, spacing: Double = 0.0) =
    TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val AppTypography = Typography(
    headlineLarge = textStyle(FontWeight.ExtraBold, 26, 32, -0.6),
    headlineSmall = textStyle(FontWeight.ExtraBold, 22, 28),
    titleLarge = textStyle(FontWeight.ExtraBold, 18, 24),
    titleMedium = textStyle(FontWeight.Bold, 16, 21),
    bodyLarge = textStyle(FontWeight.Normal, 15, 22),
    bodyMedium = textStyle(FontWeight.Normal, 14, 20),
    bodySmall = textStyle(FontWeight.Normal, 13, 18),
    labelLarge = textStyle(FontWeight.Bold, 14, 20),
    labelMedium = textStyle(FontWeight.SemiBold, 12, 16),
    labelSmall = textStyle(FontWeight.SemiBold, 12, 16),
)

@Composable
fun HabitQuestTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }
    val c = if (dark) DarkPalette else LightPalette
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = c.forest, onPrimary = c.onForest,
        primaryContainer = c.softGreen, onPrimaryContainer = c.forest,
        secondaryContainer = c.softGreen, onSecondaryContainer = c.forest,
        background = c.canvas, onBackground = c.ink,
        surface = c.card, onSurface = c.ink,
        surfaceVariant = c.softGreen, onSurfaceVariant = c.muted,
        surfaceContainerLowest = c.card, surfaceContainerLow = c.card, surfaceContainer = c.card, surfaceContainerHigh = c.card, surfaceContainerHighest = c.hairline,
        outline = c.muted, outlineVariant = c.hairline,
        // The snackbar is the opposite of the page, so its action colour flips with it.
        inverseSurface = c.ink, inverseOnSurface = if (dark) LightPalette.ink else OnGarden, inversePrimary = if (dark) LightPalette.forest else Color(0xFFFFD57A),
    )
    // Panels open in their own window and ask the device configuration whether it is dark, so it must match the choice made here.
    val device = LocalConfiguration.current
    val configuration = remember(device, dark) {
        Configuration(device).apply { uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO }
    }
    CompositionLocalProvider(LocalPalette provides c, LocalConfiguration provides configuration) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography) {
            SystemBarIcons(darkStatusIcons = !dark, darkNavigationIcons = !dark)
            Surface(Modifier.fillMaxSize(), color = c.canvas, content = content)
        }
    }
}

/** Keeps the clock and navigation buttons readable. A page with its own background overrides this while it is shown. */
@Composable
internal fun SystemBarIcons(darkStatusIcons: Boolean, darkNavigationIcons: Boolean) {
    val view = LocalView.current
    val darkTheme = LocalPalette.current.isDark
    DisposableEffect(view, darkStatusIcons, darkNavigationIcons, darkTheme) {
        val bars = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = darkStatusIcons
        bars?.isAppearanceLightNavigationBars = darkNavigationIcons
        onDispose { bars?.isAppearanceLightStatusBars = !darkTheme; bars?.isAppearanceLightNavigationBars = !darkTheme }
    }
}
