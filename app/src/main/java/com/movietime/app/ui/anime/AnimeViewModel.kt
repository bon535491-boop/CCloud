package com.movietime.app.ui.anime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movietime.app.data.model.FilterType
import com.movietime.app.data.model.Series
import com.movietime.app.data.repository.GenreRepository
import com.movietime.app.data.repository.SeriesRepository
import com.movietime.app.utils.LanguageUtils
import kotlinx.coroutines.launch

// Anime section: series from the "انیمه" genre of the same API.
// The genre id is never hardcoded — it is resolved at runtime from the
// live genre list (title contains "انیمه"), so the tab keeps working even
// if the server renumbers its genres.
class AnimeViewModel : ViewModel() {
    private val repository = SeriesRepository()
    private val genreRepository = GenreRepository()

    var series by mutableStateOf<List<Series>>(emptyList())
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

    // True when the genre list loaded but no anime genre was found in it.
    var genreNotFound by mutableStateOf(false)
        private set

    var selectedFilterType by mutableStateOf(FilterType.DEFAULT)
        private set

    private var animeGenreId: Int? = null
    private var resolvingGenre = false

    init {
        resolveAnimeGenre()
    }

    fun resolveAnimeGenre() {
        if (resolvingGenre) return
        resolvingGenre = true
        isLoading = true
        genreNotFound = false
        errorMessage = null
        viewModelScope.launch {
            var found = false
            try {
                val genres = genreRepository.getGenres()
                val animeGenre = genres.firstOrNull {
                    it.title.contains("انیمه") || it.title.contains("anime", ignoreCase = true)
                }
                if (animeGenre != null) {
                    found = true
                    animeGenreId = animeGenre.id
                    loadAnime(0)
                } else {
                    genreNotFound = true
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                resolvingGenre = false
                // When a genre was found, loadAnime owns isLoading from here.
                if (!found) isLoading = false
            }
        }
    }

    fun selectFilterType(filterType: FilterType) {
        selectedFilterType = filterType
        refresh()
    }

    fun loadAnime(page: Int = 0) {
        val genreId = animeGenreId ?: return
        viewModelScope.launch {
            try {
                if (page == 0) {
                    isLoading = true
                } else {
                    isLoadingMore = true
                }
                errorMessage = null

                val newSeries = repository.getSeries(page, genreId, selectedFilterType)

                // Filter out series with Farsi titles
                val filteredSeries = newSeries.filter { seriesItem ->
                    LanguageUtils.shouldDisplayTitle(seriesItem.title)
                }

                // If we get fewer series than expected, we've reached the end
                canLoadMore = filteredSeries.isNotEmpty()

                if (page == 0) {
                    series = filteredSeries
                } else {
                    series = series + filteredSeries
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

    fun loadMoreAnime() {
        if (!isLoading && !isLoadingMore && canLoadMore && animeGenreId != null) {
            loadAnime(currentPage + 1)
        }
    }

    fun retry() {
        if (animeGenreId == null) {
            resolveAnimeGenre()
        } else {
            loadAnime(currentPage)
        }
    }

    fun refresh() {
        if (animeGenreId == null) {
            resolveAnimeGenre()
        } else {
            loadAnime(0)
        }
    }
}
