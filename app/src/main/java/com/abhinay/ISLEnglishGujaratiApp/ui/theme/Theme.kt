package com.abhinay.ISLEnglishGujaratiApp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhinay.ISLEnglishGujaratiApp.data.Category

// Warm paper, or warm near black at night. Teal is for things you can press, brass for what you have learned,
// and each lesson has its own colour, always beside its icon or name.
private val Ink = Color(0xFF231D17)
private val Paper = Color(0xFFFFF8EE)
private val Sand = Color(0xFFF4EBDD)
private val Teal = Color(0xFF0B6B66)

private val Light = lightColorScheme(
    primary = Teal, onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEDE7), onPrimaryContainer = Color(0xFF04403C),
    secondary = Ink, onSecondary = Paper,
    secondaryContainer = Color(0xFFCDEDE7), onSecondaryContainer = Color(0xFF04403C),
    tertiary = Color(0xFF815500), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDF8F), onTertiaryContainer = Color(0xFF3A2700),
    background = Paper, onBackground = Ink,
    surface = Color.White, onSurface = Ink,
    surfaceVariant = Sand, onSurfaceVariant = Color(0xFF5C5247),
    outline = Color(0xFF7D7164), outlineVariant = Color(0xFF8D7F70),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFFFDAD4), onErrorContainer = Color(0xFF5F0F08),
    surfaceTint = Teal,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White, surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = Sand,
)

private val Night = Color(0xFF14110D)
private val NightCard = Color(0xFF221D16)
private val NightSand = Color(0xFF302A21)
private val Bone = Color(0xFFF6EFE2)
private val Mint = Color(0xFF6FD8C9)

private val Dark = darkColorScheme(
    primary = Mint, onPrimary = Color(0xFF00332E),
    primaryContainer = Color(0xFF0F4F4A), onPrimaryContainer = Color(0xFFC9F3EC),
    secondary = Bone, onSecondary = Night,
    secondaryContainer = Color(0xFF0F4F4A), onSecondaryContainer = Color(0xFFC9F3EC),
    tertiary = Color(0xFFF2BE48), onTertiary = Color(0xFF2E1F00),
    tertiaryContainer = Color(0xFF4F3A00), onTertiaryContainer = Color(0xFFFFE3A1),
    background = Night, onBackground = Bone,
    surface = NightCard, onSurface = Bone,
    surfaceVariant = NightSand, onSurfaceVariant = Color(0xFFCFC4B2),
    outline = Color(0xFF9C907F), outlineVariant = Color(0xFF807465),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF73231C), onErrorContainer = Color(0xFFFFDAD4),
    surfaceTint = Mint,
    surfaceContainerLowest = NightCard, surfaceContainerLow = NightCard, surfaceContainer = NightCard,
    surfaceContainerHigh = NightCard, surfaceContainerHighest = NightSand,
)

private fun highContrast(dark: Boolean) = if (dark) Dark.copy(
    background = Color.Black, surface = Color.Black, surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color.Black, surfaceContainer = Color.Black, surfaceContainerHigh = Color.Black,
    onBackground = Color.White, onSurface = Color.White, secondary = Color.White, onSurfaceVariant = Color.White,
    primary = Color(0xFFA6F2E6), onPrimary = Color(0xFF001F1C), tertiary = Color(0xFFFFD87A),
    outline = Color.White, outlineVariant = Color.White,
) else Light.copy(
    background = Color.White,
    onBackground = Color.Black, onSurface = Color.Black, secondary = Color.Black, onSurfaceVariant = Color.Black,
    primary = Color(0xFF00443F), tertiary = Color(0xFF5C3B00), error = Color(0xFF8C1D18),
    outline = Color.Black, outlineVariant = Color.Black,
)

val LocalHighContrast = staticCompositionLocalOf { false }

/** Progress and the learned mark. */
@Composable
@ReadOnlyComposable
fun brass(): Color = if (isSystemInDarkTheme()) Color(0xFFF2BE48) else Color(0xFFA87000)

