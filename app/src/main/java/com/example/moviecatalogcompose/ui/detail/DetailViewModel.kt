package com.example.moviecatalogcompose.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.moviecatalogcompose.domain.model.FavoriteMovie
import com.example.moviecatalogcompose.domain.model.MovieDetail
import com.example.moviecatalogcompose.domain.model.Video
import com.example.moviecatalogcompose.domain.model.getBestTrailer
import com.example.moviecatalogcompose.domain.repository.MovieRepository
import com.example.moviecatalogcompose.ui.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val movieId: Int = savedStateHandle.toRoute<Route.Detail>().movieId

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadMovieDetail()
        loadMovieVideos()
        observeFavoriteStatus()
    }

    private fun observeFavoriteStatus() {
        movieRepository.isFavorite(movieId)
            .onEach { isFavorite ->
                _uiState.update { it.copy(isFavorite = isFavorite) }
            }
            .launchIn(viewModelScope)
    }

    private fun loadMovieDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            movieRepository.getMovieDetail(movieId)
                .onSuccess { detail ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            movie = detail,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load movie details"
                        )
                    }
                }
        }
    }
    
    private fun loadMovieVideos() {
        viewModelScope.launch {
            movieRepository.getMovieVideos(movieId)
                .onSuccess { videos ->
                    val trailer = videos.getBestTrailer()
                    _uiState.update { 
                        it.copy(trailer = trailer)
                    }
                }
                .onFailure {
                    // Silently fail - trailer is optional
                }
        }
    }

    fun toggleFavorite() {
        val movie = _uiState.value.movie ?: return
        viewModelScope.launch {
            val favoriteMovie = FavoriteMovie(
                id = movie.id,
                title = movie.title,
                overview = movie.overview,
                posterPath = movie.posterPath,
                backdropPath = movie.backdropPath,
                releaseDate = movie.releaseDate,
                voteAverage = movie.voteAverage
            )
            movieRepository.toggleFavorite(favoriteMovie)
        }
    }
    
    fun showTrailer() {
        _uiState.update { it.copy(showTrailerDialog = true) }
    }
    
    fun dismissTrailer() {
        _uiState.update { it.copy(showTrailerDialog = false) }
    }

    fun retry() {
        loadMovieDetail()
        loadMovieVideos()
    }
}

data class DetailUiState(
    val isLoading: Boolean = false,
    val movie: MovieDetail? = null,
    val isFavorite: Boolean = false,
    val trailer: Video? = null,
    val showTrailerDialog: Boolean = false,
    val error: String? = null
)
