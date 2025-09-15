package com.example.laboratoria
import com.example.laboratoria.ui.theme.LaboratoriaTheme
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.compose.runtime.saveable.rememberSaveable

import kotlinx.coroutines.*
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.Gson
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import android.media.MediaPlayer
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CocktailFilterScreen(navController: NavHostController, viewModel: CocktailViewModel) {
    var time by rememberSaveable { mutableStateOf("10") }
    var difficulty by rememberSaveable { mutableStateOf("Easy") }
    var ingredients by rememberSaveable { mutableStateOf(listOf<String>()) }
    var secretIngredient by rememberSaveable { mutableStateOf("") }
    var selectedTime by rememberSaveable { mutableStateOf(5) }
    var isAlcoholic by rememberSaveable { mutableStateOf(true) }
    var sliderValue by rememberSaveable { mutableStateOf(5f) }
    val context = LocalContext.current
    val geminiApiService = GeminiApiService()
    val photos = Photos(context)
    val apiKey = BuildConfig.GEMINI_API_KEY
    var strictFilter by remember { mutableStateOf(false) }

    var isLoading by rememberSaveable { mutableStateOf(false) }
    var cocktails by remember { mutableStateOf<List<Cocktail>>(emptyList()) }

    val allIngredients = listOf(
        "Tomato" to "🍅",
        "Lemon" to "🍋",
        "Lime" to "🍈",
        "Strawberry" to "🍓",
        "Cucumber" to "🥒",
        "Raspberry" to "🫐",
        "Milk" to "🥛",
        "Coconut" to "🥥",
        "Nut" to "🌰",
        "Pineapple" to "🍍",
        "Orange" to "🍊",
        "Mango" to "🥭",
        "Banana" to "🍌",
        "Ice" to "🧊",
        "Ginger" to "🫚",
        "Honey" to "🍯",
        "Peach" to "🍑",
        "Apple" to "🍏",
        "Blueberry" to "🫐",
        "Cherry" to "🍒",
        "Kiwi" to "🥝",
        "Egg" to "🥚",
        "Cheese" to "🧀",
        "Ice Cream" to "🍨",
        "Chili" to "🌶️",
    )
    val allAlcohols = listOf(
        "Wine" to "🍷",
        "Vodka" to "🍸",
        "Rum" to "🍹",
        "Beer" to "🍺",
        "Whiskey" to "🥃",
        "Tequila" to "🌵",
        "Gin" to "🍸",
        "Champagne" to "🍾",
        "Brandy" to "🥃",
        "Absinthe" to "🧪",
        "Cognac" to "🪄",
        "Sake" to "🍶",
        "Mead" to "🍯",
        "Cider" to "🍏",
        "Moonshine" to "🌕"
    )
    val nonAlcoholicDrinks = listOf(
        "Orange Juice" to "🍊",
        "Lemon Juice" to "🍋",
        "Apple Juice" to "🍏",
        "Tomato Juice" to "🍅",
        "Ginger Ale" to "🧃",
        "Tonic Water" to "🥤",
        "Club Soda" to "💧",
        "Lemonade" to "🍋",
        "Iced Tea" to "🍹",
        "Coconut Water" to "🥥",
        "Sparkling Water" to "🍾",
        "Peach Nectar" to "🍑",
        "Mango Juice" to "🥭",
        "Berry Syrup" to "🍇",
        "Grenadine" to "🍒",
        "Lime Juice" to "🍈",
        "Mint Syrup" to "🌿"
    )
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
        val isTablet = screenWidth > 600

        if(isTablet){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                CenterAlignedTopAppBar(
                    title = { Text(
                        text = "Filters") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Open Drawer")
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.drink_app_logo),
                                contentDescription = "Drink App Logo",
                                modifier = Modifier
                                    .size(300.dp)
                                    .padding(bottom = 16.dp)
                            )
                                FilterTimeSlider(
                                    sliderValue = sliderValue,
                                    onValueChange = { sliderValue = it },
                                    onValueChangeFinished = {
                                        selectedTime = when {
                                            sliderValue < 7.5f -> 5
                                            sliderValue < 12.5f -> 10
                                            sliderValue < 17.5f -> 15
                                            else -> 20
                                        }
                                        sliderValue = selectedTime.toFloat()
                                    },
                                    isLoading = isLoading
                                )

                                DifficultySelector(
                                    selectedDifficulty = difficulty,
                                    onDifficultySelected = { difficulty = it },
                                    isLoading = isLoading
                                )

                                StrictFilterCheckbox(
                                    checked = strictFilter,
                                    onCheckedChange = { strictFilter = it }
                                )

                                DrinkTypeSelector(
                                    isAlcoholic = isAlcoholic,
                                    onSelectionChanged = { isAlcoholic = it },
                                    isLoading = isLoading
                                )
                            }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally

                        ) {
                            if (isAlcoholic) {
                                AlcoholChips(
                                    allAlcohols = allAlcohols,
                                    selectedIngredients = ingredients,
                                    onIngredientToggle = { alcohol ->
                                        ingredients =
                                            if (alcohol in ingredients) ingredients - alcohol else ingredients + alcohol
                                    },
                                    isLoading = isLoading
                                )
                            } else {
                                NonAlcoholicDrinks(
                                    nonAlcoholicDrinks = nonAlcoholicDrinks,
                                    selectedIngredients = ingredients,
                                    onIngredientToggle = { drink ->
                                        ingredients =
                                            if (drink in ingredients) ingredients - drink else ingredients + drink
                                    },
                                    isLoading = isLoading
                                )
                            }

                            IngredientChips(
                                allIngredients = allIngredients,
                                selectedIngredients = ingredients,
                                onIngredientToggle = { ingredient ->
                                    ingredients =
                                        if (ingredient in ingredients) ingredients - ingredient else ingredients + ingredient
                                },
                                isLoading = isLoading
                            )
                            SecretIngredientInput(
                                secretIngredient = secretIngredient,
                                onSecretIngredientChange = { secretIngredient = it },
                                isLoading = isLoading
                            )
                        }
                    }
                }
                val coroutineScope = rememberCoroutineScope()
                var test = false
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MixButtonWithLoader(
                            isLoading = isLoading,
                            cocktails = cocktails,
                            test = test,
                            onClick = {
                                if (secretIngredient.isNotBlank() && !ingredients.contains(secretIngredient)) {
                                    ingredients = ingredients + secretIngredient
                                }
                                isLoading = true
                                test = false

                                val prompt = geminiApiService.buildPrompt(
                                    time.toIntOrNull() ?: 10,
                                    isAlcoholic,
                                    ingredients,
                                    difficulty,
                                    strictFilter
                                )

                                geminiApiService.sendPromptToGemini(prompt, apiKey) { response ->
                                    if (response != null) {
                                        val parsedCocktails = geminiApiService.parseCocktails(response)
                                        val updatedCocktails = parsedCocktails.map { cocktail ->
                                            val randomImage = photos.getRandomImagePath(cocktail.image)
                                            cocktail.copy(image = randomImage.toString())
                                        }

                                        cocktails = updatedCocktails
                                        viewModel.cocktails.clear()
                                        viewModel.cocktails.addAll(updatedCocktails)
                                        Log.d("CocktailFilterScreen", "Ustawione koktajle: $updatedCocktails")

                                        coroutineScope.launch {
                                            if (updatedCocktails.isNotEmpty()) {
                                                navController.navigate("list")
                                            }
                                        }
                                    } else {
                                        Log.e("API_ERROR", "Brak odpowiedzi z Gemini API")
                                    }
                                    test = true
                                    isLoading = false
                                }
                            },

                            isTablet = isTablet
                        )
                    }
                }
            }
        }else{
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .background(MaterialTheme.colorScheme.background),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CenterAlignedTopAppBar(
                    title = { Text(
                        text = "Filters") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Open Drawer")
                        }
                    }
                )

                Image(
                    painter = painterResource(id = R.drawable.drink_app_logo_baner),
                    contentDescription = "Drink App Logo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                FilterTimeSlider(
                    sliderValue = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = {
                        selectedTime = when {
                            sliderValue < 7.5f -> 5
                            sliderValue < 12.5f -> 10
                            sliderValue < 17.5f -> 15
                            else -> 20
                        }
                        sliderValue = selectedTime.toFloat()
                    },
                    isLoading = isLoading
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp), // ustawienie odstępów
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                DifficultySelector(
                    selectedDifficulty = difficulty,
                    onDifficultySelected = { difficulty = it },
                    isLoading = isLoading
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp), // ustawienie odstępów
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(8.dp))

                DrinkTypeSelector(
                    isAlcoholic = isAlcoholic,
                    onSelectionChanged = { isAlcoholic = it },
                    isLoading = isLoading
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp), // ustawienie odstępów
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (isAlcoholic) {
                    AlcoholChips(
                        allAlcohols = allAlcohols,
                        selectedIngredients = ingredients,
                        onIngredientToggle = { alcohol ->
                            ingredients = if (alcohol in ingredients) ingredients - alcohol else ingredients + alcohol
                        },
                        isLoading = isLoading
                    )
                }else{
                    NonAlcoholicDrinks(
                        nonAlcoholicDrinks = nonAlcoholicDrinks,
                        selectedIngredients = ingredients,
                        onIngredientToggle = { drink ->
                            ingredients = if (drink in ingredients) ingredients - drink else ingredients + drink
                        },
                        isLoading = isLoading
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                IngredientChips(
                    allIngredients = allIngredients,
                    selectedIngredients = ingredients,
                    onIngredientToggle = { ingredient ->
                        ingredients = if (ingredient in ingredients) ingredients - ingredient else ingredients + ingredient
                    },
                    isLoading = isLoading
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                SecretIngredientInput(
                    secretIngredient = secretIngredient,
                    onSecretIngredientChange = { secretIngredient = it },
                    isLoading = isLoading
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(8.dp))

                StrictFilterCheckbox(
                    checked = strictFilter,
                    onCheckedChange = { strictFilter = it }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                val coroutineScope = rememberCoroutineScope()
                var test = false
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MixButtonWithLoader(
                        isLoading = isLoading,
                        cocktails = cocktails,
                        test = test,
                        onClick = {
                            if (secretIngredient.isNotBlank() && !ingredients.contains(secretIngredient)) {
                                ingredients = ingredients + secretIngredient
                            }
                            isLoading = true
                            test = false

                            val prompt = geminiApiService.buildPrompt(
                                time.toIntOrNull() ?: 10,
                                isAlcoholic,
                                ingredients,
                                difficulty,
                                strictFilter
                            )

                            geminiApiService.sendPromptToGemini(prompt, apiKey) { response ->
                                if (response != null) {
                                    val parsedCocktails = geminiApiService.parseCocktails(response)
                                    val updatedCocktails = parsedCocktails.map { cocktail ->
                                        val randomImage = photos.getRandomImagePath(cocktail.image)
                                        cocktail.copy(image = randomImage.toString())
                                    }

                                    cocktails = updatedCocktails
                                    viewModel.cocktails.clear()
                                    viewModel.cocktails.addAll(updatedCocktails)
                                    Log.d("CocktailFilterScreen", "Ustawione koktajle: $updatedCocktails")

                                    coroutineScope.launch {
                                        if (updatedCocktails.isNotEmpty()) {
                                            navController.navigate("list")
                                        }
                                    }
                                } else {
                                    Log.e("API_ERROR", "Brak odpowiedzi z Gemini API")
                                }
                                test = true
                                isLoading = false
                            }
                        },
                        size = 50.dp,
                        isTablet = isTablet
                    )


                }
            }
        }

    }
}

