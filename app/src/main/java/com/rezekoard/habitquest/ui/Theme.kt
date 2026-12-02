package com.rezekoard.habitquest.ui

import androidx.annotation.DrawableRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rezekoard.habitquest.R

internal val Forest = Color(0xFF1F6B45)
internal val DeepForest = Color(0xFF123D29)
internal val SoftGreen = Color(0xFFE0F0E0)
internal val Canvas = Color(0xFFF3F7EF)
internal val Ink = Color(0xFF17301F)
internal val Muted = Color(0xFF55675A)
internal val Hairline = Color(0xFFDFE8DA)

/** On [DeepForest]: the garden panel, its soil, and secondary text. */
internal val OnGarden = Color(0xFFF1F7EC)
internal val GardenMuted = Color(0xFFC4D8C6)
internal val GardenSoil = Color(0xFF2C5A41)
internal val Leaf = Color(0xFFA5D678)
internal val CompleteDay = Color(0xFFDCEFD9)

/** Sunlight is reserved for XP, levels, and things that need attention. */
internal val Sun = Color(0xFFF5B83D)
internal val OnSun = Color(0xFF3B2500)
internal val SunSoft = Color(0xFFFDF0CF)
internal val OnSunSoft = Color(0xFF6B4700)

internal data class CategoryStyle(@param:DrawableRes val icon: Int, val tint: Color, val color: Color)

internal fun categoryStyle(category: String): CategoryStyle = when (category) {
    "Olahraga" -> CategoryStyle(R.drawable.ic_workout, Color(0xFFFDEBD8), Color(0xFFA34A08))
    "Belajar" -> CategoryStyle(R.drawable.ic_book, Color(0xFFE1EDFA), Color(0xFF1E5FA8))
    "Kreativitas" -> CategoryStyle(R.drawable.ic_content, Color(0xFFF1E6F8), Color(0xFF7A3FA0))
    else -> CategoryStyle(R.drawable.ic_sprout, SoftGreen, Forest)
}

@Composable
fun HabitQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest, onPrimary = Color.White,
            primaryContainer = SoftGreen, onPrimaryContainer = Forest,
            secondaryContainer = SoftGreen, onSecondaryContainer = Forest,
            background = Canvas, onBackground = Ink,
            surface = Color.White, onSurface = Ink,
            surfaceVariant = SoftGreen, onSurfaceVariant = Muted,
            outline = Muted, outlineVariant = Hairline,
            inverseSurface = Ink, inverseOnSurface = OnGarden, inversePrimary = Color(0xFFFFD57A),
        ),
        typography = Typography(
            headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.6).sp),
            headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp),
            titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 24.sp),
            titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp),
            bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
            bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
            bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
            labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
            labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
        ),
        content = content,
    )
}
