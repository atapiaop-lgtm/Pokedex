package com.example.pokedex.ui

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.pokedex.model.Pokemon
import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.pokedex.R
import com.squareup.picasso.Picasso

class PokemonAdapter(
    private val pokemonList: List<Pokemon>
) : RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    class PokemonViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val name: TextView = view.findViewById(R.id.tvName)
        val height: TextView = view.findViewById(R.id.tvHeight)
        val weight: TextView = view.findViewById(R.id.tvWeight)
        val image: ImageView = view.findViewById(R.id.ivPokemon)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pokemon, parent, false)

        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {

        val pokemon = pokemonList[position]

        holder.name.text = pokemon.name.replaceFirstChar { it.uppercase() }
        holder.height.text = holder.itemView.context.getString(
            R.string.pokemon_height,
            pokemon.height
        )

        holder.weight.text = holder.itemView.context.getString(
            R.string.pokemon_weight,
            pokemon.weight
        )

        Picasso.get()
            .load(pokemon.sprites.front_default)
            .into(holder.image)
    }

    override fun getItemCount(): Int = pokemonList.size
}