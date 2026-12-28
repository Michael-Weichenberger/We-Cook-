package com.example.wecook.data

import com.example.wecook.data.model.Ingredient
import com.example.wecook.data.remote.MealImageSize
import com.example.wecook.data.remote.ingredientImageUrl
import com.example.wecook.data.remote.mealImageUrl
import com.example.wecook.sampleRecipe
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun `steps are split by line and lose their numbering`() {
        val text = "STEP 1\r\nHeat the oil.\r\n\r\n2. Add the onion.\r\nStep 3: Simmer for 10 minutes.\r\n4)\r\n350g flour goes in last."

        assertEquals(
            listOf("Heat the oil.", "Add the onion.", "Simmer for 10 minutes.", "350g flour goes in last."),
            splitSteps(text),
        )
    }

    @Test
    fun `blank instructions give no steps`() {
        assertEquals(emptyList<String>(), splitSteps(" \r\n "))
    }

    @Test
    fun `a meal without id or name is dropped`() {
        assertNull(JsonObject(mapOf("strMeal" to JsonPrimitive("Ohne ID"))).toRecipeDetail())
        assertNull(JsonObject(mapOf("idMeal" to JsonPrimitive("abc"), "strMeal" to JsonPrimitive("x"))).toRecipeSummary())
        assertNull(JsonObject(mapOf("idMeal" to JsonPrimitive("7"), "strMeal" to JsonPrimitive("  "))).toRecipeSummary())
    }

    @Test
    fun `a favorite survives the round trip through the database row`() {
        val recipe = sampleRecipe(7).copy(
            ingredients = listOf(Ingredient("Salt", ""), Ingredient("Olive Oil", "2 tbsp")),
            videoUrl = "https://example.org/v",
        )

        val entity = recipe.toEntity(savedAt = 5L)

        assertEquals(recipe, entity.toDetail())
        assertEquals(recipe.toSummary(), entity.toSummary())
        assertEquals(5L, entity.savedAt)
    }

    @Test
    fun `meal photos get a size suffix, other addresses stay as they are`() {
        val photo = "https://www.themealdb.com/images/media/meals/abc.jpg"

        assertEquals("$photo/medium", mealImageUrl(photo, MealImageSize.MEDIUM))
        assertEquals("$photo/large", mealImageUrl("$photo/large", MealImageSize.LARGE))
        assertEquals("https://example.org/a.jpg", mealImageUrl("https://example.org/a.jpg", MealImageSize.LARGE))
        assertNull(mealImageUrl(null, MealImageSize.SMALL))
    }

    @Test
    fun `ingredient photos encode spaces`() {
        assertEquals(
            "https://www.themealdb.com/images/ingredients/Olive%20Oil-small.png",
            ingredientImageUrl(" Olive Oil "),
        )
    }
}
