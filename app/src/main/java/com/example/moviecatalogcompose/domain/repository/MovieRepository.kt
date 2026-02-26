package com.example.moviecatalogcompose.domain.repository

import com.example.moviecatalogcompose.domain.model.FavoriteMovie
import com.example.moviecatalogcompose.domain.model.Movie
import com.example.moviecatalogcompose.domain.model.MovieCategory
import com.example.moviecatalogcompose.domain.model.MovieDetail
import com.example.moviecatalogcompose.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getMovies(category: MovieCategory, page: Int = 1): Result<List<Movie>>
    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail>
    suspend fun getMovieVideos(movieId: Int): Result<List<Video>>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>
    
    // Favorites
    fun getFavoriteMovies(): Flow<List<FavoriteMovie>>
    suspend fun addToFavorites(movie: FavoriteMovie)
    suspend fun removeFromFavorites(movieId: Int)
    fun isFavorite(movieId: Int): Flow<Boolean>
    suspend fun toggleFavorite(movie: FavoriteMovie)
}
