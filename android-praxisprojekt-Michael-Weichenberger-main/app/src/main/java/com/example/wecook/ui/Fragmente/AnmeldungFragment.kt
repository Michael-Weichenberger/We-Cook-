package com.example.wecook.ui.Fragmente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.wecook.R
import com.example.wecook.databinding.FragmentAnmeldungBinding



class AnmeldungFragment : Fragment() {

    private lateinit var binding:FragmentAnmeldungBinding


    // Methode zum Erzeugen der View des Fragments
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAnmeldungBinding.inflate(layoutInflater)
        return binding.root
    }
    // Methode, die nach dem Erzeugen der View aufgerufen wird
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // OnClickListener für den Anmelden-Button setzen
        binding.AnmeldenBTN2.setOnClickListener {
            findNavController().navigate(R.id.action_anmeldungFragment_to_homeFragment)

        }
    }
}