@Composable
fun CustomLoadingIndicator(modifier: Modifier = Modifier, size: Dp) {
    val rotation = remember { Animatable(0f) }
    val context = LocalContext.current

    // Animacja rotacji (360 stopni)
    LaunchedEffect(true) {
        // Dźwięk
        val mediaPlayer = MediaPlayer.create(context, R.raw.ice)
        mediaPlayer.start()
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 1000, easing = { it }) // Animacja trwa 1 sekundę
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.drink_app_logo),
            contentDescription = "Loading",
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .graphicsLayer(rotationZ = rotation.value)
        )
    }
}

@Composable
fun FilterTimeSlider(
    sliderValue: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    isLoading: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Maximum preparation time",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Slider(
                value = sliderValue,
                onValueChange = onValueChange,
                onValueChangeFinished = onValueChangeFinished,
                valueRange = 5f..20f,
                steps = 2,
                modifier = Modifier
                    .weight(1f)
                    .padding(4.dp),
                enabled = !isLoading,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                )
            )

            Text(
                text = "${if (sliderValue >= 20f) "20+" else sliderValue.toInt()} minutes",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp
            )
        }
    }
}
@Composable
fun DifficultySelector(
    selectedDifficulty: String,
    onDifficultySelected: (String) -> Unit,
    isLoading: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Difficulty:",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Easy", "Medium", "Hard").forEach { difficulty ->
                FilterChip(
                    selected = selectedDifficulty == difficulty,
                    onClick = { onDifficultySelected(difficulty) },
                    label = { Text(difficulty, fontSize = 18.sp) },
                    enabled = !isLoading,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }
}

