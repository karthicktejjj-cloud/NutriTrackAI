package com.nutritrack.ai.domain

import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.local.FoodEntity
import java.util.Locale
import kotlin.math.max

/** Diet filter for the food search. Unknown vegetarian status only appears under "All". */
enum class DietFilter(val label: String) {
    ALL("All"),
    VEG("Veg"),
    NON_VEG("Non-veg"),
}

/**
 * Local food search and ranking. Handles partial words, aliases and small spelling mistakes
 * (for example "biriyani" -> "Biryani", "panner" -> "Paneer") without needing any network.
 */
object FoodSearch {

    private const val FUZZY_TOKEN_THRESHOLD = 0.72
    private const val FUZZY_WORD_THRESHOLD = 0.74
    private val MULTI_SPACE = Regex("\\s+")

    fun normalize(text: String): String =
        text.lowercase(Locale.ROOT)
            .map { if (it.isLetterOrDigit()) it else ' ' }
            .joinToString("")
            .replace(MULTI_SPACE, " ")
            .trim()

    private fun aliasList(food: FoodEntity): List<String> =
        food.aliases.orEmpty().split(';', ',').map { it.trim() }.filter { it.isNotEmpty() }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val substitution = previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, substitution)
            }
            val swap = previous
            previous = current
            current = swap
        }
        return previous[b.length]
    }

    fun similarity(a: String, b: String): Double {
        if (a.isEmpty() && b.isEmpty()) return 1.0
        if (a.isEmpty() || b.isEmpty()) return 0.0
        return 1.0 - levenshtein(a, b).toDouble() / max(a.length, b.length)
    }

    private fun tokenSimilarity(queryToken: String, nameToken: String): Double {
        if (nameToken.startsWith(queryToken)) return 1.0
        if (queryToken.length < 4) return 0.0
        val direct = similarity(queryToken, nameToken)
        val prefix = similarity(queryToken, nameToken.take(minOf(nameToken.length, queryToken.length + 1)))
        return max(direct, prefix * 0.97)
    }

    /** Relevance of [food] for [query]; 0 means "do not show". Higher is better. */
    fun score(food: FoodEntity, query: String): Int {
        val q = normalize(query)
        if (q.isEmpty()) return 100
        val tokens = q.split(' ').filter { it.isNotEmpty() }
        val compactQuery = q.replace(" ", "")
        val names = buildList {
            add(food.name)
            addAll(aliasList(food))
        }
        var best = 0
        for (raw in names) {
            val name = normalize(raw)
            if (name.isEmpty()) continue
            val compactName = name.replace(" ", "")
            val nameTokens = name.split(' ').filter { it.isNotEmpty() }
            var score = when {
                name == q -> 100
                compactName == compactQuery -> 96
                name.startsWith(q) -> 88
                compactName.startsWith(compactQuery) -> 84
                name.contains(q) -> 74
                compactName.contains(compactQuery) -> 70
                else -> 0
            }
            if (score == 0 && tokens.all { token -> nameTokens.any { it.startsWith(token) || it.contains(token) } }) {
                score = 62
            }
            if (score == 0) {
                // Typo tolerance: every query word must be close to some word in the food name.
                val worst = tokens.minOf { token -> nameTokens.maxOf { nt -> tokenSimilarity(token, nt) } }
                if (worst >= FUZZY_TOKEN_THRESHOLD) {
                    score = 48
                }
            }
            if (score == 0 && compactQuery.length >= 4) {
                val whole = similarity(compactQuery, compactName)
                if (whole >= FUZZY_WORD_THRESHOLD) score = 44
            }
            // Short names win ties: "Apple" should sit above "Apple pie" for the query "apple".
            if (score > 0) score += (10 - minOf(10, name.length / 8))
            if (score > best) best = score
        }
        return best
    }

    fun matchesDiet(food: FoodEntity, diet: DietFilter): Boolean = when (diet) {
        DietFilter.ALL -> true
        DietFilter.VEG -> food.isVegetarian == true
        DietFilter.NON_VEG -> food.isVegetarian == false
    }

    /**
     * Filters by category and diet, ranks by relevance (or alphabetically when the query is blank).
     * The full result list is returned so the caller can show a total count.
     */
    fun search(foods: List<FoodEntity>, query: String, category: String, diet: DietFilter): List<FoodEntity> {
        val q = query.trim()
        val eligible = foods.asSequence()
            .filter { category == FoodCategories.ALL || it.category == category }
            .filter { matchesDiet(it, diet) }
        if (q.isEmpty()) {
            return eligible
                .sortedWith(compareByDescending<FoodEntity> { it.isCustom }.thenBy { it.name.lowercase(Locale.ROOT) })
                .toList()
        }
        return eligible
            .map { it to score(it, q) }
            .filter { it.second > 0 }
            .sortedWith(
                compareByDescending<Pair<FoodEntity, Int>> { it.second }
                    .thenBy { it.first.name.length }
                    .thenBy { it.first.name.lowercase(Locale.ROOT) },
            )
            .map { it.first }
            .toList()
    }

    /** True when the query is too generic/short to be worth sending to online databases. */
    fun canSearchOnline(query: String): Boolean = normalize(query).length >= 2
}
