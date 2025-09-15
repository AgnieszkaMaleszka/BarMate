package com.example.laboratoria


import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel

class CocktailListViewModel : ViewModel() {
    var cocktails by mutableStateOf<List<Cocktail>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun fetchCocktails(
        maxTime: Int,
        difficulty: String,
        selectedIngredients: List<String>,
        isAlcoholic: Boolean,
        geminiApiService: GeminiApiService,
        apiKey: String,
        photos: Photos
    ) {
        if (cocktails.isNotEmpty()) return

        isLoading = true
        val prompt = geminiApiService.buildPrompt(maxTime, isAlcoholic, selectedIngredients, difficulty)

        geminiApiService.sendPromptToGemini(prompt, apiKey) { response ->
            if (response != null) {
                val parsed = geminiApiService.parseCocktails(response).map { cocktail ->
                    cocktail.apply {
                        image = photos.getRandomImagePath(cocktail.image).toString()
                    }
                }
                cocktails = parsed
            }
            isLoading = false
        }
    }
}
