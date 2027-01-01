package com.nutritrack.ai.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nutritrack.ai.NutriTrackApp
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ui.screens.dashboard.DashboardViewModel
import com.nutritrack.ai.ui.screens.diary.DiaryViewModel
import com.nutritrack.ai.ui.screens.plan.PlanViewModel
import com.nutritrack.ai.ui.screens.portion.PortionViewModel
import com.nutritrack.ai.ui.screens.scanner.ScannerViewModel
import com.nutritrack.ai.ui.screens.search.SearchViewModel
import com.nutritrack.ai.ui.screens.weight.WeightViewModel

/** Wires every ViewModel to the repository held by the Application container. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { DashboardViewModel(nutriApp().container.repository) }
        initializer { DiaryViewModel(nutriApp().container.repository) }
        initializer { WeightViewModel(nutriApp().container.repository) }
        initializer { PlanViewModel(nutriApp().container.repository) }
    }

    fun searchFactory(
        meal: MealType,
        dateEpochDay: Long,
        origin: String,
        initialQuery: String,
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = nutriApp().container
            SearchViewModel(
                repository = container.repository,
                externalSearch = container.externalSearch,
                initialMeal = meal,
                dateEpochDay = dateEpochDay,
                origin = origin,
                initialQuery = initialQuery,
            )
        }
    }

    fun portionFactory(
        foodId: Long,
        logId: Long,
        meal: MealType,
        dateEpochDay: Long,
        origin: String,
    ): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            PortionViewModel(
                repository = nutriApp().container.repository,
                foodId = foodId,
                logId = logId,
                initialMeal = meal,
                dateEpochDay = dateEpochDay,
                origin = origin,
            )
        }
    }

    fun scannerFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val app = nutriApp()
            ScannerViewModel(
                classifier = app.container.foodClassifier,
                appContext = app.applicationContext,
            )
        }
    }
}

private fun CreationExtras.nutriApp(): NutriTrackApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as NutriTrackApp
