package com.example.wecook.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.wecook.WeCookApplication
import com.example.wecook.data.RecipeRepository

/** Holt das Repository aus der Application, wenn eine ViewModel-Factory es braucht. */
fun CreationExtras.recipeRepository(): RecipeRepository =
    (checkNotNull(this[APPLICATION_KEY]) as WeCookApplication).repository
