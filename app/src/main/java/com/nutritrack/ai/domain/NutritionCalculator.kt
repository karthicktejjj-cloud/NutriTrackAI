package com.nutritrack.ai.domain

import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.local.FoodLogEntity
import kotlin.math.roundToInt

/** Calories (kcal) and macros (g) for a food or a group of diary entries. */
data class MacroTotals(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
) {
    operator fun plus(other: MacroTotals): MacroTotals = MacroTotals(
        calories = calories + other.calories,
        protein = protein + other.protein,
        carbs = carbs + other.carbs,
        fat = fat + other.fat,
    )

    companion object {
        val ZERO = MacroTotals()
    }
}

/**
 * Full nutrient breakdown for a portion. Fibre, sugar and sodium are nullable because
 * many foods (and many database entries) simply do not report them.
 */
data class NutrientValues(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fibre: Double? = null,
    val sugar: Double? = null,
    val sodiumMg: Double? = null,
) {
    operator fun plus(other: NutrientValues): NutrientValues = NutrientValues(
        calories = calories + other.calories,
        protein = protein + other.protein,
        carbs = carbs + other.carbs,
        fat = fat + other.fat,
        fibre = sumAvailable(fibre, other.fibre),
        sugar = sumAvailable(sugar, other.sugar),
        sodiumMg = sumAvailable(sodiumMg, other.sodiumMg),
    )

    fun macroTotals(): MacroTotals = MacroTotals(calories, protein, carbs, fat)

    companion object {
        val ZERO = NutrientValues()

        /** Adds two optional values, keeping null when neither side has data. */
        fun sumAvailable(a: Double?, b: Double?): Double? = when {
            a == null -> b
            b == null -> a
            else -> a + b
        }
    }
}

/** Pure nutrition math, kept free of Android types so it can be unit tested. */
object NutritionCalculator {

    /**
     * Core formula used across the app:
     * nutrient for a portion = (nutrient per 100 g × weight in grams) / 100.
     */
    fun scalePer100g(
        caloriesPer100g: Double,
        proteinPer100g: Double,
        carbsPer100g: Double,
        fatPer100g: Double,
        fibrePer100g: Double?,
        sugarPer100g: Double?,
        sodiumMgPer100g: Double?,
        weightGrams: Double,
    ): NutrientValues {
        val factor = weightGrams.coerceAtLeast(0.0) / 100.0
        return NutrientValues(
            calories = caloriesPer100g * factor,
            protein = proteinPer100g * factor,
            carbs = carbsPer100g * factor,
            fat = fatPer100g * factor,
            fibre = fibrePer100g?.times(factor),
            sugar = sugarPer100g?.times(factor),
            sodiumMg = sodiumMgPer100g?.times(factor),
        )
    }

    /** Nutrition for [weightGrams] of [food], using the food's per-100 g values. */
    fun fromFood(food: FoodEntity, weightGrams: Double): NutrientValues = scalePer100g(
        caloriesPer100g = food.caloriesPer100g,
        proteinPer100g = food.proteinPer100g,
        carbsPer100g = food.carbsPer100g,
        fatPer100g = food.fatPer100g,
        fibrePer100g = food.fibrePer100g,
        sugarPer100g = food.sugarPer100g,
        sodiumMgPer100g = food.sodiumMgPer100g,
        weightGrams = weightGrams,
    )

    /**
     * Re-scales an existing log entry to a new weight using its own stored snapshot, so editing
     * still works even if the original food was changed or removed from the library.
     */
    fun scaleFromLog(log: FoodLogEntity, newWeightGrams: Double): NutrientValues {
        val weight = newWeightGrams.coerceAtLeast(0.0)
        val oldWeight = log.weightGrams
        if (oldWeight <= 0.0) {
            // Legacy rows without a usable weight: keep the snapshot unchanged.
            return NutrientValues(
                calories = log.calories,
                protein = log.protein,
                carbs = log.carbs,
                fat = log.fat,
                fibre = log.fibre,
                sugar = log.sugar,
                sodiumMg = log.sodiumMg,
            )
        }
        val factor = weight / oldWeight
        return NutrientValues(
            calories = log.calories * factor,
            protein = log.protein * factor,
            carbs = log.carbs * factor,
            fat = log.fat * factor,
            fibre = log.fibre?.times(factor),
            sugar = log.sugar?.times(factor),
            sodiumMg = log.sodiumMg?.times(factor),
        )
    }

    /** Daily totals: macro fields are summed, optional fields stay null when no entry has them. */
    fun totals(entries: Iterable<FoodLogEntity>): NutrientValues {
        var calories = 0.0
        var protein = 0.0
        var carbs = 0.0
        var fat = 0.0
        var fibre: Double? = null
        var sugar: Double? = null
        var sodiumMg: Double? = null
        for (entry in entries) {
            calories += entry.calories
            protein += entry.protein
            carbs += entry.carbs
            fat += entry.fat
            fibre = NutrientValues.sumAvailable(fibre, entry.fibre)
            sugar = NutrientValues.sumAvailable(sugar, entry.sugar)
            sodiumMg = NutrientValues.sumAvailable(sodiumMg, entry.sodiumMg)
        }
        return NutrientValues(calories, protein, carbs, fat, fibre, sugar, sodiumMg)
    }

    fun macroTotals(entries: Iterable<FoodLogEntity>): MacroTotals = totals(entries).macroTotals()

    fun sum(items: Iterable<MacroTotals>): MacroTotals = items.fold(MacroTotals.ZERO) { acc, item -> acc + item }

    /** Progress fraction clamped to 0..1 for rings and bars. */
    fun progress(consumed: Double, target: Double): Float {
        if (target <= 0.0) return 0f
        return (consumed / target).toFloat().coerceIn(0f, 1f)
    }

    /** Calories left for the day. Negative means the target was exceeded. */
    fun remaining(consumed: Double, target: Double): Double = target - consumed

    fun isOverTarget(consumed: Double, target: Double): Boolean = consumed > target + 0.5

    fun percent(consumed: Double, target: Double): Int {
        if (target <= 0.0) return 0
        return ((consumed / target) * 100.0).roundToInt().coerceAtLeast(0)
    }

    /** Energy contributed by macros using 4/4/9 kcal per gram. */
    fun macroCalories(protein: Double, carbs: Double, fat: Double): Double =
        protein * 4.0 + carbs * 4.0 + fat * 9.0

    /**
     * Suggested macro grams for a calorie target using a 30% protein / 40% carbs / 30% fat split,
     * rounded to whole grams.
     */
    fun balancedMacros(
        calories: Int,
        proteinShare: Double = 0.30,
        carbsShare: Double = 0.40,
        fatShare: Double = 0.30,
    ): Triple<Double, Double, Double> {
        val kcal = calories.coerceAtLeast(0)
        val protein = (kcal * proteinShare / 4.0).roundToInt().toDouble()
        val carbs = (kcal * carbsShare / 4.0).roundToInt().toDouble()
        val fat = (kcal * fatShare / 9.0).roundToInt().toDouble()
        return Triple(protein, carbs, fat)
    }
}
