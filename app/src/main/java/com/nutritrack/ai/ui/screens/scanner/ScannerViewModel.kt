package com.nutritrack.ai.ui.screens.scanner

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.ml.FoodClassifier
import com.nutritrack.ai.ml.FoodPrediction
import com.nutritrack.ai.ml.ImageLoader
import com.nutritrack.ai.domain.MealType
import java.time.LocalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ScannerUiState(
    val modelAvailable: Boolean = true,
    val modelName: String = FoodClassifier.MODEL_DISPLAY_NAME,
    /** Right-side-up photo being inspected, decoded locally on this device. */
    val preview: Bitmap? = null,
    val isAnalyzing: Boolean = false,
    val analyzedOnce: Boolean = false,
    val predictions: List<FoodPrediction> = emptyList(),
    val error: String? = null,
    val meal: MealType = MealType.suggestForHour(LocalTime.now().hour),
) {
    /** True when the model returned matches but none is a strong guess. */
    val lowConfidence: Boolean
        get() = predictions.isNotEmpty() && predictions.first().confidence < LOW_CONFIDENCE

    val topConfidence: Float? get() = predictions.firstOrNull()?.confidence

    companion object {
        /**
         * Advisory threshold only: below 35% the UI asks the user to double-check. It does not
         * change the probabilities reported by the model.
         */
        const val LOW_CONFIDENCE = 0.35f
    }
}

/**
 * Runs the bundled on-device classifier on camera captures or gallery picks. It never invents a
 * match or a confidence value, and it never guesses portion weight from the photo.
 */
class ScannerViewModel(
    private val classifier: FoodClassifier,
    private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState(modelAvailable = classifier.isAvailable))
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var currentBitmap: Bitmap? = null

    fun onMealSelected(meal: MealType) {
        _uiState.update { it.copy(meal = meal) }
    }

    /** Called with the JPEG written by CameraX after the shutter button was pressed. */
    fun analyzeFile(path: String) {
        analyze {
            withContext(Dispatchers.IO) { ImageLoader.decodeFromFile(path) }
                ?: error("That photo couldn't be read. Please try again.")
        }
    }

    /** Called with a photo chosen through the system photo picker. */
    fun analyzeUri(uri: Uri) {
        analyze {
            withContext(Dispatchers.IO) { ImageLoader.decodeFromUri(appContext, uri) }
                ?: error("That image couldn't be opened. Try another photo.")
        }
    }

    /** Re-runs the model on the same photo (for example after a transient failure). */
    fun retry() {
        val bitmap = currentBitmap ?: return
        classify(bitmap)
    }

    /** Clears the current photo and results so a new picture can be taken. */
    fun clearPhoto() {
        currentBitmap = null
        _uiState.update {
            it.copy(preview = null, predictions = emptyList(), error = null, isAnalyzing = false, analyzedOnce = false)
        }
    }

    private fun analyze(decode: suspend () -> Bitmap) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analyzedOnce = false,
                    predictions = emptyList(),
                    error = null,
                )
            }
            val bitmap = try {
                decode()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        preview = null,
                        error = e.message ?: "That photo couldn't be read. Please try again.",
                    )
                }
                return@launch
            }
            currentBitmap = bitmap
            _uiState.update { it.copy(preview = bitmap) }
            classify(bitmap)
        }
    }

    private fun classify(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, analyzedOnce = false, predictions = emptyList(), error = null) }
            try {
                val predictions = classifier.classify(bitmap)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analyzedOnce = true,
                        predictions = predictions,
                        error = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analyzedOnce = true,
                        predictions = emptyList(),
                        error = e.message ?: "The on-device model couldn't analyse this photo.",
                    )
                }
            }
        }
    }
}
