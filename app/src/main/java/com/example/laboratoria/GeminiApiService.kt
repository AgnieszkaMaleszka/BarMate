package com.example.laboratoria

import android.util.Log
import okhttp3.*
import org.json.JSONArray
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerateContentResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class GeminiApiService {
    private val client = OkHttpClient()

    // Funkcja do wysyłania prompta do API Gemini
    fun sendPromptToGemini(prompt: String, apiKey: String, callback: (String?) -> Unit) {
        val generativeModel = GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = apiKey
        )

        MainScope().launch(Dispatchers.IO) {
            try {
                // Wysyłanie zapytania do Gemini API
                val response: GenerateContentResponse = generativeModel.generateContent(prompt)

                // Wyciągnięcie tekstu odpowiedzi
                val responseText = response.text

                // Logowanie i przekazywanie odpowiedzi do callback
                Log.d("API RES: ", "Response Text: $responseText")
                callback(responseText)
            } catch (e: Exception) {
                Log.e("API Error", "Błąd: ${e.message}")
                callback(null)
            }
        }
    }

    fun parseCocktails(response: String): List<Cocktail> {
        val cocktails = mutableListOf<Cocktail>()
        try {
            val cleanedResponse = response
                .replace("```json", "")
                .replace("```", "")
                .trim()
            Log.d("parseCocktails", "cleanedResponse $cleanedResponse")

            val jsonArray = JSONArray(cleanedResponse)
            Log.d("parseCocktails", "jsonArray $jsonArray")

            for (i in 0 until jsonArray.length()) {
                val cocktailObject = jsonArray.getJSONObject(i)

                val name = cocktailObject.getString("name")
                val category = cocktailObject.getString("category")
                val description = cocktailObject.getString("description")
                val timePrep = cocktailObject.getLong("timePrep")
                val ingredientsString = cocktailObject.getString("ingredients")

                val ingredients = ingredientsString
                    .split("|")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                Log.d("CocktailDetail", "Ingredients: $ingredients")

                val tutorialArray = cocktailObject.getJSONArray("tutorial")
                val tutorial = mutableListOf<Pair<Int, String>>()
                for (j in 0 until tutorialArray.length()) {
                    val step = tutorialArray.getJSONObject(j)
                    val time = step.getInt("time")
                    val instruction = step.getString("instruction")
                    tutorial.add(Pair(time, instruction))
                }

                val image = cocktailObject.optString("color", "")

                val cocktail = Cocktail(
                    name = name,
                    category = category,
                    description = description,
                    timePrep = timePrep,
                    ingredients = ingredients,
                    tutorial = tutorial,
                    image = image
                )

                cocktails.add(cocktail)
            }

        } catch (e: Exception) {
            Log.e("ParsingError", "Błąd podczas parsowania JSON", e)
        }

        return cocktails
    }

    fun buildPrompt(
        time: Int,
        isAlcoholic: Boolean,
        ingredients: List<String>,
        difficulty: String,
        strictFilter: Boolean = false
    ): String {
        val alcoholText = if (isAlcoholic) "tak" else "nie"
        val ingredientsFormatted = ingredients.joinToString(", ") { it }

        val promptText = if (!strictFilter) {
            """
        Imagine you are a bartender.
        You are given the following details to create a drink:
        - Time: $time minutes
        - Alcoholic: $alcoholText
        - Ingredients: [$ingredientsFormatted]
        - Difficulty level: $difficulty
        Your task is to suggest 3 drinks that together match the specified preparation time, 
        containing ingredients from the list (you can add additional ingredients) and corresponding to the difficulty level.
        The drink should consist of at least 3 ingredients. For the color, provide a characteristic color of the drink [red, green, yellow, blue, pink, other, black, orange, transparent, white]
        The response should be in JSON format, where each drink has the following structure:
        {
            "name": "Drink name",
            "category": "Alcoholic or Non-Alcoholic",
            "description": "Ingredients and description",
            "timePrep": Preparation time in minutes,
            "ingredients": "Ingredient1|Ingredient2|...",
            "tutorial": [
                { "time": Time in seconds, "instruction": "Instruction" }
            ],
            "color": "drink color"
        }
        """.trimIndent()
        } else {
            """
        Imagine you are a bartender.
        You are given the following details to create a drink:
        - Time: $time minutes
        - Alcoholic: $alcoholText
        - Ingredients: [$ingredientsFormatted]
        - Difficulty level: $difficulty
        Your task is to suggest 3 drinks that match the specified preparation time, 
        using only ingredients from the list (do not add others) and corresponding to the difficulty level.
        The drink should consist of at least 3 ingredients. For the color, provide a characteristic color of the drink [red, green, yellow, blue, pink, other, black, orange, transparent, white]
        The response should be in JSON format, where each drink has the following structure:
        {
            "name": "Drink name",
            "category": "Alcoholic or Non-Alcoholic",
            "description": "Ingredients and description",
            "timePrep": Preparation time in minutes,
            "ingredients": "Ingredient1|Ingredient2|...",
            "tutorial": [
                { "time": Time in seconds, "instruction": "Instruction" }
            ],
            "color": "drink color"
        }
        """.trimIndent()
        }

        return promptText
    }



}