@Composable
fun DrinkTypeSelector(
    isAlcoholic: Boolean,
    onSelectionChanged: (Boolean) -> Unit,
    isLoading: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Drink type:",
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            listOf("Alcoholic" to true, "Non-alcoholic" to false).forEach { (label, value) ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    FilterChip(
                        selected = isAlcoholic == value,
                        onClick = { onSelectionChanged(value) },
                        label = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, textAlign = TextAlign.Center, fontSize = 18.sp)
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(0.5f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlcoholChips(
    allAlcohols: List<Pair<String, String>>,
    selectedIngredients: List<String>,
    onIngredientToggle: (String) -> Unit,
    isLoading: Boolean
) {
    Text(
        text = "Alcohol:",
        fontSize = 24.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    val chunkedAlcohols = allAlcohols.chunked(3)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chunkedAlcohols.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                rowItems.forEach { (alcohol, label) ->
                    val isSelected = alcohol in selectedIngredients
                    FilterChip(
                        selected = isSelected,
                        onClick = { onIngredientToggle(alcohol) },
                        enabled = !isLoading,
                        label = { Text("$label $alcohol") }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NonAlcoholicDrinks(
    nonAlcoholicDrinks: List<Pair<String, String>>,
    selectedIngredients: List<String>,
    onIngredientToggle: (String) -> Unit,
    isLoading: Boolean
) {
    Text(
        text = "Nonalcoholic drinks:",
        fontSize = 24.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    val chunkedDrinks = nonAlcoholicDrinks.chunked(2)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chunkedDrinks.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                rowItems.forEach { (drink, emoji) ->
                    val isSelected = drink in selectedIngredients
                    FilterChip(
                        selected = isSelected,
                        onClick = { onIngredientToggle(drink) },
                        enabled = !isLoading,
                        label = { Text("$emoji $drink") }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientChips(
    allIngredients: List<Pair<String, String>>,
    selectedIngredients: List<String>,
    onIngredientToggle: (String) -> Unit,
    isLoading: Boolean
) {
    Text(
        text = "Nonalcoholic ingredients:",
        fontSize = 24.sp,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(8.dp)
    )

    val chunkedIngredients = allIngredients.chunked(5)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chunkedIngredients.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                rowItems.forEach { (ingredient, emoji) ->
                    val isSelected = ingredient in selectedIngredients

                    FilterChip(
                        selected = isSelected,
                        onClick = { onIngredientToggle(ingredient) },
                        enabled = !isLoading,
                        label = { Text(emoji) }
                    )
                }
            }
        }
    }
}

@Composable
fun SecretIngredientInput(
    secretIngredient: String,
    onSecretIngredientChange: (String) -> Unit,
    isLoading: Boolean
) {
    Text(
        text = "Secret ingredient:",
        fontSize = 24.sp,
        color = MaterialTheme.colorScheme.onBackground
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = secretIngredient,
            onValueChange = { onSecretIngredientChange(it.take(100)) },
            enabled = !isLoading,
            label = { Text("Enter a secret ingredient") },
            modifier = Modifier
                .weight(1f)
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
    }
}

@Composable
fun MixButtonWithLoader(
    isLoading: Boolean,
    onClick: () -> Unit,
    cocktails: List<Cocktail>,
    test: Boolean,
    size: Dp = 100.dp,
    isTablet: Boolean
) {
    val layoutModifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)

    val arrangement = if (isTablet) Arrangement.Center else Arrangement.SpaceEvenly
    val alignment = if (isTablet) Alignment.CenterHorizontally else Alignment.CenterHorizontally

    val layout: @Composable (@Composable () -> Unit) -> Unit =
        if (isTablet) {
            { content -> Column(modifier = layoutModifier, horizontalAlignment = alignment) { content() } }
        } else {
            { content -> Row(modifier = layoutModifier, horizontalArrangement = arrangement, verticalAlignment = Alignment.CenterVertically) { content() } }
        }

    layout {
        Button(
            onClick = onClick,
            enabled = !isLoading
        ) {
            Text(text = "Mix it!", fontSize = 18.sp)
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp).then(if (!isTablet) Modifier.width(16.dp) else Modifier))
            CustomLoadingIndicator(size = size)
        }

        if (cocktails.isEmpty() && test) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No drinks were found, try again later",
                color = MaterialTheme.colorScheme.onSecondary,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StrictFilterCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Only selected ingredients",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
