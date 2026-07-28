package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val movieId: String,
    val title: String,
    val posterUrl: String,
    val serverName: String,
    val streamUrl: String,
    val progressMs: Long,
    val totalDurationMs: Long,
    val lastWatchedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val movieId: String,
    val title: String,
    val posterUrl: String,
    val releaseYear: String,
    val rating: Double,
    val genre: String,
    val addedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchQueryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val timestamp: Long = System.currentTimeMillis()
)
