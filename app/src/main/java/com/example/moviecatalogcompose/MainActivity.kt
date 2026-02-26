package com.example.moviecatalogcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.moviecatalogcompose.ui.detail.DetailScreen
import com.example.moviecatalogcompose.ui.favorite.FavoriteScreen
import com.example.moviecatalogcompose.ui.home.HomeScreen
import com.example.moviecatalogcompose.ui.navigation.Route
import com.example.moviecatalogcompose.ui.theme.MoviecatalogcomposeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlin.reflect.typeOf

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoviecatalogcomposeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieCatalogAppContent()
                }
            }
        }
    }
}

@Composable
fun MovieCatalogAppContent() {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Favorites
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry = navController.currentBackStackEntryAsState().value
            val currentDestination = navBackStackEntry?.destination
            
            // Only show bottom nav on main screens
            val showBottomNav = bottomNavItems.any { 
                currentDestination?.hierarchy?.any { dest ->
                    dest.route?.contains(it.route::class.qualifiedName ?: "") == true
                } == true
            }
            
            if (showBottomNav) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route?.contains(item.route::class.qualifiedName ?: "") == true
                        } == true
                        
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = Route.Home
            ) {
                composable<Route.Home> {
                    HomeScreen(
                        onMovieClick = { movieId ->
                            navController.navigate(Route.Detail(movieId))
                        }
                    )
                }
                composable<Route.Favorites> {
                    FavoriteScreen(
                        onMovieClick = { movieId ->
                            navController.navigate(Route.Detail(movieId))
                        }
                    )
                }
                composable<Route.Detail> {
                    DetailScreen(
                        onBackClick = {
                            navController.navigateUp()
                        }
                    )
                }
            }
        }
    }
}

sealed class BottomNavItem(
    val route: Route,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
) {
    data object Home : BottomNavItem(
        route = Route.Home,
        icon = Icons.Default.Home,
        label = "Home"
    )
    data object Favorites : BottomNavItem(
        route = Route.Favorites,
        icon = Icons.Default.Favorite,
        label = "Favorites"
    )
}
