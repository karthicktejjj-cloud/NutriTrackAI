package com.nutritrack.ai.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayInputStream
import java.io.File

/**
 * Decodes camera captures and gallery picks into a right-side-up bitmap of a manageable size.
 * No image ever leaves the device: everything here is local file/URI decoding.
 */
object ImageLoader {

    private const val MAX_SIDE = 1024

    fun decodeFromUri(context: Context, uri: Uri, maxSide: Int = MAX_SIDE): Bitmap? = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        decodeBytes(bytes, maxSide)
    }.getOrNull()

    fun decodeFromFile(path: String, maxSide: Int = MAX_SIDE): Bitmap? = runCatching {
        val file = File(path)
        if (!file.exists()) return null
        decodeBytes(file.readBytes(), maxSide)
    }.getOrNull()

    private fun decodeBytes(bytes: ByteArray, maxSide: Int): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null

        // Re-apply the EXIF rotation that BitmapFactory ignores (camera JPEGs are often rotated).
        val degrees = runCatching {
            when (ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)
        if (degrees == 0f) return decoded
        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (rotated !== decoded) decoded.recycle()
        return rotated
    }
}
