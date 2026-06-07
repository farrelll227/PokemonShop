package com.example.e_media.model

data class MovieResponse(
    val results: List<Movie>
)

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val poster_path: String,
    val vote_average: Double,
    val release_date: String
) {
    val imageUrl: String
        get() = "https://image.tmdb.org/t/p/w500$poster_path"
    
    val rating: String
        get() = "⭐ $vote_average"
}
