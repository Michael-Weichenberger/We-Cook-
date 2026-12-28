package com.example.wecook.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.example.wecook.ui.theme.LocalAccentColors

private const val RECIPE_ROUTE = "recipe"

/** Die beiden Ziele der schwebenden Leiste. */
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
    // Während die Leiste ausblendet, zeigt sie weiter das zuletzt gewählte Ziel.
    val lastTopLevel = remember { mutableStateOf(TopLevelDestination.DISCOVER) }
    SideEffect { currentTopLevel?.let { lastTopLevel.value = it } }
    val background = MaterialTheme.colorScheme.background

    // Die Fläche setzt Grund und Textfarbe für alles darunter.
    Surface(modifier = Modifier.fillMaxSize(), color = background) {
    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.DISCOVER.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(160)) },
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
                // Das Rezept gleitet von unten herein und wieder hinaus.
                enterTransition = { slideInVertically(tween(320)) { it / 10 } + fadeIn(tween(320)) },
                popExitTransition = { slideOutVertically(tween(220)) { it / 10 } + fadeOut(tween(220)) },
            ) {
                DetailScreen(onBack = { navController.popBackStack() })
            }
        }
        AnimatedVisibility(
            visible = currentTopLevel != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            // Der Inhalt läuft unter der Leiste durch und verblasst zum Rand hin.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, background)))
                    .navigationBarsPadding()
                    .padding(top = 20.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                FloatingNavigationBar(
                    current = currentTopLevel ?: lastTopLevel.value,
                    onSelect = { navController.navigateToTopLevel(it) },
                )
            }
        }
    }
    }
}

/** Die Leiste als Pille, die über dem Inhalt schwebt. Das gewählte Ziel ist hell gefüllt. */
@Composable
private fun FloatingNavigationBar(
    current: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalAccentColors.current
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = accents.bar,
        contentColor = accents.onBar,
        border = BorderStroke(1.dp, accents.onBar.copy(alpha = 0.14f)),
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier
                .padding(6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TopLevelDestination.entries.forEach { destination ->
                val selected = destination == current
                val container by animateColorAsState(
                    targetValue = if (selected) accents.barSelected else Color.Transparent,
                    label = "container",
                )
                val content by animateColorAsState(
                    targetValue = if (selected) accents.onBarSelected else accents.onBar,
                    label = "content",
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(container)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(destination) })
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(destination.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = content)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(destination.label),
                        style = MaterialTheme.typography.labelLarge,
                        color = content,
                    )
                }
            }
        }
    }
}
