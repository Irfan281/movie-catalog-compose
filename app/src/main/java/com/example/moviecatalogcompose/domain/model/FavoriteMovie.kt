package com.example.moviecatalogcompose.domain.model

data class FavoriteMovie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val addedAt: Long = System.currentTimeMillis()
) {
    val fullPosterUrl: String
        get() = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
    
    val ratingText: String
        get() = String.format("%.1f", voteAverage)
    
    val yearText: String
        get() = releaseDate?.take(4) ?: "N/A"
}

fun Movie.toFavoriteMovie(): FavoriteMovie = FavoriteMovie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage
)

fun FavoriteMovie.toMovie(): Movie = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = 0,
    popularity = 0.0,
    genreIds = emptyList(),
    adult = false
)
