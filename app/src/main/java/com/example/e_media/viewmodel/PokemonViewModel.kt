package com.example.e_media.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.e_media.model.PokemonResult
import com.example.e_media.network.PokeApiService
import kotlinx.coroutines.launch

class PokemonViewModel : ViewModel() {
    private val apiService = PokeApiService.create()
    
    var pokemonList = mutableStateOf<List<PokemonResult>>(emptyList())
        private set

    var selectedCategory = mutableStateOf("All")
        private set
        
    var isLoading = mutableStateOf(false)
        private set
        
    val likedPokemon = mutableStateListOf<String>()
    val cartItems = mutableStateListOf<PokemonResult>()

    val filteredPokemon: List<PokemonResult>
        get() {
            if (selectedCategory.value == "All") return pokemonList.value
            return pokemonList.value.filter { pokemon ->
                // Mock filtering logic based on name or ID since we don't have real categories yet
                // In a real app, you'd fetch types from PokeAPI
                when (selectedCategory.value) {
                    "Fire" -> pokemon.id % 5 == 0
                    "Water" -> pokemon.id % 5 == 1
                    "Electric" -> pokemon.id % 5 == 2
                    "Legendary" -> pokemon.id % 10 == 0
                    "Rare" -> pokemon.id % 3 == 0
                    else -> true
                }
            }
        }

    init {
        fetchPokemon()
    }

    private fun fetchPokemon() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = apiService.getPokemonList()
                pokemonList.value = response.results
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading.value = false
            }
        }
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }
    
    fun toggleLike(pokemonName: String) {
        if (likedPokemon.contains(pokemonName)) {
            likedPokemon.remove(pokemonName)
        } else {
            likedPokemon.add(pokemonName)
        }
    }

    fun addToCart(pokemon: PokemonResult) {
        cartItems.add(pokemon)
    }
}
