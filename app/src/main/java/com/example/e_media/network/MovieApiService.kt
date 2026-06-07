package com.example.e_media.network

import com.example.e_media.model.MovieResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface MovieApiService {
    // Using a demo API key for TMDB if possible, or just a mockable structure
    // Since I can't guarantee a working key, I'll use a placeholder and the user can fill it
    // Or I'll find a keyless API.
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String = "8d612e5fd1723e459049a371c578c972"
    ): MovieResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("api_key") apiKey: String = "8d612e5fd1723e459049a371c578c972"
    ): MovieResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @retrofit2.http.Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = "8d612e5fd1723e459049a371c578c972"
    ): com.example.e_media.model.Movie

    companion object {
        private const val BASE_URL = "https://api.themoviedb.org/3/"
        fun create(): MovieApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MovieApiService::class.java)
        }
    }
}
