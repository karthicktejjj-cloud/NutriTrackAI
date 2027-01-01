package com.nutritrack.ai.ui.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ui.screens.dashboard.DashboardScreen
import com.nutritrack.ai.ui.screens.diary.DiaryScreen
import com.nutritrack.ai.ui.screens.plan.PlanScreen
import com.nutritrack.ai.ui.screens.portion.PortionScreen
import com.nutritrack.ai.ui.screens.scanner.ScannerScreen
import com.nutritrack.ai.ui.screens.search.SearchScreen
import com.nutritrack.ai.ui.screens.weight.WeightScreen
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.ThemeMode
import java.time.LocalDate

/** The five destinations reachable from the bottom dock. */
enum class TopLevelDestination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    DIARY("diary", "Diary", Icons.AutoMirrored.Rounded.ReceiptLong),
    SCAN("scan", "Scan", Icons.Rounded.CameraAlt),
    WEIGHT("weight", "Weight", Icons.Rounded.MonitorWeight),
    PLAN("plan", "Plan", Icons.Rounded.TrackChanges),
}

private const val SEARCH_ROUTE = "search?meal={meal}&date={date}&origin={origin}&q={q}"
private const val PORTION_ROUTE = "portion?foodId={foodId}&logId={logId}&meal={meal}&date={date}&origin={origin}"

private fun searchRoute(
    meal: MealType,
    date: LocalDate,
    origin: String = "tab",
    query: String = "",
): String = "search?meal=${meal.name}&date=${date.toEpochDay()}&origin=$origin&q=${Uri.encode(query)}"

private fun portionRoute(
    foodId: Long,
    meal: MealType,
    date: LocalDate,
    origin: String = "tab",
    logId: Long = 0L,
): String = "portion?foodId=$foodId&logId=$logId&meal=${meal.name}&date=${date.toEpochDay()}&origin=$origin"

@Composable
fun NutriTrackNavHost(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentTopLevel = TopLevelDestination.entries.firstOrNull { top ->
        destination?.route == top.route
    }
    val showBottomBar = destination == null || currentTopLevel != null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                NutriBottomBar(
                    selected = currentTopLevel,
                    onSelect = { navController.navigateToTopLevel(it) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            composable(TopLevelDestination.HOME.route) {
                DashboardScreen(
                    onNavigateToDiary = { navController.navigateToTopLevel(TopLevelDestination.DIARY) },
                    onNavigateToWeight = { navController.navigateToTopLevel(TopLevelDestination.WEIGHT) },
                    onNavigateToPlan = { navController.navigateToTopLevel(TopLevelDestination.PLAN) },
                    onAddFood = { meal -> navController.navigate(searchRoute(meal, LocalDate.now())) },
                )
            }
            composable(TopLevelDestination.DIARY.route) {
                DiaryScreen(
                    onAddFood = { meal, date -> navController.navigate(searchRoute(meal, date)) },
                    onEditEntry = { log ->
                        navController.navigate(
                            portionRoute(
                                foodId = log.foodId ?: 0L,
                                meal = MealType.fromKey(log.mealType),
                                date = LocalDate.ofEpochDay(log.dateEpochDay),
                                origin = "tab",
                                logId = log.id,
                            ),
                        )
                    },
                )
            }
            composable(TopLevelDestination.SCAN.route) {
                ScannerScreen(
                    onOpenFood = { meal, query ->
                        navController.navigate(
                            searchRoute(meal, LocalDate.now(), origin = "scan", query = query),
                        )
                    },
                )
            }
            composable(TopLevelDestination.WEIGHT.route) {
                WeightScreen()
            }
            composable(TopLevelDestination.PLAN.route) {
                PlanScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                )
            }
            composable(
                route = SEARCH_ROUTE,
                arguments = listOf(
                    navArgument("meal") {
                        type = NavType.StringType
                        defaultValue = MealType.SNACKS.name
                    },
                    navArgument("date") {
                        type = NavType.LongType
                        defaultValue = LocalDate.now().toEpochDay()
                    },
                    navArgument("origin") {
                        type = NavType.StringType
                        defaultValue = "tab"
                    },
                    navArgument("q") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
            ) { entry ->
                val meal = MealType.fromKey(entry.arguments?.getString("meal"))
                val date = LocalDate.ofEpochDay(entry.arguments?.getLong("date") ?: LocalDate.now().toEpochDay())
                val origin = entry.arguments?.getString("origin") ?: "tab"
                val query = entry.arguments?.getString("q").orEmpty()
                SearchScreen(
                    meal = meal,
                    date = date,
                    origin = origin,
                    initialQuery = query,
                    onBack = { navController.popBackStack() },
                    onFoodSelected = { food ->
                        navController.navigate(portionRoute(food.id, meal, date, origin))
                    },
                )
            }
            composable(
                route = PORTION_ROUTE,
                arguments = listOf(
                    navArgument("foodId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("logId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("meal") {
                        type = NavType.StringType
                        defaultValue = MealType.SNACKS.name
                    },
                    navArgument("date") {
                        type = NavType.LongType
                        defaultValue = LocalDate.now().toEpochDay()
                    },
                    navArgument("origin") {
                        type = NavType.StringType
                        defaultValue = "tab"
                    },
                ),
            ) { entry ->
                val foodId = entry.arguments?.getLong("foodId") ?: 0L
                val logId = entry.arguments?.getLong("logId") ?: 0L
                val meal = MealType.fromKey(entry.arguments?.getString("meal"))
                val date = LocalDate.ofEpochDay(entry.arguments?.getLong("date") ?: LocalDate.now().toEpochDay())
                val origin = entry.arguments?.getString("origin") ?: "tab"
                PortionScreen(
                    foodId = foodId,
                    logId = logId,
                    meal = meal,
                    date = date,
                    origin = origin,
                    onBack = { navController.popBackStack() },
                    onDone = {
                        when {
                            // Scanner flow ends on the Diary tab so the new entry is visible.
                            origin == "scan" -> navController.navigateToTopLevel(TopLevelDestination.DIARY)
                            // New entry from search: skip the search screen and return to its origin.
                            logId == 0L -> {
                                val popped = navController.popBackStack(SEARCH_ROUTE, inclusive = true)
                                if (!popped) navController.popBackStack()
                            }
                            // Editing an existing diary entry: simply return to the diary.
                            else -> navController.popBackStack()
                        }
                    },
                )
            }
        }
    }
}

private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun NutriBottomBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
) {
    val extended = NutriTheme.colors
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val lift = if (extended.isDark) {
        Modifier
    } else {
        Modifier.shadow(elevation = 8.dp, shape = shape, clip = false)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .then(lift),
        shape = shape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopLevelDestination.entries.forEach { dest ->
                val isSelected = dest == selected
                val tint = if (isSelected) extended.accentText else scheme.onSurfaceVariant
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) extended.accentContainer else scheme.surface)
                        .selectable(
                            selected = isSelected,
                            onClick = { onSelect(dest) },
                            role = Role.Tab,
                        )
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (dest == TopLevelDestination.SCAN) {
                        // The scanner keeps a camera disc so it stands out without being decorative.
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) scheme.primary else extended.accentContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = null,
                                tint = if (isSelected) scheme.onPrimary else extended.accentText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = tint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
