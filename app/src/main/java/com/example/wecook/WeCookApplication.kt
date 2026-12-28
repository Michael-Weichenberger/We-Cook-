package com.example.wecook

import android.app.Application
import com.example.wecook.data.DefaultRecipeRepository
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.local.WeCookDatabase
import com.example.wecook.data.remote.createMealDbApi

/** Hält die eine Repository-Instanz, die sich alle ViewModels teilen. */
class WeCookApplication : Application() {

    val repository: RecipeRepository by lazy {
        DefaultRecipeRepository(
            api = createMealDbApi(logRequests = BuildConfig.DEBUG),
            favoriteDao = WeCookDatabase.create(this).favoriteDao(),
        )
    }
}
