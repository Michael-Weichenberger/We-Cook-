package com.example.wecook.ui.Fragmente.Adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.wecook.R
import com.example.wecook.data.local.FavoriteRecipe
import com.example.wecook.databinding.RezepteItemBinding
import com.example.wecook.ui.Fragments.HomeFragmentDirections

class RezepteHomeAdapter(private var recipes: List<FavoriteRecipe>) :
    RecyclerView.Adapter<RezepteHomeAdapter.FavoriteRecipeViewHolder>() {

    // Callback für Item-Klick-Ereignisse
    private var onItemClickListener: ((Int) -> Unit)? = null

    fun setOnItemClickListener(listener: (Int) -> Unit) {
        onItemClickListener = listener
    }

    // ViewHolder für einzelne Rezeptelemente
    inner class FavoriteRecipeViewHolder(val binding: RezepteItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Erzeugt ViewHolder-Instanzen
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteRecipeViewHolder {
        val binding = RezepteItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavoriteRecipeViewHolder(binding)
    }

    // Bindet Daten an jeden ViewHolder
    override fun onBindViewHolder(holder: FavoriteRecipeViewHolder, position: Int) {
        val recipe = recipes[position]

        // Rezepttitel setzen und Bild mit Coil laden
        holder.binding.recipeTitleIVhome.text = recipe.title
        holder.binding.recipeImageIVhome.load(recipe.imageUrl) {
            crossfade(true) // Sanfter Übergang beim Laden des Bildes
            placeholder(R.drawable.ic_launcher_background) // Platzhalter während des Ladens
            error(R.drawable.ic_launcher_foreground) // Fehlerbild, falls das Laden fehlschlägt
        }

        // Klick auf das Rezeptitem behandeln, zum Detailfragment navigieren
        holder.binding.root.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(recipe.id)
            Log.d("LoadRecipeDetails3", "${recipe.id}") // Rezept-ID für Debugging protokollieren
            holder.binding.root.findNavController().navigate(action)
        }
    }

    // Anzahl der Rezeptelemente
    override fun getItemCount(): Int = recipes.size

    // Aktualisiert die Rezeptliste, wenn neue Daten verfügbar sind
    fun updateRecipes(newRecipes: List<FavoriteRecipe>) {
        recipes = newRecipes
        notifyDataSetChanged()
    }
}