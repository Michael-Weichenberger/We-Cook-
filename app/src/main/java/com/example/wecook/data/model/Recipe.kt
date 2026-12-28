package com.example.wecook.data.model

/** Ein Rezept, wie es in Listen erscheint. */
data class RecipeSummary(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    val category: String?,
    val area: String?,
)

data class Ingredient(val name: String, val measure: String)

/** Ein Rezept mit Zutaten und Arbeitsschritten. */
data class RecipeDetail(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    val category: String?,
    val area: String?,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
    val sourceUrl: String?,
    val videoUrl: String?,
) {
    fun toSummary() = RecipeSummary(id, title, imageUrl, category, area)
}

/** Eine Rezeptkategorie von TheMealDB, zum Beispiel "Dessert". */
data class Category(val name: String, val imageUrl: String?)
