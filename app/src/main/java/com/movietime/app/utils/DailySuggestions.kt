package com.movietime.app.utils

import com.movietime.app.data.model.Movie
import kotlin.random.Random

// Daily suggestions: the newest and best-rated movies, picked fresh every day.
// The pool is the top 20 movies sorted by newest year first, then highest
// IMDb rating; those 20 are shuffled with a seed from today's date, so the
// same 5 suggestions show all day and a fresh 5 show tomorrow.
object DailySuggestions {
    fun pickDaily(movies: List<Movie>, count: Int = 5): List<Movie> {
        if (movies.isEmpty()) return emptyList()
        val pool = movies
            .sortedWith(compareByDescending<Movie> { it.year }.thenByDescending { it.imdb })
            .take(20)
        // Epoch day (UTC): the same seed all day, a new seed tomorrow.
        val daySeed = System.currentTimeMillis() / 86_400_000L
        return pool.shuffled(Random(daySeed)).take(count)
    }
}
