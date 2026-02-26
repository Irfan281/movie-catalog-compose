package com.example.moviecatalogcompose.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VideoResponse(
    val id: Int,
    val results: List<Video>
)

@Serializable
data class Video(
    val id: String,
    val name: String,
    val key: String,  // YouTube video key
    val site: String, // "YouTube" or other
    val type: String, // "Trailer", "Teaser", etc.
    val official: Boolean,
    @SerialName("published_at")
    val publishedAt: String?,
    val size: Int // 360, 480, 720, 1080
) {
    val isYouTube: Boolean
        get() = site.equals("YouTube", ignoreCase = true)
    
    val youtubeUrl: String
        get() = if (isYouTube) "https://www.youtube.com/watch?v=$key" else ""
    
    val youtubeEmbedUrl: String
        get() = if (isYouTube) "https://www.youtube.com/embed/$key?rel=0&autoplay=1" else ""
    
    val thumbnailUrl: String
        get() = if (isYouTube) "https://img.youtube.com/vi/$key/mqdefault.jpg" else ""
}

fun List<Video>.getBestTrailer(): Video? {
    // Priority: Official trailers first, then by resolution
    return this
        .filter { it.isYouTube && it.type.equals("Trailer", ignoreCase = true) }
        .sortedWith(
            compareByDescending<Video> { it.official }
                .thenByDescending { it.size }
                .thenByDescending { it.publishedAt }
        )
        .firstOrNull()
        ?: this.filter { it.isYouTube }.maxByOrNull { it.size } // Fallback to any video
}
