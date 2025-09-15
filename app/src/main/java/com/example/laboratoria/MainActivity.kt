package com.example.laboratoria
import android.content.Context
import com.example.laboratoria.ui.theme.LaboratoriaTheme
import com.google.gson.reflect.TypeToken
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.*
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel

import android.util.Log

import com.google.gson.Gson

val type = object : TypeToken<MutableList<Cocktail>>() {}.type

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("is_first_launch", true)

        if (isFirstLaunch) {
            val favoritesPrefs = getSharedPreferences("favorites", Context.MODE_PRIVATE)
            favoritesPrefs.edit().clear().apply()

            prefs.edit().putBoolean("is_first_launch", false).apply()
        }

        setContent {
            LaboratoriaTheme(dynamicColor = false) {
                val navController = rememberNavController()
                val cocktailViewModel: CocktailViewModel = viewModel()
                NavHost(navController, startDestination = "filter") {
                    composable("filter") {
                        CocktailFilterScreen(navController = navController, viewModel = cocktailViewModel)
                    }
                    composable("list") {
                        CocktailListScreen(navController = navController, viewModel = cocktailViewModel)
                    }
                    composable("favorites") {
                        CocktailListScreen(navController = navController, viewModel = cocktailViewModel, showFavorites = true)
                    }
                    composable("about") { AboutScreen(navController = navController) } // jeśli chcesz dodać About
                    composable("details") {
                        CocktailDetailScreen(navController = navController, cocktailViewModel = cocktailViewModel)
                    }
                }
            }
        }
    }
}

fun saveFavoriteDrink(context: Context, cocktail: Cocktail) {
    val sharedPreferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    val editor = sharedPreferences.edit()
    val gson = Gson()

    val favoritesJson = sharedPreferences.getString("favorite_drinks", "[]")
    val type = object : TypeToken<MutableList<Cocktail>>() {}.type
    val favoritesList: MutableList<Cocktail> = gson.fromJson(favoritesJson, type) ?: mutableListOf()

    if (favoritesList.none { it.name == cocktail.name }) {
        favoritesList.add(cocktail)
    }

    val updatedFavoritesJson = gson.toJson(favoritesList)
    editor.putString("favorite_drinks", updatedFavoritesJson)

    Log.d("Favorites", "Saving to SharedPreferences: $updatedFavoritesJson")

    //editor.apply()
    editor.commit()

    Log.d("Favorites", "Saved to SharedPreferences: ${sharedPreferences.getString("favorite_drinks", "[]")}")
}

fun getFavoriteDrinks(context: Context): List<Cocktail> {

    val sharedPreferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    val favoritesJson = sharedPreferences.getString("favorite_drinks", "[]")
    val gson = Gson()
    val favorites = gson.fromJson(favoritesJson, type) ?: emptyList<Cocktail>()
    Log.d("Favorites", "Loaded favorites: $favorites")

    return gson.fromJson(favoritesJson, type) ?: emptyList()
}

fun saveFavoriteDrinks(context: Context, drinks: List<Cocktail>) {
    val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    val editor = prefs.edit()
    val json = Gson().toJson(drinks)
    editor.putString("favorite_drinks", json)
    editor.apply()
    Log.d("SharedPrefs", "Saved favorites: $json")
}

data class Cocktail(
    val name: String,
    val category: String,
    val description: String,
    val timePrep: Long,
    val ingredients: List<String>,
    val tutorial: List<Pair<Int, String>>,
    var image: String
)
