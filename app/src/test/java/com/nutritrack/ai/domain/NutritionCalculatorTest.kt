package com.nutritrack.ai.domain

import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.local.FoodLogEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    private fun log(
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        weightGrams: Double = 100.0,
        fibre: Double? = null,
        sugar: Double? = null,
        sodiumMg: Double? = null,
        meal: MealType = MealType.LUNCH,
    ) = FoodLogEntity(
        id = 0L,
        foodId = 1L,
        foodNameSnapshot = "Test food",
        weightGrams = weightGrams,
        calories = calories,
        protein = protein,
        carbs = carbs,
        fat = fat,
        fibre = fibre,
        sugar = sugar,
        sodiumMg = sodiumMg,
        mealType = meal.name,
        loggedAt = 1_700_000_000_000L,
        dateEpochDay = 20_000L,
        source = FoodSource.BUILT_IN,
    )

    private fun food(
        calories: Double = 130.0,
        protein: Double = 4.0,
        carbs: Double = 28.0,
        fat: Double = 0.4,
        fibre: Double? = 1.0,
        sugar: Double? = 0.5,
        sodium: Double? = 210.0,
    ) = FoodEntity(
        id = 7L,
        name = "Idli",
        category = "Indian",
        caloriesPer100g = calories,
        proteinPer100g = protein,
        carbsPer100g = carbs,
        fatPer100g = fat,
        fibrePer100g = fibre,
        sugarPer100g = sugar,
        sodiumMgPer100g = sodium,
    )

    @Test
    fun `scalePer100g uses per100g times grams divided by 100`() {
        val result = NutritionCalculator.scalePer100g(
            caloriesPer100g = 200.0,
            proteinPer100g = 10.0,
            carbsPer100g = 20.0,
            fatPer100g = 5.0,
            fibrePer100g = 4.0,
            sugarPer100g = 6.0,
            sodiumMgPer100g = 300.0,
            weightGrams = 50.0,
        )
        assertEquals(100.0, result.calories, 0.0001)
        assertEquals(5.0, result.protein, 0.0001)
        assertEquals(10.0, result.carbs, 0.0001)
        assertEquals(2.5, result.fat, 0.0001)
        assertEquals(2.0, result.fibre!!, 0.0001)
        assertEquals(3.0, result.sugar!!, 0.0001)
        assertEquals(150.0, result.sodiumMg!!, 0.0001)
    }

    @Test
    fun `fromFood calculates 130 g of idli`() {
        val result = NutritionCalculator.fromFood(food(), 130.0)
        assertEquals(169.0, result.calories, 0.0001)
        assertEquals(5.2, result.protein, 0.0001)
        assertEquals(36.4, result.carbs, 0.0001)
        assertEquals(0.52, result.fat, 0.0001)
        assertEquals(1.3, result.fibre!!, 0.0001)
        assertEquals(0.65, result.sugar!!, 0.0001)
        assertEquals(273.0, result.sodiumMg!!, 0.0001)
    }

    @Test
    fun `unavailable optional nutrients stay null instead of zero`() {
        val result = NutritionCalculator.fromFood(
            food(fibre = null, sugar = null, sodium = null),
            100.0,
        )
        assertEquals(130.0, result.calories, 0.0001)
        assertNull(result.fibre)
        assertNull(result.sugar)
        assertNull(result.sodiumMg)
    }

    @Test
    fun `scalePer100g clamps negative weights to zero`() {
        val result = NutritionCalculator.scalePer100g(200.0, 10.0, 20.0, 5.0, 4.0, 6.0, 300.0, -20.0)
        assertEquals(0.0, result.calories, 0.0001)
        assertEquals(0.0, result.protein, 0.0001)
        assertEquals(0.0, result.fibre!!, 0.0001)
        assertEquals(0.0, result.sugar!!, 0.0001)
        assertEquals(0.0, result.sodiumMg!!, 0.0001)
    }

    @Test
    fun `scaleFromLog rescales snapshot when weight changes`() {
        val original = log(
            calories = 169.0,
            protein = 5.2,
            carbs = 36.4,
            fat = 0.52,
            weightGrams = 130.0,
            fibre = 1.3,
            sugar = 0.65,
            sodiumMg = 273.0,
        )
        val edited = NutritionCalculator.scaleFromLog(original, 200.0)
        assertEquals(260.0, edited.calories, 0.0001)
        assertEquals(8.0, edited.protein, 0.0001)
        assertEquals(56.0, edited.carbs, 0.0001)
        assertEquals(0.8, edited.fat, 0.0001)
        assertEquals(2.0, edited.fibre!!, 0.0001)
        assertEquals(1.0, edited.sugar!!, 0.0001)
        assertEquals(420.0, edited.sodiumMg!!, 0.0001)
    }

    @Test
    fun `scaleFromLog leaves zero-weight legacy snapshots unchanged`() {
        val legacy = log(calories = 95.0, protein = 0.5, carbs = 25.0, fat = 0.3, weightGrams = 0.0)
        val edited = NutritionCalculator.scaleFromLog(legacy, 150.0)
        assertEquals(95.0, edited.calories, 0.0001)
        assertEquals(0.5, edited.protein, 0.0001)
        assertNull(edited.fibre)
    }

    @Test
    fun `totals sums all diary entries and keeps optionals`() {
        val entries = listOf(
            log(350.0, 12.0, 40.0, 10.0, fibre = 3.0, sodiumMg = 400.0, meal = MealType.BREAKFAST),
            log(500.0, 35.0, 50.0, 18.0, fibre = 5.0, sugar = 8.0, meal = MealType.LUNCH),
            log(150.0, 5.0, 20.0, 6.0, sugar = 4.0, sodiumMg = 100.0, meal = MealType.SNACKS),
        )
        val totals = NutritionCalculator.totals(entries)
        assertEquals(1000.0, totals.calories, 0.0001)
        assertEquals(52.0, totals.protein, 0.0001)
        assertEquals(110.0, totals.carbs, 0.0001)
        assertEquals(34.0, totals.fat, 0.0001)
        assertEquals(8.0, totals.fibre!!, 0.0001)
        assertEquals(12.0, totals.sugar!!, 0.0001)
        assertEquals(500.0, totals.sodiumMg!!, 0.0001)

        val macros = totals.macroTotals()
        assertEquals(1000.0, macros.calories, 0.0001)
        assertEquals(34.0, macros.fat, 0.0001)
    }

    @Test
    fun `optional totals are null when no entry reports them`() {
        val totals = NutritionCalculator.totals(
            listOf(
                log(100.0, 1.0, 20.0, 1.0),
                log(200.0, 2.0, 30.0, 2.0),
            ),
        )
        assertNull(totals.fibre)
        assertNull(totals.sugar)
        assertNull(totals.sodiumMg)
    }

    @Test
    fun `totals of empty list is zero`() {
        val totals = NutritionCalculator.totals(emptyList())
        assertEquals(NutrientValues.ZERO, totals)
        assertEquals(MacroTotals.ZERO, totals.macroTotals())
        assertNull(totals.fibre)
    }

    @Test
    fun `sumAvailable adds when either side exists`() {
        assertNull(NutrientValues.sumAvailable(null, null))
        assertEquals(2.0, NutrientValues.sumAvailable(null, 2.0)!!, 0.0001)
        assertEquals(2.0, NutrientValues.sumAvailable(2.0, null)!!, 0.0001)
        assertEquals(5.0, NutrientValues.sumAvailable(2.0, 3.0)!!, 0.0001)
    }

    @Test
    fun `macro totals plus sums fields`() {
        val sum = MacroTotals(100.0, 5.0, 10.0, 2.0) + MacroTotals(50.0, 1.0, 5.0, 1.0)
        assertEquals(MacroTotals(150.0, 6.0, 15.0, 3.0), sum)
    }

    @Test
    fun `progress clamps between zero and one`() {
        assertEquals(0.5f, NutritionCalculator.progress(1000.0, 2000.0), 0.0001f)
        assertEquals(1f, NutritionCalculator.progress(2500.0, 2000.0), 0.0001f)
        assertEquals(0f, NutritionCalculator.progress(-100.0, 2000.0), 0.0001f)
        assertEquals(0f, NutritionCalculator.progress(500.0, 0.0), 0.0001f)
    }

    @Test
    fun `remaining is negative once the target is exceeded`() {
        assertEquals(240.0, NutritionCalculator.remaining(1760.0, 2000.0), 0.0001)
        assertEquals(-250.0, NutritionCalculator.remaining(2250.0, 2000.0), 0.0001)
    }

    @Test
    fun `over target allows half a calorie of rounding slack`() {
        assertFalse(NutritionCalculator.isOverTarget(2000.4, 2000.0))
        assertTrue(NutritionCalculator.isOverTarget(2000.6, 2000.0))
        assertFalse(NutritionCalculator.isOverTarget(1500.0, 2000.0))
    }

    @Test
    fun `percent rounds to the nearest whole percent`() {
        assertEquals(38, NutritionCalculator.percent(760.0, 2000.0))
        assertEquals(100, NutritionCalculator.percent(2000.0, 2000.0))
        assertEquals(113, NutritionCalculator.percent(2250.0, 2000.0))
        assertEquals(0, NutritionCalculator.percent(500.0, 0.0))
    }

    @Test
    fun `macro calories uses four four nine`() {
        assertEquals(4.0 * 10 + 4.0 * 20 + 9.0 * 10, NutritionCalculator.macroCalories(10.0, 20.0, 10.0), 0.0001)
    }

    @Test
    fun `balanced macros for 2000 kcal follow 30 40 30 split`() {
        val (protein, carbs, fat) = NutritionCalculator.balancedMacros(2000)
        assertEquals(150.0, protein, 0.0001)
        assertEquals(200.0, carbs, 0.0001)
        assertEquals(67.0, fat, 0.0001)
    }

    @Test
    fun `balanced macros for 1800 kcal are rounded to whole grams`() {
        val (protein, carbs, fat) = NutritionCalculator.balancedMacros(1800)
        assertEquals(135.0, protein, 0.0001)
        assertEquals(180.0, carbs, 0.0001)
        assertEquals(60.0, fat, 0.0001)
    }

    @Test
    fun `balanced macros never go negative for zero calories`() {
        val (protein, carbs, fat) = NutritionCalculator.balancedMacros(0)
        assertEquals(0.0, protein, 0.0001)
        assertEquals(0.0, carbs, 0.0001)
        assertEquals(0.0, fat, 0.0001)
    }
}
