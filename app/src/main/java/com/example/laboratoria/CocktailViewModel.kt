package com.example.laboratoria

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import android.util.Log.*

class CocktailViewModel(application: Application) : AndroidViewModel(application) {

    var cocktails = mutableStateListOf<Cocktail>()
        private set
    var selectedCocktail by mutableStateOf<Cocktail?>(null)

    var drinkTypeFilter by mutableStateOf("")
        private set

    fun updateDrinkTypeFilter(filter: String) {
        drinkTypeFilter = filter
    }

    init {
        val context = getApplication<Application>().applicationContext
        val favorites = getFavoriteDrinks(context)
        cocktails.clear()
        if (favorites.isNotEmpty()) {
            cocktails.addAll(favorites.distinctBy { it.name })
            Log.d("CocktailViewModel", "Loaded favorites from SharedPrefs: $favorites")
        } else {
            cocktails.addAll(loadDefaultCocktails())
        }
    }


    fun loadDefaultCocktails(): List<Cocktail> {
        return listOf(
            Cocktail(
                name = "Sunset Breeze",
                description = "A refreshing tropical cocktail with a citrus twist.",
                category = "alcoholic",
                timePrep = 5,
                ingredients = listOf("orange juice", "pineapple juice", "grenadine", "vodka"),
                tutorial = listOf(
                    1 to "Pour orange and pineapple juice into a shaker.",
                    2 to "Add vodka and shake well.",
                    3 to "Pour into a glass and slowly add grenadine for a layered effect."
                ),
                image = "sunset_breeze"
            ),
            Cocktail(
                name = "Minty Mojito",
                description = "A cool and classic mojito with fresh mint.",
                category = "alcoholic",
                timePrep = 7,
                ingredients = listOf("white rum", "mint leaves", "lime", "sugar", "soda water"),
                tutorial = listOf(
                    1 to "Muddle mint leaves, lime, and sugar in a glass.",
                    2 to "Add ice and pour in rum.",
                    3 to "Top with soda water and stir gently."
                ),
                image = "minty_mojito"
            ),
            Cocktail(
                name = "Berry Blast",
                description = "A fruity explosion of mixed berries and vodka.",
                category = "alcoholic",
                timePrep = 6,
                ingredients = listOf("mixed berries", "vodka", "lemon juice", "sugar syrup"),
                tutorial = listOf(
                    1 to "Blend mixed berries with lemon juice and sugar syrup.",
                    2 to "Strain into a shaker with ice and add vodka.",
                    3 to "Shake well and serve chilled."
                ),
                image = "berry_blast"
            )
        )
    }

    fun addCocktail(cocktail: Cocktail) {
        if (cocktails.none { it == cocktail }) {
            cocktails.add(cocktail)
            saveFavoriteDrinks(getApplication(), cocktails.distinct())
        } else {
            Log.d("addCocktail", "Cocktail '${cocktail.name}' already exists identically — not adding.")
        }
    }


    fun loadCocktails(context: Context): List<Cocktail> {
        val favoriteCocktails = getFavoriteDrinks(context)
        Log.d("CocktailViewModel", "Loaded favorites from SharedPrefs")
        return favoriteCocktails
    }
    fun clearCocktails() {
        cocktails.clear()
    }

    fun filterCocktails(query: String, context: Context, showFavorites: Boolean): List<Cocktail> {
        val lowerQuery = query.lowercase()

        val source = if (showFavorites) {
            loadCocktails(context)
        } else {
            cocktails
        }

        return source.filter { cocktail ->
            val matchesQuery = cocktail.name.lowercase().contains(lowerQuery) ||
                    cocktail.ingredients.any { it.lowercase().contains(lowerQuery) }
            Log.d("kategoria koktajlu", "${cocktail.category}")
            val matchesType = when (drinkTypeFilter) {
                "Alcoholic" -> cocktail.category.equals("alcoholic", ignoreCase = true)
                "Non-Alcoholic" -> cocktail.category.equals("Non-Alcoholic", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesType
        }
    }


}

