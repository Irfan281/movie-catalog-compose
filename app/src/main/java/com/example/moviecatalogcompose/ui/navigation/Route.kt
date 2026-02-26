package com.example.moviecatalogcompose.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Route {
    @Serializable
    data object Home : Route()
    
    @Serializable
    data object Favorites : Route()
    
    @Serializable
    data class Detail(val movieId: Int) : Route()
}

@Serializable
enum class BottomNavItem {
    HOME,
    FAVORITES
}
