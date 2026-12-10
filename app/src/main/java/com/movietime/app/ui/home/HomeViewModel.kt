package com.movietime.app.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movietime.app.data.model.FilterType
import com.movietime.app.data.model.Movie
import com.movietime.app.data.model.Series
import com.movietime.app.data.repository.GenreRepository
import com.movietime.app.data.repository.MovieRepository
import com.movietime.app.data.repository.SeriesRepository
import com.movietime.app.components.FeaturedItem
import com.movietime.app.utils.LanguageUtils
import kotlinx.coroutines.launch
import kotlin.random.Random

// Home dashboard data, all real: the featured carousel (5 daily picks —
// the newest and best-rated movies and series, fresh every day),
// trending this week (top by IMDb) and action movies (the action genre
// resolved at runtime from the live genre list, never hardcoded — the
// same pattern AnimeViewModel uses for the anime genre).
class HomeViewModel : ViewModel() {
    private val repository = MovieRepository()
    private val genreRepository = GenreRepository()
    private val seriesRepository = SeriesRepository()

    // The 5 daily featured picks (newest year + highest rating, fresh
    // every day) — movies and series mixed, shown in the featured
    // carousel at the top of the home page.
    var dailyFeatured by mutableStateOf<List<FeaturedItem>>(emptyList())
        private set

    // Top movies by IMDb, shown in the "ترند این هفته" row.
    var trendingMovies by mutableStateOf<List<Movie>>(emptyList())
        private set

    // Action-genre movies, shown in the "فیلم‌های اکشن" row.
    var actionMovies by mutableStateOf<List<Movie>>(emptyList())
        private set

    // Newest series, shown in the "سریال‌های جدید" row.
    var newSeries by mutableStateOf<List<Series>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadHome()
    }

    fun loadHome() {
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            try {
                // Newest first: the server /year/ endpoint sorts by year
                // descending, so freshly released movies show up here.
                val newest = repository.getMovies(0, 0, FilterType.BY_YEAR)
                    .filter { movie -> LanguageUtils.shouldDisplayTitle(movie.title) }

                // Trending: top by IMDb.
                val topRated = repository.getMovies(0, 0, FilterType.BY_IMDB)
                    .filter { movie -> LanguageUtils.shouldDisplayTitle(movie.title) }
                trendingMovies = topRated.take(10)

                // Featured: 5 daily picks, movies and series mixed.
                val newestSeries = loadSeriesList(FilterType.BY_YEAR)
                val topRatedSeries = loadSeriesList(FilterType.BY_IMDB)
                newSeries = newestSeries.take(10)
                dailyFeatured = pickDailyFeatured(newest, topRated, newestSeries, topRatedSeries)

                // Action: resolve the genre at runtime, fall back to the
                // newest movies when no action genre is found.
                actionMovies = loadActionMovies(newest)

            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun loadSeriesList(filterType: FilterType): List<Series> {
        return try {
            seriesRepository.getSeries(0, 0, filterType)
                .filter { series -> LanguageUtils.shouldDisplayTitle(series.title) }
        } catch (e: Exception) {
            // Fall back to the default series list, like the grid loads it.
            try {
                seriesRepository.getSeries(0, 0, FilterType.DEFAULT)
                    .filter { series -> LanguageUtils.shouldDisplayTitle(series.title) }
            } catch (e2: Exception) {
                emptyList()
            }
        }
    }

    // 5 featured picks a day: the pool is the top 20 movies and top 20
    // series by newest year then highest rating, shuffled with a seed
    // from the epoch day so the same 5 show all day and a fresh 5 show
    // tomorrow.
    private fun pickDailyFeatured(
        newestMovies: List<Movie>,
        topRatedMovies: List<Movie>,
        newestSeries: List<Series>,
        topRatedSeries: List<Series>
    ): List<FeaturedItem> {
        val moviePool = (newestMovies + topRatedMovies)
            .distinctBy { it.id }
            .sortedWith(compareByDescending<Movie> { it.year }.thenByDescending { it.imdb })
            .take(20)
            .map { FeaturedItem.FeaturedMovie(it) }
        val seriesPool = (newestSeries + topRatedSeries)
            .distinctBy { it.id }
            .sortedWith(compareByDescending<Series> { it.year }.thenByDescending { it.imdb })
            .take(20)
            .map { FeaturedItem.FeaturedSeries(it) }
        val daySeed = System.currentTimeMillis() / 86_400_000L
        return (moviePool + seriesPool).shuffled(Random(daySeed)).take(5)
    }

    private suspend fun loadActionMovies(newest: List<Movie>): List<Movie> {
        return try {
            val genres = genreRepository.getGenres()
            val actionGenre = genres.firstOrNull {
                it.title.contains("اکشن") ||
                    it.title.contains("action", ignoreCase = true)
            }
            if (actionGenre != null) {
                repository.getMovies(0, actionGenre.id, FilterType.DEFAULT)
                    .filter { movie -> LanguageUtils.shouldDisplayTitle(movie.title) }
                    .take(10)
            } else {
                newest.take(10)
            }
        } catch (e: Exception) {
            newest.take(10)
        }
    }

    fun retry() {
        loadHome()
    }
}
