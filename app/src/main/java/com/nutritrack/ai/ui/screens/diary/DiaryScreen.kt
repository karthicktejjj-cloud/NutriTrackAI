package com.nutritrack.ai.ui.screens.diary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.local.FoodLogEntity
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.NutrientValues
import com.nutritrack.ai.domain.NutritionCalculator
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.MacroProgressBar
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.mealColor
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.formatFullDate
import com.nutritrack.ai.ui.util.formatGrams
import com.nutritrack.ai.ui.util.formatKcal
import com.nutritrack.ai.ui.util.formatSmallGrams
import com.nutritrack.ai.ui.util.relativeDayLabel
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun DiaryScreen(
    onAddFood: (MealType, LocalDate) -> Unit,
    onEditEntry: (FoodLogEntity) -> Unit,
    viewModel: DiaryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scheme = MaterialTheme.colorScheme

    val deleted = state.lastDeleted
    LaunchedEffect(deleted?.id) {
        if (deleted != null) {
            val result = snackbarHostState.showSnackbar(
                message = "${deleted.foodNameSnapshot} removed",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.clearDeleted()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(nutriScreenBackgroundBrush()),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).statusBarsPadding(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "header") {
                    DiaryHeader(
                        state = state,
                        onPreviousDay = viewModel::previousDay,
                        onNextDay = viewModel::nextDay,
                        onGoToToday = viewModel::goToToday,
                    )
                }
                item(key = "summary") {
                    DiarySummaryCard(state = state)
                }
                if (!state.loaded) {
                    item(key = "loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = scheme.secondary,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp,
                            )
                        }
                    }
                } else {
                    items(items = MealType.entries.toList(), key = { it.name }) { meal ->
                        MealSectionCard(
                            meal = meal,
                            entries = state.mealEntries[meal].orEmpty(),
                            onAdd = { onAddFood(meal, state.selectedDate) },
                            onEdit = onEditEntry,
                            onDelete = viewModel::deleteEntry,
                        )
                    }
                }
            }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun DiaryHeader(
    state: DiaryUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onGoToToday: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Column {
        Text(text = "Diary", style = MaterialTheme.typography.headlineMedium, color = scheme.onSurface)
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DateArrowButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous day",
                enabled = true,
                onClick = onPreviousDay,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !state.isToday, onClick = onGoToToday)
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = relativeDayLabel(state.selectedDate, state.today),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                )
                Text(
                    text = formatFullDate(state.selectedDate),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
                if (!state.isToday) {
                    Text(
                        text = "Tap to return to today",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.accentText,
                    )
                }
            }
            DateArrowButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Next day",
                enabled = state.canGoForward,
                onClick = onNextDay,
            )
        }
    }
}

@Composable
private fun DateArrowButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = scheme.surface,
        contentColor = if (enabled) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (enabled) extended.strongBorder else extended.border),
        modifier = Modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun DiarySummaryCard(state: DiaryUiState) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val totals = state.totals
    val target = state.profile.calorieTarget
    val isOver = NutritionCalculator.isOverTarget(totals.calories, target.toDouble())
    val remaining = (target - totals.calories).toInt()
    val progressColor = if (isOver) extended.warning else extended.accent
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Consumed", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatKcal(totals.calories),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = scheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "/ ${formatKcal(target)} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isOver) "Over target" else "Remaining",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatKcal(abs(remaining))} kcal",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (isOver) extended.warning else extended.positive,
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        MacroProgressBar(
            progress = NutritionCalculator.progress(totals.calories, target.toDouble()),
            color = progressColor,
            height = 8.dp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroMiniStat("Protein", totals.protein, extended.protein, Modifier.weight(1f))
            MacroMiniStat("Carbs", totals.carbs, extended.carbs, Modifier.weight(1f))
            MacroMiniStat("Fat", totals.fat, extended.fat, Modifier.weight(1f))
        }
        if (totals.fibre != null || totals.sodiumMg != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                totals.fibre?.let { fibre ->
                    Text(
                        text = "Fibre ${formatSmallGrams(fibre)} g",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                totals.sugar?.let { sugar ->
                    Text(
                        text = "Sugar ${formatSmallGrams(sugar)} g",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
                totals.sodiumMg?.let { sodium ->
                    Text(
                        text = "Sodium ${sodium.toInt()} mg",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroMiniStat(label: String, grams: Double, color: Color, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${formatSmallGrams(grams)} g",
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            color = scheme.onSurface,
        )
    }
}

@Composable
private fun MealSectionCard(
    meal: MealType,
    entries: List<FoodLogEntity>,
    onAdd: () -> Unit,
    onEdit: (FoodLogEntity) -> Unit,
    onDelete: (FoodLogEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val accent = mealColor(meal)
    val mealTotals: NutrientValues = NutritionCalculator.totals(entries)
    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (extended.isDark) 0.16f else 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = meal.title.take(1),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = meal.title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
                Text(
                    text = when {
                        entries.isEmpty() -> "No foods logged"
                        entries.size == 1 -> "1 item · ${formatKcal(mealTotals.calories)} kcal"
                        else -> "${entries.size} items · ${formatKcal(mealTotals.calories)} kcal"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent.copy(alpha = if (extended.isDark) 0.16f else 0.12f),
                    contentColor = accent,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp),
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = "Add", style = MaterialTheme.typography.labelLarge)
            }
        }
        if (entries.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = extended.border)
            entries.forEach { entry ->
                DiaryEntryRow(
                    entry = entry,
                    onEdit = { onEdit(entry) },
                    onDelete = { onDelete(entry) },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun DiaryEntryRow(entry: FoodLogEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Edit ${entry.foodNameSnapshot}", onClick = onEdit)
            .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.foodNameSnapshot,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val sourceNote = when {
                entry.customFood -> " · ${FoodSource.shortLabel(FoodSource.CUSTOM)}"
                FoodSource.isExternal(entry.source) -> " · ${FoodSource.shortLabel(entry.source)}"
                else -> ""
            }
            Text(
                text = "${formatGrams(entry.weightGrams)} g$sourceNote",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "P ${formatSmallGrams(entry.protein)} g · C ${formatSmallGrams(entry.carbs)} g · F ${formatSmallGrams(entry.fat)} g",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant.copy(alpha = 0.85f),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatKcal(entry.calories),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = scheme.onSurface,
            )
            Text(text = "kcal", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove ${entry.foodNameSnapshot}",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
