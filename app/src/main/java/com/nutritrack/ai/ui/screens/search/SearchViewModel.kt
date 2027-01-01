package com.nutritrack.ai.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.ai.data.FoodCategories
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.data.remote.ExternalFoodSearchService
import com.nutritrack.ai.data.remote.friendlyNetworkError
import com.nutritrack.ai.domain.DietFilter
import com.nutritrack.ai.domain.FoodSearch
import com.nutritrack.ai.domain.InputValidation
import com.nutritrack.ai.domain.MealType
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val category: String = FoodCategories.ALL,
    val diet: DietFilter = DietFilter.ALL,
    val categories: List<String> = listOf(FoodCategories.ALL),
    val localResults: List<FoodEntity> = emptyList(),
    val recentFoods: List<FoodEntity> = emptyList(),
    val frequentFoods: List<FoodEntity> = emptyList(),
    /** Everything loaded from online databases for the current query (cached locally with ids). */
    val onlineItems: List<FoodEntity> = emptyList(),
    /** Online items that are not already visible in [localResults]. */
    val onlineVisible: List<FoodEntity> = emptyList(),
    val onlineLoading: Boolean = false,
    val onlineLoadingMore: Boolean = false,
    val onlineError: String? = null,
    val onlineSearched: Boolean = false,
    val onlineHasMore: Boolean = false,
    val onlineQuery: String = "",
    val onlineProviders: Int = 0,
    val meal: MealType = MealType.SNACKS,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val origin: String = "tab",
) {
    val hasQuery: Boolean get() = query.isNotBlank()
    val showDiscoveryShelves: Boolean
        get() = query.isBlank() && category == FoodCategories.ALL && diet == DietFilter.ALL
    val canSearchOnline: Boolean get() = FoodSearch.canSearchOnline(query)
    val onlineBusy: Boolean get() = onlineLoading || onlineLoadingMore
    val showOnlineSection: Boolean
        get() = onlineLoading || onlineLoadingMore || onlineError != null || onlineSearched || onlineItems.isNotEmpty()
}

data class CustomFoodUiState(
    val isSaving: Boolean = false,
    val error: String? = null,
)

sealed interface SearchEvent {
    /** A custom food was saved; open the portion screen for it. */
    data class OpenPortion(val food: FoodEntity) : SearchEvent
}

private data class OnlineData(
    val query: String = "",
    val items: List<FoodEntity> = emptyList(),
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val searched: Boolean = false,
    val hasMore: Boolean = false,
    val page: Int = 0,
    val providersResponded: Int = 0,
)

/**
 * Universal food search.
 *
 * Priority: the local Room library (built-in + previously cached online foods + custom foods)
 * is always searched first and instantly. Only when nothing local matches the typed query does
 * the view model ask the free online databases (USDA FoodData Central and Open Food Facts);
 * results are cached back into Room and shown with their source badge. If the network is down
 * the local results stay usable and the online section explains the failure with a retry action.
 */
