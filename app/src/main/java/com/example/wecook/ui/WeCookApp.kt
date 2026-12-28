package com.example.wecook.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wecook.R
import com.example.wecook.ui.detail.DetailScreen
import com.example.wecook.ui.detail.DetailViewModel
import com.example.wecook.ui.discover.DiscoverScreen
import com.example.wecook.ui.favorites.FavoritesScreen

private const val RECIPE_ROUTE = "recipe"

/** Die beiden Ziele der unteren Leiste. */
private enum class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector,
) {
    DISCOVER("discover", R.string.nav_discover, Icons.Filled.Search),
    FAVORITES("favorites", R.string.nav_favorites, Icons.Filled.Favorite),
}

/** Wechselt zwischen den Hauptzielen, ohne dass sich Einträge im Verlauf stapeln. */
private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun WeCookApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentTopLevel = TopLevelDestination.entries.firstOrNull { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentTopLevel != null) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp) {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = destination == currentTopLevel,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val bottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.DISCOVER.route,
            // Die Leiste deckt den unteren Rand schon ab. Die Screens kümmern sich selbst
            // um die Statusleiste und dürfen den unteren Abstand nicht doppelt zählen.
            modifier = Modifier
                .padding(bottomPadding)
                .consumeWindowInsets(bottomPadding),
        ) {
            composable(TopLevelDestination.DISCOVER.route) {
                DiscoverScreen(onRecipeClick = { id -> navController.navigate("$RECIPE_ROUTE/$id") })
            }
            composable(TopLevelDestination.FAVORITES.route) {
                FavoritesScreen(
                    onRecipeClick = { id -> navController.navigate("$RECIPE_ROUTE/$id") },
                    onDiscoverClick = { navController.navigateToTopLevel(TopLevelDestination.DISCOVER) },
                )
            }
            composable(
                route = "$RECIPE_ROUTE/{${DetailViewModel.RECIPE_ID_ARG}}",
                arguments = listOf(navArgument(DetailViewModel.RECIPE_ID_ARG) { type = NavType.IntType }),
            ) {
                DetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
