package com.example.wecook.ui.Fragmente.Adapter


import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.wecook.R
import com.example.wecook.data.model.Recipe
import com.example.wecook.databinding.RezepteItemBinding
import com.example.wecook.ui.Fragmente.ListFragmentDirections

class RezepteListAdapter(private var recipes: List<Recipe>, private val onItemClickListener: (Recipe) -> Unit) :
    RecyclerView.Adapter<RezepteListAdapter.RezeptViewHolder>() {

    // ViewHolder für einzelne Rezeptelemente
    inner class RezeptViewHolder(val binding: RezepteItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Erzeugt ViewHolder-Instanzen
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RezeptViewHolder {
        val binding = RezepteItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RezeptViewHolder(binding)
    }

    // Bindet Daten an jeden ViewHolder
    override fun onBindViewHolder(holder: RezeptViewHolder, position: Int) {
        val recipe = recipes[position]

        // Rezepttitel und Kochzeit setzen
        holder.binding.recipeTitleIVhome.text = recipe.title


        // Rezeptbild mit Coil laden, Platzhalter und Fehlerbild definieren
        holder.binding.recipeImageIVhome.load(recipe.image) {
            placeholder(R.drawable.ic_launcher_background)
            error(R.drawable.ic_launcher_foreground)
        }

        // Klick auf Rezept behandeln: Navigation zum Detailfragment mit Rezept-ID
        holder.binding.root.setOnClickListener {
            onItemClickListener(recipe)
            Log.d("LoadRecipeDetails4", "${recipe.id}")
        }
    }

    // Anzahl der Rezeptelemente
    override fun getItemCount(): Int = recipes.size

    // Aktualisiert die Rezeptliste bei neuen Daten
    fun updateRecipes(newRecipes: List<Recipe>) {
        recipes = newRecipes
        notifyDataSetChanged()
    }
}
