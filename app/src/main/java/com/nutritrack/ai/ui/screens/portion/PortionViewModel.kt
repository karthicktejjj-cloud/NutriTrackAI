package com.nutritrack.ai.ui.screens.portion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.local.FoodLogEntity
import com.nutritrack.ai.domain.InputValidation
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.NutrientValues
import com.nutritrack.ai.domain.NutritionCalculator
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Quick gram presets offered under the weight field. */
val QUICK_GRAM_OPTIONS = listOf(50, 100, 150, 200, 250)

data class PortionUiState(
    val isLoading: Boolean = true,
    val notFound: Boolean = false,
    val isEdit: Boolean = false,
    val foodId: Long = 0L,
    val foodName: String = "",
    val foodCategory: String = "",
    val foodSource: String = "",
    val brand: String? = null,
    val isCustomFood: Boolean = false,
    val gramsInput: String = "100",
    val meal: MealType = MealType.SNACKS,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    /** Nutrition for the currently typed weight, or null when the weight is not valid. */
    val preview: NutrientValues? = null,
    /** Reference values per 100 g for the context line. */
    val per100g: NutrientValues? = null,
    val originalWeightGrams: Double? = null,
    val gramsError: String? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val saveError: String? = null,
    val origin: String = "tab",
) {
    val grams: Double? get() = InputValidation.parseWeightGrams(gramsInput)
    val canSave: Boolean get() = !isLoading && !notFound && grams != null && !isSaving && !saved
}

/**
 * Drives the weight/meal screen for both new logs and edits of existing logs.
 * All nutrition shown is recalculated live from the shared per-100 g engine.
 */
class PortionViewModel(
    private val repository: NutriRepository,
    private val foodId: Long,
    private val logId: Long,
    initialMeal: MealType,
    dateEpochDay: Long,
    origin: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PortionUiState(
            meal = initialMeal,
            dateEpochDay = dateEpochDay,
            origin = origin,
            isEdit = logId > 0L,
        ),
    )
    val uiState: StateFlow<PortionUiState> = _uiState.asStateFlow()

    private var loadedFood: FoodEntity? = null
    private var loadedLog: FoodLogEntity? = null

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            if (logId > 0L) {
                val log = repository.getLog(logId)
                if (log == null) {
                    _uiState.update { it.copy(isLoading = false, notFound = true) }
                    return@launch
                }
                loadedLog = log
                // Derive per-100 g context values from the stored snapshot (old weight > 0).
                val per100 = if (log.weightGrams > 0.0) {
                    NutritionCalculator.scaleFromLog(log, 100.0)
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEdit = true,
                        foodId = log.foodId ?: 0L,
                        foodName = log.foodNameSnapshot,
                        foodCategory = "",
                        foodSource = log.source,
                        isCustomFood = log.customFood,
                        gramsInput = formatGramsInput(log.weightGrams),
                        meal = MealType.fromKey(log.mealType),
                        originalWeightGrams = log.weightGrams,
                        preview = NutritionCalculator.scaleFromLog(log, log.weightGrams),
                        per100g = per100,
                    )
                }
            } else {
                val food = repository.getFood(foodId)
                if (food == null) {
                    _uiState.update { it.copy(isLoading = false, notFound = true) }
                    return@launch
                }
                loadedFood = food
                val initialGrams = _uiState.value.gramsInput
                val parsed = InputValidation.parseWeightGrams(initialGrams)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEdit = false,
                        foodId = food.id,
                        foodName = food.name,
                        foodCategory = food.category,
                        foodSource = food.source,
                        brand = food.brand,
                        isCustomFood = food.isCustom,
                        preview = parsed?.let { grams -> NutritionCalculator.fromFood(food, grams) },
                        per100g = NutritionCalculator.fromFood(food, 100.0),
                    )
                }
            }
        }
    }

    fun onGramsChange(raw: String) {
        val cleaned = InputValidation.sanitizeDecimal(raw, maxDecimals = 1).take(6)
        _uiState.update { state ->
            val parsed = InputValidation.parseWeightGrams(cleaned)
            val preview = when {
                parsed != null -> calculatePreview(parsed)
                else -> null
            }
            state.copy(
                gramsInput = cleaned,
                preview = preview,
                gramsError = if (cleaned.isBlank() || parsed != null) null else gramsErrorFor(cleaned),
                saveError = null,
            )
        }
    }

    fun onQuickWeight(grams: Int) {
        onGramsChange(grams.toString())
    }

    fun onMealSelected(meal: MealType) {
        _uiState.update { it.copy(meal = meal, saveError = null) }
    }

    private fun calculatePreview(grams: Double): NutrientValues? {
        loadedLog?.let { return NutritionCalculator.scaleFromLog(it, grams) }
        loadedFood?.let { return NutritionCalculator.fromFood(it, grams) }
        return null
    }

    /** Saves once; repeated taps while saving or after success are ignored. */
    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.saved || state.isLoading) return
        val grams = InputValidation.parseWeightGrams(state.gramsInput)
        if (grams == null) {
            _uiState.update { it.copy(gramsError = gramsErrorFor(state.gramsInput)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            try {
                if (state.isEdit) {
                    val log = loadedLog ?: throw IllegalStateException("Log entry is no longer loaded")
                    repository.updateLog(log, grams, state.meal)
                } else {
                    val food = loadedFood ?: throw IllegalStateException("Food is no longer loaded")
                    repository.logFood(
                        food = food,
                        weightGrams = grams,
                        meal = state.meal,
                        date = LocalDate.ofEpochDay(state.dateEpochDay),
                    )
                    if (food.id > 0L) repository.markRecentSearched(food.id)
                }
                _uiState.update { it.copy(isSaving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, saveError = "Couldn't save this entry. Please try again.")
                }
            }
        }
    }

    companion object {
        fun formatGramsInput(value: Double): String =
            if (value == value.toLong().toDouble()) value.toLong().toString()
            else String.format(Locale.US, "%.1f", value)

        fun gramsErrorFor(input: String): String {
            val parsed = input.trim().replace(',', '.').toDoubleOrNull()
            return when {
                input.isBlank() -> "Enter the weight in grams."
                parsed == null -> "Enter a valid weight in grams."
                parsed <= 0.0 -> "Weight must be greater than 0 g."
                parsed > InputValidation.MAX_PORTION_GRAMS -> "That's over 5,000 g. Check the weight."
                else -> "Enter a weight between 0.1 and 5,000 g."
            }
        }
    }
}
