package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.local.FoodEntity
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** One page of results from one or more online nutrition databases. */
data class ExternalPage(
    val items: List<FoodEntity>,
    val page: Int,
    val hasMore: Boolean,
)

/** Shared name cleanup so provider quirks never leak into the food library. */
internal object ExternalNames {

    private val MULTI_SPACE = Regex("\\s+")

    fun clean(raw: String?): String = (raw ?: "").replace(MULTI_SPACE, " ").trim().trim(',', ';', '-', '|').trim()

    /**
     * USDA branded foods and Open Food Facts products are often typed in ALL CAPS.
     * Those are converted to Title Case; names that already use mixed case stay untouched.
     */
    fun displayName(raw: String?): String {
        val name = clean(raw)
        if (name.isEmpty()) return name
        val letters = name.filter { it.isLetter() }
        val isShouting = letters.length >= 3 && letters.none { it.isLowerCase() }
        if (!isShouting) return name
        return name.split(' ').joinToString(" ") { word ->
            word.split('-').joinToString("-") { part ->
                part.lowercase().replaceFirstChar { ch ->
                    if (ch.isLetter()) ch.titlecase() else ch.toString()
                }
            }
        }
    }

    /** Validates a parsed value against physical limits; returns null when clearly bad data. */
    fun sane(value: Double?, max: Double): Double? {
        if (value == null || value.isNaN() || value.isInfinite()) return null
        if (value < 0.0 || value > max) return null
        return value
    }
}

/** Maps a network failure to a short, honest message for the search screen. */
fun friendlyNetworkError(error: Throwable): String = when (error) {
    is HttpStatusException -> when (error.code) {
        429 -> "The free nutrition service is rate-limiting requests right now. Please wait a moment and try again."
        401, 403 -> "The nutrition service refused the request (HTTP ${error.code}). Try again later."
        in 500..599 -> "The nutrition service is temporarily unavailable (HTTP ${error.code}). Please try again later."
        else -> "The nutrition service rejected the request (HTTP ${error.code})."
    }
    is SocketTimeoutException -> "The connection timed out. Check your internet connection and try again."
    is UnknownHostException, is ConnectException -> "You're offline or the nutrition service can't be reached. Check your internet connection and try again."
    is IOException -> "Couldn't reach the online food databases. Check your internet connection and try again."
    else -> "Something went wrong while searching online. Please try again."
}
