package com.example.moviecatalogcompose.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    @SerialName("poster_path")
    val posterPath: String?,
    @SerialName("backdrop_path")
    val backdropPath: String?,
    @SerialName("release_date")
    val releaseDate: String?,
    @SerialName("vote_average")
    val voteAverage: Double,
    @SerialName("vote_count")
    val voteCount: Int,
    val popularity: Double,
    @SerialName("genre_ids")
    val genreIds: List<Int> = emptyList(),
    val adult: Boolean = false
) {
    val fullPosterUrl: String
        get() = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
    
    val fullBackdropUrl: String
        get() = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" } ?: ""
    
    val ratingText: String
        get() = String.format("%.1f", voteAverage)
    
    val yearText: String
        get() = releaseDate?.take(4) ?: "N/A"
}

@Serializable
data class MovieResponse(
    val page: Int,
    val results: List<Movie>,
    @SerialName("total_pages")
    val totalPages: Int,
    @SerialName("total_results")
    val totalResults: Int
)

@Serializable
data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    @SerialName("poster_path")
    val posterPath: String?,
    @SerialName("backdrop_path")
    val backdropPath: String?,
    @SerialName("release_date")
    val releaseDate: String?,
    @SerialName("vote_average")
    val voteAverage: Double,
    @SerialName("vote_count")
    val voteCount: Int,
    val popularity: Double,
    val genres: List<Genre> = emptyList(),
    val runtime: Int?,
    val status: String?,
    val tagline: String?,
    val adult: Boolean = false,
    val homepage: String?,
    val budget: Long?,
    val revenue: Long?
) {
    val fullPosterUrl: String
        get() = posterPath?.let { "https://image.tmdb.org/t/p/w500$it" } ?: ""
    
    val fullBackdropUrl: String
        get() = backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" } ?: ""
    
    val ratingText: String
        get() = String.format("%.1f", voteAverage)
    
    val yearText: String
        get() = releaseDate?.take(4) ?: "N/A"
    
    val runtimeText: String
        get() = runtime?.let { "${it / 60}h ${it % 60}m" } ?: "N/A"
    
    val genresText: String
        get() = genres.joinToString(", ") { it.name }
}

@Serializable
data class Genre(
    val id: Int,
    val name: String
)

enum class MovieCategory(val value: String, val displayName: String) {
    NOW_PLAYING("now_playing", "Now Playing"),
    POPULAR("popular", "Popular"),
    TOP_RATED("top_rated", "Top Rated"),
    UPCOMING("upcoming", "Upcoming")
}
