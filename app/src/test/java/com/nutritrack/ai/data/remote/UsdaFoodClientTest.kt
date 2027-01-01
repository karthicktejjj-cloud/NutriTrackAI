package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsdaFoodClientTest {

    private fun usdaJson(
        foods: String,
        totalHits: Int = 0,
    ) = """{"totalHits":$totalHits,"foods":[$foods]}"""

    private fun nutrient(id: Int, value: Double, unit: String = "g") =
        """{"nutrientId":$id,"value":$value,"unitName":"$unit"}"""

    @Test
    fun `parses a complete foundation food with all optional nutrients`() {
        val food = listOf(
            nutrient(1008, 165.0, "kcal"),
            nutrient(1003, 31.0),
            nutrient(1004, 3.6),
            nutrient(1005, 0.0),
            nutrient(1079, 0.0),
            nutrient(2000, 0.0),
            nutrient(1093, 74.0, "mg"),
        ).joinToString(",")
        val json = usdaJson(
            """{"fdcId":173944,"description":"CHICKEN BREAST, RAW","dataType":"Foundation","foodNutrients":[$food]}""",
            totalHits = 45,
        )
        val page = UsdaFoodClient.parseUsdaResponse(json, page = 1)
        assertEquals(1, page.items.size)
        assertTrue(page.hasMore)
        val item = page.items.first()
        assertEquals("Chicken Breast, Raw", item.name)
        assertEquals(165.0, item.caloriesPer100g, 0.0001)
        assertEquals(31.0, item.proteinPer100g, 0.0001)
        assertEquals(3.6, item.fatPer100g, 0.0001)
        assertEquals(0.0, item.carbsPer100g, 0.0001)
        assertEquals(0.0, item.fibrePer100g!!, 0.0001)
        assertEquals(0.0, item.sugarPer100g!!, 0.0001)
        assertEquals(74.0, item.sodiumMgPer100g!!, 0.0001)
        assertEquals(FoodSource.USDA, item.source)
        assertEquals("173944", item.sourceId)
        assertEquals(false, item.isCustom)
        assertNull(item.isVegetarian)
    }

    @Test
    fun `converts kilojoules to kcal when kcal is missing`() {
        val food = listOf(
            nutrient(1008, 418.4, "kJ"),
            nutrient(1003, 5.0),
            nutrient(1004, 2.0),
            nutrient(1005, 20.0),
        ).joinToString(",")
        val json = usdaJson(
            """{"fdcId":1,"description":"Test kJ food","dataType":"SR Legacy","foodNutrients":[$food]}""",
        )
        val item = UsdaFoodClient.parseUsdaResponse(json, page = 1).items.single()
        assertEquals(100.0, item.caloriesPer100g, 0.01)
        assertNull(item.fibrePer100g)
        assertNull(item.sugarPer100g)
        assertNull(item.sodiumMgPer100g)
    }

    @Test
    fun `prefers total sugars over NLEA sugars and converts sodium grams to milligrams`() {
        val food = listOf(
            nutrient(1008, 50.0, "kcal"),
            nutrient(1003, 1.0),
            nutrient(1004, 0.2),
            nutrient(1005, 12.0),
            nutrient(2000, 8.5),
            nutrient(1063, 4.0),
            nutrient(1093, 0.03, "g"),
        ).joinToString(",")
        val json = usdaJson(
            """{"fdcId":2,"description":"Apple test","dataType":"SR Legacy","foodNutrients":[$food]}""",
        )
        val item = UsdaFoodClient.parseUsdaResponse(json, page = 1).items.single()
        assertEquals(8.5, item.sugarPer100g!!, 0.0001)
        assertEquals(30.0, item.sodiumMgPer100g!!, 0.0001)
    }

    @Test
    fun `falls back to NLEA sugars when total sugars is absent`() {
        val food = listOf(
            nutrient(1008, 50.0, "kcal"),
            nutrient(1003, 1.0),
            nutrient(1004, 0.2),
            nutrient(1005, 12.0),
            nutrient(1063, 4.0),
        ).joinToString(",")
        val json = usdaJson("""{"fdcId":3,"description":"Apple NLEA","foodNutrients":[$food]}""")
        val item = UsdaFoodClient.parseUsdaResponse(json, page = 1).items.single()
        assertEquals(4.0, item.sugarPer100g!!, 0.0001)
    }

    @Test
    fun `skips records missing name or core macros instead of inventing values`() {
        val complete = listOf(
            nutrient(1008, 100.0, "kcal"),
            nutrient(1003, 5.0),
            nutrient(1004, 2.0),
            nutrient(1005, 15.0),
        ).joinToString(",")
        val missingFat = nutrient(1008, 100.0, "kcal") + "," + nutrient(1003, 5.0) + "," + nutrient(1005, 15.0)
        val json = usdaJson(
            listOf(
                """{"fdcId":10,"description":"","foodNutrients":[$complete]}""",
                """{"fdcId":11,"description":"No fat food","foodNutrients":[$missingFat]}""",
                """{"fdcId":0,"description":"No id","foodNutrients":[$complete]}""",
                """{"fdcId":12,"description":"Good food","foodNutrients":[$complete]}""",
                """{"fdcId":13,"description":"Absurd kcal","foodNutrients":[${nutrient(1008, 5000.0, "kcal")},${nutrient(1003, 5.0)},${nutrient(1004, 2.0)},${nutrient(1005, 15.0)}]}""",
            ).joinToString(","),
        )
        val page = UsdaFoodClient.parseUsdaResponse(json, page = 1)
        assertEquals(listOf("Good food"), page.items.map { it.name })
    }

    @Test
    fun `page size heuristic decides hasMore when totalHits is absent`() {
        val food = """{"fdcId":20,"description":"Egg","foodNutrients":[${nutrient(1008, 155.0, "kcal")},${nutrient(1003, 13.0)},${nutrient(1004, 11.0)},${nutrient(1005, 1.1)}]}"""
        val json = usdaJson(food)
        assertFalse(UsdaFoodClient.parseUsdaResponse(json, page = 1, pageSize = 20).hasMore)
        assertTrue(UsdaFoodClient.parseUsdaResponse(json, page = 1, pageSize = 1).hasMore)

        val withTotal = usdaJson(food, totalHits = 2)
        assertTrue(UsdaFoodClient.parseUsdaResponse(withTotal, page = 1, pageSize = 1).hasMore)
        assertFalse(UsdaFoodClient.parseUsdaResponse(withTotal, page = 2, pageSize = 1).hasMore)
    }

    @Test
    fun `empty response is handled safely`() {
        val page = UsdaFoodClient.parseUsdaResponse("""{"foods":[]}""", page = 1)
        assertNotNull(page.items)
        assertTrue(page.items.isEmpty())
        assertFalse(page.hasMore)
    }

    @Test
    fun `branded foods use a keyword category or fall back to packaged and keep the brand`() {
        val food = listOf(
            nutrient(1008, 250.0, "kcal"),
            nutrient(1003, 10.0),
            nutrient(1004, 9.0),
            nutrient(1005, 30.0),
        ).joinToString(",")
        val json = usdaJson(
            """{"fdcId":5,"description":"POTATO CHIPS","dataType":"Branded","brandName":"Lays","foodNutrients":[$food]}, """ +
                """{"fdcId":6,"description":"MYSTERY CRUNCH BAR","dataType":"Branded","brandName":"Acme","foodNutrients":[$food]}, """ +
                """{"fdcId":7,"description":"MYSTERY GRAIN","dataType":"SR Legacy","foodNutrients":[$food]}""",
        )
        val items = UsdaFoodClient.parseUsdaResponse(json, page = 1).items
        assertEquals(3, items.size)
        assertEquals("Potato Chips", items[0].name)
        assertEquals("Lays", items[0].brand)
        assertEquals("Snacks", items[0].category)
        assertEquals("Mystery Crunch Bar", items[1].name)
        assertEquals("Packaged", items[1].category)
        assertEquals("Mystery Grain", items[2].name)
        assertNull(items[2].brand)
        assertEquals("Other", items[2].category)
    }

    @Test
    fun `search builds request url with query page and key`() {
        var requested = ""
        val client = UsdaFoodClient(http = { url -> requested = url; """{"foods":[]}""" }, apiKey = "TEST_KEY")
        kotlinx.coroutines.runBlocking { client.search("paneer butter", page = 2) }
        assertTrue(requested.startsWith(UsdaFoodClient.BASE_URL))
        assertTrue(requested.contains("query=paneer%20butter"))
        assertTrue(requested.contains("pageNumber=2"))
        assertTrue(requested.contains("api_key=TEST_KEY"))
    }
}
