package com.nutritrack.ai.ui.screens.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.local.UserProfileEntity
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.MacroTotals
import com.nutritrack.ai.domain.NutritionCalculator
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.MacroProgressBar
import com.nutritrack.ai.ui.components.StatusPill
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.mealColor
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriHeroGradientBrush
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.formatFullDate
import com.nutritrack.ai.ui.util.formatKcal
import com.nutritrack.ai.ui.util.formatMediumDate
import com.nutritrack.ai.ui.util.formatSignedWeight
import com.nutritrack.ai.ui.util.formatWeight
import com.nutritrack.ai.ui.util.greetingForHour
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onNavigateToDiary: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onNavigateToPlan: () -> Unit,
    onAddFood: (MealType) -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(nutriScreenBackgroundBrush()),
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                color = scheme.secondary,
                modifier = Modifier.align(Alignment.Center),
                strokeWidth = 3.dp,
            )
            return@Box
        }

        val now = remember { LocalTime.now() }
        val today = remember { LocalDate.now() }

        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                DashboardHeader(
                    displayName = state.displayName,
                    dateLabel = formatFullDate(today),
                    greeting = greetingForHour(now.hour),
                    onProfileClick = onNavigateToPlan,
                )
            }
            item { EnergyHeroCard(state = state, profile = state.profile) }
            item {
                QuickActionsRow(
                    suggestedMeal = MealType.suggestForHour(now.hour),
                    onLogFood = { onAddFood(MealType.suggestForHour(now.hour)) },
                    onLogWeight = onNavigateToWeight,
                )
            }
            item { MacroCard(totals = state.totals, profile = state.profile) }
            item {
                MealsCard(
                    state = state,
                    onOpenDiary = onNavigateToDiary,
                    onQuickAdd = onAddFood,
                )
            }
            item { WeightPreviewCard(state = state, onOpenWeight = onNavigateToWeight) }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun DashboardHeader(
    displayName: String,
    dateLabel: String,
    greeting: String,
    onProfileClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = dateLabel, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$greeting, $displayName",
                style = MaterialTheme.typography.headlineMedium,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            onClick = onProfileClick,
            shape = CircleShape,
            color = scheme.surface,
            border = BorderStroke(1.dp, extended.border),
            shadowElevation = if (extended.isDark) 0.dp else 2.dp,
            modifier = Modifier.size(46.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = displayName.trim().firstOrNull()?.uppercase() ?: "N",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = extended.accentText,
                )
            }
        }
    }
}

@Composable
private fun EnergyHeroCard(state: DashboardUiState, profile: UserProfileEntity) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val statusText: String
    val statusColor: Color
    when {
        state.isOverTarget -> {
            statusText = "Over target"
            statusColor = extended.warning
        }
        state.calorieProgress >= 0.85f -> {
            statusText = "Almost there"
            statusColor = extended.positive
        }
        state.calorieProgress > 0f -> {
            statusText = "On track"
            statusColor = extended.positive
        }
        else -> {
            statusText = "Fresh start"
            statusColor = extended.positive
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        contentColor = extended.heroOn,
        border = BorderStroke(1.dp, extended.gradientEnd.copy(alpha = 0.35f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .background(nutriHeroGradientBrush())
                .padding(20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Today's energy",
                        style = MaterialTheme.typography.titleSmall,
                        color = extended.heroOnVariant,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(text = statusText, color = statusColor)
                }
                Spacer(modifier = Modifier.height(18.dp))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 300.dp
                    val ringSize = if (compact) 100.dp else 118.dp
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EnergyRing(
                            progress = state.calorieProgress,
                            consumedKcal = state.totals.calories.roundToInt(),
                            isOver = state.isOverTarget,
                            compact = compact,
                            modifier = Modifier.size(ringSize),
                        )
                        Spacer(modifier = Modifier.width(if (compact) 12.dp else 18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isOverTarget) "Over target" else "Remaining",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.heroOnVariant,
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = formatKcal(abs(state.remainingCalories)),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = if (compact) 30.sp else 34.sp,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (state.isOverTarget) extended.warning else extended.heroOn,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "kcal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.heroOnVariant,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "of ${formatKcal(profile.calorieTarget)} kcal target",
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.heroOnVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${state.caloriePercent}% of daily goal",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (state.isOverTarget) extended.warning else extended.positive,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnergyRing(
    progress: Float,
    consumedKcal: Int,
    isOver: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val extended = NutriTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "calorieRing",
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val strokeWidth = size.minDimension * 0.085f
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = extended.heroOn.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0.005f) {
                val brush = if (isOver) {
                    SolidColor(extended.warning)
                } else {
                    Brush.sweepGradient(listOf(extended.heroRingStart, extended.heroRingEnd, extended.heroRingStart))
                }
                drawArc(
                    brush = brush,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatKcal(consumedKcal),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                    fontSize = if (compact) 21.sp else 24.sp,
                ),
                color = extended.heroOn,
                maxLines = 1,
            )
            Text(text = "kcal eaten", style = MaterialTheme.typography.labelSmall, color = extended.heroOnVariant)
        }
    }
}

@Composable
private fun QuickActionsRow(
    suggestedMeal: MealType,
    onLogFood: () -> Unit,
    onLogWeight: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onLogFood,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Log ${suggestedMeal.title.lowercase()}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onLogWeight,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, extended.strongBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = scheme.surface,
                contentColor = scheme.onSurface,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MonitorWeight,
                contentDescription = null,
                tint = extended.accentText,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Log weight",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MacroCard(totals: MacroTotals, profile: UserProfileEntity) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Macros",
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Daily targets",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        MacroRow(label = "Protein", consumed = totals.protein, target = profile.proteinTarget, color = extended.protein)
        Spacer(modifier = Modifier.height(16.dp))
        MacroRow(label = "Carbs", consumed = totals.carbs, target = profile.carbsTarget, color = extended.carbs)
        Spacer(modifier = Modifier.height(16.dp))
        MacroRow(label = "Fat", consumed = totals.fat, target = profile.fatTarget, color = extended.fat)
    }
}

