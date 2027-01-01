package com.nutritrack.ai.data

import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.seed.SeedIndian
import com.nutritrack.ai.data.seed.SeedPantry
import com.nutritrack.ai.data.seed.SeedProteinProduce
import com.nutritrack.ai.data.seed.SeedTreats
import com.nutritrack.ai.data.seed.SeedWorld

object FoodCategories {
    const val ALL = "All"
    const val INDIAN = "Indian"
    const val PROTEIN = "Protein"
    const val FRUITS_VEG = "Fruits & Vegetables"
    const val INTERNATIONAL = "International"
    const val DAIRY = "Dairy"
    const val BAKERY = "Bakery"
    const val SNACKS = "Snacks"
    const val DESSERTS = "Desserts"
    const val BEVERAGES = "Beverages"
    const val CEREALS = "Cereals"
    const val GRAINS = "Grains"
    const val NUTS = "Nuts & Seeds"
    const val PACKAGED = "Packaged"
    const val FAST_FOOD = "Fast Food"
    const val HOMEMADE = "Homemade"
    const val RESTAURANT = "Restaurant"
    const val OTHER = "Other"
    const val CUSTOM = "Custom"

    /** Display order for filter chips (ALL is prepended separately by the search screen). */
    val ORDER = listOf(
        INDIAN,
        PROTEIN,
        FRUITS_VEG,
        INTERNATIONAL,
        DAIRY,
        BAKERY,
        SNACKS,
        DESSERTS,
        BEVERAGES,
        CEREALS,
        GRAINS,
        NUTS,
        PACKAGED,
        FAST_FOOD,
        HOMEMADE,
        RESTAURANT,
        OTHER,
        CUSTOM,
    )
}

/**
 * Builds one built-in seed food. All values are per 100 g; [sodium] is mg per 100 g.
 * [veg] is null only when the food's vegetarian status genuinely depends on the recipe.
 */
internal fun sf(
    key: String,
    name: String,
    category: String,
    kcal: Double,
    protein: Double,
    carbs: Double,
    fat: Double,
    fibre: Double? = null,
    sugar: Double? = null,
    sodium: Double? = null,
    veg: Boolean? = null,
    aliases: String? = null,
): FoodEntity = FoodEntity(
    name = name,
    category = category,
    caloriesPer100g = kcal,
    proteinPer100g = protein,
    carbsPer100g = carbs,
    fatPer100g = fat,
    fibrePer100g = fibre,
    sugarPer100g = sugar,
    sodiumMgPer100g = sodium,
    source = FoodSource.BUILT_IN,
    sourceId = "builtin:$key",
    isCustom = false,
    isVegetarian = veg,
    aliases = aliases,
)

/**
 * Built-in food library, stored per 100 g.
 *
 * Values are typical reference estimates compiled from standard nutrition tables
 * (USDA-style averages and common Indian food composition values) for generic, home-style
 * preparations. They are estimates, not lab measurements: packaged or restaurant versions can
 * differ a lot, so search online or create a custom food for those.
 *
 * Optional nutrients (fibre, sugar, sodium mg) are null when the reference value is not known,
 * and the UI shows "unavailable" instead of guessing.
 */
object SeedFoods {
    val items: List<FoodEntity> = buildList {
        addAll(SeedIndian.items)
        addAll(SeedProteinProduce.items)
        addAll(SeedWorld.items)
        addAll(SeedTreats.items)
        addAll(SeedPantry.items)
    }
}
