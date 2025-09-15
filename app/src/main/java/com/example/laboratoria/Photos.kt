package com.example.laboratoria

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log

class Photos(private val context: Context) {
    @SuppressLint("DiscouragedApi")
    fun getRandomImagePath(color: String): String {
        val standardizedColor = color.lowercase().replace(" ", "_")
        val randomIndex = (1..10).random()  // losowa liczba od 1 do 4
        val imageName = "${standardizedColor}${randomIndex}"

        val drawableResId = context.resources.getIdentifier(imageName, "drawable", context.packageName)

        Log.d("photos: ", "Generated image name: $imageName")

        return if (drawableResId != 0) {
            Log.d("photos: ", "Found image for color '$color': $imageName")
            imageName
        } else {
            Log.d("photos: ", "No image found for color '$color'. Returning default image 'aperol'.")
            "aperol"
        }
    }
}
