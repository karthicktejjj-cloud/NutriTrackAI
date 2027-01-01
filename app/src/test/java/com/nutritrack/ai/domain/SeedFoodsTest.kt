package com.nutritrack.ai.domain

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.SeedFoods
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeedFoodsTest {

    @Test
    fun `library is large and has unique source ids and names`() {
        val items = SeedFoods.items
        assertTrue("expected at least 200 built-in foods, got ${items.size}", items.size >= 200)
        val ids = items.map { it.sourceId }
        assertEquals(ids.size, ids.toSet().size)
        val names = items.map { it.name.lowercase() }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `every seed food uses built-in source with builtin key`() {
        SeedFoods.items.forEach { food ->
            assertEquals(FoodSource.BUILT_IN, food.source)
            assertTrue(food.sourceId!!.startsWith("builtin:"))
            assertEquals(false, food.isCustom)
            assertTrue("blank name", food.name.isNotBlank())
        }
    }

    @Test
    fun `every seed category is part of the filter order`() {
        SeedFoods.items.forEach { food ->
            assertTrue("Unexpected category ${food.category} on ${food.name}", food.category in FoodCategories.ORDER)
        }
    }

    @Test
    fun `all shelf categories have built-in foods`() {
        // "Other" is a fallback for uncategorised online records and "Custom" holds user foods,
        // so only the remaining shelves are expected to contain built-in foods.
        FoodCategories.ORDER
            .filter { it != FoodCategories.OTHER && it != FoodCategories.CUSTOM }
            .forEach { category ->
            val count = SeedFoods.items.count { it.category == category }
            assertTrue("Category $category has no foods", count > 0)
        }
    }

    @Test
    fun `nutrition values per 100 g are physically plausible`() {
        SeedFoods.items.forEach { food ->
            assertTrue("${food.name} kcal=${food.caloriesPer100g}", food.caloriesPer100g in 0.0..900.0)
            assertTrue("${food.name} protein", food.proteinPer100g in 0.0..100.0)
            assertTrue("${food.name} carbs", food.carbsPer100g in 0.0..100.0)
            assertTrue("${food.name} fat", food.fatPer100g in 0.0..100.0)
            val macroSum = food.proteinPer100g + food.carbsPer100g + food.fatPer100g
            assertTrue("${food.name} macro sum $macroSum", macroSum <= 105.0)
            food.fibrePer100g?.let { assertTrue("${food.name} fibre", it in 0.0..100.0) }
            food.sugarPer100g?.let { assertTrue("${food.name} sugar", it in 0.0..100.0) }
            food.sodiumMgPer100g?.let { assertTrue("${food.name} sodium", it in 0.0..100_000.0) }
        }
    }

    @Test
    fun `required indian dishes are present`() {
        val names = SeedFoods.items.map { it.name }.joinToString(" | ").lowercase()
        listOf(
            "idli", "dosa", "masala dosa", "rava dosa", "pongal", "upma", "biryani",
            "curd rice", "lemon rice", "sambar rice", "rasam", "chapati", "parotta", "poori",
            "pani puri", "vada", "samosa", "paneer",
        ).forEach { keyword ->
            assertTrue("Missing Indian dish: $keyword", names.contains(keyword))
        }
    }

    @Test
    fun `required international and other categories are present`() {
        val names = SeedFoods.items.map { it.name }.joinToString(" | ").lowercase()
        listOf("pizza", "burger", "pasta", "sandwich", "noodle", "sushi", "fried rice", "salad", "taco")
            .forEach { keyword ->
                assertTrue("Missing international dish: $keyword", names.contains(keyword))
            }
    }

    @Test
    fun `indian and international categories have substantial coverage`() {
        assertTrue(SeedFoods.items.count { it.category == FoodCategories.INDIAN } >= 40)
        assertTrue(SeedFoods.items.count { it.category == FoodCategories.INTERNATIONAL } >= 20)
        assertTrue(SeedFoods.items.count { it.category == FoodCategories.FRUITS_VEG } >= 30)
        assertTrue(SeedFoods.items.count { it.category == FoodCategories.PROTEIN } >= 10)
    }

    @Test
    fun `vegetarian and non-vegetarian foods both exist`() {
        assertTrue(SeedFoods.items.any { it.isVegetarian == true })
        assertTrue(SeedFoods.items.any { it.isVegetarian == false })
    }
}
