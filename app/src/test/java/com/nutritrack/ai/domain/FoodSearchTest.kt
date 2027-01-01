package com.nutritrack.ai.domain

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.SeedFoods
import com.nutritrack.ai.data.local.FoodEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSearchTest {

    private fun food(
        id: Long,
        name: String,
        category: String = FoodCategories.INDIAN,
        veg: Boolean? = true,
        source: String = FoodSource.BUILT_IN,
        sourceId: String? = "test:$id",
        isCustom: Boolean = false,
        aliases: String? = null,
    ) = FoodEntity(
        id = id,
        name = name,
        category = category,
        caloriesPer100g = 100.0,
        proteinPer100g = 5.0,
        carbsPer100g = 15.0,
        fatPer100g = 2.0,
        source = source,
        sourceId = sourceId,
        isCustom = isCustom,
        isVegetarian = veg,
        aliases = aliases,
    )

    private val sample = listOf(
        food(1, "Paneer Butter Masala", category = FoodCategories.RESTAURANT),
        food(2, "Chicken Curry", veg = false),
        food(3, "Apple", category = FoodCategories.FRUITS_VEG),
        food(4, "Apple Pie", category = FoodCategories.DESSERTS),
        food(5, "Chapati (Roti)", aliases = "roti; roti canai"),
        food(6, "Mystery Dish", veg = null),
        food(7, "My Custom Bowl", category = FoodCategories.CUSTOM, source = FoodSource.CUSTOM, isCustom = true),
        food(8, "Masala Dosa"),
        food(9, "Plain Dosa"),
    )

    @Test
    fun `normalize lowercases and removes punctuation`() {
        assertEquals("chicken biryani home style", FoodSearch.normalize("Chicken Biryani (Home-style)!"))
        assertEquals("", FoodSearch.normalize("   "))
        assertEquals("idli 2", FoodSearch.normalize("  Idli, 2  "))
    }

    @Test
    fun `levenshtein and similarity measure small edits`() {
        assertEquals(0, FoodSearch.levenshtein("idli", "idli"))
        assertEquals(1, FoodSearch.levenshtein("idli", "idly"))
        assertEquals(1, FoodSearch.levenshtein("paneer", "panner"))
        assertEquals(2, FoodSearch.levenshtein("kitchen", "kitten"))
        assertEquals(1.0, FoodSearch.similarity("dosa", "dosa"), 0.0001)
        assertEquals(0.0, FoodSearch.similarity("", "dosa"), 0.0001)
        assertTrue(FoodSearch.similarity("paneer", "panner") > 0.8)
    }

    @Test
    fun `exact name ranks above longer names containing the word`() {
        val results = FoodSearch.search(sample, "apple", FoodCategories.ALL, DietFilter.ALL)
        assertEquals(listOf("Apple", "Apple Pie"), results.map { it.name })
    }

    @Test
    fun `partial prefix finds foods`() {
        val results = FoodSearch.search(sample, "pan", FoodCategories.ALL, DietFilter.ALL)
        assertEquals("Paneer Butter Masala", results.first().name)
        val dosa = FoodSearch.search(sample, "dos", FoodCategories.ALL, DietFilter.ALL).map { it.name }
        assertTrue(dosa.containsAll(listOf("Masala Dosa", "Plain Dosa")))
    }

    @Test
    fun `common spelling mistakes still find built-in dishes`() {
        val biriyani = FoodSearch.search(SeedFoods.items, "biriyani", FoodCategories.ALL, DietFilter.ALL)
        assertTrue(biriyani.isNotEmpty())
        assertTrue(biriyani.any { it.name.contains("Biryani", ignoreCase = true) })

        val paneer = FoodSearch.search(SeedFoods.items, "panner", FoodCategories.ALL, DietFilter.ALL)
        assertTrue(paneer.isNotEmpty())
        assertTrue(paneer.any { it.name.contains("Paneer", ignoreCase = true) })

        val sambhar = FoodSearch.search(SeedFoods.items, "sambhar", FoodCategories.ALL, DietFilter.ALL)
        assertTrue(sambhar.any { it.name.contains("Sambar", ignoreCase = true) })
    }

    @Test
    fun `aliases are searchable`() {
        val roti = FoodSearch.search(sample, "roti", FoodCategories.ALL, DietFilter.ALL)
        assertEquals("Chapati (Roti)", roti.first().name)
        val idli = FoodSearch.search(SeedFoods.items, "idly", FoodCategories.ALL, DietFilter.ALL)
        assertTrue(idli.any { it.name == "Idli" })
    }

    @Test
    fun `diet filters split veg non-veg and keep unknown only in all`() {
        val all = FoodSearch.search(sample, "", FoodCategories.ALL, DietFilter.ALL).map { it.name }
        val veg = FoodSearch.search(sample, "", FoodCategories.ALL, DietFilter.VEG).map { it.name }
        val nonVeg = FoodSearch.search(sample, "", FoodCategories.ALL, DietFilter.NON_VEG).map { it.name }

        assertTrue(all.contains("Mystery Dish"))
        assertFalse(veg.contains("Mystery Dish"))
        assertFalse(nonVeg.contains("Mystery Dish"))
        assertTrue(veg.contains("Apple"))
        assertFalse(veg.contains("Chicken Curry"))
        assertEquals(listOf("Chicken Curry"), nonVeg)
    }

    @Test
    fun `category filter narrows results`() {
        val desserts = FoodSearch.search(sample, "apple", FoodCategories.DESSERTS, DietFilter.ALL)
        assertEquals(listOf("Apple Pie"), desserts.map { it.name })
        val restaurant = FoodSearch.search(sample, "", FoodCategories.RESTAURANT, DietFilter.ALL)
        assertEquals(listOf("Paneer Butter Masala"), restaurant.map { it.name })
    }

    @Test
    fun `blank query lists custom foods first then alphabetically`() {
        val names = FoodSearch.search(sample, "  ", FoodCategories.ALL, DietFilter.ALL).map { it.name }
        assertEquals("My Custom Bowl", names.first())
        val rest = names.drop(1)
        assertEquals(rest.sortedBy { it.lowercase() }, rest)
    }

    @Test
    fun `unrelated query returns nothing`() {
        assertTrue(FoodSearch.search(sample, "zzzzqqq", FoodCategories.ALL, DietFilter.ALL).isEmpty())
        assertTrue(FoodSearch.search(SeedFoods.items, "zzzzqqq", FoodCategories.ALL, DietFilter.ALL).isEmpty())
    }

    @Test
    fun `matchesDiet handles unknown status`() {
        val unknown = food(10, "Branded snack", veg = null)
        assertTrue(FoodSearch.matchesDiet(unknown, DietFilter.ALL))
        assertFalse(FoodSearch.matchesDiet(unknown, DietFilter.VEG))
        assertFalse(FoodSearch.matchesDiet(unknown, DietFilter.NON_VEG))
    }

    @Test
    fun `canSearchOnline needs two meaningful characters`() {
        assertFalse(FoodSearch.canSearchOnline(""))
        assertFalse(FoodSearch.canSearchOnline("a"))
        assertFalse(FoodSearch.canSearchOnline(" ! "))
        assertTrue(FoodSearch.canSearchOnline("id"))
        assertTrue(FoodSearch.canSearchOnline("paneer"))
    }

    @Test
    fun `built-in library covers required indian and international dishes`() {
        fun top(query: String) = FoodSearch.search(SeedFoods.items, query, FoodCategories.ALL, DietFilter.ALL).map { it.name }
        assertTrue(top("idli").contains("Idli"))
        assertTrue(top("dosa").any { it.contains("Dosa") })
        assertTrue(top("biryani").any { it.contains("Biryani") })
        assertTrue(top("chapati").any { it.contains("Chapati") })
        assertTrue(top("samosa").contains("Samosa"))
        assertTrue(top("pizza").any { it.contains("Pizza") })
        assertTrue(top("burger").any { it.contains("Burger", ignoreCase = true) })
        assertTrue(top("sushi").any { it.contains("Sushi", ignoreCase = true) })
        assertTrue(top("noodles").any { it.contains("Noodle", ignoreCase = true) })
        assertTrue(top("taco").any { it.contains("Taco", ignoreCase = true) })
    }
}
