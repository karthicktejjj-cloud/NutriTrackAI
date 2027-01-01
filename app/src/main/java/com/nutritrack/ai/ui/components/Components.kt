@file:OptIn(ExperimentalMaterial3Api::class)

package com.nutritrack.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ui.theme.NutriTheme

/** Ivory Minimal card with a soft lift in light mode, a hairline border and optional click. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val extended = NutriTheme.colors
    val lift = if (extended.isDark) {
        Modifier
    } else {
        Modifier.shadow(elevation = 2.dp, shape = shape, clip = false)
    }
    val interaction = if (onClick != null) {
        Modifier.clip(shape).clickable(onClickLabel = onClickLabel, onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier.then(lift).then(interaction),
        shape = shape,
        color = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** Rounded progress indicator drawn directly so the track and fill always share a pill shape. */
@Composable
fun MacroProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = NutriTheme.colors.progressTrack,
    height: Dp = 8.dp,
) {
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0f) {
            val width = (size.width * clamped).coerceAtLeast(size.height)
            drawRoundRect(
                color = color,
                topLeft = Offset.Zero,
                size = Size(width.coerceAtMost(size.width), size.height),
                cornerRadius = radius,
            )
        }
    }
}

/** Selectable pill used for categories, filters and meal pickers. */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick),
        shape = CircleShape,
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        contentColor = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, scheme.outlineVariant),
        tonalElevation = 0.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
        )
    }
}

/** Theme-aware color identity for each food category, reused by tiles, chips and meal accents. */
@Composable
fun categoryColor(category: String): Color {
    val extended = NutriTheme.colors
    return extended.categoryColors[category] ?: MaterialTheme.colorScheme.onSurfaceVariant
}

/** Small rounded monogram tile that carries a category's color into lists. */
@Composable
fun CategoryTile(
    category: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val tint = categoryColor(category)
    val extended = NutriTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = if (extended.isDark) 0.16f else 0.12f))
            .border(1.dp, tint.copy(alpha = if (extended.isDark) 0.30f else 0.24f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = category.take(1).uppercase(),
            color = tint,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.4f).sp,
            ),
        )
    }
}

/** Compact tinted status pill; the caller supplies a theme-aware accent color. */
@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val extended = NutriTheme.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color.copy(alpha = if (extended.isDark) 0.16f else 0.12f),
        contentColor = color,
        tonalElevation = 0.dp,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (trailing != null) trailing()
    }
}

/** Empty state with an icon, short explanation and one clear next action. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(extended.accentContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = extended.accentText,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Box(modifier = Modifier.padding(top = 16.dp)) { action() }
        }
    }
}

/** Shared colors for outlined inputs so every form looks the same in both themes. */
@Composable
fun nutriFieldColors(): TextFieldColors {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = scheme.onSurface,
        unfocusedTextColor = scheme.onSurface,
        disabledTextColor = scheme.onSurfaceVariant.copy(alpha = 0.6f),
        focusedContainerColor = scheme.surfaceContainerHigh,
        unfocusedContainerColor = scheme.surfaceContainerHigh,
        disabledContainerColor = scheme.surfaceContainerLow,
        cursorColor = extended.accent,
        focusedBorderColor = extended.accent,
        unfocusedBorderColor = scheme.outlineVariant,
        disabledBorderColor = scheme.outlineVariant,
        errorBorderColor = scheme.error,
        focusedLabelColor = extended.accentText,
        unfocusedLabelColor = scheme.onSurfaceVariant,
        focusedPlaceholderColor = scheme.onSurfaceVariant.copy(alpha = 0.75f),
        unfocusedPlaceholderColor = scheme.onSurfaceVariant.copy(alpha = 0.75f),
        focusedLeadingIconColor = extended.accentText,
        unfocusedLeadingIconColor = scheme.onSurfaceVariant,
        focusedTrailingIconColor = scheme.onSurfaceVariant,
        unfocusedTrailingIconColor = scheme.onSurfaceVariant,
        focusedSuffixColor = scheme.onSurfaceVariant,
        unfocusedSuffixColor = scheme.onSurfaceVariant,
        errorTextColor = scheme.onSurface,
        errorContainerColor = scheme.surfaceContainerHigh,
        errorCursorColor = scheme.error,
        errorLabelColor = scheme.error,
        errorLeadingIconColor = scheme.error,
        errorSupportingTextColor = scheme.error,
        focusedSupportingTextColor = scheme.onSurfaceVariant,
        unfocusedSupportingTextColor = scheme.onSurfaceVariant,
    )
}

/**
 * Fades scrolling content out beneath the status bar instead of letting it ghost behind the clock.
 * Defaults to the theme's warm top gradient color; place it as the last child of a full-screen Box.
 */
@Composable
fun TopScrim(modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    val scrimColor = if (color == Color.Unspecified) NutriTheme.colors.gradientStart else color
    val topInset = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(topInset + 16.dp)
            .background(
                Brush.verticalGradient(
                    0f to scrimColor,
                    0.62f to scrimColor,
                    1f to scrimColor.copy(alpha = 0f),
                ),
            ),
    )
}

/** Theme-aware accent color for each meal section, shared by the dashboard and the diary. */
@Composable
fun mealColor(meal: MealType): Color {
    val extended = NutriTheme.colors
    return when (meal) {
        MealType.BREAKFAST -> extended.breakfast
        MealType.LUNCH -> extended.lunch
        MealType.DINNER -> extended.dinner
        MealType.SNACKS -> extended.snacks
    }
}

/** Theme-aware badge color for each data source so provenance is visible at a glance. */
@Composable
fun foodSourceColor(source: String): Color {
    val extended = NutriTheme.colors
    return when (source) {
        FoodSource.BUILT_IN -> extended.sourceBuiltIn
        FoodSource.USDA -> extended.sourceUsda
        FoodSource.OPEN_FOOD_FACTS -> extended.sourceOpenFoodFacts
        FoodSource.CUSTOM -> extended.sourceCustom
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
