package com.nutritrack.ai.data.remote

import com.nutritrack.ai.data.FoodSource
import com.nutritrack.ai.data.local.FoodEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

/**
 * Client for Open Food Facts, the free open database of packaged food products
 * (https://openfoodfacts.github.io/openfoodfacts-server/api/). No API key is needed.
 *
 * Search results carry per-100 g nutriments. Products missing energy or any of the three main
 * macros are skipped rather than filling the gaps with zeros.
 */
class OpenFoodFactsClient(private val http: HttpJsonClient) {

    suspend fun search(query: String, page: Int, pageSize: Int = PAGE_SIZE): ExternalPage = withContext(Dispatchers.IO) {
        val body = http.get(buildUrl(query, page, pageSize))
        parseOpenFoodFactsResponse(body, page, pageSize)
    }

    private fun buildUrl(query: String, page: Int, pageSize: Int): String {
        val encoded = URLEncoder.encode(query, "UTF-8").replace("+", "%20")
        return "$BASE_URL?search_terms=$encoded&search_simple=1&action=process&json=1" +
            "&page=$page&page_size=$pageSize&fields=$FIELDS"
    }

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/cgi/search.pl"
        const val PAGE_SIZE = 20
        private const val FIELDS = "code,product_name,product_name_en,generic_name,brands,nutriments,image_front_small_url,serving_size"

        /** Parses an Open Food Facts search response into per-100 g food records. */
        fun parseOpenFoodFactsResponse(body: String, page: Int, pageSize: Int = PAGE_SIZE): ExternalPage {
            val root = JSONObject(body)
            val products = root.optJSONArray("products") ?: JSONArray()
            val count = root.optInt("count", 0)
            val items = ArrayList<FoodEntity>(products.length())
            for (i in 0 until products.length()) {
                val product = products.optJSONObject(i) ?: continue
                val food = parseProduct(product) ?: continue
                items += food
            }
            val hasMore = if (count > 0) page * pageSize < count else products.length() >= pageSize
            return ExternalPage(items = items, page = page, hasMore = hasMore)
        }

        private fun parseProduct(product: JSONObject): FoodEntity? {
            val code = product.optString("code").trim()
            if (code.isEmpty()) return null
            val rawName = product.optString("product_name").trim().ifEmpty { product.optString("product_name_en").trim() }
                .ifEmpty { product.optString("generic_name").trim() }
            val name = ExternalNames.displayName(rawName)
            if (name.length < 2) return null
            val brand = product.optString("brands").substringBefore(',').trim().ifBlank { null }
            val nutriments = product.optJSONObject("nutriments") ?: return null

            fun number(key: String): Double? {
                if (!nutriments.has(key) || nutriments.isNull(key)) return null
                val v = nutriments.optDouble(key, Double.NaN)
                return if (v.isNaN() || v.isInfinite()) null else v
            }

            // energy-kcal_100g is kcal; energy_100g is kJ (older products only have this).
            val kcal = number("energy-kcal_100g") ?: number("energy_100g")?.let { it / 4.184 }
            val protein = number("proteins_100g")
            val carbs = number("carbohydrates_100g")
            val fat = number("fat_100g")
            val kcalSane = ExternalNames.sane(kcal, 900.0) ?: return null
            val proteinSane = ExternalNames.sane(protein, 100.0) ?: return null
            val carbsSane = ExternalNames.sane(carbs, 100.0) ?: return null
            val fatSane = ExternalNames.sane(fat, 100.0) ?: return null
            // OFF reports sodium in grams per 100 g; the app stores milligrams.
            val sodiumMg = ExternalNames.sane(number("sodium_100g"), 100.0)?.times(1000.0)
            val imageUrl = product.optString("image_front_small_url").trim().takeIf { it.startsWith("http") }

            return FoodEntity(
                name = name,
                category = ExternalCategoryMapper.map(
                    name = listOfNotNull(name, brand).joinToString(" "),
                    branded = true,
                ),
                caloriesPer100g = kcalSane,
                proteinPer100g = proteinSane,
                carbsPer100g = carbsSane,
                fatPer100g = fatSane,
                fibrePer100g = ExternalNames.sane(number("fiber_100g"), 100.0),
                sugarPer100g = ExternalNames.sane(number("sugars_100g"), 100.0),
                sodiumMgPer100g = sodiumMg,
                source = FoodSource.OPEN_FOOD_FACTS,
                sourceId = code,
                isCustom = false,
                // Open Food Facts does not reliably label veg/non-veg, so we never guess.
                isVegetarian = null,
                brand = brand,
                imageUrl = imageUrl,
            )
        }
    }
}
