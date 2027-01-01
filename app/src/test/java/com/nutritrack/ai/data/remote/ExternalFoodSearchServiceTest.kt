package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodSource
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Assert.assertThrows

class ExternalFoodSearchServiceTest {

    private val usdaOk = """{"totalHits": 40, "foods": [{"fdcId": 101, "description": "Paneer raw", "foodNutrients": [
        {"nutrientId": 1008, "value": 265, "unitName": "kcal"},
        {"nutrientId": 1003, "value": 18.3, "unitName": "g"},
        {"nutrientId": 1004, "value": 20.8, "unitName": "g"},
        {"nutrientId": 1005, "value": 3.6, "unitName": "g"}]}]}"""

    private val offOk = """{"count": 40, "products": [{"code": "off-1", "product_name": "Paneer Tikka Pack", "brands": "BrandX",
        "nutriments": {"energy-kcal_100g": 190, "proteins_100g": 10, "carbohydrates_100g": 8, "fat_100g": 13}}]}"""

    private fun service(
        onUsda: () -> String,
        onOff: () -> String,
    ) = ExternalFoodSearchService(
        usda = UsdaFoodClient(http = { onUsda() }, apiKey = "DEMO_KEY"),
        openFoodFacts = OpenFoodFactsClient { onOff() },
    )

    @Test
    fun `merges results from both providers and marks both responded`() = runBlocking {
        val result = service({ usdaOk }, { offOk }).search("paneer", page = 1)
        assertEquals(2, result.providersResponded)
        assertEquals(2, result.page.items.size)
        assertEquals(
            setOf(FoodSource.USDA, FoodSource.OPEN_FOOD_FACTS),
            result.page.items.map { it.source }.toSet(),
        )
        // Both providers report 40 total hits => page 1 of 20 still has more.
        assertTrue(result.page.hasMore)
        assertEquals(1, result.page.page)
    }

    @Test
    fun `partial provider failure still returns the other provider's results`() = runBlocking {
        val usdaDown = service({ throw IOException("offline") }, { offOk }).search("paneer", page = 1)
        assertEquals(1, usdaDown.providersResponded)
        assertEquals(listOf("Paneer Tikka Pack"), usdaDown.page.items.map { it.name })
        assertTrue(usdaDown.page.hasMore)

        val offDown = service({ usdaOk }, { throw SocketTimeoutException("timeout") }).search("paneer", page = 1)
        assertEquals(1, offDown.providersResponded)
        assertEquals(listOf("Paneer raw"), offDown.page.items.map { it.name })
        assertTrue(offDown.page.hasMore)
    }

    @Test
    fun `throws only when both providers fail`() {
        val error = assertThrows(UnknownHostException::class.java) {
            runBlocking {
                service({ throw UnknownHostException("no dns") }, { throw IOException("down") }).search("x", page = 1)
            }
        }
        assertTrue(error is UnknownHostException)
    }

    @Test
    fun `duplicate records with same source and id are removed`() = runBlocking {
        val duplicateUsda = """{"totalHits": 1, "foods": [
            {"fdcId": 101, "description": "Paneer raw", "foodNutrients": [
                {"nutrientId": 1008, "value": 265, "unitName": "kcal"},
                {"nutrientId": 1003, "value": 18.3, "unitName": "g"},
                {"nutrientId": 1004, "value": 20.8, "unitName": "g"},
                {"nutrientId": 1005, "value": 3.6, "unitName": "g"}]},
            {"fdcId": 101, "description": "Paneer raw duplicate", "foodNutrients": [
                {"nutrientId": 1008, "value": 265, "unitName": "kcal"},
                {"nutrientId": 1003, "value": 18.3, "unitName": "g"},
                {"nutrientId": 1004, "value": 20.8, "unitName": "g"},
                {"nutrientId": 1005, "value": 3.6, "unitName": "g"}]}]}"""
        val result = service({ duplicateUsda }, { """{"count": 0, "products": []}""" }).search("paneer", page = 2)
        assertEquals(1, result.page.items.size)
        assertEquals(2, result.providersResponded)
        // No total hits from OFF and empty page from both => no more pages.
        assertEquals(false, result.page.hasMore)
    }

    @Test
    fun `friendly error messages explain common failures`() {
        assertTrue(friendlyNetworkError(UnknownHostException("x")).contains("offline"))
        assertTrue(friendlyNetworkError(SocketTimeoutException("x")).contains("timed out"))
        assertTrue(friendlyNetworkError(HttpStatusException(429, "limit")).contains("rate-limiting"))
        assertTrue(friendlyNetworkError(HttpStatusException(503, "down")).contains("temporarily unavailable"))
        assertTrue(friendlyNetworkError(HttpStatusException(400, "bad")).contains("rejected"))
        assertTrue(friendlyNetworkError(IllegalStateException("x")).contains("Something went wrong"))
    }

    @Test
    fun `display name title-cases shouting names without touching mixed case`() {
        assertEquals("Chicken Breast, Raw", ExternalNames.displayName("  CHICKEN   BREAST, RAW "))
        assertEquals("Paneer-Tikka", ExternalNames.displayName("PANEER-TIKKA"))
        assertEquals("Masala chai", ExternalNames.displayName("Masala chai"))
        assertEquals("", ExternalNames.displayName("   "))
        assertEquals("Abc", ExternalNames.displayName("ABC"))
    }
}
