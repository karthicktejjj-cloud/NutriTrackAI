package com.nutritrack.ai.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.UserProfileEntity
import com.nutritrack.ai.data.local.WeightLogEntity
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.MacroTotals
import com.nutritrack.ai.domain.NutritionCalculator
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val isLoading: Boolean = true,
    val displayName: String = "Friend",
    val profile: UserProfileEntity = UserProfileEntity(),
    val totals: MacroTotals = MacroTotals.ZERO,
    val mealTotals: Map<MealType, MacroTotals> = emptyMap(),
    val mealCounts: Map<MealType, Int> = emptyMap(),
    val remainingCalories: Int = 0,
    val isOverTarget: Boolean = false,
    val calorieProgress: Float = 0f,
    val caloriePercent: Int = 0,
    val latestWeight: WeightLogEntity? = null,
    val previousWeightKg: Double? = null,
    val weightHistory: List<WeightLogEntity> = emptyList(),
)

/** Dashboard always reflects today. It recomputes whenever diary, profile or weight data changes. */
class DashboardViewModel(repository: NutriRepository) : ViewModel() {

    private val today: LocalDate = LocalDate.now()

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.diaryFor(today),
        repository.profile,
        repository.weights,
    ) { entries, profile, weights ->
        val totals = NutritionCalculator.totals(entries).macroTotals()
        val target = profile.calorieTarget.toDouble()
        val sortedWeights = weights.sortedBy { it.dateEpochDay }
        DashboardUiState(
            isLoading = false,
            displayName = profile.displayName,
            profile = profile,
            totals = totals,
            mealTotals = MealType.entries.associateWith { meal ->
                NutritionCalculator.macroTotals(entries.filter { it.mealType == meal.name })
            },
            mealCounts = MealType.entries.associateWith { meal ->
                entries.count { it.mealType == meal.name }
            },
            remainingCalories = (target - totals.calories).roundToInt(),
            isOverTarget = NutritionCalculator.isOverTarget(totals.calories, target),
            calorieProgress = NutritionCalculator.progress(totals.calories, target),
            caloriePercent = NutritionCalculator.percent(totals.calories, target),
            latestWeight = sortedWeights.lastOrNull(),
            previousWeightKg = sortedWeights.dropLast(1).lastOrNull()?.weightKg,
            weightHistory = sortedWeights,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )
}
