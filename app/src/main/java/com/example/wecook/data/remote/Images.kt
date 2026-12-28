package com.example.wecook.data.remote

import java.net.URLEncoder

/** Bildgrößen, die TheMealDB für Gerichtfotos anbietet. */
enum class MealImageSize(val suffix: String) {
    SMALL("/small"),
    MEDIUM("/medium"),
    LARGE("/large"),
}

private const val MEAL_IMAGE_PATH = "themealdb.com/images/media/meals/"
private const val INGREDIENT_IMAGE_BASE = "https://www.themealdb.com/images/ingredients/"

/** Hängt die gewünschte Größe an ein Gerichtfoto. Fremde Adressen bleiben unverändert. */
fun mealImageUrl(url: String?, size: MealImageSize): String? = when {
    url == null -> null
    MEAL_IMAGE_PATH in url && !url.endsWith(size.suffix) -> url + size.suffix
    else -> url
}

/** Kleines Foto einer Zutat. Nicht jede Zutat hat eines, dann antwortet der Server mit 404. */
fun ingredientImageUrl(name: String): String =
    INGREDIENT_IMAGE_BASE + URLEncoder.encode(name.trim(), "UTF-8").replace("+", "%20") + "-small.png"
