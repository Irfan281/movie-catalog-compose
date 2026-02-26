package com.example.moviecatalogcompose.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviecatalogcompose.domain.model.Movie
import com.example.moviecatalogcompose.domain.model.MovieCategory
import com.example.moviecatalogcompose.ui.components.EmptyState
import com.example.moviecatalogcompose.ui.components.ErrorMessage
import com.example.moviecatalogcompose.ui.components.LoadingIndicator
import com.example.moviecatalogcompose.ui.components.MovieCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(text = "Movie Catalog") }
                )
                
                // Category Tabs
                PrimaryTabRow(
                    selectedTabIndex = MovieCategory.entries.indexOf(selectedCategory)
                ) {
                    MovieCategory.entries.forEach { category ->
                        Tab(
                            selected = selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            text = { Text(category.displayName) }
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
            when {
                uiState.isLoading && uiState.movies.isEmpty() -> {
                    LoadingIndicator()
                }
                uiState.error != null && uiState.movies.isEmpty() -> {
                    ErrorMessage(
                        message = uiState.error!!,
                        onRetry = { viewModel.loadMovies() }
                    )
                }
                uiState.movies.isEmpty() -> {
                    EmptyState(
                        title = "No Movies Found",
                        message = "There are no movies available in this category"
                    )
                }
                else -> {
                    MovieList(
                        movies = uiState.movies,
                        favoriteIds = favoriteIds,
                        isLoadingMore = uiState.isLoadingMore,
                        onMovieClick = onMovieClick,
                        onFavoriteClick = { viewModel.toggleFavorite(it) },
                        onLoadMore = { viewModel.loadNextPage() }
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieList(
    movies: List<Movie>,
    favoriteIds: Set<Int>,
    isLoadingMore: Boolean,
    onMovieClick: (Int) -> Unit,
    onFavoriteClick: (Movie) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        items(
            items = movies,
            key = { it.id }
        ) { movie ->
            MovieCard(
                movie = movie,
                isFavorite = favoriteIds.contains(movie.id),
                onClick = { onMovieClick(movie.id) },
                onFavoriteClick = { onFavoriteClick(movie) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Load more trigger
        item(key = "load_more") {
            if (movies.isNotEmpty()) {
                LoadMoreItem(isLoading = isLoadingMore, onLoadMore = onLoadMore)
            }
        }
    }
}

@Composable
private fun LoadMoreItem(
    isLoading: Boolean,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                strokeWidth = 2.dp
            )
        } else {
            // Trigger load more when this item becomes visible
            androidx.compose.runtime.LaunchedEffect(Unit) {
                onLoadMore()
            }
        }
    }
}
