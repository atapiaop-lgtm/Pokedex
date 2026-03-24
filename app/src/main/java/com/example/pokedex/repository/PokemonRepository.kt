package com.example.pokedex.repository

import android.util.Log
import com.example.pokedex.network.PokemonApiService
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonDao

class PokemonRepository(
    private val api: PokemonApiService,
    private val dao: PokemonDao
) {

    fun getPokemonById(id: Int): Pokemon? {
        return try {
            val response = api.getPokemon(id).execute()

            if (response.isSuccessful) {
                val pokemon = response.body()

                pokemon?.let {
                    dao.insertPokemon(it) // guardar en DB
                }

                pokemon
            } else {
                null
            }

        } catch (e: Exception) {
            Log.e("PokemonRepository", "Error obteniendo Pokémon", e)
            null
        }
    }
}