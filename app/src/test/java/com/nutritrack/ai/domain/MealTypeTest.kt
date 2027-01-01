package com.nutritrack.ai.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MealTypeTest {

    @Test
    fun `fromKey matches names case-insensitively and falls back to snacks`() {
        assertEquals(MealType.BREAKFAST, MealType.fromKey("BREAKFAST"))
        assertEquals(MealType.LUNCH, MealType.fromKey("lunch"))
        assertEquals(MealType.DINNER, MealType.fromKey("Dinner"))
        assertEquals(MealType.SNACKS, MealType.fromKey("snacks"))
        assertEquals(MealType.SNACKS, MealType.fromKey("unknown"))
        assertEquals(MealType.SNACKS, MealType.fromKey(null))
    }

    @Test
    fun `suggestForHour maps the day into four meal windows`() {
        assertEquals(MealType.SNACKS, MealType.suggestForHour(0))
        assertEquals(MealType.SNACKS, MealType.suggestForHour(3))
        assertEquals(MealType.BREAKFAST, MealType.suggestForHour(4))
        assertEquals(MealType.BREAKFAST, MealType.suggestForHour(10))
        assertEquals(MealType.LUNCH, MealType.suggestForHour(11))
        assertEquals(MealType.LUNCH, MealType.suggestForHour(14))
        assertEquals(MealType.SNACKS, MealType.suggestForHour(15))
        assertEquals(MealType.SNACKS, MealType.suggestForHour(16))
        assertEquals(MealType.DINNER, MealType.suggestForHour(17))
        assertEquals(MealType.DINNER, MealType.suggestForHour(20))
        assertEquals(MealType.SNACKS, MealType.suggestForHour(21))
        assertEquals(MealType.SNACKS, MealType.suggestForHour(23))
    }

    @Test
    fun `there are four meal sections with display titles`() {
        assertEquals(4, MealType.entries.size)
        assertEquals(listOf("Breakfast", "Lunch", "Dinner", "Snacks"), MealType.entries.map { it.title })
    }
}
