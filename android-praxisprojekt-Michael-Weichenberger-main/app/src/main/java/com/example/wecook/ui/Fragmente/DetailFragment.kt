package com.example.wecook.ui.Fragments

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import coil.load
import com.example.wecook.databinding.FragmentDetailBinding
import com.example.wecook.MainViewModel
import com.example.wecook.R
import com.example.wecook.data.local.FavoriteRecipe
import com.example.wecook.data.model.RecipeInstructionsAndIngredients

class DetailFragment : Fragment() {

    // View Binding für effiziente View-Referenzen
    private lateinit var binding: FragmentDetailBinding
    private val viewModel: MainViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs() // Argument aus Navigation

    // Fragment-Layout initialisieren
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Nach dem Erstellen der View
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recipeId = args.recipeId // Rezept-ID aus Argumenten
        viewModel.loadRecipeDetails(recipeId.toString())
        Log.d("LoadRecipeDetails1", "$recipeId") // Log für Debugging

        // Beobachten der Rezeptdetails im ViewModel
        viewModel.recipeDetails.observe(viewLifecycleOwner) { recipeDetails ->
            recipeDetails?.let {
                // Details anzeigen, falls vorhanden
                binding.textViewTitle.text = it.title
                loadImageFromApi(it.image, binding.DetailIv)

                // Zutatenliste formatieren
                val ingredientsText = SpannableStringBuilder("Zutaten:\n\n")
                it.extendedIngredients.forEach { ingredient ->
                    ingredientsText.append("\u2022 $ingredient\n")
                }
                binding.textViewIngredients.text = ingredientsText

                // Anleitung formatieren
                val instructionsText = SpannableStringBuilder("Anleitung:\n\n")
                it.analyzedInstructions.getOrNull(0)?.steps?.forEach { step ->
                    instructionsText.append("\u2022 ${step.step}\n")
                }
                binding.textViewRecipe.text = instructionsText

                setupAddToFavoritesButton(it) // Button für Favoriten konfigurieren
            } ?: run {
                // Fehlermeldung, falls Details nicht geladen werden konnten
                Toast.makeText(requireContext(), "Fehler beim Laden der Rezeptdetails", Toast.LENGTH_SHORT).show()
            }

            // Zurück-Button
            binding.ZurCk.setOnClickListener {
                findNavController().navigate(R.id.action_detailFragment_to_homeFragment)
            }
        }
    }

    // Bild aus API laden (mit Platzhaltern)
    private fun loadImageFromApi(imageUrl: String, imageView: ImageView) {
        imageView.load(imageUrl) {
            placeholder(R.drawable.wecook)
            error(R.drawable.ic_launcher_background) // Standardbild bei Fehler
        }
    }

    // Button zum Hinzufügen zu Favoriten konfigurieren
    private fun setupAddToFavoritesButton(recipeDetails: RecipeInstructionsAndIngredients) {
        binding.buttonFavorite.setOnClickListener {
            // FavoriteRecipe-Objekt erstellen und speichern
            val favoriteRecipe = FavoriteRecipe(
                id = recipeDetails.id,
                title = recipeDetails.title,
                ingredients = recipeDetails.extendedIngredients.joinToString("\n"),
                instructions = recipeDetails.analyzedInstructions.getOrNull(0)?.steps?.joinToString("\n") { it.step } ?: "",
                imageUrl = recipeDetails.image,
                isFavorite = true
            )
            viewModel.saveFavoriteRecipe(favoriteRecipe)

            // Erfolgsmeldung und Navigation zurück zur Startseite
            Toast.makeText(requireContext(), "Rezept zu Favoriten hinzugefügt!", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_detailFragment_to_homeFragment)
        }
    }
}