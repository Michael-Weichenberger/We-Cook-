package com.example.wecook.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * Antwort auf Suche, Filter, Zufall und Einzelabruf. Ein Gericht hat bei TheMealDB
 * zwanzig durchnummerierte Zutaten- und Mengenfelder, deshalb bleibt es hier ein
 * rohes JSON-Objekt und wird in den Mappern gelesen. Ohne Treffer ist [meals] null.
 */
@Serializable
data class MealsResponse(val meals: List<JsonObject>? = null)

@Serializable
data class CategoriesResponse(val categories: List<CategoryDto> = emptyList())

@Serializable
data class CategoryDto(
    @SerialName("strCategory") val name: String = "",
    @SerialName("strCategoryThumb") val imageUrl: String? = null,
)
