package com.example.wecook.data.model

// Datenklasse für die Antwort des Endpunkts recipes/complexSearch
data class RecipeSearchResponse(
    val offset: Int,
    val number: Int,
    val results: List<Recipe>,
    val totalResults: Int,

    )

data class RecipeDetails(
    val id: Int,
    val title: String,
    val ingredients: List<String>,
    val instructions: String,
    val imageUrl: String
)

// Datenklasse für ein Rezept
data class Recipe(
    val id: Int,
    val title: String,
    val image: String,
    val imageType: String,
    val readyInMinutes: Int?,
    val servings: Int? = null, // Anzahl der Portionen
    val sourceUrl: String? = null, // URL zur Quelle des Rezepts
    val aggregateLikes: Int? = null, // Anzahl der Likes für das Rezept
    val vegetarian: Boolean? = null, // Ob das Rezept vegetarisch ist
    val vegan: Boolean? = null, // Ob das Rezept vegan ist
    val glutenFree: Boolean? = null, // Ob das Rezept glutenfrei ist
    val dairyFree: Boolean? = null, // Ob das Rezept laktosefrei ist
    val veryHealthy: Boolean? = null, // Ob das Rezept als sehr gesund eingestuft wird
    val cheap: Boolean? = null, // Ob das Rezept als preiswert eingestuft wird
    val ketogenic: Boolean? = null, // Ob das Rezept ketogen ist
    val whole30: Boolean? = null, // Ob das Rezept Whole30-konform ist
    val dishTypes: List<String>? = null, // Liste der Gerichtstypen (z.B. "Hauptgericht", "Dessert")
    val cuisines: List<String>? = null, // Liste der Küchenrichtungen (z.B. "Italienisch", "Asiatisch")
    val extendedIngredients: List<Ingredient>? = null, // Liste der Zutaten
    val nutrition: Nutrition? = null // Nährwertinformationen des Rezepts
)

data class ReadyInMinutes
    (val value: Int)

data class Ingredient(
    val id: Int,
    val name: String,
    val amount: Double? = null, // Menge der Zutat (z.B. 2.5)
    val unit: String? = null, // Einheit der Zutat (z.B. "Tassen")
    val image: String? = null // Bild der Zutat
)

data class Nutrition(
    val nutrients: List<Nutrient>? = null,
    val caloricBreakdown: Map<String, Double>? = null,
    val weightPerServing: Weight? = null
)

data class Nutrient(
    val name: String,
    val amount: Double,
    val unit: String
)

data class Weight(
    val amount: Double,
    val unit: String
)

// Datenklasse für Zutateninformationen eines Rezepts
data class RecipeIngredient(
    val usedIngredients: List<Ingredient>,
    val missedIngredients: List<Ingredient>,
    val unusedIngredients: List<Ingredient>
)

// Datenklasse für die Antwort des Endpunkts miscellaneous/randomFoodJoke
data class RandomFoodJokeResponse(
    val text: String
)

// Datenklasse für die Antwort des Endpunkts wine/wineRecommendation
data class WineRecommendationResponse(
    val pairedWines: List<String>,
    // Weitere Attribute können je nach Bedarf hinzugefügt werden
)

// Datenklasse für die Antwort des Endpunkts wine/dishPairing
data class DishPairingResponse(
    val pairedWines: List<String>,
    // Weitere Attribute können je nach Bedarf hinzugefügt werden
)

data class RecipeInstructionsAndIngredients(
    val id: Int,
    val title: String,
    val image: String, // Bild URL
    val extendedIngredients: List<ExtendedIngredient>,  // Liste der erweiterten Zutaten
    val analyzedInstructions: List<AnalyzedInstruction> // Liste der analysierten Anweisungen
) {

}

data class ExtendedIngredient(
    val original: String, // Der ursprüngliche Zutatenname
    // ... weitere Eigenschaften der Zutat
)

data class AnalyzedInstruction(
    val name: String,
    val steps: List<Step> // Liste der Schritte in dieser Anweisung
)

data class Step(
    val number: Int,
    val step: String

)
