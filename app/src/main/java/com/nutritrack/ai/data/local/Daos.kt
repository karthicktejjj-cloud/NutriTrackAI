package com.nutritrack.ai.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY isCustom DESC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<FoodEntity?>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FoodEntity?

    @Query("SELECT * FROM foods WHERE source = :source AND sourceId = :sourceId LIMIT 1")
    suspend fun getBySourceId(source: String, sourceId: String): FoodEntity?

    @Query("SELECT COUNT(*) FROM foods WHERE isCustom = 0")
    suspend fun countBuiltIn(): Int

    /** UNIQUE (source, sourceId) makes this safe to call repeatedly; duplicates are ignored. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(foods: List<FoodEntity>)

    /** Returns the new row id, or -1 when the (source, sourceId) pair already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(food: FoodEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodEntity): Long

    @Query(
        "SELECT f.* FROM foods f INNER JOIN recent_foods r ON f.id = r.foodId " +
            "ORDER BY r.searchedAt DESC, r.id DESC LIMIT :limit",
    )
    fun observeRecent(limit: Int = 12): Flow<List<FoodEntity>>

    @Query(
        "SELECT f.* FROM foods f INNER JOIN (" +
            "SELECT foodId, COUNT(*) AS uses, MAX(loggedAt) AS lastAt FROM food_logs " +
            "WHERE foodId IS NOT NULL GROUP BY foodId ORDER BY uses DESC, lastAt DESC LIMIT :limit" +
            ") u ON f.id = u.foodId ORDER BY u.uses DESC, u.lastAt DESC",
    )
    fun observeFrequent(limit: Int = 12): Flow<List<FoodEntity>>
}

@Dao
interface RecentFoodDao {
    /** REPLACE on the unique foodId index moves an existing food to the top with a new timestamp. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recent: RecentFoodEntity)

    @Query("DELETE FROM recent_foods WHERE id NOT IN (SELECT id FROM recent_foods ORDER BY searchedAt DESC, id DESC LIMIT :keep)")
    suspend fun trim(keep: Int = 20)
}

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs WHERE dateEpochDay = :dateEpochDay ORDER BY loggedAt ASC, id ASC")
    fun observeByDate(dateEpochDay: Long): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FoodLogEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: FoodLogEntity): Long

    /**
     * REPLACE keeps the original id when an entry is restored after an undo. It is only used
     * for restore, never for logging new entries (which must not overwrite an existing row).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun restore(entry: FoodLogEntity): Long

    @Update
    suspend fun update(entry: FoodLogEntity)

    @Delete
    suspend fun delete(entry: FoodLogEntity)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC")
    fun observeAll(): Flow<List<WeightLogEntity>>

    @Query("SELECT * FROM weight_logs WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getByDate(dateEpochDay: Long): WeightLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WeightLogEntity): Long

    @Delete
    suspend fun delete(entry: WeightLogEntity)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observe(): Flow<UserProfileEntity?>

    /** Used only for the very first launch so saved plans are never overwritten. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}
