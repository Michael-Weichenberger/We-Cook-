package com.example.wecook.data

import com.example.wecook.data.remote.IngredientDto
import com.example.wecook.data.remote.InstructionDto
import com.example.wecook.data.remote.RecipeInformationDto
import com.example.wecook.data.remote.RecipeSummaryDto
import com.example.wecook.data.remote.StepDto
import com.example.wecook.sampleRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun `ingredients come from the original text, cleaned and without duplicates`() {
        val dto = RecipeInformationDto(
            id = 1,
            title = "  Pasta \n al Forno ",
            extendedIngredients = listOf(
                IngredientDto("200 g  Nudeln"),
                IngredientDto("  "),
                IngredientDto("1 Zwiebel,\ngewürfelt"),
                IngredientDto("200 g  Nudeln"),
            ),
        )

        val recipe = dto.toDomain()

        assertEquals("Pasta al Forno", recipe.title)
        assertEquals(listOf("200 g Nudeln", "1 Zwiebel, gewürfelt"), recipe.ingredients)
    }

    @Test
    fun `steps of every instruction block are kept in order`() {
        val dto = RecipeInformationDto(
            id = 1,
            analyzedInstructions = listOf(
                InstructionDto(listOf(StepDto("Teig kneten."), StepDto(""))),
                InstructionDto(listOf(StepDto("Sauce kochen."), StepDto("Servieren."))),
            ),
        )

        assertEquals(listOf("Teig kneten.", "Sauce kochen.", "Servieren."), dto.toDomain().steps)
    }

    @Test
    fun `zero, negative and missing numbers and blank texts become null`() {
        val summary = RecipeSummaryDto(id = 3, title = "Suppe", image = " ", readyInMinutes = 0.0, servings = -1.0)
            .toDomain()

        assertNull(summary.imageUrl)
        assertNull(summary.readyInMinutes)
        assertNull(summary.servings)
        assertEquals(45, RecipeSummaryDto(id = 3, readyInMinutes = 45.0).toDomain().readyInMinutes)
    }

    @Test
    fun `a favorite survives the trip through the database row`() {
        val recipe = sampleRecipe(9).copy(sourceUrl = "https://example.org/9")

        val entity = recipe.toEntity(savedAt = 1234L)

        assertEquals(1234L, entity.savedAt)
        assertEquals(recipe, entity.toDetail())
        assertEquals(recipe.toSummary(), entity.toSummary())
    }

    @Test
    fun `a recipe without ingredients or steps stays empty after storing`() {
        val recipe = sampleRecipe(9).copy(ingredients = emptyList(), steps = emptyList())

        assertEquals(recipe, recipe.toEntity(savedAt = 0L).toDetail())
    }
}
