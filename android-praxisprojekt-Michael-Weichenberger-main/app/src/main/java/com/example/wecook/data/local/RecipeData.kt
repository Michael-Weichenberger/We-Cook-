package com.example.wecook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_recipes")
data class FavoriteRecipe(
    @PrimaryKey
    val id: Int = 0,
    val title: String,
    val ingredients: String,
    val instructions: String,
    val imageUrl: String,
    val isFavorite: Boolean = false
)
