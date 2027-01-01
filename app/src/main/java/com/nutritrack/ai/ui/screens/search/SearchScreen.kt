@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.nutritrack.ai.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.local.FoodEntity
import com.nutritrack.ai.domain.DietFilter
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.ChoiceChip
import com.nutritrack.ai.ui.components.SectionHeader
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.nutriFieldColors
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.relativeDayLabel
import java.time.LocalDate

/**
 * Universal food search: local library first (built-in, cached online, custom), online databases
 * only when nothing local matches, plus filters, shelves and the custom-food entry point.
 */
@Composable
fun SearchScreen(
    meal: MealType,
    date: LocalDate,
    origin: String,
    initialQuery: String,
    onBack: () -> Unit,
    onFoodSelected: (FoodEntity) -> Unit,
    viewModel: SearchViewModel = viewModel(
        factory = AppViewModelProvider.searchFactory(
            meal = meal,
            dateEpochDay = date.toEpochDay(),
            origin = origin,
            initialQuery = initialQuery,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val customState by viewModel.customUiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is SearchEvent.OpenPortion -> {
                    showCustomDialog = false
                    onFoodSelected(event.food)
                }
            }
        }
    }

    fun pick(food: FoodEntity) {
        keyboard?.hide()
        viewModel.onFoodPicked(food)
        onFoodSelected(food)
    }

    Box(modifier = Modifier.fillMaxSize().background(nutriScreenBackgroundBrush()).imePadding()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            SearchHeader(
                state = state,
                onBack = onBack,
                onQueryChange = viewModel::onQueryChange,
                onClearQuery = viewModel::clearQuery,
                onSearchAction = {
                    keyboard?.hide()
                    if (state.canSearchOnline) viewModel.onSearchOnline()
                },
                onDietSelected = viewModel::onDietSelected,
                onCategorySelected = viewModel::onCategorySelected,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (state.showDiscoveryShelves) {
                    if (state.recentFoods.isNotEmpty()) {
                        item(key = "recent-title") { SectionHeader(title = "Recently searched") }
                        item(key = "recent-row") {
                            FoodShelfRow(foods = state.recentFoods, onPick = ::pick)
                        }
                    }
                    if (state.frequentFoods.isNotEmpty()) {
                        item(key = "frequent-title") { SectionHeader(title = "Frequently logged") }
                        item(key = "frequent-row") {
                            FoodShelfRow(foods = state.frequentFoods, onPick = ::pick)
                        }
                    }
                    item(key = "browse-title") {
                        SectionHeader(
                            title = "Browse all foods",
                            trailing = {
                                Text(
                                    text = "${state.localResults.size} foods",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            },
                        )
                    }
                    item(key = "browse-hint") { SearchResultHint() }
                } else if (state.hasQuery) {
                    item(key = "result-count") {
                        val count = state.localResults.size
                        Text(
                            text = when {
                                count == 0 -> "No matches in your library for \"${state.query.trim()}\""
                                count == 1 -> "1 match in your library"
                                else -> "$count matches in your library"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                } else {
                    item(key = "filter-count") {
                        Text(
                            text = "${state.localResults.size} foods · ${state.category}",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }

                items(
                    items = state.localResults,
                    key = { "food-${it.id}" },
                ) { food ->
                    FoodRow(food = food, onClick = { pick(food) })
                }

                if (state.hasQuery) {
                    if (state.onlineLoading) {
                        item(key = "online-loading") {
                            OnlineStatusCard(message = "Searching USDA FoodData Central and Open Food Facts…")
                        }
                    }

                    state.onlineError?.let { error ->
                        item(key = "online-error") {
                            OnlineErrorCard(
                                message = error,
                                localCount = state.localResults.size,
                                onRetry = viewModel::onSearchOnline,
                            )
                        }
                    }

                    if (state.onlineVisible.isNotEmpty()) {
                        item(key = "online-title") {
                            OnlineSectionHeader(
                                shown = state.onlineVisible.size,
                                providers = state.onlineProviders,
                            )
                        }
                        items(
                            items = state.onlineVisible,
                            key = { "online-${it.source}-${it.id}" },
                        ) { food ->
                            FoodRow(food = food, onClick = { pick(food) })
                        }
                        if (state.onlineHasMore) {
                            item(key = "online-more") {
                                OutlinedButton(
                                    onClick = viewModel::onLoadMoreOnline,
                                    enabled = !state.onlineLoadingMore,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, extended.strongBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = scheme.surface,
                                        contentColor = extended.accentText,
                                    ),
                                ) {
                                    if (state.onlineLoadingMore) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = extended.accentText,
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Loading more…", fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("Load more online results", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    } else if (state.onlineSearched && !state.onlineLoading && state.onlineError == null) {
                        item(key = "online-empty") {
                            OnlineStatusCard(
                                message = if (state.localResults.isEmpty()) {
                                    "No matching foods found online either. Try another spelling, or create a custom food below."
                                } else {
                                    "No additional matches from the online databases."
                                },
                            )
                        }
                    } else if (!state.onlineSearched && !state.onlineLoading && state.localResults.isNotEmpty() && state.canSearchOnline) {
                        item(key = "online-manual") {
                            TextButton(onClick = viewModel::onSearchOnline) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = extended.accentText,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Search USDA & Open Food Facts for more matches",
                                    color = extended.accentText,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }

                if (state.localResults.isEmpty() && state.onlineVisible.isEmpty() && !state.onlineLoading &&
                    !state.showDiscoveryShelves && !state.hasQuery
                ) {
                    item(key = "no-filter-match") {
                        NoFilterMatchCard(
                            onClearFilters = {
                                viewModel.onCategorySelected(com.nutritrack.ai.data.FoodCategories.ALL)
                                viewModel.onDietSelected(DietFilter.ALL)
                            },
                        )
                    }
                }

                item(key = "custom-cta") {
                    CustomFoodCta(
                        hasQuery = state.hasQuery,
                        query = state.query,
                        onCreate = { showCustomDialog = true },
                    )
                }
            }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }

    if (showCustomDialog) {
        CustomFoodDialog(
            state = customState,
            onDismiss = {
                showCustomDialog = false
                viewModel.clearCustomError()
            },
            onClearError = viewModel::clearCustomError,
            onSubmit = viewModel::createCustomFood,
        )
    }
}

@Composable
private fun SearchHeader(
    state: SearchUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSearchAction: () -> Unit,
    onDietSelected: (DietFilter) -> Unit,
    onCategorySelected: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val date = LocalDate.ofEpochDay(state.dateEpochDay)
    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = scheme.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 2.dp)) {
                Text(
                    text = "Search foods",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                )
                Text(
                    text = "Adding to ${state.meal.title} · ${relativeDayLabel(date, LocalDate.now())}",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            placeholder = {
                Text(
                    text = "Search idli, biryani, paneer, pizza…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(imageVector = Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(22.dp))
            },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = onClearQuery) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(20.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = nutriFieldColors(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Diet", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(2.dp))
            DietFilter.entries.forEach { diet ->
                ChoiceChip(
                    label = diet.label,
                    selected = state.diet == diet,
                    onClick = { onDietSelected(diet) },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.categories.forEach { category ->
                ChoiceChip(
                    label = category,
                    selected = state.category == category,
                    onClick = { onCategorySelected(category) },
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun FoodShelfRow(foods: List<FoodEntity>, onPick: (FoodEntity) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        foods.forEach { food ->
            FoodShelfCard(food = food, onClick = { onPick(food) })
        }
    }
}

@Composable
private fun OnlineSectionHeader(shown: Int, providers: Int) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.padding(top = 6.dp)) {
        SectionHeader(title = "From online databases")
        Spacer(modifier = Modifier.height(2.dp))
        val sources = when (providers) {
            2 -> "USDA FoodData Central + Open Food Facts"
            1 -> "one online database"
            else -> "online databases"
        }
        Text(
            text = "$shown result${if (shown == 1) "" else "s"} from $sources · cached on this device",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnlineStatusCard(message: String) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = extended.accentText, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun OnlineErrorCard(message: String, localCount: Int, onRetry: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = extended.warningContainer,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.3f)),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Online search unavailable",
                style = MaterialTheme.typography.titleSmall,
                color = extended.warning,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (localCount > 0) {
                    "Your $localCount local match${if (localCount == 1) "" else "es"} above still work offline."
                } else {
                    "You can still browse the offline library, or create a custom food below."
                },
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = extended.warning),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Retry", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun NoFilterMatchCard(onClearFilters: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "No foods match these filters",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Try another category or diet filter.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onClearFilters) {
                Text(text = "Clear filters", color = extended.accentText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CustomFoodCta(hasQuery: Boolean, query: String, onCreate: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        shape = RoundedCornerShape(22.dp),
        color = extended.accentContainer,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.accent.copy(alpha = 0.35f)),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Can't find your food?",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (hasQuery) {
                    "No database has \"${query.trim().take(40)}\"? Add it yourself from the pack label — it's saved on this device and searchable later."
                } else {
                    "Add any dish, brand or homemade recipe yourself. It's saved on this device and marked as user-entered."
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCreate,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                ),
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Create Custom Food",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

/** Thin divider used between dense list sections. */
@Composable
fun SearchDivider(modifier: Modifier = Modifier) {
    val extended = NutriTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(extended.border),
    )
}
