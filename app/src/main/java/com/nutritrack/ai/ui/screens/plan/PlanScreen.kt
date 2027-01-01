@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.nutritrack.ai.ui.screens.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.local.UserProfileEntity
import com.nutritrack.ai.domain.InputValidation
import com.nutritrack.ai.domain.NutritionCalculator
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.ChoiceChip
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.nutriFieldColors
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.ThemeMode
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.formatKcal
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

private val CALORIE_PRESETS = listOf(1600, 1800, 2000, 2200, 2500)

@Composable
fun PlanScreen(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    viewModel: PlanViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var name by rememberSaveable { mutableStateOf("") }
    var caloriesInput by rememberSaveable { mutableStateOf("") }
    var proteinInput by rememberSaveable { mutableStateOf("") }
    var carbsInput by rememberSaveable { mutableStateOf("") }
    var fatInput by rememberSaveable { mutableStateOf("") }
    var initialized by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    // Fill the form once from the stored profile; later saves already match the fields.
    LaunchedEffect(profile) {
        val current = profile
        if (current != null && !initialized) {
            name = current.displayName
            caloriesInput = current.calorieTarget.toString()
            proteinInput = macroToInput(current.proteinTarget)
            carbsInput = macroToInput(current.carbsTarget)
            fatInput = macroToInput(current.fatTarget)
            initialized = true
        }
    }

    val nameError = if (!InputValidation.isValidName(name, 24)) "Enter a name (up to 24 characters)" else null
    val caloriesError = if (InputValidation.parseCalorieTarget(caloriesInput) == null) "Enter 800–8,000 kcal" else null
    val proteinError = if (InputValidation.parseMacroTarget(proteinInput) == null) "0–1,000 g" else null
    val carbsError = if (InputValidation.parseMacroTarget(carbsInput) == null) "0–1,000 g" else null
    val fatError = if (InputValidation.parseMacroTarget(fatInput) == null) "0–1,000 g" else null

    val parsedCalories = InputValidation.parseCalorieTarget(caloriesInput)
    val parsedProtein = InputValidation.parseMacroTarget(proteinInput)
    val parsedCarbs = InputValidation.parseMacroTarget(carbsInput)
    val parsedFat = InputValidation.parseMacroTarget(fatInput)

    val saved = profile
    val isDirty = saved != null && (
        name.trim() != saved.displayName ||
            parsedCalories != saved.calorieTarget ||
            parsedProtein != saved.proteinTarget ||
            parsedCarbs != saved.carbsTarget ||
            parsedFat != saved.fatTarget
        )

    fun savePlan() {
        submitted = true
        val kcal = parsedCalories ?: return
        val protein = parsedProtein ?: return
        val carbs = parsedCarbs ?: return
        val fat = parsedFat ?: return
        if (nameError != null) return
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.save(
            UserProfileEntity(
                displayName = name.trim(),
                calorieTarget = kcal,
                proteinTarget = protein,
                carbsTarget = carbs,
                fatTarget = fat,
            ),
        )
        submitted = false
    }

    fun balanceMacros() {
        val kcal = parsedCalories
        if (kcal == null) {
            submitted = true
            scope.launch { snackbarHostState.showSnackbar("Enter a valid calorie target first") }
            return
        }
        val (protein, carbs, fat) = NutritionCalculator.balancedMacros(kcal)
        proteinInput = macroToInput(protein)
        carbsInput = macroToInput(carbs)
        fatInput = macroToInput(fat)
        submitted = false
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
                    Column {
                        Text(text = "Daily plan", style = MaterialTheme.typography.headlineMedium, color = scheme.onSurface)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Set the targets NutriTrack measures each day against.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }

                if (!initialized) {
                    item(key = "loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = scheme.secondary, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                        }
                    }
                } else {
                    item(key = "name") {
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { if (it.length <= 24) name = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Display name") },
                                placeholder = { Text("Friend") },
                                singleLine = true,
                                isError = submitted && nameError != null,
                                supportingText = {
                                    Text(text = if (submitted && nameError != null) nameError else "Used for your dashboard greeting.")
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = nutriFieldColors(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            )
                        }
                    }

                    item(key = "calories") {
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Calorie target", style = MaterialTheme.typography.titleLarge, color = scheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "The daily energy budget every meal adds up against.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = caloriesInput,
                                onValueChange = { raw ->
                                    caloriesInput = InputValidation.sanitizeInteger(raw, maxDigits = 4)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Daily calories") },
                                suffix = { Text("kcal") },
                                singleLine = true,
                                isError = submitted && caloriesError != null,
                                supportingText = {
                                    Text(
                                        text = if (submitted && caloriesError != null) {
                                            caloriesError
                                        } else {
                                            "Most adults aim for 1,600–2,400 kcal. Adjust to your needs."
                                        },
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = nutriFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CALORIE_PRESETS.forEach { preset ->
                                    ChoiceChip(
                                        label = preset.toString(),
                                        selected = parsedCalories == preset,
                                        onClick = { caloriesInput = preset.toString() },
                                    )
                                }
                            }
                        }
                    }

                    item(key = "macros") {
                        AppCard(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Macro targets", style = MaterialTheme.typography.titleLarge, color = scheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Protein and carbs supply 4 kcal per gram, fat supplies 9.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MacroTargetField(
                                    label = "Protein",
                                    value = proteinInput,
                                    onValueChange = { proteinInput = InputValidation.sanitizeDecimal(it, maxDecimals = 1) },
                                    error = if (submitted) proteinError else null,
                                    color = extended.protein,
                                    modifier = Modifier.weight(1f),
                                )
                                MacroTargetField(
                                    label = "Carbs",
                                    value = carbsInput,
                                    onValueChange = { carbsInput = InputValidation.sanitizeDecimal(it, maxDecimals = 1) },
                                    error = if (submitted) carbsError else null,
                                    color = extended.carbs,
                                    modifier = Modifier.weight(1f),
                                )
                                MacroTargetField(
                                    label = "Fat",
                                    value = fatInput,
                                    onValueChange = { fatInput = InputValidation.sanitizeDecimal(it, maxDecimals = 1) },
                                    error = if (submitted) fatError else null,
                                    color = extended.fat,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            val proteinKcal = (parsedProtein ?: 0.0) * 4.0
                            val carbsKcal = (parsedCarbs ?: 0.0) * 4.0
                            val fatKcal = (parsedFat ?: 0.0) * 9.0
                            MacroSplitBar(
                                proteinKcal = proteinKcal,
                                carbsKcal = carbsKcal,
                                fatKcal = fatKcal,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val macroKcal = proteinKcal + carbsKcal + fatKcal
                            val previewText = if (parsedProtein != null && parsedCarbs != null && parsedFat != null) {
                                val target = parsedCalories
                                if (target != null) {
                                    val percent = (macroKcal / target * 100.0).toInt()
                                    val diff = macroKcal - target
                                    val gapNote = if (abs(diff) > 50) {
                                        " That is ${formatKcal(abs(diff))} kcal ${if (diff > 0) "above" else "below"} your calorie target."
                                    } else {
                                        " Matches your calorie target."
                                    }
                                    "Macros supply ${formatKcal(macroKcal)} kcal — $percent% of your target.$gapNote"
                                } else {
                                    "Macros supply ${formatKcal(macroKcal)} kcal in total."
                                }
                            } else {
                                "Enter protein, carbs and fat to see how they add up."
                            }
                            Text(text = previewText, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { balanceMacros() },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, extended.strongBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = extended.accentText),
                            ) {
                                Icon(imageVector = Icons.Rounded.Balance, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Balance 30 / 40 / 30",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Fills protein, carbs and fat from your calorie target: 30% protein, 40% carbs, 30% fat.",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }

                    item(key = "save") {
                        Column {
                            Button(
                                onClick = { savePlan() },
                                enabled = isDirty,
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary,
                                    disabledContainerColor = scheme.surfaceContainerHighest,
                                    disabledContentColor = scheme.onSurfaceVariant.copy(alpha = 0.65f),
                                ),
                            ) {
                                Text(
                                    text = if (isDirty) "Save plan" else "Plan is up to date",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isDirty) {
                                    "Changes apply to your dashboard and diary totals right away."
                                } else {
                                    "Edit any field above to enable saving."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                item(key = "appearance") {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Choose how NutriTrack looks. System follows your device setting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppearanceChoice(
                                label = "System default",
                                icon = Icons.Rounded.BrightnessAuto,
                                selected = themeMode == ThemeMode.SYSTEM,
                                onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                            )
                            AppearanceChoice(
                                label = "Light",
                                icon = Icons.Rounded.LightMode,
                                selected = themeMode == ThemeMode.LIGHT,
                                onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                            )
                            AppearanceChoice(
                                label = "Dark",
                                icon = Icons.Rounded.DarkMode,
                                selected = themeMode == ThemeMode.DARK,
                                onClick = { onThemeModeChange(ThemeMode.DARK) },
                            )
                        }
                    }
                }

                item(key = "about") {
                    AppCard(modifier = Modifier.fillMaxWidth(), color = scheme.surfaceContainerHigh) {
                        Text(
                            text = "About NutriTrack AI",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Everything you log stays on this device in a local database. Nutrition values for built-in foods are estimates for typical servings; custom foods use the values you enter. The scanner uses an on-device model to suggest possible dish matches with confidence scores; you always confirm the food and enter the weight yourself. NutriTrack AI is not a medical device — speak with a qualified professional before changing your diet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun AppearanceChoice(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = CircleShape,
        color = if (selected) scheme.primary else scheme.surfaceContainerHigh,
        contentColor = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, scheme.outlineVariant),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            )
        }
    }
}

@Composable
private fun MacroTargetField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    color: Color,
    modifier: Modifier = Modifier,
    focusManager: FocusManager = LocalFocusManager.current,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = label)
            }
        },
        suffix = { Text("g") },
        singleLine = true,
        isError = error != null,
        supportingText = {
            if (error != null) Text(text = error)
        },
        shape = RoundedCornerShape(16.dp),
        colors = nutriFieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) }),
    )
}

@Composable
private fun MacroSplitBar(
    proteinKcal: Double,
    carbsKcal: Double,
    fatKcal: Double,
    modifier: Modifier = Modifier,
) {
    val extended = NutriTheme.colors
    val total = proteinKcal + carbsKcal + fatKcal
    val shape = RoundedCornerShape(6.dp)
    if (total <= 0.0) {
        Box(modifier = modifier.height(10.dp).clip(shape).background(extended.progressTrack))
        return
    }
    Row(
        modifier = modifier.height(10.dp).clip(shape),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (proteinKcal > 0.0) {
            Box(modifier = Modifier.weight(proteinKcal.toFloat()).fillMaxHeight().background(extended.protein))
        }
        if (carbsKcal > 0.0) {
            Box(modifier = Modifier.weight(carbsKcal.toFloat()).fillMaxHeight().background(extended.carbs))
        }
        if (fatKcal > 0.0) {
            Box(modifier = Modifier.weight(fatKcal.toFloat()).fillMaxHeight().background(extended.fat))
        }
    }
}

private fun macroToInput(value: Double): String =
    if (abs(value - value.toInt()) < 0.05) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
