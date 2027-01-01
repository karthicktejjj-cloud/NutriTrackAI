package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.local.FoodEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Client for USDA FoodData Central's free search API (https://fdc.nal.usda.gov/api-guide).
 * The public DEMO_KEY works without signup (rate limited); a personal free key can be
 * supplied at build time through USDA_FDC_API_KEY.
 *
 * All nutrient values returned by the search endpoint are per 100 g.
 */
class UsdaFoodClient(
    private val http: HttpJsonClient,
    private val apiKey: String,
) {
    suspend fun search(query: String, page: Int, pageSize: Int = PAGE_SIZE): ExternalPage = withContext(Dispatchers.IO) {
        val body = http.get(buildUrl(query, page, pageSize))
        parseUsdaResponse(body, page, pageSize)
    }

    private fun buildUrl(query: String, page: Int, pageSize: Int): String {
        val encoded = URLEncoder.encode(query, "UTF-8").replace("+", "%20")
        val key = URLEncoder.encode(apiKey, "UTF-8")
        return "$BASE_URL?query=$encoded&pageNumber=$page&pageSize=$pageSize&api_key=$key"
    }

    companion object {
        const val BASE_URL = "https://api.nal.usda.gov/fdc/v1/foods/search"
        const val PAGE_SIZE = 20
        const val DEFAULT_API_KEY = "DEMO_KEY"

        // USDA nutrient ids used by FoodData Central (per 100 g in search results).
        private const val ENERGY_KCAL = 1008
        private const val ENERGY_ATWATER_GENERAL = 2047
        private const val ENERGY_ATWATER_SPECIFIC = 2048
        private const val ENERGY_KJ = 1062
        private const val PROTEIN = 1003
        private const val FAT = 1004
        private const val CARBS = 1005
        private const val FIBER = 1079
        private const val SUGARS_TOTAL = 2000
        private const val SUGARS_NLEA = 1063
        private const val SODIUM = 1093

        /** Parses a USDA /foods/search response. Records without complete kcal/protein/carbs/fat are skipped. */
        fun parseUsdaResponse(body: String, page: Int, pageSize: Int = PAGE_SIZE): ExternalPage {
            val root = JSONObject(body)
            val foods = root.optJSONArray("foods") ?: JSONArray()
            val totalHits = root.optInt("totalHits", 0)
            val items = ArrayList<FoodEntity>(foods.length())
            for (i in 0 until foods.length()) {
                val item = foods.optJSONObject(i) ?: continue
                val food = parseFood(item) ?: continue
                items += food
            }
            val hasMore = if (totalHits > 0) page * pageSize < totalHits else foods.length() >= pageSize
            return ExternalPage(items = items, page = page, hasMore = hasMore)
        }

        private fun parseFood(item: JSONObject): FoodEntity? {
            val fdcId = item.optLong("fdcId", 0L)
            if (fdcId <= 0L) return null
            val name = ExternalNames.displayName(item.optString("description"))
            if (name.length < 2) return null
            val dataType = item.optString("dataType")
            val branded = dataType.contains("Branded", ignoreCase = true) ||
                item.optString("brandOwner").isNotBlank() || item.optString("brandName").isNotBlank()
            val brand = item.optString("brandName").trim().ifBlank { item.optString("brandOwner").trim() }.ifBlank { null }

            val nutrients = readNutrients(item.optJSONArray("foodNutrients")) ?: return null
            val kcal = ExternalNames.sane(nutrients.kcal, 900.0) ?: return null
            val protein = ExternalNames.sane(nutrients.protein, 100.0) ?: return null
            val carbs = ExternalNames.sane(nutrients.carbs, 100.0) ?: return null
            val fat = ExternalNames.sane(nutrients.fat, 100.0) ?: return null
            val fibre = ExternalNames.sane(nutrients.fibre, 100.0)
            val sugar = ExternalNames.sane(nutrients.sugar, 100.0)
            val sodium = ExternalNames.sane(nutrients.sodiumMg, 100_000.0)

            return FoodEntity(
                name = name,
                category = ExternalCategoryMapper.map(name, branded),
                caloriesPer100g = kcal,
                proteinPer100g = protein,
                carbsPer100g = carbs,
                fatPer100g = fat,
                fibrePer100g = fibre,
                sugarPer100g = sugar,
                sodiumMgPer100g = sodium,
                source = FoodSource.USDA,
                sourceId = fdcId.toString(),
                isCustom = false,
                // USDA does not label foods vegetarian/non-vegetarian, so we never guess.
                isVegetarian = null,
                brand = brand,
            )
        }

        private data class ParsedNutrients(
            val kcal: Double?,
            val protein: Double?,
            val carbs: Double?,
            val fat: Double?,
            val fibre: Double?,
            val sugar: Double?,
            val sodiumMg: Double?,
        )

        private data class Observed(val value: Double, val unit: String)

        private fun readNutrients(array: JSONArray?): ParsedNutrients? {
            if (array == null) return null
            val byId = HashMap<Int, Observed>()
            var energyKcal: Double? = null
            var energyKj: Double? = null
            for (i in 0 until array.length()) {
                val n = array.optJSONObject(i) ?: continue
                val id = n.optInt("nutrientId", -1)
                if (id < 0) continue
                val value = when {
                    n.has("value") && !n.isNull("value") -> n.optDouble("value", Double.NaN)
                    n.has("amount") && !n.isNull("amount") -> n.optDouble("amount", Double.NaN)
                    else -> Double.NaN
                }
                if (value.isNaN() || value.isInfinite()) continue
                val unit = n.optString("unitName").trim().lowercase()
                // FDC sometimes reports nutrient 1008 with unit kJ; trust the unit over the id.
                if (id == ENERGY_KCAL || id == ENERGY_ATWATER_GENERAL || id == ENERGY_ATWATER_SPECIFIC) {
                    if (unit == "kj") {
                        if (energyKj == null) energyKj = value
                    } else if (unit == "kcal" || unit.isEmpty()) {
                        if (energyKcal == null) energyKcal = value
                    }
                    continue
                }
                if (id == ENERGY_KJ && unit == "kj") {
                    if (energyKj == null) energyKj = value
                    continue
                }
                if (!byId.containsKey(id)) byId[id] = Observed(value, unit)
            }
            fun value(id: Int, unit: String): Double? = byId[id]?.takeIf { it.unit == unit || it.unit.isEmpty() }?.value

            val kcal = energyKcal ?: energyKj?.let { it / 4.184 }
            // Sodium is mg per 100 g in FDC; accept grams too just in case and convert to mg.
            val sodium = value(SODIUM, "mg") ?: value(SODIUM, "g")?.times(1000.0)
            return ParsedNutrients(
                kcal = kcal,
                protein = value(PROTEIN, "g"),
                carbs = value(CARBS, "g"),
                fat = value(FAT, "g"),
                fibre = value(FIBER, "g"),
                sugar = value(SUGARS_TOTAL, "g") ?: value(SUGARS_NLEA, "g"),
                sodiumMg = sodium,
            )
        }
    }
}