class SearchViewModel(
    private val repository: NutriRepository,
    private val externalSearch: ExternalFoodSearchService,
    initialMeal: MealType,
    dateEpochDay: Long,
    origin: String,
    initialQuery: String = "",
) : ViewModel() {

    private val query = MutableStateFlow(initialQuery.trim().take(MAX_QUERY_LENGTH))
    private val category = MutableStateFlow(FoodCategories.ALL)
    private val diet = MutableStateFlow(DietFilter.ALL)
    private val online = MutableStateFlow(OnlineData())
    private val customState = MutableStateFlow(CustomFoodUiState())

    private val _events = Channel<SearchEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val customUiState: StateFlow<CustomFoodUiState> = customState.asStateFlow()

    @Volatile
    private var latestFoods: List<FoodEntity> = emptyList()
    private var autoSearchJob: Job? = null
    private var onlineJob: Job? = null

    private val filters = combine(query, category, diet) { q, c, d -> Triple(q, c, d) }

    val uiState: StateFlow<SearchUiState> = combine(
        repository.foods,
        repository.recentFoods,
        repository.frequentFoods,
        filters,
        online,
    ) { foods, recent, frequent, (q, selectedCategory, selectedDiet), onlineData ->
        val categories = buildList {
            add(FoodCategories.ALL)
            FoodCategories.ORDER.forEach { cat ->
                if (cat == FoodCategories.CUSTOM || foods.any { it.category == cat }) add(cat)
            }
        }
        // If the active category disappears (for example after data changes), fall back to All.
        val activeCategory = if (selectedCategory in categories) selectedCategory else FoodCategories.ALL
        val local = FoodSearch.search(foods, q, activeCategory, selectedDiet)
        val localIds = local.mapTo(HashSet()) { it.id }
        val onlineVisible = if (onlineData.query == q.trim().lowercase()) {
            onlineData.items.filter { it.id !in localIds }
        } else {
            emptyList()
        }
        SearchUiState(
            isLoading = false,
            query = q,
            category = activeCategory,
            diet = selectedDiet,
            categories = categories,
            localResults = local,
            recentFoods = recent,
            frequentFoods = frequent,
            onlineItems = onlineData.items,
            onlineVisible = onlineVisible,
            onlineLoading = onlineData.loading,
            onlineLoadingMore = onlineData.loadingMore,
            onlineError = onlineData.error,
            onlineSearched = onlineData.searched,
            onlineHasMore = onlineData.hasMore,
            onlineQuery = onlineData.query,
            onlineProviders = onlineData.providersResponded,
            meal = initialMeal,
            dateEpochDay = dateEpochDay,
            origin = origin,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(query = query.value, meal = initialMeal, dateEpochDay = dateEpochDay, origin = origin),
    )

    init {
        // Keep a non-observing copy of the library so auto-search can decide without waiting for the UI.
        viewModelScope.launch {
            repository.foods.collect { latestFoods = it }
        }
        if (query.value.trim().length >= 2) {
            viewModelScope.launch {
                // Wait for the first library emission (seeding may still be finishing), then decide.
                val foods = repository.foods.first()
                if (latestFoods.isEmpty()) latestFoods = foods
                maybeAutoSearch(delayMs = 350)
            }
        }
    }

    fun onQueryChange(value: String) {
        val next = value.replace('\n', ' ').take(MAX_QUERY_LENGTH)
        if (next == query.value) return
        query.value = next
        // Results that belonged to the previous query are no longer valid.
        autoSearchJob?.cancel()
        onlineJob?.cancel()
        online.value = OnlineData()
        maybeAutoSearch()
    }

    fun clearQuery() = onQueryChange("")

    fun onCategorySelected(value: String) {
        category.value = value
    }

    fun onDietSelected(value: DietFilter) {
        diet.value = value
    }

    /** Marks the picked food as recently used and lets the caller navigate to the portion screen. */
    fun onFoodPicked(food: FoodEntity) {
        if (food.id <= 0L) return
        viewModelScope.launch { runCatching { repository.markRecentSearched(food.id) } }
    }

    /** Manual "Search online" / "Retry" action; always restarts from page 1. */
    fun onSearchOnline() {
        val q = query.value.trim()
        if (!FoodSearch.canSearchOnline(q)) return
        autoSearchJob?.cancel()
        startOnlineSearch(rawQuery = q, page = 1, append = false)
    }

    fun onLoadMoreOnline() {
        val q = query.value.trim()
        if (!FoodSearch.canSearchOnline(q)) return
        val current = online.value
        if (current.loading || current.loadingMore) return
        if (current.query != q.lowercase()) {
            onSearchOnline()
            return
        }
        if (!current.hasMore || current.page <= 0) return
        startOnlineSearch(rawQuery = q, page = current.page + 1, append = true)
    }

    /**
     * Schedules an online search only when the local library has no match at all for the query.
     * A short debounce keeps typing from firing a request per keystroke.
     */
    private fun maybeAutoSearch(delayMs: Long = 400) {
        val q = query.value.trim()
        if (!FoodSearch.canSearchOnline(q)) return
        autoSearchJob?.cancel()
        autoSearchJob = viewModelScope.launch {
            delay(delayMs)
            val currentQ = query.value.trim()
            if (!currentQ.equals(q, ignoreCase = true)) return@launch
            val localMatch = latestFoods.any { FoodSearch.score(it, currentQ) > 0 }
            if (localMatch) return@launch
            val existing = online.value
            if (existing.query == currentQ.lowercase() && (existing.searched || existing.loading)) return@launch
            startOnlineSearch(rawQuery = currentQ, page = 1, append = false)
        }
    }

    private fun startOnlineSearch(rawQuery: String, page: Int, append: Boolean) {
        val key = rawQuery.lowercase()
        onlineJob?.cancel()
        onlineJob = viewModelScope.launch {
            online.update { prev ->
                val base = if (prev.query == key) prev else OnlineData(query = key)
                if (append) base.copy(loadingMore = true, error = null) else OnlineData(query = key, loading = true)
            }
            try {
                val result = externalSearch.search(rawQuery, page)
                // Cache first so the results are searchable offline next time.
                val stored = repository.cacheExternalFoods(result.page.items)
                if (query.value.trim().lowercase() != key) return@launch
                online.update { prev ->
                    val current = if (prev.query == key) prev else OnlineData(query = key)
                    current.copy(
                        items = if (append) (current.items + stored).distinctBy { it.id } else stored,
                        loading = false,
                        loadingMore = false,
                        error = null,
                        searched = true,
                        hasMore = result.page.hasMore,
                        page = result.page.page,
                        providersResponded = result.providersResponded,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (query.value.trim().lowercase() == key) {
                    online.update { prev ->
                        val current = if (prev.query == key) prev else OnlineData(query = key)
                        current.copy(
                            loading = false,
                            loadingMore = false,
                            error = friendlyNetworkError(e),
                            searched = true,
                            hasMore = false,
                        )
                    }
                }
            }
        }
    }

    /**
     * Validates and saves a user-entered custom food (values per 100 g). On success the food is
     * stored in Room as CUSTOM, marked recent, and an [SearchEvent.OpenPortion] is emitted.
     */
    fun createCustomFood(
        name: String,
        calories: String,
        protein: String,
        carbs: String,
        fat: String,
        fibre: String,
    ) {
        if (customState.value.isSaving) return
        val trimmedName = name.trim()
        val kcal = InputValidation.parseFoodCalories(calories)
        val proteinValue = InputValidation.parseFoodMacro(protein)
        val carbsValue = InputValidation.parseFoodMacro(carbs)
        val fatValue = InputValidation.parseFoodMacro(fat)
        val fibreValue = InputValidation.parseOptionalFoodMacro(fibre)
        val validationError = when {
            !InputValidation.isValidName(trimmedName, 60) -> "Enter a food name (up to 60 characters)."
            kcal == null -> "Enter calories per 100 g as a number from 0 to 900."
            proteinValue == null -> "Enter protein per 100 g (0–100 g)."
            carbsValue == null -> "Enter carbohydrate per 100 g (0–100 g)."
            fatValue == null -> "Enter fat per 100 g (0–100 g)."
            fibre.isNotBlank() && fibreValue == null -> "Fibre must be between 0 and 100 g, or left blank."
            else -> null
        }
        if (validationError != null) {
            customState.value = CustomFoodUiState(error = validationError)
            return
        }
        viewModelScope.launch {
            customState.value = CustomFoodUiState(isSaving = true)
            try {
                val saved = repository.createCustomFood(
                    name = trimmedName,
                    caloriesPer100g = kcal!!,
                    proteinPer100g = proteinValue!!,
                    carbsPer100g = carbsValue!!,
                    fatPer100g = fatValue!!,
                    fibrePer100g = fibreValue,
                )
                repository.markRecentSearched(saved.id)
                customState.value = CustomFoodUiState()
                _events.send(SearchEvent.OpenPortion(saved))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                customState.value = CustomFoodUiState(error = "Couldn't save your custom food. Please try again.")
            }
        }
    }

    fun clearCustomError() {
        customState.update { if (it.error != null) it.copy(error = null) else it }
    }

    companion object {
        const val MAX_QUERY_LENGTH = 60
    }
}
