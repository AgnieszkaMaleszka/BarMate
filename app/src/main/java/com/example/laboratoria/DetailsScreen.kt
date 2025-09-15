package com.example.laboratoria

import TimerViewModel
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CocktailDetailScreen(
    navController: NavHostController,
    cocktailViewModel: CocktailViewModel
) {
    val cocktail = cocktailViewModel.selectedCocktail
    if (cocktail == null) {
        // np. wracamy do listy jeśli ktoś wejdzie tu z palca
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
        return
    }
    val name = cocktail.name
    val description = cocktail.description
    val timePrep = cocktail.timePrep
    val imageUrl = cocktail.image
    val ingredients = cocktail.ingredients
    val tutorial = cocktail.tutorial
    val category = cocktail.category

    val context = LocalContext.current
    val viewModel: CocktailDetailViewModel = viewModel()
    //val viewModel2: CocktailViewModel = viewModel()
    viewModel.initialize(ingredients.size, tutorial.size, tutorial)
    val checkedState = viewModel.checkedState

    var isFavorite by remember { mutableStateOf(false) }
    val favoriteDrinks = try {
        getFavoriteDrinks(context) ?: emptyList()
    } catch (e: Exception) {
        Log.e("Favorites", "Błąd przy odczycie ulubionych: ${e.message}")
        emptyList()
    }

    isFavorite = favoriteDrinks.any { it.name == name }
//    val timerViewModels = remember { mutableMapOf<Int, TimerViewModel>() }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(navController) {
                scope.launch { drawerState.close() }
            }
        }
    ) {
        val screenWidth = LocalConfiguration.current.screenWidthDp
        val isTablet = screenWidth > 600 // Szerokość ekranu powyżej 600dp traktujemy jako tablet

        if (isTablet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text("$name")
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Open Drawer")
                        }
                    }
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = "android.resource://${context.packageName}/drawable/${imageUrl}",
                                    contentDescription = name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(350.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isFavorite) {
                                                val updatedFavorites =
                                                    favoriteDrinks.filterNot { it.name == name }
                                                saveFavoriteDrinks(context, updatedFavorites)
                                            } else {
                                                val newCocktail = Cocktail(
                                                    name = name,
                                                    description = description,
                                                    timePrep = timePrep,
                                                    ingredients = ingredients,
                                                    tutorial = tutorial,
                                                    image = imageUrl,
                                                    category = category
                                                )
                                                saveFavoriteDrink(context, newCocktail)
                                                cocktailViewModel.addCocktail(newCocktail)
                                            }
                                            isFavorite = !isFavorite
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isFavorite)

                                                Icons.Filled.Favorite else Icons.Outlined.Favorite,
                                            contentDescription = "Add to favorites",
                                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface//,
                                        )
                                    }
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Left,
                                    fontSize = 18.sp
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Ingredients:",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.weight(1f)
                                    )

                                    val context = LocalContext.current

                                    FloatingActionButton(
                                        onClick = {
                                            val smsBody =
                                                "Ingredients for $name: ${ingredients.joinToString(", ")}"
                                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                                data = Uri.parse("smsto:")
                                                putExtra("sms_body", smsBody)
                                            }

                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    context,
                                                    "Nie udało się otworzyć wiadomości",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(40.dp),
                                        shape = CircleShape
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Send,
                                            contentDescription = "Send SMS",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                ingredients.forEachIndexed { index, ingredient ->
                                    if (index < checkedState.size) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = checkedState.getOrElse(index) { false },
                                                onCheckedChange = { isChecked ->
                                                    viewModel.toggleCheckbox(index, isChecked)
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = MaterialTheme.colorScheme.primary,
                                                    uncheckedColor = MaterialTheme.colorScheme.onSurface,
                                                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            )
                                            Text(
                                                text = ingredient,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f),
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                fontSize = 18.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "How to prepare:",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                tutorial.forEachIndexed { index, (time, step) ->
                                    val isVisible = viewModel.isTimerVisible(index)
                                    val localTimerViewModel = viewModel.getTimer(index)

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 18.sp
                                                    ).toSpanStyle()
                                                ) {
                                                    val minutes = (time / 60).toInt()
                                                    val seconds = (time % 60).toInt()

                                                    if (time > 0) {
                                                        if (minutes > 0 && seconds > 0) {
                                                            append("$minutes min $seconds sec")
                                                        } else if (minutes > 0) {
                                                            append("$minutes min")
                                                        } else {
                                                            append("$seconds sec ")
                                                        }
                                                    }
                                                }
                                                withStyle(
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = 18.sp
                                                    ).toSpanStyle()
                                                ) {
                                                    append("$step")
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                        if (time > 0) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.toggleTimer(index)

                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Timer,
                                                    contentDescription = "Timer",
                                                    tint = if (isVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    if (isVisible) {
                                        localTimerViewModel.initializeOnceFromStepTime(time * 1000L)
                                        Timer(timerViewModel = localTimerViewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text("${name}")
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Open Drawer")
                        }
                    }
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = "android.resource://${context.packageName}/drawable/${imageUrl}",
                            contentDescription = name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = {
                                    if (isFavorite) {
                                        val updatedFavorites =
                                            favoriteDrinks.filterNot { it.name == name }
                                        saveFavoriteDrinks(context, updatedFavorites)
                                    } else {
                                        val newCocktail = Cocktail(
                                            name = name,
                                            description = description,
                                            timePrep = timePrep,
                                            ingredients = ingredients,
                                            tutorial = tutorial,
                                            image = imageUrl,
                                            category = category
                                        )
                                        saveFavoriteDrink(context, newCocktail)
                                    }
                                    isFavorite = !isFavorite
                                }
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.Favorite,
                                    contentDescription = "Add to favorites",
                                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface//,
                                )
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.secondary, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Ingredients:",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.weight(1f)
                            )

                            val context = LocalContext.current

                            FloatingActionButton(
                                onClick = {
                                    val smsBody =
                                        "Ingredients for $name: ${ingredients.joinToString(", ")}"
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("smsto:")
                                        putExtra("sms_body", smsBody)
                                    }

                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            "Nie udało się otworzyć wiadomości",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(40.dp), // mniejszy, ale wciąż okrągły
                                shape = CircleShape
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Send,
                                    contentDescription = "Send SMS",
                                    modifier = Modifier.size(18.dp) // dopasowany rozmiar ikony
                                )
                            }
                        }
                        ingredients.forEachIndexed { index, ingredient ->
                            if (index < checkedState.size) {
                                Log.d("CocktailDetail1", "index data: $index $ingredients")
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = checkedState.getOrElse(index) { false },
                                        onCheckedChange = { isChecked ->
                                            viewModel.toggleCheckbox(index, isChecked)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary,
                                            uncheckedColor = MaterialTheme.colorScheme.onSurface,
                                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                    Text(
                                        text = ingredient,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }

                        Text(
                            text = "How to prepare:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        tutorial.forEachIndexed { index, (time, step) ->
                            val isVisible = viewModel.isTimerVisible(index)
                            val localTimerViewModel = viewModel.getTimer(index)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            ).toSpanStyle()
                                        ) {
                                            val minutes = (time / 60).toInt()
                                            val seconds = (time % 60).toInt()

                                            if (time > 0) {
                                                if (minutes > 0 && seconds > 0) {
                                                    append("$minutes min $seconds sek - ")
                                                } else if (minutes > 0) {
                                                    append("$minutes min - ")
                                                } else {
                                                    append("$seconds sek - ")
                                                }
                                            }
                                        }
                                        withStyle(
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 18.sp
                                            ).toSpanStyle()
                                        ) {
                                            append(" $step")
                                        }

                                    },
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                if (time > 0) {
                                    IconButton(
                                        onClick = {
                                            viewModel.toggleTimer(index)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = "Timer",
                                            tint = if (isVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                                if (isVisible) {
                                    localTimerViewModel.initializeOnceFromStepTime(time * 1000L)
                                    Timer(timerViewModel = localTimerViewModel)
                                }

                            }
                        }
                    }
                }
            }
        }
    }

