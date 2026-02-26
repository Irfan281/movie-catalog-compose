package com.example.moviecatalogcompose.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviecatalogcompose.domain.model.Movie
import com.example.moviecatalogcompose.domain.model.MovieCategory
import com.example.moviecatalogcompose.domain.model.toFavoriteMovie
import com.example.moviecatalogcompose.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(MovieCategory.NOW_PLAYING)
    val selectedCategory: StateFlow<MovieCategory> = _selectedCategory.asStateFlow()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    private var currentPage = 1
    private var isLastPage = false

    init {
        loadMovies()
        observeFavorites()
    }

    private fun observeFavorites() {
        movieRepository.getFavoriteMovies()
            .map { favorites -> favorites.map { it.id }.toSet() }
            .onEach { ids -> _favoriteIds.value = ids }
            .launchIn(viewModelScope)
    }

    fun selectCategory(category: MovieCategory) {
        _selectedCategory.value = category
        currentPage = 1
        isLastPage = false
        loadMovies()
    }

    fun loadMovies() {
        if (_uiState.value.isLoading || isLastPage) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            movieRepository.getMovies(_selectedCategory.value, currentPage)
                .onSuccess { movies ->
                    isLastPage = movies.isEmpty()
                    _uiState.update { currentState ->
                        val updatedMovies = if (currentPage == 1) {
                            movies
                        } else {
                            currentState.movies + movies
                        }
                        currentState.copy(
                            isLoading = false,
                            movies = updatedMovies.distinctBy { it.id },
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "An error occurred"
                        )
                    }
                }
        }
    }

    fun loadNextPage() {
        if (_uiState.value.isLoadingMore || isLastPage) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            currentPage++
            
            movieRepository.getMovies(_selectedCategory.value, currentPage)
                .onSuccess { movies ->
                    isLastPage = movies.isEmpty()
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoadingMore = false,
                            movies = (currentState.movies + movies).distinctBy { it.id },
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    currentPage-- // Revert page increment on failure
                    _uiState.update { 
                        it.copy(
                            isLoadingMore = false,
                            error = error.message ?: "An error occurred"
                        )
                    }
                }
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            movieRepository.toggleFavorite(movie.toFavoriteMovie())
        }
    }

    fun isFavorite(movieId: Int): Boolean {
        return _favoriteIds.value.contains(movieId)
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val error: String? = null
)
