package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarkEntity
import com.example.data.local.CineDatabase
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Movie
import com.example.data.model.ServerType
import com.example.data.model.StreamingServer
import com.example.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CineDatabase.getDatabase(application)
    private val repository = MovieRepository(db.cineDao())

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Movie>>(emptyList())
    val searchResults: StateFlow<List<Movie>> = _searchResults.asStateFlow()

    // Selected Movie & Active Server
    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    private val _activeServer = MutableStateFlow<StreamingServer?>(null)
    val activeServer: StateFlow<StreamingServer?> = _activeServer.asStateFlow()

    // Active Playback State
    private val _isPlaying = MutableStateFlow(true)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgressMs = MutableStateFlow(0L)
    val playbackProgressMs: StateFlow<Long> = _playbackProgressMs.asStateFlow()

    private val _totalDurationMs = MutableStateFlow(0L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs.asStateFlow()

    private val _isIframePlayer = MutableStateFlow(false)
    val isIframePlayer: StateFlow<Boolean> = _isIframePlayer.asStateFlow()

    // Custom Web Link Inspector State
    private val _customInspectorUrl = MutableStateFlow("")
    val customInspectorUrl: StateFlow<String> = _customInspectorUrl.asStateFlow()

    private val _extractedServer = MutableStateFlow<StreamingServer?>(null)
    val extractedServer: StateFlow<StreamingServer?> = _extractedServer.asStateFlow()

    // Library Data
    val watchHistory: StateFlow<List<WatchHistoryEntity>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isCurrentMovieBookmarked = MutableStateFlow(false)

    init {
        // Initial search load
        performSearch("", "All")
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        performSearch(query, _selectedCategory.value)
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        performSearch(_searchQuery.value, category)
    }

    fun performSearch(query: String, category: String) {
        viewModelScope.launch {
            val results = repository.searchMovies(query, category)
            _searchResults.value = results
            if (query.isNotBlank()) {
                repository.addSearchQuery(query)
            }
        }
    }

    fun selectMovie(movie: Movie, server: StreamingServer? = null) {
        _selectedMovie.value = movie
        val chosenServer = server ?: movie.servers.firstOrNull()
        _activeServer.value = chosenServer
        _isIframePlayer.value = chosenServer?.type == ServerType.WEB_EMBED || chosenServer?.type == ServerType.IFRAME_PLAYER
        _isPlaying.value = true
        _playbackProgressMs.value = 0L

        // Check bookmark status
        viewModelScope.launch {
            repository.isBookmarked(movie.id).collect { bookmarked ->
                isCurrentMovieBookmarked.value = bookmarked
            }
        }
    }

    fun selectServer(server: StreamingServer) {
        _activeServer.value = server
        _isIframePlayer.value = server.type == ServerType.WEB_EMBED || server.type == ServerType.IFRAME_PLAYER
        _isPlaying.value = true
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun updateProgress(currentMs: Long, totalMs: Long) {
        _playbackProgressMs.value = currentMs
        _totalDurationMs.value = totalMs

        // Save progress to watch history periodically
        val movie = _selectedMovie.value ?: return
        val server = _activeServer.value ?: return
        if (currentMs > 3000L) {
            viewModelScope.launch {
                repository.saveProgress(
                    movieId = movie.id,
                    title = movie.title,
                    posterUrl = movie.posterUrl,
                    serverName = server.serverName,
                    streamUrl = server.streamUrl,
                    progressMs = currentMs,
                    totalDurationMs = totalMs
                )
            }
        }
    }

    fun toggleBookmark() {
        val movie = _selectedMovie.value ?: return
        viewModelScope.launch {
            repository.toggleBookmark(movie, isCurrentMovieBookmarked.value)
        }
    }

    fun onCustomInspectorUrlChanged(url: String) {
        _customInspectorUrl.value = url
    }

    fun extractAndInspectLink() {
        val url = _customInspectorUrl.value
        if (url.isNotBlank()) {
            val extracted = repository.extractStreamFromUrl(url)
            _extractedServer.value = extracted
        }
    }

    fun playExtractedLink(server: StreamingServer) {
        val tempMovie = Movie(
            id = "custom_${System.currentTimeMillis()}",
            title = "Extracted Stream (${server.providerDomain})",
            originalTitle = server.streamUrl,
            overview = "Direct stream extracted from custom web URL inspection.",
            posterUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2026",
            rating = 9.0,
            genre = "Web Extraction",
            durationMinutes = 120,
            cast = "Web Stream Extractor",
            servers = listOf(server)
        )
        selectMovie(tempMovie, server)
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
