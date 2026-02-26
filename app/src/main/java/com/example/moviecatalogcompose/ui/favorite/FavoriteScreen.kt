package com.example.moviecatalogcompose.ui.favorite

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviecatalogcompose.domain.model.FavoriteMovie
import com.example.moviecatalogcompose.ui.components.EmptyFavorites
import com.example.moviecatalogcompose.ui.components.FavoriteMovieCard
import com.example.moviecatalogcompose.ui.components.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "My Favorites") }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is FavoriteUiState.Loading -> {
                    LoadingIndicator()
                }
                is FavoriteUiState.Empty -> {
                    EmptyFavorites(
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is FavoriteUiState.Success -> {
                    FavoriteList(
                        favorites = state.favorites,
                        onMovieClick = onMovieClick,
                        onRemoveClick = { viewModel.removeFromFavorites(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteList(
    favorites: List<FavoriteMovie>,
    onMovieClick: (Int) -> Unit,
    onRemoveClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        items(
            items = favorites,
            key = { it.id }
        ) { movie ->
            FavoriteMovieCard(
                movie = movie,
                onClick = { onMovieClick(movie.id) },
                onRemoveClick = { onRemoveClick(movie.id) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
