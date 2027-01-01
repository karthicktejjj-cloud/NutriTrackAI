package com.nutritrack.ai.data

/** Where a food record came from. Shown as a badge in search results and kept on each log. */
object FoodSource {
    const val BUILT_IN = "BUILT_IN"
    const val USDA = "USDA"
    const val OPEN_FOOD_FACTS = "OPEN_FOOD_FACTS"
    const val CUSTOM = "CUSTOM"

    fun shortLabel(source: String): String = when (source) {
        BUILT_IN -> "Built-in"
        USDA -> "USDA"
        OPEN_FOOD_FACTS -> "Open Food Facts"
        CUSTOM -> "User-entered"
        else -> source
    }

    fun fullLabel(source: String): String = when (source) {
        BUILT_IN -> "Built-in reference estimate"
        USDA -> "USDA FoodData Central"
        OPEN_FOOD_FACTS -> "Open Food Facts"
        CUSTOM -> "User-entered custom food"
        else -> source
    }

    fun isExternal(source: String): Boolean = source == USDA || source == OPEN_FOOD_FACTS
}
