package com.example.moviecatalogcompose.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalogcompose.domain.model.FavoriteMovie
import com.example.moviecatalogcompose.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) : ViewModel() {

    val uiState: StateFlow<FavoriteUiState> = movieRepository.getFavoriteMovies()
        .map { favorites ->
            if (favorites.isEmpty()) {
                FavoriteUiState.Empty
            } else {
                FavoriteUiState.Success(favorites)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FavoriteUiState.Loading
        )

    fun removeFromFavorites(movieId: Int) {
        viewModelScope.launch {
            movieRepository.removeFromFavorites(movieId)
        }
    }
}

sealed interface FavoriteUiState {
    data object Loading : FavoriteUiState
    data object Empty : FavoriteUiState
    data class Success(val favorites: List<FavoriteMovie>) : FavoriteUiState
}
