package com.example.wecook.ui.Fragmente

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.wecook.MainViewModel
import com.example.wecook.databinding.FragmentListBinding
import com.example.wecook.ui.Fragmente.Adapter.RezepteListAdapter


class ListFragment : Fragment() {

    // ViewModel zum Verwalten von UI-bezogenen Daten
    private val viewModel: MainViewModel by viewModels()

    // Adapter zur Anzeige der Rezeptliste
    private lateinit var adapter: RezepteListAdapter

    // View Binding für effiziente Referenzierung von UI-Elementen
    private lateinit var binding: FragmentListBinding

    //Layout des Fragments erstellen
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Initialisierungen, Listener
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Konfiguration des RecyclerView für die Rezeptliste
        val recipeRecyclerView = binding.rezepteRV

        // Initialisierung des Adapters und Setzen des Click-Listeners für Rezeptelemente
        adapter = RezepteListAdapter(emptyList()) { recipeId ->
            val action = ListFragmentDirections.actionListFragmentToDetailFragment(recipeId.id)
            Log.d("LoadRecipeDetails2", "$recipeId") // Log für Debugging
            findNavController().navigate(action) // Navigation zur Detailansicht des Rezepts
        }
        recipeRecyclerView.adapter = adapter

        // Beobachten von Änderungen an der Rezeptliste im ViewModel
        viewModel.recipes.observe(viewLifecycleOwner) { recipes ->
            adapter.updateRecipes(recipes) // Aktualisierung des Adapters bei neuen Rezepten
        }

        // Initiales Laden von Rezepten mit Standardparametern
        viewModel.loadRecipes("Asian", 20, 10, listOf("Hauptgericht"), listOf("Asiatisch"))

        // TextWatcher für die Suchleiste (Echtzeit-Suche)
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            // Wird nach jeder Änderung des Suchtextes aufgerufen
            override fun afterTextChanged(s: Editable?) {
                try {
                    // Abfrage der Rezepte mit dem aktuellen Suchbegriff und weiteren Parametern
                    val searchQuery = s.toString()
                    val dishTypes = listOf("Hauptgericht", "Dessert")
                    viewModel.loadRecipes(searchQuery, 20, 10, dishTypes, listOf("Asiatisch"))
                } catch (e: Exception) {
                    // Fehlerbehandlung, falls die API-Anfrage fehlschlägt
                    activity?.runOnUiThread {
                        Toast.makeText(requireContext(), "API-Anfrage fehlgeschlagen", Toast.LENGTH_SHORT).show()
                    }
                    Log.e("ListFragment", "API Error: ${e.message}") // Fehlerprotokollierung
                }
            }
        })
        // Click-Listener für den Zurück-Button
        binding.BackBtn.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}