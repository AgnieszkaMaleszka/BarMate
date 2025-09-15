package com.example.laboratoria

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.LazyColumn
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CocktailListScreen(
    navController: NavHostController,
    viewModel: CocktailViewModel,
    showFavorites: Boolean = false
) {

    val cocktails = viewModel.cocktails
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    val tabs = listOf("All", "Alcoholic", "Nonalcoholic")
    var selectedTabIndex by remember { mutableStateOf(-1) }
    val interactionSource = remember { MutableInteractionSource() }
    val gridState = rememberLazyGridState()
    val isScrollingDown by remember {
        derivedStateOf {
            gridState.firstVisibleItemScrollOffset > 0
        }
    }
    LaunchedEffect(Unit) {
        selectedTabIndex = 0
    }
    LaunchedEffect(selectedTabIndex) {
        viewModel.updateDrinkTypeFilter(
            when (selectedTabIndex) {
                0 -> "All"
                1 -> "Alcoholic"
                2 -> "Non-Alcoholic"
                else -> ""
            }
        )
    }
    val displayedCocktails = viewModel.filterCocktails(searchQuery, context, showFavorites)

    Log.d("CocktailListScreen", "Displayed cocktails: $displayedCocktails")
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
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (showFavorites) "Favorite drinks" else "Gemini proposition")
                },
                navigationIcon = {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open Drawer")
                    }
                },
                actions = {
                    if (showFavorites) {
                        IconButton(onClick = {
                            showSearch = !showSearch
                        }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                }
            )
            if (showSearch) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondary),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search by name or ingredient") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(0.8f)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                        ,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onSecondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSecondary,
                            cursorColor = MaterialTheme.colorScheme.onSecondary,
                            focusedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            focusedTextColor = MaterialTheme.colorScheme.onSecondary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSecondary
                        )
                    )
                }
            }
            if (showFavorites) {
                AnimatedVisibility(
                    visible = !isScrollingDown,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondary)
                ) { Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                        tabs.forEachIndexed { index, tab ->
                            val isSelected = selectedTabIndex == index
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                    ) {
                                        selectedTabIndex = index
                                        Log.d("Sellected tab index", "${selectedTabIndex}")
                                    },
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 0.dp),
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected)
                                        MaterialTheme.colorScheme.background
                                    else
                                        MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.Unspecified,
                                    disabledContainerColor = Color.Transparent,
                                    disabledContentColor = Color.Unspecified
                                )
                            )
                            {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab,
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        textAlign = TextAlign.Center,
                                        color = if (isSelected)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else
                                            MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (displayedCocktails.isEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // Sprawdzanie, czy mają być wyświetlane ulubione drinki
                    item {
                        val message = when {
                            showSearch && searchQuery.isNotEmpty() -> "No cocktails match your search."
                            showFavorites -> "You have no favorite drinks yet."
                            else -> "No cocktails found. Try again later."
                        }

                        Text(
                            text = message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp
                        )
                    }
                }
                if (displayedCocktails.isEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        item {
                            val message = when {
                                showSearch && searchQuery.isNotEmpty() -> "No cocktails match your search."
                                showFavorites -> "You have no favorite drinks yet."
                                else -> "No cocktails found. Try again later."
                            }

                            Text(
                                text = message,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    items(displayedCocktails) { cocktail ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .padding(8.dp)
                                .background(MaterialTheme.colorScheme.background)
                                .clickable {
                                    viewModel.selectedCocktail = cocktail
                                    //navController.navigate("details")
                                    val ingredientsStr = cocktail.ingredients.joinToString("|")
                                    val tutorialStr = cocktail.tutorial.joinToString("\n") { "${it.first}: ${it.second}" }

                                   /* val intent = Intent(context, CocktailDetailActivity::class.java).apply {
                                        putExtra("cocktail_name", cocktail.name)
                                        putExtra("cocktail_description", cocktail.description)
                                        putExtra("cocktail_timePrep", cocktail.timePrep)
                                        putExtra("cocktail_ingredients", ingredientsStr)
                                        putExtra("cocktail_tutorial", tutorialStr)
                                        putExtra("cocktail_image", cocktail.image)
                                    }*/
                                    viewModel.selectedCocktail = cocktail
                                    navController.navigate("details")


                                    //context.startActivity(intent)
                                    /*
                                    navController.navigate(

                                        //"details/${cocktail.name}/${cocktail.description}/${cocktail.timePrep}/$ingredientsStr/$tutorialStr/${cocktail.image}"
                                    )*/
                                },
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondary),
                                // .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = "android.resource://${context.packageName}/drawable/${cocktail.image}",
                                    contentDescription = cocktail.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        //.fillMaxWidth()
                                        .height(180.dp)
                                        .width(180.dp)
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = cocktail.name,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
