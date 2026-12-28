package com.example.wecook.data.model

/** Ein Rezept, wie es in Listen erscheint. */
data class RecipeSummary(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    val readyInMinutes: Int?,
    val servings: Int?,
)

/** Ein Rezept mit Zutaten und Arbeitsschritten. */
data class RecipeDetail(
    val id: Int,
    val title: String,
    val imageUrl: String?,
    val readyInMinutes: Int?,
    val servings: Int?,
    val ingredients: List<String>,
    val steps: List<String>,
    val sourceUrl: String?,
) {
    fun toSummary() = RecipeSummary(id, title, imageUrl, readyInMinutes, servings)
}
