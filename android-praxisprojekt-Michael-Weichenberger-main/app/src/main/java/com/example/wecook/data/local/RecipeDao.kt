package com.example.wecook.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface RecipeDao {
    @Query("SELECT * FROM favorite_recipes")
    fun getAllRecipes(): LiveData<List<FavoriteRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFavoriteRecipe(favoriteRecipe: FavoriteRecipe): Long


}

