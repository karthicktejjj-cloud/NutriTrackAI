package com.nutritrack.ai.domain

/** Input cleaning and range checks shared by every form in the app. */
object InputValidation {

    const val MIN_WEIGHT_KG = 20.0
    const val MAX_WEIGHT_KG = 500.0

    /** Portion weight in grams. Zero is explicitly rejected: a food must weigh something. */
    const val MIN_PORTION_GRAMS = 0.1
    const val MAX_PORTION_GRAMS = 5000.0

    const val MIN_CALORIE_TARGET = 800
    const val MAX_CALORIE_TARGET = 8000
    const val MAX_MACRO_GRAMS = 1000.0

    /** Per 100 g limits: pure fat is ~900 kcal and no macro can exceed 100 g in 100 g of food. */
    const val MAX_FOOD_CALORIES = 900.0
    const val MAX_FOOD_MACROS = 100.0

    /**
     * Keeps only digits and a single decimal separator while typing.
     * A comma typed on locales that use it is treated as a decimal point.
     */
    fun sanitizeDecimal(raw: String, maxDecimals: Int = 2): String {
        val normalized = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
        val firstDot = normalized.indexOf('.')
        if (firstDot == -1) return normalized.take(6)
        val whole = normalized.substring(0, firstDot).take(5)
        val fraction = normalized.substring(firstDot + 1).filter { it.isDigit() }.take(maxDecimals)
        return whole.ifEmpty { "0" } + "." + fraction
    }

    fun sanitizeInteger(raw: String, maxDigits: Int = 5): String = raw.filter { it.isDigit() }.take(maxDigits)

    private fun parseDouble(text: String): Double? {
        val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
        if (value.isNaN() || value.isInfinite()) return null
        return value
    }

    fun parseDecimal(text: String, min: Double, max: Double): Double? =
        parseDouble(text)?.takeIf { it in min..max }

    fun parseWeightKg(text: String): Double? = parseDecimal(text, MIN_WEIGHT_KG, MAX_WEIGHT_KG)

    /** Portion weight in grams: must be greater than zero and no more than 5 kg. */
    fun parseWeightGrams(text: String): Double? = parseDecimal(text, MIN_PORTION_GRAMS, MAX_PORTION_GRAMS)

    fun parseFoodCalories(text: String): Double? = parseDecimal(text, 0.0, MAX_FOOD_CALORIES)

    fun parseFoodMacro(text: String): Double? = parseDecimal(text, 0.0, MAX_FOOD_MACROS)

    /** Optional macro (for example fibre): blank means "not provided" and returns null. */
    fun parseOptionalFoodMacro(text: String): Double? {
        if (text.isBlank()) return null
        return parseFoodMacro(text)
    }

    fun parseCalorieTarget(text: String): Int? =
        text.trim().toIntOrNull()?.takeIf { it in MIN_CALORIE_TARGET..MAX_CALORIE_TARGET }

    fun parseMacroTarget(text: String): Double? = parseDecimal(text, 0.0, MAX_MACRO_GRAMS)

    fun isValidName(text: String, maxLength: Int): Boolean {
        val trimmed = text.trim()
        return trimmed.isNotEmpty() && trimmed.length <= maxLength
    }
}
