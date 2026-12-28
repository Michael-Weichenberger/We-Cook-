package com.example.wecook

import android.app.Application
import com.example.wecook.data.DefaultRecipeRepository
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.local.WeCookDatabase
import com.example.wecook.data.remote.createSpoonacularApi

/** Hält die eine Repository-Instanz, die sich alle ViewModels teilen. */
class WeCookApplication : Application() {

    val repository: RecipeRepository by lazy {
        val apiKey = BuildConfig.SPOONACULAR_API_KEY
        DefaultRecipeRepository(
            api = createSpoonacularApi(apiKey, logRequests = BuildConfig.DEBUG),
            favoriteDao = WeCookDatabase.create(this).favoriteDao(),
            hasApiKey = apiKey.isNotBlank(),
        )
    }
}
