package com.example.wecook.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ein gespeichertes Rezept. Zutaten und Schritte stehen zeilenweise in je einem Textfeld,
 * bei den Zutaten trennt ein Tabulator Menge und Name.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val imageUrl: String?,
    val category: String?,
    val area: String?,
    val ingredients: String,
    val steps: String,
    val sourceUrl: String?,
    val videoUrl: String?,
    val savedAt: Long,
)