/** Progress on the hero card, where [brass] would not show. */
val HeroGold = Color(0xFFFFD469)

/** Fill and text colour of the one hero card a screen may have. */
@Composable
@ReadOnlyComposable
fun heroColors(): Pair<Color, Color> = with(MaterialTheme.colorScheme) {
    if (isSystemInDarkTheme()) primaryContainer to onPrimaryContainer else primary to onPrimary
}

/** The thin line round a card. Solid when high contrast is on. */
@Composable
@ReadOnlyComposable
fun cardEdge() = BorderStroke(
    1.dp,
    if (LocalHighContrast.current) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
)

/** A lesson's colour, for its tile and its progress bar. Readable on a card in light and dark. */
@Composable
@ReadOnlyComposable
fun lessonColor(category: Category): Color {
    val (light, dark) = when (category) {
        Category.GREETINGS, Category.ACTIONS, Category.MEET -> 0xFF6B55C4 to 0xFFB7A8F5
        Category.NUMBERS, Category.PLACES -> 0xFF2B6CB0 to 0xFF8CC0F5
        Category.DAYS, Category.HOME, Category.HEALTH -> 0xFFBF4327 to 0xFFFF9C80
        Category.QUESTIONS, Category.WORK -> 0xFF4F6479 to 0xFFAFC3D9
        Category.PEOPLE, Category.DESCRIBING -> 0xFF8B4A9C to 0xFFDDA3EA
        Category.FEELINGS, Category.CLOTHES, Category.FEEL -> 0xFFB23A68 to 0xFFF59AC0
        Category.FOOD, Category.ANIMALS, Category.DAILY -> 0xFF3F7D2C to 0xFF93D27E
    }
    return Color(if (isSystemInDarkTheme()) dark else light)
}

/** The icon colour on a tile of [lessonColor]. */
@Composable
@ReadOnlyComposable
fun onLessonColor(): Color = if (isSystemInDarkTheme()) Night else Color.White

private val Shape = Shapes(
    small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** [cap] stops the big styles growing past twice their size, where one word would no longer fit a line. */
private fun type(cap: Float): Typography {
    val base = Typography()
    fun TextStyle.set(size: Float, line: Float, weight: FontWeight) =
        copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)
    fun TextStyle.big(size: Float, line: Float, weight: FontWeight) = set(size * cap, line * cap, weight)
    return base.copy(
        displaySmall = base.displaySmall.big(30f, 40f, FontWeight.Bold),
        headlineLarge = base.headlineLarge.big(26f, 36f, FontWeight.Bold),
        headlineMedium = base.headlineMedium.big(22f, 30f, FontWeight.Bold),
        headlineSmall = base.headlineSmall.big(20f, 28f, FontWeight.Bold),
        titleLarge = base.titleLarge.big(18f, 26f, FontWeight.SemiBold),
        titleMedium = base.titleMedium.set(15f, 21f, FontWeight.SemiBold),
        titleSmall = base.titleSmall.set(14f, 20f, FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.set(14f, 20f, FontWeight.Normal),
        bodyMedium = base.bodyMedium.set(13f, 18f, FontWeight.Normal),
        bodySmall = base.bodySmall.set(11.5f, 16f, FontWeight.Normal),
        labelLarge = base.labelLarge.set(14f, 20f, FontWeight.SemiBold),
        labelMedium = base.labelMedium.set(12f, 16f, FontWeight.SemiBold),
    )
}

@Composable
fun SanketSetuTheme(textScale: Int, highContrast: Boolean, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (highContrast) highContrast(dark) else if (dark) Dark else Light
    val density = LocalDensity.current
    val scale = density.fontScale * floatArrayOf(1f, 1.15f, 1.3f)[textScale.coerceIn(0, 2)]
    CompositionLocalProvider(LocalDensity provides Density(density.density, scale), LocalHighContrast provides highContrast) {
        MaterialTheme(colorScheme = scheme, shapes = Shape, typography = type(minOf(1f, 2f / scale)), content = content)
    }
}
