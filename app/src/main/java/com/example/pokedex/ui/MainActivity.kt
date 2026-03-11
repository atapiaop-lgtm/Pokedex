package com.example.pokedex.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pokedex.R
import com.example.pokedex.model.Pokemon
import com.example.pokedex.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: PokemonAdapter
    private val pokemonList = mutableListOf<Pokemon>()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val button = findViewById<Button>(R.id.btnBuscar)
        val input = findViewById<EditText>(R.id.etPokemon)
        val btnLimpiar = findViewById<Button>(R.id.btnLimpiar)

        adapter = PokemonAdapter(pokemonList)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        button.setOnClickListener {

            val idText = input.text.toString()

            if (idText.isNotEmpty()) {

                val id = idText.toInt()
                buscarPokemon(id)

            } else {

                Toast.makeText(
                    this,
                    "Ingrese un número de Pokémon",
                    Toast.LENGTH_SHORT
                ).show()

            }
        }
        btnLimpiar.setOnClickListener {

            pokemonList.clear()
            adapter.notifyDataSetChanged()
        }
    }

    private fun buscarPokemon(id: Int) {

        RetrofitClient.api.getPokemon(id)
            .enqueue(object : Callback<Pokemon> {

                override fun onResponse(
                    call: Call<Pokemon>,
                    response: Response<Pokemon>
                ) {

                    if (response.isSuccessful) {

                        val pokemon = response.body()

                        pokemon?.let {

                            pokemonList.add(it)
                            adapter.notifyItemInserted(pokemonList.size - 1)

                        }

                    } else {

                        Toast.makeText(
                            this@MainActivity,
                            "Pokémon no encontrado",
                            Toast.LENGTH_SHORT
                        ).show()

                    }
                }

                override fun onFailure(call: Call<Pokemon>, t: Throwable) {

                    Toast.makeText(
                        this@MainActivity,
                        "Error de conexión",
                        Toast.LENGTH_SHORT
                    ).show()

                }

            })
    }
}