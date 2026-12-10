package com.movietime.app.ui.movies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movietime.app.data.model.FilterType
import com.movietime.app.data.model.Genre
import com.movietime.app.data.model.Movie
import com.movietime.app.data.repository.GenreRepository
import com.movietime.app.data.repository.MovieRepository
import com.movietime.app.utils.DailySuggestions
import com.movietime.app.utils.LanguageUtils
import kotlinx.coroutines.launch

class MoviesViewModel : ViewModel() {
    private val repository = MovieRepository()
    private val genreRepository = GenreRepository()
    
    var movies by mutableStateOf<List<Movie>>(emptyList())
        private set
    
    var isLoading by mutableStateOf(false)
        private set
    
    var isLoadingMore by mutableStateOf(false)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var currentPage by mutableStateOf(0)
        private set
    
    var canLoadMore by mutableStateOf(true)
        private set
    
    var genres by mutableStateOf<List<Genre>>(emptyList())
        private set
    
    var selectedGenreId by mutableStateOf(0)
        private set
    
    var selectedFilterType by mutableStateOf(FilterType.DEFAULT)
        private set

    // Newest movies for the featured carousel, loaded independently of
    // the grid's genre/filter: the server /year/ endpoint sorts by year
    // descending, so freshly released movies show up here on their own.
    var featuredMovies by mutableStateOf<List<Movie>>(emptyList())
        private set

    init {
        loadGenres()
        loadMovies()
        loadFeaturedMovies()
    }
    
    fun loadGenres() {
        viewModelScope.launch {
            try {
                genres = genreRepository.getGenres()
            } catch (e: Exception) {
                errorMessage = e.message
            }
        }
    }
    
    fun selectGenre(genreId: Int) {
        selectedGenreId = genreId
        refresh()
    }
    
    fun selectFilterType(filterType: FilterType) {
        selectedFilterType = filterType
        refresh()
    }
    
    fun loadMovies(page: Int = 0) {
        viewModelScope.launch {
            try {
                if (page == 0) {
                    isLoading = true
                } else {
                    isLoadingMore = true
                }
                errorMessage = null
                
                val newMovies = repository.getMovies(page, selectedGenreId, selectedFilterType)
                
                // Filter out movies with Farsi titles
                val filteredMovies = newMovies.filter { movie ->
                    LanguageUtils.shouldDisplayTitle(movie.title)
                }
                
                // If we get fewer movies than expected, we've reached the end
                canLoadMore = filteredMovies.isNotEmpty()
                
                if (page == 0) {
                    movies = filteredMovies
                } else {
                    movies = movies + filteredMovies
                }
                
                currentPage = page
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
                isLoadingMore = false
            }
        }
    }
    
    fun loadFeaturedMovies() {
        viewModelScope.launch {
            try {
                // Newest first, plus top rated: the pool for the daily pick.
                val newest = repository.getMovies(0, 0, FilterType.BY_YEAR)
                    .filter { movie -> LanguageUtils.shouldDisplayTitle(movie.title) }
                val topRated = repository.getMovies(0, 0, FilterType.BY_IMDB)
                    .filter { movie -> LanguageUtils.shouldDisplayTitle(movie.title) }
                val pool = (newest + topRated).distinctBy { it.id }
                // 5 suggestions a day: newest year + highest rating, fresh daily.
                featuredMovies = DailySuggestions.pickDaily(pool, 5)
            } catch (e: Exception) {
                // Leave featuredMovies empty; the screen falls back to the
                // grid's own top movies so the carousel still shows.
                featuredMovies = emptyList()
            }
        }
    }

    fun loadMoreMovies() {
        if (!isLoading && !isLoadingMore && canLoadMore) {
            loadMovies(currentPage + 1)
        }
    }
    
    fun retry() {
        loadMovies(currentPage)
    }
    
    fun refresh() {
        loadMovies(0)
    }
}