@Composable
private fun MacroRow(label: String, consumed: Double, target: Double, color: Color) {
    val scheme = MaterialTheme.colorScheme
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = scheme.onSurface, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum")) {
                        append(formatGramsRounded(consumed))
                    }
                    withStyle(SpanStyle(color = scheme.onSurfaceVariant)) {
                        append(" / ${formatGramsRounded(target)} g")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        MacroProgressBar(
            progress = NutritionCalculator.progress(consumed, target),
            color = color,
        )
    }
}

private fun formatGramsRounded(value: Double): String = value.roundToInt().toString()

@Composable
private fun MealsCard(
    state: DashboardUiState,
    onOpenDiary: () -> Unit,
    onQuickAdd: (MealType) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Meals today",
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            val totalItems = state.mealCounts.values.sum()
            Text(
                text = if (totalItems == 0) "None logged" else "$totalItems logged",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        MealType.entries.forEachIndexed { index, meal ->
            if (index > 0) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extended.border)
            }
            val mealTotals = state.mealTotals[meal] ?: MacroTotals.ZERO
            val count = state.mealCounts[meal] ?: 0
            val accent = mealColor(meal)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "Open ${meal.title} in diary", onClick = onOpenDiary)
                    .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = if (extended.isDark) 0.16f else 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = meal.title.take(1),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                    )
                    Text(
                        text = if (count == 0) "Nothing logged" else if (count == 1) "1 item" else "$count items",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = formatKcal(mealTotals.calories),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (count == 0) scheme.onSurfaceVariant.copy(alpha = 0.65f) else scheme.onSurface,
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = { onQuickAdd(meal) },
                    modifier = Modifier.size(42.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = "Add food to ${meal.title}",
                        tint = extended.accentText,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightPreviewCard(state: DashboardUiState, onOpenWeight: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenWeight,
        onClickLabel = "Open weight tracking",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Weight", style = MaterialTheme.typography.titleSmall, color = scheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                val latest = state.latestWeight
                if (latest == null) {
                    Text(
                        text = "No weigh-ins yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap to log your first weight",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatWeight(latest.weightKg),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = scheme.onSurface,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "kg",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    val previous = state.previousWeightKg
                    val changeLabel: String
                    val changeColor: Color
                    if (previous == null) {
                        changeLabel = "First weigh-in · ${formatMediumDate(LocalDate.ofEpochDay(latest.dateEpochDay))}"
                        changeColor = scheme.onSurfaceVariant
                    } else {
                        val delta = latest.weightKg - previous
                        changeLabel = "${formatSignedWeight(delta)} kg vs previous entry"
                        changeColor = if (delta <= 0.0) extended.positive else extended.warning
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = changeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = changeColor,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (state.weightHistory.size >= 2) {
                WeightSparkline(
                    weights = state.weightHistory.takeLast(10).map { it.weightKg },
                    modifier = Modifier.width(104.dp).height(56.dp),
                )
            } else {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(extended.accentContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonitorWeight,
                        contentDescription = null,
                        tint = extended.accentText,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightSparkline(weights: List<Double>, modifier: Modifier = Modifier) {
    val extended = NutriTheme.colors
    val lineColor = extended.chartLine
    val dotColor = extended.accent
    Canvas(modifier = modifier) {
        if (weights.size < 2) return@Canvas
        val minWeight = weights.min()
        val maxWeight = weights.max()
        val range = (maxWeight - minWeight).takeIf { it > 0.01 } ?: 1.0
        val verticalPadding = size.height * 0.18f
        val usableHeight = size.height - verticalPadding * 2f
        val points = weights.mapIndexed { index, weight ->
            val x = size.width * index / (weights.size - 1)
            val y = verticalPadding + (1f - ((weight - minWeight) / range).toFloat()) * usableHeight
            Offset(x, y)
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.24f), Color.Transparent)),
        )
        drawPath(
            path = line,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(color = dotColor, radius = 3.5.dp.toPx(), center = points.last())
    }
}
