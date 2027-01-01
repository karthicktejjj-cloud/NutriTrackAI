package com.nutritrack.ai.data.remote

import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Result of one online page together with whether each provider answered. */
data class ExternalSearchResult(
    val page: ExternalPage,
    val providersResponded: Int,
)

/**
 * Queries both free databases for one page and merges the results. If one provider fails the
 * other one's results are still returned; only when both fail is the error surfaced.
 */
class ExternalFoodSearchService(
    private val usda: UsdaFoodClient,
    private val openFoodFacts: OpenFoodFactsClient,
) {
    suspend fun search(query: String, page: Int): ExternalSearchResult = coroutineScope {
        val usdaDeferred = async { runCatching { usda.search(query, page) } }
        val offDeferred = async { runCatching { openFoodFacts.search(query, page) } }
        val usdaOutcome = usdaDeferred.await()
        val offOutcome = offDeferred.await()
        val usdaPage = usdaOutcome.getOrNull()
        val offPage = offOutcome.getOrNull()
        if (usdaPage == null && offPage == null) {
            throw usdaOutcome.exceptionOrNull() ?: offOutcome.exceptionOrNull() ?: IOException("No online source available")
        }
        val merged = (usdaPage?.items.orEmpty() + offPage?.items.orEmpty())
            .distinctBy { it.source to it.sourceId }
        ExternalSearchResult(
            page = ExternalPage(
                items = merged,
                page = page,
                hasMore = (usdaPage?.hasMore == true) || (offPage?.hasMore == true),
            ),
            providersResponded = listOfNotNull(usdaPage, offPage).size,
        )
    }
}
