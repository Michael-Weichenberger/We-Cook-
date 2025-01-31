package com.example.wecook.ui.Fragmente

import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.Fragment
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.wecook.R
import com.example.wecook.databinding.FragmentRegistrierungBinding


class RegistrierenFragment : Fragment() {

    private lateinit var binding:FragmentRegistrierungBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRegistrierungBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.RegestrierenBTN2.setOnClickListener {
            findNavController().navigate(R.id.action_RegistrierenFragment_to_homeFragment)

        }
    }
}
