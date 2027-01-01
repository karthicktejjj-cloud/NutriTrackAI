package com.nutritrack.ai.ui.screens.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.WeightLogEntity
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeightUiState(
    val isLoading: Boolean = true,
    /** Newest entry first. */
    val entries: List<WeightLogEntity> = emptyList(),
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
) {
    val todayEntry: WeightLogEntity? get() = entries.firstOrNull { it.dateEpochDay == todayEpochDay }
    val latestEntry: WeightLogEntity? get() = entries.firstOrNull()
    val previousEntry: WeightLogEntity? get() = entries.drop(1).firstOrNull()
    /** Oldest to newest, limited to the most recent entries for the chart. */
    val chartEntries: List<WeightLogEntity> get() = entries.take(14).reversed()
}

class WeightViewModel(private val repository: NutriRepository) : ViewModel() {

    private val _events = Channel<String>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<WeightUiState> = repository.weights
        .map { weights ->
            WeightUiState(
                isLoading = false,
                entries = weights.sortedByDescending { it.dateEpochDay },
                todayEpochDay = LocalDate.now().toEpochDay(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeightUiState(),
        )

    fun saveTodayWeight(weightKg: Double) {
        viewModelScope.launch {
            try {
                repository.logWeight(LocalDate.now(), weightKg)
                _events.send("Today's weight saved")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send("Couldn't save your weight. Please try again.")
            }
        }
    }

    fun deleteEntry(entry: WeightLogEntity) {
        viewModelScope.launch {
            try {
                repository.deleteWeight(entry)
                _events.send("Weigh-in removed")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send("Couldn't remove that entry. Please try again.")
            }
        }
    }
}
