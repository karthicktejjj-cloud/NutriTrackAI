package com.nutritrack.ai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nutritrack.ai.data.FoodSource

/**
 * A food in the local library, stored per 100 g so any portion can be calculated.
 *
 * - Built-in foods: [source] = "BUILT_IN", [sourceId] = "builtin:<key>".
 * - Cached online foods: [source] = "USDA" / "OPEN_FOOD_FACTS", [sourceId] = the provider's id.
 *   The unique (source, sourceId) index lets the same record be cached again without duplicating it.
 * - User-created foods: [source] = "CUSTOM", [isCustom] = true.
 *
 * Fibre, sugar, sodium and vegetarian status are nullable because many foods simply do not
 * report them; null is always shown as "unavailable", never as zero.
 */
@Entity(
    tableName = "foods",
    indices = [Index(value = ["source", "sourceId"], unique = true)],
)
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fibrePer100g: Double? = null,
    val sugarPer100g: Double? = null,
    val sodiumMgPer100g: Double? = null,
    val source: String = FoodSource.BUILT_IN,
    val sourceId: String? = null,
    val isCustom: Boolean = false,
    val isVegetarian: Boolean? = null,
    val aliases: String? = null,
    val brand: String? = null,
    val imageUrl: String? = null,
)

/**
 * One logged food portion on a diary day. Every nutrient is stored already scaled to the
 * logged weight, so the log keeps its own snapshot even if the food library changes later.
 */
@Entity(
    tableName = "food_logs",
    indices = [Index("dateEpochDay"), Index("foodId")],
)
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val foodId: Long? = null,
    val foodNameSnapshot: String,
    val weightGrams: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fibre: Double? = null,
    val sugar: Double? = null,
    val sodiumMg: Double? = null,
    val mealType: String,
    val loggedAt: Long = System.currentTimeMillis(),
    val dateEpochDay: Long,
    val source: String = FoodSource.BUILT_IN,
    val customFood: Boolean = false,
)

/** One body-weight measurement per calendar day. */
@Entity(tableName = "weight_logs", indices = [Index(value = ["dateEpochDay"], unique = true)])
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weightKg: Double,
    val recordedAt: Long = System.currentTimeMillis(),
    val dateEpochDay: Long,
)

/** Foods the user recently selected in food search, newest first. */
@Entity(tableName = "recent_foods", indices = [Index(value = ["foodId"], unique = true)])
data class RecentFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val foodId: Long,
    val searchedAt: Long = System.currentTimeMillis(),
)

/** Single-row table (id = 1) holding the user's daily targets. */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Friend",
    val calorieTarget: Int = 2000,
    val proteinTarget: Double = 150.0,
    val carbsTarget: Double = 200.0,
    val fatTarget: Double = 67.0,
)
