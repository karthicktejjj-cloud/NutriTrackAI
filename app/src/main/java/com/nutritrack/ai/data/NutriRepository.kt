package com.nutritrack.ai.data

import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.local.FoodLogEntity
import com.nutritrack.ai.data.local.NutriTrackDatabase
import com.nutritrack.ai.data.local.RecentFoodEntity
import com.nutritrack.ai.data.local.UserProfileEntity
import com.nutritrack.ai.data.local.WeightLogEntity
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.domain.NutritionCalculator
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Single entry point to local storage. All reads are Flows so the UI updates automatically. */
class NutriRepository(database: NutriTrackDatabase) {

    private val foodDao = database.foodDao()
    private val logDao = database.foodLogDao()
    private val weightDao = database.weightDao()
    private val profileDao = database.userProfileDao()
    private val recentDao = database.recentFoodDao()

    val foods: Flow<List<FoodEntity>> = foodDao.observeAll()
    val weights: Flow<List<WeightLogEntity>> = weightDao.observeAll()
    val profile: Flow<UserProfileEntity> = profileDao.observe().map { it ?: UserProfileEntity() }
    val recentFoods: Flow<List<FoodEntity>> = foodDao.observeRecent(RECENT_LIMIT)
    val frequentFoods: Flow<List<FoodEntity>> = foodDao.observeFrequent(FREQUENT_LIMIT)

    fun diaryFor(date: LocalDate): Flow<List<FoodLogEntity>> = logDao.observeByDate(date.toEpochDay())

    fun observeFood(id: Long): Flow<FoodEntity?> = foodDao.observeById(id)

    /** Inserts the built-in food library and default profile the first time the database is empty. */
    suspend fun seedIfNeeded() {
        if (foodDao.countBuiltIn() == 0) {
            foodDao.insertAll(SeedFoods.items)
        }
        profileDao.insertIfAbsent(UserProfileEntity())
    }

    suspend fun getFood(id: Long): FoodEntity? = foodDao.getById(id)

    /**
     * Caches online search results in the local foods table so they are searchable offline next
     * time. The UNIQUE (source, sourceId) index deduplicates, and the stored rows (with their ids)
     * are returned so the UI can open them like any local food.
     */
    suspend fun cacheExternalFoods(items: List<FoodEntity>): List<FoodEntity> {
        val stored = ArrayList<FoodEntity>(items.size)
        for (item in items) {
            val sourceId = item.sourceId ?: continue
            val existing = foodDao.getBySourceId(item.source, sourceId)
            if (existing != null) {
                stored += existing
                continue
            }
            val newId = foodDao.insertIgnore(item)
            if (newId > 0L) {
                stored += item.copy(id = newId)
            } else {
                foodDao.getBySourceId(item.source, sourceId)?.let { stored += it }
            }
        }
        return stored
    }

    /** Saves a user-created food (values per 100 g) to the library. It is marked as user-entered. */
    suspend fun createCustomFood(
        name: String,
        caloriesPer100g: Double,
        proteinPer100g: Double,
        carbsPer100g: Double,
        fatPer100g: Double,
        fibrePer100g: Double?,
        sugarPer100g: Double? = null,
        sodiumMgPer100g: Double? = null,
    ): FoodEntity {
        val entity = FoodEntity(
            name = name.trim(),
            category = FoodCategories.CUSTOM,
            caloriesPer100g = caloriesPer100g,
            proteinPer100g = proteinPer100g,
            carbsPer100g = carbsPer100g,
            fatPer100g = fatPer100g,
            fibrePer100g = fibrePer100g,
            sugarPer100g = sugarPer100g,
            sodiumMgPer100g = sodiumMgPer100g,
            source = FoodSource.CUSTOM,
            sourceId = null,
            isCustom = true,
        )
        val id = foodDao.insert(entity)
        return entity.copy(id = id)
    }

    /**
     * Logs [weightGrams] of [food] into [meal] on [date]. Nutrients are calculated with the shared
     * per-100 g formula and stored as a snapshot on the log row.
     */
    suspend fun logFood(
        food: FoodEntity,
        weightGrams: Double,
        meal: MealType,
        date: LocalDate,
        loggedAt: Long = System.currentTimeMillis(),
    ): Long {
        val scaled = NutritionCalculator.fromFood(food, weightGrams)
        return logDao.insert(
            FoodLogEntity(
                foodId = food.id.takeIf { it > 0L },
                foodNameSnapshot = food.name,
                weightGrams = weightGrams,
                calories = scaled.calories,
                protein = scaled.protein,
                carbs = scaled.carbs,
                fat = scaled.fat,
                fibre = scaled.fibre,
                sugar = scaled.sugar,
                sodiumMg = scaled.sodiumMg,
                mealType = meal.name,
                loggedAt = loggedAt,
                dateEpochDay = date.toEpochDay(),
                source = food.source,
                customFood = food.isCustom,
            ),
        )
    }

    suspend fun getLog(id: Long): FoodLogEntity? = logDao.getById(id)

    /**
     * Updates an existing log's weight and meal. New nutrients come from the log's own stored
     * snapshot, so edits stay consistent even if the original food was changed or removed.
     */
    suspend fun updateLog(log: FoodLogEntity, newWeightGrams: Double, meal: MealType): FoodLogEntity {
        val scaled = NutritionCalculator.scaleFromLog(log, newWeightGrams)
        val updated = log.copy(
            weightGrams = newWeightGrams,
            calories = scaled.calories,
            protein = scaled.protein,
            carbs = scaled.carbs,
            fat = scaled.fat,
            fibre = scaled.fibre,
            sugar = scaled.sugar,
            sodiumMg = scaled.sodiumMg,
            mealType = meal.name,
        )
        logDao.update(updated)
        return updated
    }

    suspend fun deleteLog(entry: FoodLogEntity) = logDao.delete(entry)

    suspend fun restoreLog(entry: FoodLogEntity) {
        logDao.restore(entry)
    }

    /** Records that the user picked [foodId] in search, feeding the "Recently searched" shelf. */
    suspend fun markRecentSearched(foodId: Long) {
        if (foodId <= 0L) return
        recentDao.upsert(RecentFoodEntity(foodId = foodId, searchedAt = System.currentTimeMillis()))
        recentDao.trim(RECENT_LIMIT)
    }

    /** Stores one weight per day; logging again on the same day updates that day's value. */
    suspend fun logWeight(date: LocalDate, weightKg: Double) {
        val epochDay = date.toEpochDay()
        val existing = weightDao.getByDate(epochDay)
        weightDao.upsert(
            WeightLogEntity(
                id = existing?.id ?: 0L,
                weightKg = weightKg,
                recordedAt = System.currentTimeMillis(),
                dateEpochDay = epochDay,
            ),
        )
    }

    suspend fun deleteWeight(entry: WeightLogEntity) = weightDao.delete(entry)

    suspend fun saveProfile(profile: UserProfileEntity) {
        profileDao.upsert(profile.copy(id = 1))
    }

    companion object {
        const val RECENT_LIMIT = 10
        const val FREQUENT_LIMIT = 8
    }
}
