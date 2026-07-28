package com.example.data.model

enum class ServerType {
    DIRECT_MP4,
    HLS_M3U8,
    WEB_EMBED,
    IFRAME_PLAYER
}

data class StreamingServer(
    val id: String,
    val movieId: String,
    val serverName: String,
    val providerDomain: String,
    val streamUrl: String,
    val quality: String = "1080p",
    val type: ServerType = ServerType.DIRECT_MP4,
    val pingMs: Int = 45,
    val isActive: Boolean = true,
    val hasSubtitles: Boolean = true,
    val language: String = "Arabic / Eng",
    val note: String = "Direct Stream"
)

data class Movie(
    val id: String,
    val title: String,
    val originalTitle: String = "",
    val overview: String,
    val posterUrl: String,
    val backdropUrl: String = "",
    val releaseYear: String,
    val rating: Double,
    val genre: String,
    val durationMinutes: Int,
    val cast: String,
    val category: String = "Trending",
    val servers: List<StreamingServer> = emptyList()
)
