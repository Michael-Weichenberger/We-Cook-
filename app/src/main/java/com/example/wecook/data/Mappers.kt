package com.example.wecook.data

import com.example.wecook.data.local.FavoriteEntity
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.remote.RecipeInformationDto
import com.example.wecook.data.remote.RecipeSummaryDto
import kotlin.math.roundToInt

private val whitespace = Regex("\\s+")

/** Zeilenumbrüche und Mehrfach-Leerzeichen raus, damit jeder Eintrag eine Zeile bleibt. */
private fun String.singleLine(): String = replace(whitespace, " ").trim()

/** Spoonacular meldet fehlende Angaben oft als 0 oder -1. */
private fun Double?.positiveOrNull(): Int? = this?.roundToInt()?.takeIf { it > 0 }

private fun String?.notBlankOrNull(): String? = this?.takeIf { it.isNotBlank() }

fun RecipeSummaryDto.toDomain() = RecipeSummary(
    id = id,
    title = title.singleLine(),
    imageUrl = image.notBlankOrNull(),
    readyInMinutes = readyInMinutes.positiveOrNull(),
    servings = servings.positiveOrNull(),
)

fun RecipeInformationDto.toDomain() = RecipeDetail(
    id = id,
    title = title.singleLine(),
    imageUrl = image.notBlankOrNull(),
    readyInMinutes = readyInMinutes.positiveOrNull(),
    servings = servings.positiveOrNull(),
    ingredients = extendedIngredients.map { it.original.singleLine() }.filter { it.isNotEmpty() }.distinct(),
    steps = analyzedInstructions.flatMap { it.steps }.map { it.step.singleLine() }.filter { it.isNotEmpty() },
    sourceUrl = sourceUrl.notBlankOrNull(),
)

fun RecipeDetail.toEntity(savedAt: Long) = FavoriteEntity(
    id = id,
    title = title,
    imageUrl = imageUrl,
    readyInMinutes = readyInMinutes,
    servings = servings,
    ingredients = ingredients.joinToString("\n"),
    steps = steps.joinToString("\n"),
    sourceUrl = sourceUrl,
    savedAt = savedAt,
)

fun FavoriteEntity.toDetail() = RecipeDetail(
    id = id,
    title = title,
    imageUrl = imageUrl,
    readyInMinutes = readyInMinutes,
    servings = servings,
    ingredients = ingredients.split("\n").filter { it.isNotEmpty() },
    steps = steps.split("\n").filter { it.isNotEmpty() },
    sourceUrl = sourceUrl,
)

fun FavoriteEntity.toSummary() = RecipeSummary(id, title, imageUrl, readyInMinutes, servings)
