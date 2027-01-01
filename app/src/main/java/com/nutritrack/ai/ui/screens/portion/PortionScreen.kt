@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.nutritrack.ai.ui.screens.portion

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.CategoryTile
import com.nutritrack.ai.ui.components.ChoiceChip
import com.nutritrack.ai.ui.components.EmptyState
import com.nutritrack.ai.ui.components.StatusPill
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.nutriFieldColors
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.formatGrams
import com.nutritrack.ai.ui.util.formatKcal
import com.nutritrack.ai.ui.util.formatSmallGrams
import com.nutritrack.ai.ui.util.relativeDayLabel
import java.time.LocalDate

/**
 * Weight + meal screen. Used both for adding a new portion (foodId) and for editing an existing
 * diary entry (logId). Nutrition is recalculated live before anything is saved.
 */
@Composable
fun PortionScreen(
    foodId: Long,
    logId: Long,
    meal: MealType,
    date: LocalDate,
    origin: String,
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: PortionViewModel = viewModel(
        key = "portion-$foodId-$logId",
        factory = AppViewModelProvider.portionFactory(foodId, logId, meal, date.toEpochDay(), origin),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(state.saved) {
        if (state.saved) {
            val message = if (state.isEdit) {
                "Entry updated"
            } else {
                "Added ${state.foodName} (${formatGrams(state.grams ?: 0.0)} g) to ${state.meal.title}"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onDone()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(nutriScreenBackgroundBrush())) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = scheme.secondary, strokeWidth = 3.dp)
                }
            }

            state.notFound -> {
                Column(
                    modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    verticalArrangement = Arrangement.Center,
                ) {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "Entry not found",
                        message = "This food or diary entry is no longer available.",
                        action = {
                            Button(
                                onClick = onBack,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary,
                                ),
                            ) { Text("Go back", fontWeight = FontWeight.SemiBold) }
                        },
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    PortionHeader(state = state, onBack = onBack)
                    SelectedFoodCard(state = state)
                    WeightCard(state = state, viewModel = viewModel)
                    NutritionPreviewCard(state = state)
                    MealCard(state = state, onMealSelected = viewModel::onMealSelected)

                    state.saveError?.let { error ->
                        Text(text = error, style = MaterialTheme.typography.bodyMedium, color = scheme.error)
                    }

                    Button(
                        onClick = viewModel::save,
                        enabled = state.canSave,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary,
                            disabledContainerColor = scheme.surfaceContainerHighest,
                            disabledContentColor = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                        ),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = scheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Saving…",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.isEdit) "Save Changes" else "Add to Meal",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                    Text(
                        text = "Nothing is saved until you tap ${if (state.isEdit) "Save Changes" else "Add to Meal"}. " +
                            "You can edit the weight, move it to another meal, or delete it from the Diary later.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
            }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun PortionHeader(state: PortionUiState, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = scheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (state.isEdit) "Edit entry" else "Add food",
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
            )
            Text(
                text = "${relativeDayLabel(LocalDate.ofEpochDay(state.dateEpochDay), LocalDate.now())} · ${state.meal.title}",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SelectedFoodCard(state: PortionUiState) {
    val scheme = MaterialTheme.colorScheme
    AppCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryTile(
                category = state.foodCategory.ifBlank { FoodCategories.CUSTOM },
                size = 48.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.foodName,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val subtitle = when {
                    state.isEdit && state.originalWeightGrams != null ->
                        "Saved entry · ${formatGrams(state.originalWeightGrams)} g"
                    !state.brand.isNullOrBlank() -> "${state.foodCategory.ifBlank { "Packaged" }} · ${state.brand}"
                    state.foodCategory.isNotBlank() -> state.foodCategory
                    else -> if (state.isCustomFood) "Custom food" else "Food"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(
                text = FoodSource.shortLabel(state.foodSource),
                color = sourceColor(state.foodSource),
            )
        }
        state.per100g?.let { per100 ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Per 100 g: ${formatKcal(per100.calories)} kcal · P ${formatSmallGrams(per100.protein)} g · " +
                    "C ${formatSmallGrams(per100.carbs)} g · F ${formatSmallGrams(per100.fat)} g",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurfaceVariant,
            )
        }
        if (state.isEdit) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Changes are recalculated from this entry's saved nutrition snapshot.",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        } else if (state.isCustomFood) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "User-entered values. Check the pack label when you have it.",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeightCard(state: PortionUiState, viewModel: PortionViewModel) {
    val scheme = MaterialTheme.colorScheme
    AppCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = "How much did you have?",
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = state.gramsInput,
            onValueChange = viewModel::onGramsChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Weight") },
            suffix = { Text("g") },
            placeholder = { Text("e.g. 150") },
            singleLine = true,
            isError = state.gramsError != null,
            supportingText = {
                Text(state.gramsError ?: "Type any weight in grams, or pick a quick amount below.")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            shape = RoundedCornerShape(16.dp),
            colors = nutriFieldColors(),
            textStyle = MaterialTheme.typography.titleLarge.copy(
                color = scheme.onSurface,
                fontFeatureSettings = "tnum",
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QUICK_GRAM_OPTIONS.forEach { option ->
                val selected = state.gramsInput.toDoubleOrNull() == option.toDouble()
                ChoiceChip(
                    label = "$option g",
                    selected = selected,
                    onClick = { viewModel.onQuickWeight(option) },
                )
            }
        }
    }
}

@Composable
private fun NutritionPreviewCard(state: PortionUiState) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val preview = state.preview
    AppCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "NUTRITION",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    if (preview != null) {
                        Text(
                            text = formatKcal(preview.calories),
                            style = MaterialTheme.typography.headlineMedium,
                            color = scheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    } else {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = scheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            if (preview != null) {
                StatusPill(text = "for ${formatGrams(state.grams ?: 0.0)} g", color = extended.accentText)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (preview == null) {
            Text(
                text = "Enter a weight in grams to see the calories and macros for your portion.",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroCell("Protein", preview.protein, extended.protein, Modifier.weight(1f))
                MacroCell("Carbs", preview.carbs, extended.carbs, Modifier.weight(1f))
                MacroCell("Fat", preview.fat, extended.fat, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = extended.border)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailCell("Fibre", preview.fibre, "g", Modifier.weight(1f))
                DetailCell("Sugar", preview.sugar, "g", Modifier.weight(1f))
                DetailCell("Sodium", preview.sodiumMg, "mg", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Calculated as (value per 100 g × weight in g) ÷ 100.",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MacroCell(label: String, value: Double, color: Color, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, maxLines = 1)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${formatSmallGrams(value)} g",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = scheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun DetailCell(label: String, value: Double?, unit: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (value == null) "Unavailable" else "${formatSmallGrams(value)} $unit",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (value == null) FontWeight.Normal else FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = if (value == null) scheme.onSurfaceVariant else scheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun MealCard(state: PortionUiState, onMealSelected: (MealType) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AppCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = if (state.isEdit) {
                "Which meal should this entry go to?"
            } else {
                "Which meal do you want to add this food to?"
            },
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onSurface,
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MealType.entries.forEach { meal ->
                ChoiceChip(
                    label = meal.title,
                    selected = meal == state.meal,
                    onClick = { onMealSelected(meal) },
                )
            }
        }
    }
}

@Composable
private fun sourceColor(source: String): Color {
    val extended = NutriTheme.colors
    return when (source) {
        FoodSource.BUILT_IN -> extended.sourceBuiltIn
        FoodSource.USDA -> extended.sourceUsda
        FoodSource.OPEN_FOOD_FACTS -> extended.sourceOpenFoodFacts
        FoodSource.CUSTOM -> extended.sourceCustom
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
