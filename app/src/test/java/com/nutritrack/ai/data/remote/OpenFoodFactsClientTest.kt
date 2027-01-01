package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenFoodFactsClientTest {

    @Test
    fun `parses a complete packaged product`() {
        val json = """
            {
              "count": 30,
              "products": [
                {
                  "code": "8901234567890",
                  "product_name": "HIGH PROTEIN GREEK YOGURT",
                  "brands": "Epigamia, Other Brand",
                  "image_front_small_url": "https://images.openfoodfacts.org/front.jpg",
                  "nutriments": {
                    "energy-kcal_100g": 97,
                    "proteins_100g": 9.5,
                    "carbohydrates_100g": 3.6,
                    "fat_100g": 5.0,
                    "fiber_100g": 0,
                    "sugars_100g": 3.6,
                    "sodium_100g": 0.045
                  }
                }
              ]
            }
        """.trimIndent()
        val page = OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 1)
        val item = page.items.single()
        assertEquals("High Protein Greek Yogurt", item.name)
        assertEquals("Epigamia", item.brand)
        assertEquals(97.0, item.caloriesPer100g, 0.0001)
        assertEquals(9.5, item.proteinPer100g, 0.0001)
        assertEquals(3.6, item.carbsPer100g, 0.0001)
        assertEquals(5.0, item.fatPer100g, 0.0001)
        assertEquals(0.0, item.fibrePer100g!!, 0.0001)
        assertEquals(3.6, item.sugarPer100g!!, 0.0001)
        assertEquals(45.0, item.sodiumMgPer100g!!, 0.0001)
        assertEquals("https://images.openfoodfacts.org/front.jpg", item.imageUrl)
        assertEquals(FoodSource.OPEN_FOOD_FACTS, item.source)
        assertEquals("8901234567890", item.sourceId)
        assertNull(item.isVegetarian)
        assertTrue(page.hasMore)
    }

    @Test
    fun `converts kilojoules when energy kcal is missing`() {
        val json = """
            {"count": 1, "products": [{
              "code": "111",
              "product_name": "Digestive Biscuits",
              "nutriments": {"energy_100g": 2092, "proteins_100g": 7.0, "carbohydrates_100g": 67.0, "fat_100g": 20.0}
            }]}
        """.trimIndent()
        val item = OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 1).items.single()
        assertEquals(500.0, item.caloriesPer100g, 0.01)
        assertNull(item.fibrePer100g)
        assertNull(item.sugarPer100g)
        assertNull(item.sodiumMgPer100g)
        assertNull(item.imageUrl)
        assertNull(item.brand)
    }

    @Test
    fun `skips products missing name energy or core macros`() {
        val good = """{"code":"1","product_name":"Good Pasta","nutriments":{"energy-kcal_100g":150,"proteins_100g":5,"carbohydrates_100g":30,"fat_100g":1}}"""
        val json = """
            {"products": [
              {"code":"","product_name":"No Code","nutriments":{"energy-kcal_100g":150,"proteins_100g":5,"carbohydrates_100g":30,"fat_100g":1}},
              {"code":"2","product_name":"","nutriments":{"energy-kcal_100g":150,"proteins_100g":5,"carbohydrates_100g":30,"fat_100g":1}},
              {"code":"3","product_name":"No Energy","nutriments":{"proteins_100g":5,"carbohydrates_100g":30,"fat_100g":1}},
              {"code":"4","product_name":"No Fat","nutriments":{"energy-kcal_100g":150,"proteins_100g":5,"carbohydrates_100g":30}},
              {"code":"5","product_name":"Negative Fat","nutriments":{"energy-kcal_100g":150,"proteins_100g":5,"carbohydrates_100g":30,"fat_100g":-2}},
              {"code":"6","product_name":"No Nutriments"},
              $good
            ]}
        """.trimIndent()
        val page = OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 1)
        assertEquals(listOf("Good Pasta"), page.items.map { it.name })
        assertFalse(page.hasMore)
    }

    @Test
    fun `uses english name when product name is blank and keeps mixed case`() {
        val json = """
            {"count": 1, "products": [{
              "code": "222",
              "product_name": "",
              "product_name_en": "masala chai tea bags",
              "nutriments": {"energy-kcal_100g": 2, "proteins_100g": 0, "carbohydrates_100g": 0.5, "fat_100g": 0}
            }]}
        """.trimIndent()
        val item = OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 1).items.single()
        assertEquals("masala chai tea bags", item.name)
        assertEquals("Beverages", item.category)
    }

    @Test
    fun `hasMore follows count and page size`() {
        val json = """{"count": 45, "products": []}"""
        assertTrue(OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 1, pageSize = 20).hasMore)
        assertTrue(OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 2, pageSize = 20).hasMore)
        assertFalse(OpenFoodFactsClient.parseOpenFoodFactsResponse(json, page = 3, pageSize = 20).hasMore)
    }

    @Test
    fun `search builds request url with encoded query and page`() {
        var requested = ""
        val client = OpenFoodFactsClient { url -> requested = url; """{"products":[]}""" }
        kotlinx.coroutines.runBlocking { client.search("greek yogurt", page = 3) }
        assertTrue(requested.startsWith(OpenFoodFactsClient.BASE_URL))
        assertTrue(requested.contains("search_terms=greek%20yogurt"))
        assertTrue(requested.contains("page=3"))
        assertTrue(requested.contains("json=1"))
    }
}
