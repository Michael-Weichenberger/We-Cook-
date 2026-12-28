package com.example.wecook.data

import com.example.wecook.data.remote.JokeDto
import com.example.wecook.data.remote.RecipeInformationDto
import com.example.wecook.data.remote.SearchResponseDto
import com.example.wecook.data.remote.SpoonacularJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpoonacularJsonTest {

    @Test
    fun `search response ignores unknown fields and tolerates missing ones`() {
        val json = """
            {
              "results": [
                {"id": 716429, "title": "Pasta with Garlic", "image": "https://img/1.jpg", "imageType": "jpg",
                 "readyInMinutes": 45, "servings": 2, "vegan": false},
                {"id": 715538}
              ],
              "offset": 0, "number": 2, "totalResults": 86
            }
        """.trimIndent()

        val response = SpoonacularJson.decodeFromString<SearchResponseDto>(json)

        assertEquals(listOf(716429, 715538), response.results.map { it.id })
        assertEquals(45.0, response.results[0].readyInMinutes!!, 0.0)
        assertEquals("", response.results[1].title)
        assertNull(response.results[1].image)
    }

    @Test
    fun `recipe information reads ingredients, steps and decimal numbers`() {
        val json = """
            {
              "id": 1, "title": "Soup", "image": null, "servings": 4.0, "readyInMinutes": 30,
              "sourceUrl": "https://example.org/soup",
              "extendedIngredients": [{"id": 5, "original": "1 onion", "amount": 1.0, "unit": ""}],
              "analyzedInstructions": [{"name": "", "steps": [{"number": 1, "step": "Chop.", "equipment": []}]}]
            }
        """.trimIndent()

        val info = SpoonacularJson.decodeFromString<RecipeInformationDto>(json)

        assertEquals(4.0, info.servings!!, 0.0)
        assertEquals("1 onion", info.extendedIngredients.single().original)
        assertEquals("Chop.", info.analyzedInstructions.single().steps.single().step)
        assertNull(info.image)
    }

    @Test
    fun `a null title falls back to the default instead of failing`() {
        val info = SpoonacularJson.decodeFromString<RecipeInformationDto>("""{"id": 2, "title": null}""")

        assertEquals("", info.title)
        assertTrue(info.extendedIngredients.isEmpty())
    }

    @Test
    fun `joke text is read`() {
        assertEquals("Ha", SpoonacularJson.decodeFromString<JokeDto>("""{"text": "Ha"}""").text)
    }
}
