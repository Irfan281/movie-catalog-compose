package com.example.moviecatalogcompose.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.moviecatalogcompose.domain.model.FavoriteMovie

@Entity(tableName = "favorite_movies")
data class FavoriteMovieEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val addedAt: Long = System.currentTimeMillis()
)

fun FavoriteMovieEntity.toDomainModel(): FavoriteMovie = FavoriteMovie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    addedAt = addedAt
)

fun FavoriteMovie.toEntity(): FavoriteMovieEntity = FavoriteMovieEntity(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    addedAt = addedAt
)
