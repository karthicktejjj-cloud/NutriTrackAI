package com.nutritrack.ai.ml

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.abs
import kotlin.math.exp

/** One class the on-device model actually produced, with the probability it reported. */
data class FoodPrediction(
    val label: String,
    val confidence: Float,
)

/**
 * Real on-device food image classifier: Google's AIY Vision Classifier "food_V1" converted to
 * TensorFlow Lite (2024 dish classes, Apache-2.0), bundled in assets with its label list.
 *
 * Input:  uint8 image tensor [1, 192, 192, 3] (RGB, 0..255).
 * Output: uint8 softmax tensor [1, 2024]; each byte is the model's probability × 255.
 *
 * Everything runs locally through the TFLite interpreter; the image is never uploaded.
 */
class FoodClassifier(private val context: Context) {

    private val labels: List<String> by lazy {
        runCatching {
            context.assets.open(LABELS_ASSET).bufferedReader(Charsets.UTF_8).use { it.readLines() }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    private val interpreter: Interpreter? by lazy {
        runCatching {
            val model = loadModel()
            Interpreter(model, Interpreter.Options().setNumThreads(2))
        }.getOrNull()
    }

    /** True only when the bundled model file and labels were loaded successfully. */
    val isAvailable: Boolean
        get() = interpreter != null && labels.isNotEmpty()

    val modelName: String = MODEL_DISPLAY_NAME

    /**
     * Classifies [bitmap] and returns up to [topK] label/probability pairs sorted by the model's
     * own probabilities. Never invents a confidence: values are exactly what the model outputs.
     */
    suspend fun classify(bitmap: Bitmap, topK: Int = 5): List<FoodPrediction> = withContext(Dispatchers.Default) {
        val model = interpreter ?: throw IllegalStateException("The on-device food model could not be loaded.")
        val inputTensor = model.getInputTensor(0)
        val outputTensor = model.getOutputTensor(0)
        val inputShape = inputTensor.shape()
        if (inputShape.size != 4) throw IllegalStateException("Unexpected model input shape.")
        val height = inputShape[1]
        val width = inputShape[2]
        val input = preprocess(bitmap, width, height, inputTensor.dataType())
        val output = ByteBuffer.allocateDirect(outputTensor.numBytes()).order(ByteOrder.nativeOrder())
        model.run(input, output)
        decodeOutput(output, outputTensor.dataType(), outputTensor.numElements(), topK)
    }

    private fun loadModel(): MappedByteBuffer {
        val descriptor = context.assets.openFd(MODEL_ASSET)
        FileInputStream(descriptor.fileDescriptor).channel.use { channel ->
            return channel.map(FileChannel.MapMode.READ_ONLY, descriptor.startOffset, descriptor.declaredLength)
        }
    }

    private fun preprocess(bitmap: Bitmap, width: Int, height: Int, type: DataType): ByteBuffer {
        val squared = centerCropSquare(bitmap)
        val scaled = if (squared.width == width && squared.height == height) squared else Bitmap.createScaledBitmap(squared, width, height, true)
        val pixels = IntArray(width * height)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)
        val buffer = when (type) {
            DataType.UINT8 -> ByteBuffer.allocateDirect(width * height * 3).order(ByteOrder.nativeOrder()).apply {
                for (pixel in pixels) {
                    put(((pixel shr 16) and 0xFF).toByte())
                    put(((pixel shr 8) and 0xFF).toByte())
                    put((pixel and 0xFF).toByte())
                }
                rewind()
            }
            DataType.FLOAT32 -> ByteBuffer.allocateDirect(width * height * 3 * 4).order(ByteOrder.nativeOrder()).apply {
                for (pixel in pixels) {
                    putFloat(((pixel shr 16) and 0xFF) / 255f)
                    putFloat(((pixel shr 8) and 0xFF) / 255f)
                    putFloat((pixel and 0xFF) / 255f)
                }
                rewind()
            }
            else -> throw IllegalStateException("Unsupported model input type: $type")
        }
        if (scaled !== bitmap && scaled !== squared) scaled.recycle()
        if (squared !== bitmap) squared.recycle()
        return buffer
    }

    /** Center-crops to a square; the model expects a square 192×192 input. */
    private fun centerCropSquare(source: Bitmap): Bitmap {
        val size = minOf(source.width, source.height)
        if (source.width == source.height) return source
        val x = (source.width - size) / 2
        val y = (source.height - size) / 2
        return Bitmap.createBitmap(source, x, y, size, size)
    }

    private fun decodeOutput(buffer: ByteBuffer, type: DataType, count: Int, topK: Int): List<FoodPrediction> {
        if (labels.size != count) {
            throw IllegalStateException("The model output ($count classes) does not match its labels (${labels.size}).")
        }
        buffer.rewind()
        val probabilities = FloatArray(count)
        when (type) {
            DataType.UINT8 -> for (i in 0 until count) {
                // Quantized softmax output: probability ≈ byte / 255.
                probabilities[i] = (buffer.get().toInt() and 0xFF) / 255f
            }
            DataType.FLOAT32 -> {
                var sum = 0f
                var looksLikeProbabilities = true
                for (i in 0 until count) {
                    val v = buffer.float
                    probabilities[i] = v
                    sum += v
                    if (v < 0f || v > 1f) looksLikeProbabilities = false
                }
                if (!looksLikeProbabilities || abs(sum - 1f) > 0.05f) {
                    // Raw logits: convert with softmax so the shown values are real probabilities.
                    val max = probabilities.max()
                    var total = 0f
                    for (i in 0 until count) {
                        probabilities[i] = exp((probabilities[i] - max).toDouble()).toFloat()
                        total += probabilities[i]
                    }
                    for (i in 0 until count) probabilities[i] /= total
                }
            }
            else -> throw IllegalStateException("Unsupported model output type: $type")
        }

        // Index 0 is the model's "__background__" class; real dishes start at index 1.
        return probabilities.indices
            .filter { it > 0 && probabilities[it] >= MIN_CONFIDENCE }
            .sortedByDescending { probabilities[it] }
            .take(topK)
            .map { index -> FoodPrediction(label = labels[index], confidence = probabilities[index].coerceIn(0f, 1f)) }
    }

    companion object {
        const val MODEL_ASSET = "food_classifier.tflite"
        const val LABELS_ASSET = "food_labels.txt"
        const val MODEL_DISPLAY_NAME = "AIY Food Classifier V1 (on-device)"
        private const val MIN_CONFIDENCE = 0.01f
    }
}
