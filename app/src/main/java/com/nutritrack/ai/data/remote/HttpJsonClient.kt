package com.nutritrack.ai.data.remote

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Minimal HTTP GET used by the online nutrition clients. Must be called from an IO thread. */
fun interface HttpJsonClient {
    fun get(url: String): String
}

/** Non-2xx HTTP response from an online nutrition service. */
class HttpStatusException(val code: Int, message: String) : IOException(message)

/**
 * Tiny HttpURLConnection implementation so external nutrition lookups need no extra dependency.
 * Both providers are free and keyless (USDA uses the public DEMO_KEY by default).
 */
class UrlConnectionJsonClient(
    private val userAgent: String = DEFAULT_USER_AGENT,
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 12_000,
) : HttpJsonClient {

    override fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", userAgent)
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                val detail = runCatching {
                    connection.errorStream?.bufferedReader()?.use { it.readText().take(300) }
                }.getOrNull().orEmpty()
                throw HttpStatusException(code, "HTTP $code $detail")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        /** Open Food Facts asks clients to identify themselves with a descriptive User-Agent. */
        const val DEFAULT_USER_AGENT = "NutriTrackAI/2.0 (Android; free nutrition lookup)"
    }
}
