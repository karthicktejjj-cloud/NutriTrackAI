package com.nutritrack.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nutritrack.ai.data.FoodCategories

/**
 * Theme-aware colors that Material 3 does not model: nutrition identity colors, meal and category
 * accents, provenance badges, gradients and progress treatments. Read through [NutriTheme.colors].
 */
@Immutable
data class NutriColors(
    val isDark: Boolean,
    val accent: Color,
    val accentText: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val heroOn: Color,
    val heroOnVariant: Color,
    val heroRingStart: Color,
    val heroRingEnd: Color,
    val border: Color,
    val strongBorder: Color,
    val positive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val progressTrack: Color,
    val chartLine: Color,
    val protein: Color,
    val carbs: Color,
    val fat: Color,
    val breakfast: Color,
    val lunch: Color,
    val dinner: Color,
    val snacks: Color,
    val categoryColors: Map<String, Color>,
    val sourceBuiltIn: Color,
    val sourceUsda: Color,
    val sourceOpenFoodFacts: Color,
    val sourceCustom: Color,
    val vegMark: Color,
    val nonVegMark: Color,
)

private val LightNutriColors = NutriColors(
    isDark = false,
    accent = IvoryLight.Accent,
    accentText = IvoryLight.AccentText,
    accentContainer = IvoryLight.AccentContainer,
    onAccentContainer = IvoryLight.OnAccentContainer,
    gradientStart = IvoryLight.GradientStart,
    gradientEnd = IvoryLight.GradientEnd,
    heroOn = IvoryLight.HeroOn,
    heroOnVariant = IvoryLight.HeroOnVariant,
    heroRingStart = IvoryLight.HeroRingStart,
    heroRingEnd = IvoryLight.HeroRingEnd,
    border = IvoryLight.Border,
    strongBorder = IvoryLight.StrongBorder,
    positive = IvoryLight.Positive,
    positiveContainer = IvoryLight.PositiveContainer,
    onPositiveContainer = IvoryLight.OnPositiveContainer,
    warning = IvoryLight.Warning,
    warningContainer = IvoryLight.WarningContainer,
    onWarningContainer = IvoryLight.OnWarningContainer,
    progressTrack = IvoryLight.ProgressTrack,
    chartLine = IvoryLight.ChartLine,
    protein = IvoryLight.Protein,
    carbs = IvoryLight.Carbs,
    fat = IvoryLight.Fat,
    breakfast = IvoryLight.Breakfast,
    lunch = IvoryLight.Lunch,
    dinner = IvoryLight.Dinner,
    snacks = IvoryLight.Snacks,
    categoryColors = mapOf(
        FoodCategories.INDIAN to IvoryLight.CategoryIndian,
        FoodCategories.PROTEIN to IvoryLight.CategoryProtein,
        FoodCategories.FRUITS_VEG to IvoryLight.CategoryFruitsVeg,
        FoodCategories.INTERNATIONAL to IvoryLight.CategoryInternational,
        FoodCategories.DAIRY to IvoryLight.CategoryDairy,
        FoodCategories.BAKERY to IvoryLight.CategoryBakery,
        FoodCategories.SNACKS to IvoryLight.CategorySnacks,
        FoodCategories.DESSERTS to IvoryLight.CategoryDesserts,
        FoodCategories.BEVERAGES to IvoryLight.CategoryBeverages,
        FoodCategories.CEREALS to IvoryLight.CategoryCereals,
        FoodCategories.GRAINS to IvoryLight.CategoryGrains,
        FoodCategories.NUTS to IvoryLight.CategoryNuts,
        FoodCategories.PACKAGED to IvoryLight.CategoryPackaged,
        FoodCategories.FAST_FOOD to IvoryLight.CategoryFastFood,
        FoodCategories.HOMEMADE to IvoryLight.CategoryHomemade,
        FoodCategories.RESTAURANT to IvoryLight.CategoryRestaurant,
        FoodCategories.CUSTOM to IvoryLight.CategoryCustom,
    ),
    sourceBuiltIn = IvoryLight.SourceBuiltIn,
    sourceUsda = IvoryLight.SourceUsda,
    sourceOpenFoodFacts = IvoryLight.SourceOpenFoodFacts,
    sourceCustom = IvoryLight.SourceCustom,
    vegMark = IvoryLight.VegMark,
    nonVegMark = IvoryLight.NonVegMark,
)

