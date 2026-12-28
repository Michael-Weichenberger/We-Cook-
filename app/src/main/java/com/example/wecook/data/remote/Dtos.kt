package com.example.wecook.data.remote

import kotlinx.serialization.Serializable

// Spoonacular liefert Zahlen mal als 4, mal als 4.0. Double liest beides.

@Serializable
data class SearchResponseDto(
    val results: List<RecipeSummaryDto> = emptyList(),
)

@Serializable
data class RecipeSummaryDto(
    val id: Int,
    val title: String = "",
    val image: String? = null,
    val readyInMinutes: Double? = null,
    val servings: Double? = null,
)

@Serializable
data class RecipeInformationDto(
    val id: Int,
    val title: String = "",
    val image: String? = null,
    val readyInMinutes: Double? = null,
    val servings: Double? = null,
    val sourceUrl: String? = null,
    val extendedIngredients: List<IngredientDto> = emptyList(),
    val analyzedInstructions: List<InstructionDto> = emptyList(),
)

@Serializable
data class IngredientDto(
    val original: String = "",
)

@Serializable
data class InstructionDto(
    val steps: List<StepDto> = emptyList(),
)

@Serializable
data class StepDto(
    val step: String = "",
)

@Serializable
data class JokeDto(
    val text: String = "",
)
