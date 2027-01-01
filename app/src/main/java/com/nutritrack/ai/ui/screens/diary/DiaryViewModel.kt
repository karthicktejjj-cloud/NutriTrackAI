package com.nutritrack.ai.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.FoodLogEntity
import com.nutritrack.ai.data.local.UserProfileEntity
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.NutrientValues
import com.nutritrack.ai.domain.NutritionCalculator
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiaryUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val today: LocalDate = LocalDate.now(),
    val loaded: Boolean = false,
    val entries: List<FoodLogEntity> = emptyList(),
    val profile: UserProfileEntity = UserProfileEntity(),
    val totals: NutrientValues = NutrientValues.ZERO,
    val mealEntries: Map<MealType, List<FoodLogEntity>> = emptyMap(),
    val lastDeleted: FoodLogEntity? = null,
) {
    val canGoForward: Boolean get() = selectedDate.isBefore(today)
    val isToday: Boolean get() = selectedDate == today
}

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModel(private val repository: NutriRepository) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val selectedDate = MutableStateFlow(today)
    private val lastDeleted = MutableStateFlow<FoodLogEntity?>(null)

    // Emits the date together with its entries so stale entries are never shown under a new date.
    private val entriesWithDate = selectedDate.flatMapLatest { date ->
        repository.diaryFor(date).map { entries -> date to entries }
    }

    val uiState: StateFlow<DiaryUiState> = combine(
        entriesWithDate,
        selectedDate,
        repository.profile,
        lastDeleted,
    ) { (loadedDate, entries), date, profile, deleted ->
        val isLoaded = loadedDate == date
        val visible = if (isLoaded) entries else emptyList()
        DiaryUiState(
            selectedDate = date,
            today = today,
            loaded = isLoaded,
            entries = visible,
            profile = profile,
            totals = NutritionCalculator.totals(visible),
            mealEntries = MealType.entries.associateWith { meal -> visible.filter { it.mealType == meal.name } },
            lastDeleted = deleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiaryUiState(today = today),
    )

    fun previousDay() {
        // An undo banner belongs to the day it was created on.
        lastDeleted.value = null
        selectedDate.update { it.minusDays(1) }
    }

    fun nextDay() {
        lastDeleted.value = null
        selectedDate.update { if (it.isBefore(today)) it.plusDays(1) else it }
    }

    fun goToToday() {
        lastDeleted.value = null
        selectedDate.value = today
    }

    fun deleteEntry(entry: FoodLogEntity) {
        viewModelScope.launch {
            runCatching { repository.deleteLog(entry) }
                .onSuccess { lastDeleted.value = entry }
        }
    }

    fun undoDelete() {
        val entry = lastDeleted.value ?: return
        viewModelScope.launch {
            runCatching { repository.restoreLog(entry) }
            lastDeleted.value = null
        }
    }

    fun clearDeleted() {
        lastDeleted.value = null
    }
}