private val DarkNutriColors = NutriColors(
    isDark = true,
    accent = IvoryDark.Accent,
    accentText = IvoryDark.AccentText,
    accentContainer = IvoryDark.AccentContainer,
    onAccentContainer = IvoryDark.OnAccentContainer,
    gradientStart = IvoryDark.GradientStart,
    gradientEnd = IvoryDark.GradientEnd,
    heroOn = IvoryDark.HeroOn,
    heroOnVariant = IvoryDark.HeroOnVariant,
    heroRingStart = IvoryDark.HeroRingStart,
    heroRingEnd = IvoryDark.HeroRingEnd,
    border = IvoryDark.Border,
    strongBorder = IvoryDark.StrongBorder,
    positive = IvoryDark.Positive,
    positiveContainer = IvoryDark.PositiveContainer,
    onPositiveContainer = IvoryDark.OnPositiveContainer,
    warning = IvoryDark.Warning,
    warningContainer = IvoryDark.WarningContainer,
    onWarningContainer = IvoryDark.OnWarningContainer,
    progressTrack = IvoryDark.ProgressTrack,
    chartLine = IvoryDark.ChartLine,
    protein = IvoryDark.Protein,
    carbs = IvoryDark.Carbs,
    fat = IvoryDark.Fat,
    breakfast = IvoryDark.Breakfast,
    lunch = IvoryDark.Lunch,
    dinner = IvoryDark.Dinner,
    snacks = IvoryDark.Snacks,
    categoryColors = mapOf(
        FoodCategories.INDIAN to IvoryDark.CategoryIndian,
        FoodCategories.PROTEIN to IvoryDark.CategoryProtein,
        FoodCategories.FRUITS_VEG to IvoryDark.CategoryFruitsVeg,
        FoodCategories.INTERNATIONAL to IvoryDark.CategoryInternational,
        FoodCategories.DAIRY to IvoryDark.CategoryDairy,
        FoodCategories.BAKERY to IvoryDark.CategoryBakery,
        FoodCategories.SNACKS to IvoryDark.CategorySnacks,
        FoodCategories.DESSERTS to IvoryDark.CategoryDesserts,
        FoodCategories.BEVERAGES to IvoryDark.CategoryBeverages,
        FoodCategories.CEREALS to IvoryDark.CategoryCereals,
        FoodCategories.GRAINS to IvoryDark.CategoryGrains,
        FoodCategories.NUTS to IvoryDark.CategoryNuts,
        FoodCategories.PACKAGED to IvoryDark.CategoryPackaged,
        FoodCategories.FAST_FOOD to IvoryDark.CategoryFastFood,
        FoodCategories.HOMEMADE to IvoryDark.CategoryHomemade,
        FoodCategories.RESTAURANT to IvoryDark.CategoryRestaurant,
        FoodCategories.CUSTOM to IvoryDark.CategoryCustom,
    ),
    sourceBuiltIn = IvoryDark.SourceBuiltIn,
    sourceUsda = IvoryDark.SourceUsda,
    sourceOpenFoodFacts = IvoryDark.SourceOpenFoodFacts,
    sourceCustom = IvoryDark.SourceCustom,
    vegMark = IvoryDark.VegMark,
    nonVegMark = IvoryDark.NonVegMark,
)

private val LocalNutriColors = staticCompositionLocalOf { LightNutriColors }

object NutriTheme {
    /** Extended Ivory Minimal colors for the active light or dark theme. */
    val colors: NutriColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNutriColors.current
}

