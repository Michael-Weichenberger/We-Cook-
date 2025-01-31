package com.example.wecook.ui.Fragments

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wecook.MainViewModel
import com.example.wecook.R
import com.example.wecook.data.local.getDatabase
import com.example.wecook.databinding.FragmentHomeBinding
import com.example.wecook.ui.Fragmente.Adapter.RezepteHomeAdapter


class HomeFragment : Fragment() {

    // View Binding für effiziente Referenzierung von UI-Elementen
    private lateinit var binding: FragmentHomeBinding

    // ViewModel zum Verwalten von UI-bezogenen Daten
    private lateinit var viewModel: MainViewModel

    // Adapter zur Anzeige der Liste von Favoritenrezepten
    private lateinit var favoriteRecipesAdapter: RezepteHomeAdapter

    //das Layout des Fragments wird erstellt
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(layoutInflater)
        return binding.root
    }

    // Initialisierungen, Listener
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewModelProvider zur Bereitstellung des ViewModels
        viewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        // Navigationsaktion zum Suchbildschirm
        binding.searchButton.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_listFragment)
        }

        // Beobachten von Änderungen am zufälligen Essenswitz im ViewModel
        viewModel.randomFoodJoke.observe(viewLifecycleOwner) { randomFoodJoke ->
            randomFoodJoke?.let { joke ->
                // Formatierung des Witzes mit neuen Zeilen nach Sätzen
                val formattedJoke = SpannableStringBuilder()
                joke.split(". ").forEach { sentence ->
                    formattedJoke.append(sentence.trim()).append(".\n")
                }
                binding.textViewJokes.text = formattedJoke
            } ?: run {
                binding.textViewJokes.text = "Etwas ist schief gelaufen. Bitte versuche es erneut."
            }
        }

        // Laden eines zufälligen Essenswitzes im ViewModel
        viewModel.fetchRandomFoodJoke()

        // Einrichten des Adapters für die Favoritenliste
        favoriteRecipesAdapter = RezepteHomeAdapter(emptyList())  // Beginne mit einer leeren Liste
        binding.HomeRV.adapter = favoriteRecipesAdapter
        binding.HomeRV.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // Beobachten von Änderungen an den Favoritenrezepten
        viewModel.favoriteRecipes.observe(viewLifecycleOwner) { favoriteRecipes ->
            favoriteRecipesAdapter.updateRecipes(favoriteRecipes)
        }

        // Click-Listener für Navigation zur Detailansicht
        favoriteRecipesAdapter.setOnItemClickListener { recipeId ->
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(recipeId)
            findNavController().navigate(action)
        }
    }
}