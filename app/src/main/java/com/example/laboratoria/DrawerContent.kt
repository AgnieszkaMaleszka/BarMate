package com.example.laboratoria


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*


import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
@Composable
fun DrawerContent(navController: NavHostController, closeDrawer: () -> Unit) {
    val backgroundColor = MaterialTheme.colorScheme.surface

    Column(
        modifier = Modifier
            .fillMaxWidth(0.5f)
            .fillMaxHeight()
            .background(backgroundColor)
    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            text = "Menu",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuItem("Cocktail Filter", navController, closeDrawer, "filter")
        MenuItem("Favorite Cocktails", navController, closeDrawer, "favorites")
        MenuItem("About App", navController, closeDrawer, "about")
    }
}


@Composable
fun MenuItem(text: String, navController: NavHostController, closeDrawer: () -> Unit, route: String) {

    var isSelected by remember { mutableStateOf(false) }

    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                closeDrawer()
                navController.navigate(route)
                isSelected = true
            }
            .padding(12.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        color = MaterialTheme.colorScheme.onSurface
    )
}



