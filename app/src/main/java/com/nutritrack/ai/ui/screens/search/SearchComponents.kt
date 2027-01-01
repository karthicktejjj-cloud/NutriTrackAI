@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.nutritrack.ai.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.domain.InputValidation
import com.nutritrack.ai.ui.components.CategoryTile
import com.nutritrack.ai.ui.components.foodSourceColor
import com.nutritrack.ai.ui.components.nutriFieldColors
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.util.formatKcal
import com.nutritrack.ai.ui.util.formatSmallGrams

/** Small veg / non-veg marker. Nothing is drawn when the food's status is unknown. */
@Composable
fun VegMark(isVegetarian: Boolean?, modifier: Modifier = Modifier) {
    if (isVegetarian == null) return
    val extended = NutriTheme.colors
    val tint = if (isVegetarian) extended.vegMark else extended.nonVegMark
    Box(
        modifier = modifier
            .size(12.dp)
            .border(1.5.dp, tint, RoundedCornerShape(2.5.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(tint))
    }
}

@Composable
fun SourceBadge(source: String, modifier: Modifier = Modifier) {
    val tint = foodSourceColor(source)
    val extended = NutriTheme.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = tint.copy(alpha = if (extended.isDark) 0.18f else 0.12f),
        contentColor = tint,
        tonalElevation = 0.dp,
    ) {
        Text(
            text = FoodSource.shortLabel(source),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}

private fun subtitleFor(food: FoodEntity): String = buildList {
    add(food.category)
    food.brand?.takeIf { it.isNotBlank() }?.let { add(it) }
    if (food.isCustom) add("your entry")
}.joinToString(" · ")

/** Full-width food row used in the result list. */
@Composable
fun FoodRow(
    food: FoodEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClickLabel = "Choose ${food.name}", onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryTile(category = food.category, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegMark(isVegetarian = food.isVegetarian)
                    if (food.isVegetarian != null) Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = subtitleFor(food),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatKcal(food.caloriesPer100g)} kcal / 100 g",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = scheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SourceBadge(source = food.source)
                }
            }
        }
    }
}

/** Compact card for the Recently used / Frequently used horizontal shelves. */
@Composable
fun FoodShelfCard(
    food: FoodEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = modifier
            .width(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClickLabel = "Choose ${food.name}", onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryTile(category = food.category, size = 38.dp)
                Spacer(modifier = Modifier.weight(1f))
                VegMark(isVegetarian = food.isVegetarian)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = food.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${formatKcal(food.caloriesPer100g)} kcal / 100 g",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(6.dp))
            SourceBadge(source = food.source)
        }
    }
}

/**
 * "Create Custom Food" dialog. All values are per 100 g; fibre is optional.
 * Values are saved marked as user-entered and are never presented as database values.
 */
@Composable
fun CustomFoodDialog(
    state: CustomFoodUiState,
    onDismiss: () -> Unit,
    onClearError: () -> Unit,
    onSubmit: (name: String, calories: String, protein: String, carbs: String, fat: String, fibre: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var calories by rememberSaveable { mutableStateOf("") }
    var protein by rememberSaveable { mutableStateOf("") }
    var carbs by rememberSaveable { mutableStateOf("") }
    var fat by rememberSaveable { mutableStateOf("") }
    var fibre by rememberSaveable { mutableStateOf("") }
    var triedSubmit by rememberSaveable { mutableStateOf(false) }

    val scheme = MaterialTheme.colorScheme

    val nameError = if (triedSubmit && !InputValidation.isValidName(name, 60)) "Enter a name (up to 60 characters)." else null
    val caloriesError = if (calories.isNotBlank() && InputValidation.parseFoodCalories(calories) == null) {
        "Use a number from 0 to 900."
    } else null
    val macroError = { value: String ->
        if (value.isNotBlank() && InputValidation.parseFoodMacro(value) == null) "Use a number from 0 to 100." else null
    }

    AlertDialog(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        containerColor = scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text(
                    text = "Create Custom Food",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter values from the package label. Saved per 100 g and marked as user-entered.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CustomField(
                    value = name,
                    onChange = { name = it.take(60); onClearError() },
                    label = "Food name",
                    placeholder = "e.g. Amma's tomato chutney",
                    error = nameError,
                )
                CustomField(
                    value = calories,
                    onChange = { calories = InputValidation.sanitizeDecimal(it, 1); onClearError() },
                    label = "Calories per 100 g",
                    suffix = "kcal",
                    numeric = true,
                    error = caloriesError,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomField(
                        value = protein,
                        onChange = { protein = InputValidation.sanitizeDecimal(it, 1); onClearError() },
                        label = "Protein / 100 g",
                        suffix = "g",
                        numeric = true,
                        error = if (triedSubmit) macroError(protein) else null,
                        modifier = Modifier.weight(1f),
                    )
                    CustomField(
                        value = carbs,
                        onChange = { carbs = InputValidation.sanitizeDecimal(it, 1); onClearError() },
                        label = "Carbs / 100 g",
                        suffix = "g",
                        numeric = true,
                        error = if (triedSubmit) macroError(carbs) else null,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomField(
                        value = fat,
                        onChange = { fat = InputValidation.sanitizeDecimal(it, 1); onClearError() },
                        label = "Fat / 100 g",
                        suffix = "g",
                        numeric = true,
                        error = if (triedSubmit) macroError(fat) else null,
                        modifier = Modifier.weight(1f),
                    )
                    CustomField(
                        value = fibre,
                        onChange = { fibre = InputValidation.sanitizeDecimal(it, 1); onClearError() },
                        label = "Fibre (optional)",
                        suffix = "g",
                        numeric = true,
                        error = if (triedSubmit) macroError(fibre) else null,
                        modifier = Modifier.weight(1f),
                    )
                }
                state.error?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.error,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Text(
                    text = "Fibre, sugar and sodium that you don't enter are shown as unavailable for this food.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    triedSubmit = true
                    onSubmit(name, calories, protein, carbs, fat, fibre)
                },
                enabled = !state.isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                ),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = scheme.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving…", fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Save food", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) {
                Text(text = "Cancel", color = scheme.onSurfaceVariant)
            }
        },
    )
}

@Composable
private fun CustomField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    numeric: Boolean = false,
    error: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        suffix = suffix?.let { { Text(it) } },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it, style = MaterialTheme.typography.labelSmall) } },
        keyboardOptions = if (numeric) {
            KeyboardOptions(keyboardType = KeyboardType.Decimal)
        } else {
            KeyboardOptions.Default
        },
        shape = RoundedCornerShape(14.dp),
        colors = nutriFieldColors(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
    )
}

/** Small hint strip shown above search results to explain how values are calculated. */
@Composable
fun SearchResultHint(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(scheme.surfaceContainerHigh)
            .border(1.dp, extended.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Tap a food to enter how many grams you had. Values are per 100 g.",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

/** Context line under a result list: macros per 100 g for the food, used in tests-friendly formatting. */
fun per100Summary(food: FoodEntity): String =
    "P ${formatSmallGrams(food.proteinPer100g)} · C ${formatSmallGrams(food.carbsPer100g)} · F ${formatSmallGrams(food.fatPer100g)} g"
