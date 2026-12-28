package com.example.wecook.data

import com.example.wecook.data.local.FavoriteEntity
import com.example.wecook.data.model.Category
import com.example.wecook.data.model.Ingredient
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.remote.CategoryDto
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private const val MAX_INGREDIENTS = 20
private const val FIELD_SEPARATOR = "\t"
private val whitespace = Regex("\\s+")
private val lineBreak = Regex("\\r?\\n")

// "Step 1", "2." oder "3)" allein auf einer Zeile ist nur eine Nummerierung.
private val stepLabel = Regex("^(?:step\\s*)?\\d+\\s*[.:)]?$", RegexOption.IGNORE_CASE)
private val stepPrefix = Regex("^(?:step\\s*)?\\d+\\s*[.:)]\\s+", RegexOption.IGNORE_CASE)

private fun JsonObject.text(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.replace(whitespace, " ")?.trim()?.ifEmpty { null }

/** Liest ein Gericht. null, wenn ID oder Name fehlen. */
fun JsonObject.toRecipeDetail(): RecipeDetail? {
    val id = text("idMeal")?.toIntOrNull() ?: return null
    val title = text("strMeal") ?: return null
    val ingredients = (1..MAX_INGREDIENTS).mapNotNull { index ->
        val name = text("strIngredient$index") ?: return@mapNotNull null
        Ingredient(name = name, measure = text("strMeasure$index").orEmpty())
    }
    val instructions = (this["strInstructions"] as? JsonPrimitive)?.contentOrNull.orEmpty()
    return RecipeDetail(
        id = id,
        title = title,
        imageUrl = text("strMealThumb"),
        category = text("strCategory"),
        area = text("strArea"),
        ingredients = ingredients,
        steps = splitSteps(instructions),
        sourceUrl = text("strSource"),
        videoUrl = text("strYoutube"),
    )
}

/** Liest einen Listeneintrag. Filterergebnisse nennen ihre Kategorie nicht, dann gilt [fallbackCategory]. */
fun JsonObject.toRecipeSummary(fallbackCategory: String? = null): RecipeSummary? {
    val id = text("idMeal")?.toIntOrNull() ?: return null
    val title = text("strMeal") ?: return null
    return RecipeSummary(
        id = id,
        title = title,
        imageUrl = text("strMealThumb"),
        category = text("strCategory") ?: fallbackCategory,
        area = text("strArea"),
    )
}

/** Zerlegt die Anleitung in Schritte: ein Schritt je Zeile, ohne Nummerierung. */
fun splitSteps(instructions: String): List<String> =
    instructions.split(lineBreak)
        .map { it.replace(whitespace, " ").trim() }
        .filterNot { it.isEmpty() || stepLabel.matches(it) }
        .map { it.replaceFirst(stepPrefix, "") }

fun CategoryDto.toDomain(): Category? =
    name.trim().takeIf { it.isNotEmpty() }?.let { Category(it, imageUrl?.trim()?.ifEmpty { null }) }

fun RecipeDetail.toEntity(savedAt: Long) = FavoriteEntity(
    id = id,
    title = title,
    imageUrl = imageUrl,
    category = category,
    area = area,
    ingredients = ingredients.joinToString("\n") { it.measure + FIELD_SEPARATOR + it.name },
    steps = steps.joinToString("\n"),
    sourceUrl = sourceUrl,
    videoUrl = videoUrl,
    savedAt = savedAt,
)

fun FavoriteEntity.toDetail() = RecipeDetail(
    id = id,
    title = title,
    imageUrl = imageUrl,
    category = category,
    area = area,
    ingredients = ingredients.lines().filter { it.isNotBlank() }.map { line ->
        Ingredient(name = line.substringAfter(FIELD_SEPARATOR), measure = line.substringBefore(FIELD_SEPARATOR, ""))
    },
    steps = steps.lines().filter { it.isNotBlank() },
    sourceUrl = sourceUrl,
    videoUrl = videoUrl,
)

fun FavoriteEntity.toSummary() = RecipeSummary(id, title, imageUrl, category, area)
