package com.example.e_media.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_media.data.AppDatabase
import com.example.e_media.data.MovieEntity
import com.example.e_media.data.toEntity
import com.example.e_media.data.toMovie
import com.example.e_media.model.Movie
import com.example.e_media.network.MovieApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService = MovieApiService.create()
    private val movieDao = AppDatabase.getDatabase(application).movieDao()
    
    var movieList = mutableStateOf<List<Movie>>(emptyList())
        private set

    val watchlist: Flow<List<Movie>> = movieDao.getWatchlist().map { entities ->
        entities.map { it.toMovie() }
    }

    val watchlistIds: Flow<Set<Int>> = movieDao.getWatchlist().map { entities ->
        entities.map { it.id }.toSet()
    }
        
    var isLoading = mutableStateOf(false)
        private set

    var selectedCategory = mutableStateOf("Popular")
        private set

    var searchQuery = mutableStateOf("")
        private set

    private val searchFlow = MutableStateFlow("")

    var selectedMovie = mutableStateOf<Movie?>(null)
        private set

    init {
        fetchMovies()
        setupSearchDebounce()
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchFlow
                .debounce(500L)
                .collectLatest { query ->
                    if (query.isNotBlank()) {
                        performSearch(query)
                    }
                }
        }
    }

    fun fetchMovieById(movieId: Int) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                // First check if it's already in our list or watchlist to avoid network call if possible
                // But for details, fresh data from API is better
                val movie = apiService.getMovieDetails(movieId)
                selectedMovie.value = movie
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading.value = false
            }
        }
    }

    fun clearSelectedMovie() {
        selectedMovie.value = null
    }

    fun fetchMovies() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = apiService.getPopularMovies()
                movieList.value = response.results
                searchQuery.value = ""
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading.value = false
            }
        }
    }

    fun searchMovies(query: String) {
        searchQuery.value = query
        if (query.isBlank()) {
            fetchMovies()
        } else {
            searchFlow.value = query
        }
    }

    private suspend fun performSearch(query: String) {
        isLoading.value = true
        try {
            val response = apiService.searchMovies(query)
            movieList.value = response.results
        } catch (e: Exception) {
            // Handle error
        } finally {
            isLoading.value = false
        }
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
        // In a real app, you might fetch different endpoints based on category
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            if (movieDao.isFavorite(movie.id)) {
                movieDao.removeFromWatchlist(movie.toEntity())
            } else {
                movieDao.addToWatchlist(movie.toEntity())
            }
        }
    }

    suspend fun isFavorite(movieId: Int): Boolean {
        return movieDao.isFavorite(movieId)
    }
}
