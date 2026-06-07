package com.example.e_media.network

import com.example.e_media.model.PokemonResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface PokeApiService {
    @GET("pokemon?limit=20")
    suspend fun getPokemonList(): PokemonResponse

    companion object {
        private const val BASE_URL = "https://pokeapi.co/api/v2/"
        fun create(): PokeApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PokeApiService::class.java)
        }
    }
}
