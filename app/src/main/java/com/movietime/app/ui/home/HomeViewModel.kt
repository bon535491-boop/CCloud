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
import com.movietime.app.utils.DailySuggestions
import com.movietime.app.utils.LanguageUtils
import kotlinx.coroutines.launch

// Home dashboard data, all real: today's suggestion (the newest movie),
// trending this week (top by IMDb) and action movies (the action genre
// resolved at runtime from the live genre list, never hardcoded — the
// same pattern AnimeViewModel uses for the anime genre).
class HomeViewModel : ViewModel() {
    private val repository = MovieRepository()
    private val genreRepository = GenreRepository()
    private val seriesRepository = SeriesRepository()

    // Newest movie, shown in the "پیشنهاد امروز" card.
    var suggestion by mutableStateOf<Movie?>(null)
        private set

    // The 5 daily suggestions (newest year + highest rating, fresh every
    // day), shown in the featured carousel on the home page.
    var dailySuggestions by mutableStateOf<List<Movie>>(emptyList())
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

                // Today's suggestion: one of the 5 daily picks (newest year +
                // highest rating, fresh every day) — never the same movie
                // two days in a row unless the pool is tiny.
                dailySuggestions = DailySuggestions.pickDaily(newest + topRated, 5)
                suggestion = dailySuggestions.firstOrNull()
                    ?: newest.firstOrNull()

                // Action: resolve the genre at runtime, fall back to the
                // newest movies when no action genre is found.
                actionMovies = loadActionMovies(newest)

                // Newest series: the /year/ endpoint sorts by year
                // descending, same as for movies.
                newSeries = loadNewSeries()
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun loadNewSeries(): List<Series> {
        return try {
            seriesRepository.getSeries(0, 0, FilterType.BY_YEAR)
                .filter { series -> LanguageUtils.shouldDisplayTitle(series.title) }
                .take(10)
        } catch (e: Exception) {
            // Fall back to the default series list, like the grid loads it.
            try {
                seriesRepository.getSeries(0, 0, FilterType.DEFAULT)
                    .filter { series -> LanguageUtils.shouldDisplayTitle(series.title) }
                    .take(10)
            } catch (e2: Exception) {
                emptyList()
            }
        }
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
