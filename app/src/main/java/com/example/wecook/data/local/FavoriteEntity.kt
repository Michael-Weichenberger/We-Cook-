package com.example.wecook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Ein gespeichertes Rezept. Zutaten und Schritte stehen zeilenweise in je einem Textfeld. */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val imageUrl: String?,
    val readyInMinutes: Int?,
    val servings: Int?,
    val ingredients: String,
    val steps: String,
    val sourceUrl: String?,
    val savedAt: Long,
)
