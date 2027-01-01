package com.nutritrack.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FoodEntity::class,
        FoodLogEntity::class,
        WeightLogEntity::class,
        RecentFoodEntity::class,
        UserProfileEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun recentFoodDao(): RecentFoodDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun weightDao(): WeightDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        private const val DATABASE_NAME = "nutritrack.db"

        /**
         * Phase 1 stored foods per serving and diary rows with "servings". Phase 2 stores foods
         * per 100 g and food logs with a gram weight. Existing logs are kept: one old serving is
         * carried over as 100 g, preserving every kcal/macro value exactly. Old built-in foods are
         * dropped and re-seeded by the repository; user-created foods are kept with their values
         * (now read as per 100 g) and their original ids so old logs still point at them.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Move the old per-serving foods table out of the way.
                db.execSQL("ALTER TABLE `foods` RENAME TO `foods_legacy`")

                // 2. New per-100 g foods table.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `foods` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`category` TEXT NOT NULL, " +
                        "`caloriesPer100g` REAL NOT NULL, " +
                        "`proteinPer100g` REAL NOT NULL, " +
                        "`carbsPer100g` REAL NOT NULL, " +
                        "`fatPer100g` REAL NOT NULL, " +
                        "`fibrePer100g` REAL, " +
                        "`sugarPer100g` REAL, " +
                        "`sodiumMgPer100g` REAL, " +
                        "`source` TEXT NOT NULL, " +
                        "`sourceId` TEXT, " +
                        "`isCustom` INTEGER NOT NULL, " +
                        "`isVegetarian` INTEGER, " +
                        "`aliases` TEXT, " +
                        "`brand` TEXT, " +
                        "`imageUrl` TEXT)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_foods_source_sourceId` ON `foods` (`source`, `sourceId`)",
                )

                // 3. Carry user-created foods across, keeping their ids and values (now per 100 g).
                db.execSQL(
                    "INSERT INTO `foods` (" +
                        "`id`, `name`, `category`, `caloriesPer100g`, `proteinPer100g`, `carbsPer100g`, `fatPer100g`, " +
                        "`fibrePer100g`, `sugarPer100g`, `sodiumMgPer100g`, `source`, `sourceId`, `isCustom`, " +
                        "`isVegetarian`, `aliases`, `brand`, `imageUrl`) " +
                        "SELECT `id`, `name`, 'Custom', `calories`, `protein`, `carbs`, `fat`, " +
                        "NULL, NULL, NULL, 'CUSTOM', NULL, 1, NULL, NULL, NULL, NULL " +
                        "FROM `foods_legacy` WHERE `isCustom` = 1",
                )

                // 4. New food_logs table.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `food_logs` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`foodId` INTEGER, " +
                        "`foodNameSnapshot` TEXT NOT NULL, " +
                        "`weightGrams` REAL NOT NULL, " +
                        "`calories` REAL NOT NULL, " +
                        "`protein` REAL NOT NULL, " +
                        "`carbs` REAL NOT NULL, " +
                        "`fat` REAL NOT NULL, " +
                        "`fibre` REAL, " +
                        "`sugar` REAL, " +
                        "`sodiumMg` REAL, " +
                        "`mealType` TEXT NOT NULL, " +
                        "`loggedAt` INTEGER NOT NULL, " +
                        "`dateEpochDay` INTEGER NOT NULL, " +
                        "`source` TEXT NOT NULL, " +
                        "`customFood` INTEGER NOT NULL)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_logs_dateEpochDay` ON `food_logs` (`dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_logs_foodId` ON `food_logs` (`foodId`)")

                // 5. Copy diary entries: one old serving = 100 g, so all stored macros stay valid.
                //    Built-in legacy food ids are cleared (those rows are re-seeded with new ids);
                //    custom food ids are kept because step 3 preserved them.
                db.execSQL(
                    "INSERT INTO `food_logs` (" +
                        "`foodId`, `foodNameSnapshot`, `weightGrams`, `calories`, `protein`, `carbs`, `fat`, " +
                        "`fibre`, `sugar`, `sodiumMg`, `mealType`, `loggedAt`, `dateEpochDay`, `source`, `customFood`) " +
                        "SELECT CASE WHEN `foodId` IN (SELECT `id` FROM `foods_legacy` WHERE `isCustom` = 1) " +
                        "THEN `foodId` ELSE NULL END, " +
                        "`foodName`, `servings` * 100.0, `calories`, `protein`, `carbs`, `fat`, " +
                        "NULL, NULL, NULL, `meal`, `createdAt`, `dateEpochDay`, 'BUILT_IN', " +
                        "CASE WHEN `foodId` IN (SELECT `id` FROM `foods_legacy` WHERE `isCustom` = 1) " +
                        "THEN 1 ELSE 0 END " +
                        "FROM `diary_entries`",
                )

                // 6. New weight_logs table, copied from the old weight_entries.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `weight_logs` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`weightKg` REAL NOT NULL, " +
                        "`recordedAt` INTEGER NOT NULL, " +
                        "`dateEpochDay` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_weight_logs_dateEpochDay` ON `weight_logs` (`dateEpochDay`)",
                )
                db.execSQL(
                    "INSERT INTO `weight_logs` (`id`, `weightKg`, `recordedAt`, `dateEpochDay`) " +
                        "SELECT `id`, `weightKg`, `createdAt`, `dateEpochDay` FROM `weight_entries`",
                )

                // 7. Empty recent-foods table.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recent_foods` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`foodId` INTEGER NOT NULL, " +
                        "`searchedAt` INTEGER NOT NULL)",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_recent_foods_foodId` ON `recent_foods` (`foodId`)",
                )

                // 8. Drop the old tables.
                db.execSQL("DROP TABLE `diary_entries`")
                db.execSQL("DROP TABLE `weight_entries`")
                db.execSQL("DROP TABLE `foods_legacy`")
            }
        }

        fun create(context: Context): NutriTrackDatabase =
            Room.databaseBuilder(context.applicationContext, NutriTrackDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
