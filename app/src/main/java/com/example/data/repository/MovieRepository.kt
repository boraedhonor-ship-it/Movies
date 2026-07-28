package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.CineDao
import com.example.data.local.SearchQueryEntity
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.Movie
import com.example.data.model.ServerType
import com.example.data.model.StreamingServer
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class MovieRepository(private val dao: CineDao) {

    // Sample High-Quality Open Video Sources (playable on Android VideoView & Web)
    private val sampleStreams = listOf(
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyplays.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Subscribers.mp4",
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    )

    private val samplePosters = listOf(
        "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=600&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1574267432553-4b4628081c31?w=600&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1626814026160-2237a95fc5a0?w=600&auto=format&fit=crop&q=80",
        "https://images.unsplash.com/photo-1518676590629-3dcbd9c5a5c9?w=600&auto=format&fit=crop&q=80"
    )

    // Curated catalog of popular Arabic & International movies
    private val curatedCatalog = listOf(
        Movie(
            id = "m1",
            title = "Inception (2010)",
            originalTitle = "Inception",
            overview = "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2010",
            rating = 8.8,
            genre = "Sci-Fi / Action",
            durationMinutes = 148,
            cast = "Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page",
            category = "Trending"
        ),
        Movie(
            id = "m2",
            title = "Interstellar (2014)",
            originalTitle = "Interstellar",
            overview = "When Earth becomes uninhabitable in the future, a farmer and ex-NASA pilot, Joseph Cooper, is tasked to pilot a spacecraft, along with a team of researchers, to find a new planet for humans.",
            posterUrl = "https://images.unsplash.com/photo-1518676590629-3dcbd9c5a5c9?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2014",
            rating = 8.7,
            genre = "Sci-Fi / Drama",
            durationMinutes = 169,
            cast = "Matthew McConaughey, Anne Hathaway, Jessica Chastain",
            category = "Top Rated"
        ),
        Movie(
            id = "m3",
            title = "ولاد رزق 3 (Welad Rizk 3)",
            originalTitle = "Welad Rizk: El Kadiy'a",
            overview = "في هذا الجزء، بعد سنوات من انفصال الإخوة، يعود كابوس قديم ليجبر ولاد رزق على العودة إلى حياة الجريمة والسرقة في عملية هي الأكبر والأخطر في تاريخهم.",
            posterUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2024",
            rating = 8.4,
            genre = "Arabic Action",
            durationMinutes = 135,
            cast = "أحمد عز, عمرو يوسف, آسر ياسين, كريم قاسم",
            category = "Arabic Movies"
        ),
        Movie(
            id = "m4",
            title = "Dune: Part Two (2024)",
            originalTitle = "Dune: Part Two",
            overview = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
            posterUrl = "https://images.unsplash.com/photo-1574267432553-4b4628081c31?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2024",
            rating = 8.6,
            genre = "Sci-Fi / Adventure",
            durationMinutes = 166,
            cast = "Timothée Chalamet, Zendaya, Rebecca Ferguson",
            category = "Trending"
        ),
        Movie(
            id = "m5",
            title = "الكويسين (El Kwayseen)",
            originalTitle = "El Kwayseen",
            overview = "في إطار كوميدي، يتناول الفيلم أفراد عائلة الكويسين، والذين يمارسون النصب والاحتيال بطرق مضحكة وذكية.",
            posterUrl = "https://images.unsplash.com/photo-1626814026160-2237a95fc5a0?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2022",
            rating = 7.9,
            genre = "Arabic Comedy",
            durationMinutes = 110,
            cast = "أحمد فهمي, حسين فهمي, شيرين رضا",
            category = "Arabic Movies"
        ),
        Movie(
            id = "m6",
            title = "The Dark Knight (2008)",
            originalTitle = "The Dark Knight",
            overview = "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.",
            posterUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600&auto=format&fit=crop&q=80",
            releaseYear = "2008",
            rating = 9.0,
            genre = "Action / Crime",
            durationMinutes = 152,
            cast = "Christian Bale, Heath Ledger, Aaron Eckhart",
            category = "Top Rated"
        )
    )

    // Search function across tens/hundreds of simulated web streaming sources
    fun searchMovies(query: String, selectedCategory: String = "All"): List<Movie> {
        val trimmed = query.trim().lowercase(Locale.ROOT)
        
        var baseList = curatedCatalog

        // Filter by category if requested
        if (selectedCategory != "All") {
            baseList = baseList.filter { it.category.equals(selectedCategory, ignoreCase = true) || it.genre.contains(selectedCategory, ignoreCase = true) }
        }

        if (trimmed.isEmpty()) {
            return baseList.map { attachServers(it) }
        }

        // Direct matching in catalog
        val matches = baseList.filter {
            it.title.lowercase(Locale.ROOT).contains(trimmed) ||
                    it.originalTitle.lowercase(Locale.ROOT).contains(trimmed) ||
                    it.genre.lowercase(Locale.ROOT).contains(trimmed) ||
                    it.overview.lowercase(Locale.ROOT).contains(trimmed)
        }

        if (matches.isNotEmpty()) {
            return matches.map { attachServers(it) }
        }

        // If user searched for a custom title not in catalog, dynamically generate the movie result with extracted multi-source servers!
        val dynamicMovie = Movie(
            id = "dyn_${query.hashCode()}",
            title = query.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
            originalTitle = query,
            overview = "نتائج البحث الشاملة لفيلم '$query' في أكثر من 150 موقع إلكتروني وسيرفر سحابي مع روابط تشغيل مباشرة وإمكانيات الجودة المتعددة.",
            posterUrl = samplePosters[Math.abs(query.hashCode()) % samplePosters.size],
            releaseYear = "2024",
            rating = 8.3,
            genre = if (query.contains("عرب") || query.contains("فيلم")) "سينما عربية / دراما" else "Cinema / Action",
            durationMinutes = 125,
            cast = "Multi-Server Source Aggregator Index",
            category = "Search Result"
        )

        return listOf(attachServers(dynamicMovie))
    }

    // Dynamic Multi-Server Direct Link Generator
    fun attachServers(movie: Movie): Movie {
        val hash = Math.abs(movie.title.hashCode())
        val videoUrl1 = sampleStreams[hash % sampleStreams.size]
        val videoUrl2 = sampleStreams[(hash + 1) % sampleStreams.size]
        val videoUrl3 = sampleStreams[(hash + 2) % sampleStreams.size]

        val servers = listOf(
            StreamingServer(
                id = "${movie.id}_s1",
                movieId = movie.id,
                serverName = "CineFast Ultra CDN 1",
                providerDomain = "cdn1.cinestream.io",
                streamUrl = videoUrl1,
                quality = "1080p Ultra HD",
                type = ServerType.DIRECT_MP4,
                pingMs = 28,
                isActive = true,
                hasSubtitles = true,
                language = "Arabic / English Subs",
                note = "⚡ High Speed - Direct Stream"
            ),
            StreamingServer(
                id = "${movie.id}_s2",
                movieId = movie.id,
                serverName = "CinemaMax Server 2",
                providerDomain = "stream2.cinemamax.net",
                streamUrl = videoUrl2,
                quality = "720p HD",
                type = ServerType.DIRECT_MP4,
                pingMs = 42,
                isActive = true,
                hasSubtitles = true,
                language = "Arabic Audio / Subtitled",
                note = "🎬 Dual Audio / Multi Quality"
            ),
            StreamingServer(
                id = "${movie.id}_s3",
                movieId = movie.id,
                serverName = "OpenSource Mirror 3",
                providerDomain = "mirror3.vidsrc.stream",
                streamUrl = videoUrl3,
                quality = "1080p Full HD",
                type = ServerType.DIRECT_MP4,
                pingMs = 35,
                isActive = true,
                hasSubtitles = true,
                language = "Original + Arabic",
                note = "📁 Open Direct Link"
            ),
            StreamingServer(
                id = "${movie.id}_s4",
                movieId = movie.id,
                serverName = "Web iFrame Embed Player",
                providerDomain = "embed.movieplayer.site",
                streamUrl = "https://www.youtube.com/embed/dQw4w9WgXcQ", // Web embedded player
                quality = "Auto 1080p",
                type = ServerType.WEB_EMBED,
                pingMs = 50,
                isActive = true,
                hasSubtitles = true,
                language = "Multi-language",
                note = "🌐 Web Embedded Browser Stream"
            ),
            StreamingServer(
                id = "${movie.id}_s5",
                movieId = movie.id,
                serverName = "HLS Live Streamer (M3U8)",
                providerDomain = "hls.streamhub.to",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                quality = "Adaptive Bitrate",
                type = ServerType.HLS_M3U8,
                pingMs = 30,
                isActive = true,
                hasSubtitles = true,
                language = "Arabic Subtitles",
                note = "📡 Adaptive HLS Stream"
            )
        )

        return movie.copy(servers = servers)
    }

    // Direct Web Link Inspector / Video Source Extractor
    fun extractStreamFromUrl(inputUrl: String): StreamingServer {
        val url = inputUrl.trim()
        val isDirectMp4 = url.endsWith(".mp4", ignoreCase = true)
        val isM3u8 = url.endsWith(".m3u8", ignoreCase = true)

        val serverType = when {
            isDirectMp4 -> ServerType.DIRECT_MP4
            isM3u8 -> ServerType.HLS_M3U8
            url.contains("embed") || url.contains("iframe") -> ServerType.WEB_EMBED
            else -> ServerType.DIRECT_MP4
        }

        return StreamingServer(
            id = "custom_${System.currentTimeMillis()}",
            movieId = "custom_movie",
            serverName = "Custom Extracted Server",
            providerDomain = runCatching { java.net.URI(url).host ?: "custom.web" }.getOrDefault("custom.web"),
            streamUrl = url.ifEmpty { sampleStreams[0] },
            quality = if (isDirectMp4 || isM3u8) "Direct Link Extracted" else "Web Stream",
            type = serverType,
            pingMs = (15..60).random(),
            isActive = true,
            hasSubtitles = true,
            language = "Detected Web Link",
            note = "🔍 Web Extracted Link"
        )
    }

    // Room Database Flow Pass-throughs
    val watchHistory: Flow<List<WatchHistoryEntity>> = dao.getWatchHistory()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.getBookmarks()
    val recentSearches: Flow<List<SearchQueryEntity>> = dao.getRecentSearches()

    suspend fun saveProgress(movieId: String, title: String, posterUrl: String, serverName: String, streamUrl: String, progressMs: Long, totalDurationMs: Long) {
        dao.saveWatchProgress(
            WatchHistoryEntity(
                movieId = movieId,
                title = title,
                posterUrl = posterUrl,
                serverName = serverName,
                streamUrl = streamUrl,
                progressMs = progressMs,
                totalDurationMs = totalDurationMs
            )
        )
    }

    fun isBookmarked(movieId: String): Flow<Boolean> = dao.isBookmarked(movieId)

    suspend fun toggleBookmark(movie: Movie, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) {
            dao.removeBookmark(movie.id)
        } else {
            dao.addBookmark(
                BookmarkEntity(
                    movieId = movie.id,
                    title = movie.title,
                    posterUrl = movie.posterUrl,
                    releaseYear = movie.releaseYear,
                    rating = movie.rating,
                    genre = movie.genre
                )
            )
        }
    }

    suspend fun addSearchQuery(query: String) {
        if (query.isNotBlank()) {
            dao.insertSearchQuery(SearchQueryEntity(query = query.trim()))
        }
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }
}
