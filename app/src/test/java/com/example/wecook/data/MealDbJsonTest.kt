package com.example.wecook.data

import com.example.wecook.data.model.Ingredient
import com.example.wecook.data.remote.CategoriesResponse
import com.example.wecook.data.remote.MealsResponse
import com.example.wecook.data.remote.MealDbJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MealDbJsonTest {

    // Gekürzte echte Antwort von lookup.php
    private val lookup = """
        {"meals":[{"idMeal":"52814","strMeal":"Thai Green Curry","strMealAlternate":null,
        "strCategory":"Chicken","strArea":"Thai",
        "strInstructions":"Put the potatoes in a pan.\r\nIn a wok, heat the oil.\r\n",
        "strMealThumb":"https://www.themealdb.com/images/media/meals/sstssx1487349585.jpg",
        "strYoutube":"https://www.youtube.com/watch?v=LIbKVpBQKJI",
        "strIngredient1":"Potatoes","strIngredient2":"green beans","strIngredient3":"","strIngredient4":null,
        "strMeasure1":"225g new","strMeasure2":"100g ","strMeasure3":" ","strMeasure4":null,
        "strSource":"","dateModified":null}]}
    """.trimIndent()

    @Test
    fun `a full meal is read with ingredients, measures and steps`() {
        val recipe = MealDbJson.decodeFromString<MealsResponse>(lookup).meals!!.single().toRecipeDetail()!!

        assertEquals(52814, recipe.id)
        assertEquals("Thai Green Curry", recipe.title)
        assertEquals("Chicken", recipe.category)
        assertEquals("Thai", recipe.area)
        assertEquals(listOf(Ingredient("Potatoes", "225g new"), Ingredient("green beans", "100g")), recipe.ingredients)
        assertEquals(listOf("Put the potatoes in a pan.", "In a wok, heat the oil."), recipe.steps)
        assertEquals("https://www.youtube.com/watch?v=LIbKVpBQKJI", recipe.videoUrl)
        assertNull(recipe.sourceUrl)
    }

    @Test
    fun `no hits arrive as null`() {
        assertNull(MealDbJson.decodeFromString<MealsResponse>("""{"meals":null}""").meals)
    }

    @Test
    fun `filter results carry only id, name and photo`() {
        val json = """{"meals":[{"strMeal":"Flan","strMealThumb":"https://example.org/f.jpg","idMeal":"53100"}]}"""
        val summary = MealDbJson.decodeFromString<MealsResponse>(json).meals!!.single().toRecipeSummary("Dessert")!!

        assertEquals(53100, summary.id)
        assertEquals("Dessert", summary.category)
        assertNull(summary.area)
    }

    @Test
    fun `categories are read and unknown fields ignored`() {
        val json = """{"categories":[{"idCategory":"1","strCategory":"Beef",
            "strCategoryThumb":"https://www.themealdb.com/images/category/beef.png","strCategoryDescription":"..."},
            {"idCategory":"2","strCategory":" ","strCategoryThumb":null}]}"""
        val categories = MealDbJson.decodeFromString<CategoriesResponse>(json).categories.mapNotNull { it.toDomain() }

        assertEquals(1, categories.size)
        assertEquals("Beef", categories.single().name)
        assertTrue(categories.single().imageUrl!!.endsWith("beef.png"))
    }
}
