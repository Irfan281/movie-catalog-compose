package com.example.moviecatalogcompose.data.repository

import com.example.moviecatalogcompose.data.local.FavoriteMovieDao
import com.example.moviecatalogcompose.data.local.toDomainModel
import com.example.moviecatalogcompose.data.local.toEntity
import com.example.moviecatalogcompose.data.remote.TmdbApi
import com.example.moviecatalogcompose.domain.model.FavoriteMovie
import com.example.moviecatalogcompose.domain.model.Movie
import com.example.moviecatalogcompose.domain.model.MovieCategory
import com.example.moviecatalogcompose.domain.model.MovieDetail
import com.example.moviecatalogcompose.domain.model.Video
import com.example.moviecatalogcompose.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApi,
    private val favoriteDao: FavoriteMovieDao
) : MovieRepository {

    override suspend fun getMovies(category: MovieCategory, page: Int): Result<List<Movie>> {
        return try {
            val response = when (category) {
                MovieCategory.NOW_PLAYING -> api.getNowPlayingMovies(page)
                MovieCategory.POPULAR -> api.getPopularMovies(page)
                MovieCategory.TOP_RATED -> api.getTopRatedMovies(page)
                MovieCategory.UPCOMING -> api.getUpcomingMovies(page)
            }
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> {
        return try {
            val detail = api.getMovieDetail(movieId)
            Result.success(detail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMovieVideos(movieId: Int): Result<List<Video>> {
        return try {
            val response = api.getMovieVideos(movieId)
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> {
        return try {
            val response = api.searchMovies(query, page)
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getFavoriteMovies(): Flow<List<FavoriteMovie>> {
        return favoriteDao.getAllFavorites().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun addToFavorites(movie: FavoriteMovie) {
        favoriteDao.insertFavorite(movie.toEntity())
    }

    override suspend fun removeFromFavorites(movieId: Int) {
        favoriteDao.deleteFavoriteById(movieId)
    }

    override fun isFavorite(movieId: Int): Flow<Boolean> {
        return favoriteDao.isFavorite(movieId)
    }

    override suspend fun toggleFavorite(movie: FavoriteMovie) {
        val isFav = favoriteDao.getFavoriteById(movie.id) != null
        if (isFav) {
            favoriteDao.deleteFavoriteById(movie.id)
        } else {
            favoriteDao.insertFavorite(movie.toEntity())
        }
    }
}