private val NutriLightColorScheme = lightColorScheme(
    primary = IvoryLight.ButtonBackground,
    onPrimary = IvoryLight.ButtonText,
    primaryContainer = IvoryLight.SurfaceSecondary,
    onPrimaryContainer = IvoryLight.OnSurface,
    secondary = IvoryLight.Accent,
    onSecondary = IvoryLight.OnAccent,
    secondaryContainer = IvoryLight.AccentContainer,
    onSecondaryContainer = IvoryLight.OnAccentContainer,
    tertiary = IvoryLight.AccentText,
    onTertiary = IvoryLight.ButtonText,
    tertiaryContainer = IvoryLight.AccentContainer,
    onTertiaryContainer = IvoryLight.OnAccentContainer,
    background = IvoryLight.Background,
    onBackground = IvoryLight.OnSurface,
    surface = IvoryLight.Surface,
    onSurface = IvoryLight.OnSurface,
    surfaceVariant = IvoryLight.SurfaceSecondary,
    onSurfaceVariant = IvoryLight.OnSurfaceVariant,
    surfaceTint = IvoryLight.Accent,
    surfaceContainerLowest = IvoryLight.Surface,
    surfaceContainerLow = IvoryLight.Surface,
    surfaceContainer = IvoryLight.Surface,
    surfaceContainerHigh = IvoryLight.SurfaceSecondary,
    surfaceContainerHighest = IvoryLight.SurfaceHighest,
    outline = IvoryLight.Border,
    outlineVariant = IvoryLight.Border,
    error = IvoryLight.Error,
    onError = IvoryLight.OnError,
    errorContainer = IvoryLight.ErrorContainer,
    onErrorContainer = IvoryLight.OnErrorContainer,
    inverseSurface = IvoryLight.InverseSurface,
    inverseOnSurface = IvoryLight.InverseOnSurface,
    inversePrimary = IvoryLight.InversePrimary,
    scrim = IvoryLight.Scrim,
)

private val NutriDarkColorScheme = darkColorScheme(
    primary = IvoryDark.ButtonBackground,
    onPrimary = IvoryDark.ButtonText,
    primaryContainer = IvoryDark.AccentContainer,
    onPrimaryContainer = IvoryDark.OnAccentContainer,
    secondary = IvoryDark.Accent,
    onSecondary = IvoryDark.OnAccent,
    secondaryContainer = IvoryDark.AccentContainer,
    onSecondaryContainer = IvoryDark.OnAccentContainer,
    tertiary = IvoryDark.Accent,
    onTertiary = IvoryDark.OnAccent,
    tertiaryContainer = IvoryDark.AccentContainer,
    onTertiaryContainer = IvoryDark.OnAccentContainer,
    background = IvoryDark.Background,
    onBackground = IvoryDark.OnSurface,
    surface = IvoryDark.Surface,
    onSurface = IvoryDark.OnSurface,
    surfaceVariant = IvoryDark.SurfaceSecondary,
    onSurfaceVariant = IvoryDark.OnSurfaceVariant,
    surfaceTint = IvoryDark.Accent,
    surfaceContainerLowest = IvoryDark.Background,
    surfaceContainerLow = IvoryDark.Background,
    surfaceContainer = IvoryDark.Surface,
    surfaceContainerHigh = IvoryDark.SurfaceSecondary,
    surfaceContainerHighest = IvoryDark.SurfaceHighest,
    outline = IvoryDark.Border,
    outlineVariant = IvoryDark.Border,
    error = IvoryDark.Error,
    onError = IvoryDark.OnError,
    errorContainer = IvoryDark.ErrorContainer,
    onErrorContainer = IvoryDark.OnErrorContainer,
    inverseSurface = IvoryDark.InverseSurface,
    inverseOnSurface = IvoryDark.InverseOnSurface,
    inversePrimary = IvoryDark.InversePrimary,
    scrim = IvoryDark.Scrim,
)

private val NutriShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Resolves the active theme from [ThemeMode]. System is the default and follows the device
 * setting; Light and Dark are explicit user choices persisted by [ThemeModeStore].
 */
@Composable
fun NutriTrackAITheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val extendedColors = if (darkTheme) DarkNutriColors else LightNutriColors
    CompositionLocalProvider(LocalNutriColors provides extendedColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) NutriDarkColorScheme else NutriLightColorScheme,
            typography = NutriTypography,
            shapes = NutriShapes,
            content = content,
        )
    }
}

/** Subtle vertical wash from the warm Ivory gradient top into the page background. */
@Composable
fun nutriScreenBackgroundBrush(): Brush {
    val extended = NutriTheme.colors
    val background = MaterialTheme.colorScheme.background
    return Brush.verticalGradient(
        0f to extended.gradientStart,
        0.32f to background,
        1f to background,
    )
}

/** Signature Ivory gradient used by the dashboard energy hero. */
@Composable
fun nutriHeroGradientBrush(): Brush {
    val extended = NutriTheme.colors
    return Brush.linearGradient(listOf(extended.gradientStart, extended.gradientEnd))
}
