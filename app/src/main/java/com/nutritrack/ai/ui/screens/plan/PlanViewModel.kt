package com.nutritrack.ai.ui.screens.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.UserProfileEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanViewModel(private val repository: NutriRepository) : ViewModel() {

    private val _events = Channel<String>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Null until the stored profile has been read for the first time. */
    val profile: StateFlow<UserProfileEntity?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun save(profile: UserProfileEntity) {
        viewModelScope.launch {
            try {
                repository.saveProfile(profile)
                _events.send("Daily plan updated")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send("Couldn't save your plan. Please try again.")
            }
        }
    }
}
