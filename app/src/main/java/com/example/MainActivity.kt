package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WebInspectorScreen
import com.example.ui.theme.CineTheme
import com.example.ui.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CineTheme {
                CineSearchApp()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Search : Screen("search", "الرئيسية", Icons.Default.Home)
    object Player : Screen("player", "المشغل", Icons.Default.Movie)
    object Library : Screen("library", "المكتبة", Icons.Default.Bookmark)
    object Inspector : Screen("inspector", "مستخرج الروابط", Icons.Default.Language)
}

@Composable
fun CineSearchApp() {
    val navController = rememberNavController()
    val viewModel: MovieViewModel = viewModel()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    val selectedMovie by viewModel.selectedMovie.collectAsState()
    val activeServer by viewModel.activeServer.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isBookmarked by viewModel.isCurrentMovieBookmarked.collectAsState()

    val watchHistory by viewModel.watchHistory.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    val customInspectorUrl by viewModel.customInspectorUrl.collectAsState()
    val extractedServer by viewModel.extractedServer.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Search.route

    val screens = listOf(
        Screen.Search,
        Screen.Player,
        Screen.Library,
        Screen.Inspector
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                tonalElevation = 4.dp
            ) {
                screens.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_${screen.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Search.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Search.route) {
                SearchScreen(
                    searchQuery = searchQuery,
                    onQueryChanged = { viewModel.onSearchQueryChanged(it) },
                    selectedCategory = selectedCategory,
                    onCategorySelected = { viewModel.onCategorySelected(it) },
                    movies = searchResults,
                    onMovieSelected = { movie, server ->
                        viewModel.selectMovie(movie, server)
                    },
                    onNavigateToPlayer = {
                        navController.navigate(Screen.Player.route)
                    }
                )
            }

            composable(Screen.Player.route) {
                PlayerScreen(
                    movie = selectedMovie,
                    activeServer = activeServer,
                    isPlaying = isPlaying,
                    onPlayPauseToggle = { viewModel.togglePlayPause() },
                    onProgressUpdate = { current, total ->
                        viewModel.updateProgress(current, total)
                    },
                    onServerSelected = { server ->
                        viewModel.selectServer(server)
                    },
                    isBookmarked = isBookmarked,
                    onToggleBookmark = { viewModel.toggleBookmark() },
                    onNavigateToSearch = {
                        navController.navigate(Screen.Search.route)
                    }
                )
            }

            composable(Screen.Library.route) {
                LibraryScreen(
                    watchHistory = watchHistory,
                    bookmarks = bookmarks,
                    onSelectHistoryItem = { historyItem ->
                        val movie = searchResults.find { it.id == historyItem.movieId }
                            ?: com.example.data.model.Movie(
                                id = historyItem.movieId,
                                title = historyItem.title,
                                overview = "Resumed from Watch History",
                                posterUrl = historyItem.posterUrl,
                                releaseYear = "2024",
                                rating = 8.5,
                                genre = "History",
                                durationMinutes = 120,
                                cast = ""
                            )
                        val server = com.example.data.model.StreamingServer(
                            id = "history_${historyItem.movieId}",
                            movieId = historyItem.movieId,
                            serverName = historyItem.serverName,
                            providerDomain = "cinestream.net",
                            streamUrl = historyItem.streamUrl
                        )
                        viewModel.selectMovie(movie, server)
                        navController.navigate(Screen.Player.route)
                    },
                    onSelectBookmark = { bookmark ->
                        val movie = searchResults.find { it.id == bookmark.movieId }
                            ?: com.example.data.model.Movie(
                                id = bookmark.movieId,
                                title = bookmark.title,
                                overview = "Bookmarked Movie",
                                posterUrl = bookmark.posterUrl,
                                releaseYear = bookmark.releaseYear,
                                rating = bookmark.rating,
                                genre = bookmark.genre,
                                durationMinutes = 120,
                                cast = ""
                            )
                        viewModel.selectMovie(movie, movie.servers.firstOrNull())
                        navController.navigate(Screen.Player.route)
                    },
                    onClearHistory = { viewModel.clearHistory() }
                )
            }

            composable(Screen.Inspector.route) {
                WebInspectorScreen(
                    customUrlInput = customInspectorUrl,
                    onUrlChanged = { viewModel.onCustomInspectorUrlChanged(it) },
                    onExtractLink = { viewModel.extractAndInspectLink() },
                    extractedServer = extractedServer,
                    onPlayExtractedServer = { server ->
                        viewModel.playExtractedLink(server)
                    },
                    onNavigateToPlayer = {
                        navController.navigate(Screen.Player.route)
                    }
                )
            }
        }
    }
}
