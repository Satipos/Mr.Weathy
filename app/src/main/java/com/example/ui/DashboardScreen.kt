package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Import the Room entities from our data package
import com.example.data.UserProfile
import com.example.data.Friend
import com.example.data.Achievement
import com.example.data.UnlockedItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: WeahtyViewModel,
    modifier: Modifier = Modifier
) {
    // Collect Room state Flow reactively
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val profile by viewModel.profileFlow.collectAsStateWithLifecycle()
    val unlockedItems by viewModel.unlockedItemsFlow.collectAsStateWithLifecycle()
    val friends by viewModel.friendsFlow.collectAsStateWithLifecycle()
    val achievements by viewModel.achievementsFlow.collectAsStateWithLifecycle()
    val stylingVerdict by viewModel.stylingVerdict.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }

    // Floating dialog for adding a friend with Captcha verification
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var showFriendCaptcha by remember { mutableStateOf(false) }
    var pendingFriendName by remember { mutableStateOf("") }
    var pendingFriendScore by remember { mutableStateOf("") }

    // Dynamic Weather background gradients
    val backgroundBrush = remember(weatherState.weatherCode, weatherState.temp) {
        val code = weatherState.weatherCode
        val temp = weatherState.temp
        val isRaining = code in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)
        val isSnow = code in listOf(71, 73, 75, 77, 85, 86)
        
        when {
            isRaining -> Brush.verticalGradient(
                colors = listOf(Color(0xFF2B3A4F), Color(0xFF4A6572))
            )
            isSnow -> Brush.verticalGradient(
                colors = listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
            )
            temp < 12.0 -> Brush.verticalGradient(
                colors = listOf(Color(0xFF6A82FB), Color(0xFFFC5C7D))
            )
            temp > 25.0 -> Brush.verticalGradient(
                colors = listOf(Color(0xFFF12711), Color(0xFFF5AF19))
            )
            else -> Brush.verticalGradient(
                colors = listOf(Color(0xFF3498DB), Color(0xFF8E44AD))
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("app_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Weather tab") },
                    label = { Text("Погода") },
                    modifier = Modifier.testTag("nav_weather_tab")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Shop tab") },
                    label = { Text("Гардероб") },
                    modifier = Modifier.testTag("nav_wardrobe_tab")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Star, contentDescription = "Rank tab") },
                    label = { Text("Лидеры") },
                    modifier = Modifier.testTag("nav_rank_tab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            // Header Stats Board
            val animatedCoins by animateIntAsState(
                targetValue = profile.coins,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                label = "coins_anim"
            )
            val animatedStyleScore by animateIntAsState(
                targetValue = profile.styleScore,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                label = "style_anim"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(
                        androidx.compose.foundation.BorderStroke(1.dp, Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        )),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Style Score
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Style rating",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Стиль: $animatedStyleScore / 1000",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Рекорд: ${profile.highScore}",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Title
                Text(
                    text = "Mr. Weahty",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Coins Box
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.White.copy(alpha = 0.22f)
                                )
                            )
                        )
                        .border(
                            androidx.compose.foundation.BorderStroke(1.2.dp, Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFFD700).copy(alpha = 0.6f),
                                    Color(0xFFFFA500).copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.15f)
                                )
                            )),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪙",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$animatedCoins",
                        color = Color(0xFFFFE082),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        modifier = Modifier.testTag("coin_balance_text")
                    )
                }
            }

            // Central tab-switched areas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 70.dp) // Leave room for top header
            ) {
                when (selectedTab) {
                    0 -> MrWeahtyTab(viewModel, weatherState, profile, stylingVerdict)
                    1 -> WardrobeTab(viewModel, profile, unlockedItems)
                    2 -> LeaderboardTab(viewModel, profile, friends, achievements, onAddFriendClick = { showAddFriendDialog = true })
                }
            }
        }
    }

    if (showAddFriendDialog) {
        AddFriendDialog(
            onDismiss = { showAddFriendDialog = false },
            onSubmit = { name, score ->
                pendingFriendName = name
                pendingFriendScore = score
                showFriendCaptcha = true
                showAddFriendDialog = false
            }
        )
    }

    if (showFriendCaptcha) {
        CaptchaDialog(
            onDismiss = { showFriendCaptcha = false },
            onSuccess = {
                viewModel.addLeaderboardFriend(pendingFriendName, pendingFriendScore)
                showFriendCaptcha = false
            }
        )
    }
}

@Composable
fun MrWeahtyTab(
    viewModel: WeahtyViewModel,
    weatherState: WeatherUIState,
    profile: UserProfile,
    stylingVerdict: String
) {
    var searchInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // City weather input field
        item {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchInput,
                onValueChange = { 
                    searchInput = it
                    viewModel.queryCitySuggestions(it)
                },
                placeholder = { Text("Поиск города... (напр. Москва)", color = Color.White.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Поиск", tint = Color.White) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (searchInput.isNotBlank()) {
                        viewModel.fetchWeather(searchInput)
                        keyboardController?.hide()
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("city_search_input")
            )

            // Dynamic Autocomplete dropdown container card overlay
            val autocompleteSuggestions by viewModel.autocompleteSuggestions.collectAsStateWithLifecycle()
            if (autocompleteSuggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        autocompleteSuggestions.forEach { suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchInput = suggestion.cityName
                                        viewModel.selectSuggestion(suggestion)
                                        keyboardController?.hide()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Place,
                                    contentDescription = "Place",
                                    tint = Color(0xFF3498DB),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = suggestion.fullTitle,
                                    color = Color(0xFF2C3E50),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick suggestions row
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                listOf("Москва", "Лондон", "Токио", "Сочи").forEach { city ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable {
                                searchInput = city
                                viewModel.fetchWeather(city)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(city, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Weather Stats display
        item {
            if (weatherState.isLoading) {
                Spacer(modifier = Modifier.height(40.dp))
                CircularProgressIndicator(color = Color.White)
                Text(
                    text = "Загружаем погодный ветер... 🌀",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else if (weatherState.error != null) {
                Spacer(modifier = Modifier.height(30.dp))
                Text(
                    text = weatherState.error ?: "",
                    color = Color(0xFFFF8A80),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = weatherState.cityName,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${weatherState.temp}°C",
                                color = Color.White,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            // Simple weather icon based on code
                            val weatherLabelAndIcon = getWeatherDescriptionRussian(weatherState.weatherCode)
                            Column {
                                Text(
                                    text = weatherLabelAndIcon.first,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Влажность: ${weatherState.humidity}% • Ветер: ${weatherState.windSpeed} км/ч",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated Character Renderer
        item {
            Spacer(modifier = Modifier.height(20.dp))
            val currentMood = remember(weatherState.weatherCode, weatherState.temp, profile.styleScore) {
                val code = weatherState.weatherCode
                val temp = weatherState.temp
                val isRaining = code in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)
                
                when {
                    profile.styleScore >= 350 -> CharacterMood.COOL
                    profile.equippedHat == "hat_crown" -> CharacterMood.RICH
                    isRaining && profile.equippedTorso != "cloth_raincoat" && profile.equippedHandheld != "hand_umbrella" -> CharacterMood.FREEZING
                    temp < 10.0 && profile.equippedHat != "hat_beanie" && profile.equippedTorso != "cloth_scarf" -> CharacterMood.FREEZING
                    temp > 26.0 && (profile.equippedHat == "hat_beanie" || profile.equippedTorso == "cloth_scarf") -> CharacterMood.SWEATY
                    else -> CharacterMood.HAPPY
                }
            }

            WeahtyCharacter(
                equippedHat = profile.equippedHat,
                equippedFace = profile.equippedFace,
                equippedTorso = profile.equippedTorso,
                equippedHandheld = profile.equippedHandheld,
                mood = currentMood,
                modifier = Modifier
                    .size(190.dp)
                    .testTag("weahty_character")
            )
        }

        // Sassy Styler verdict speech bubble
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(3.dp, Color(0xFF2C3E50), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "ВЕРДИКТ МР. ВЭЙТИ:",
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = Color(0xFF7F8C8D),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stylingVerdict,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50),
                        lineHeight = 18.sp,
                        modifier = Modifier.testTag("styler_verdict_text")
                    )
                }
            }
        }

        // Daily Weather check coin award button
        item {
            Spacer(modifier = Modifier.height(20.dp))
            
            var currentTimeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(1000)
                    currentTimeMillis = System.currentTimeMillis()
                }
            }

            val timeSinceLastClaim = currentTimeMillis - profile.lastDailyCollectTime
            val canClaim = timeSinceLastClaim >= 24 * 60 * 60 * 1000L
            val timeLeftMs = (24 * 60 * 60 * 1000L) - timeSinceLastClaim
            
            val countdownText = remember(timeLeftMs) {
                if (timeLeftMs <= 0) "" else {
                    val seconds = (timeLeftMs / 1000) % 60
                    val minutes = (timeLeftMs / (1000 * 60)) % 60
                    val hours = (timeLeftMs / (1000 * 60 * 60)) % 24
                    String.format("%02d:%02d:%02d", hours, minutes, seconds)
                }
            }

            var showDailyCaptcha by remember { mutableStateOf(false) }

            if (showDailyCaptcha) {
                CaptchaDialog(
                    onDismiss = { showDailyCaptcha = false },
                    onSuccess = {
                        viewModel.collectDailyCheckReward()
                        showDailyCaptcha = false
                    }
                )
            }

            if (weatherState.dailyRewardClaimed) {
                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Color(0xFF2ECC71).copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Награда получена! +🪙 Увидимся завтра!", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else if (!canClaim) {
                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Color.White.copy(alpha = 0.25f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Дневные монеты доступны через: $countdownText ⏳",
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                Button(
                    onClick = { showDailyCaptcha = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .testTag("daily_reward_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "Coins bag", tint = Color(0xFF5D4037))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Получить дневные монеты! (+60-120 🪙)",
                            color = Color(0xFF5D4037),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WardrobeTab(
    viewModel: WeahtyViewModel,
    profile: UserProfile,
    unlockedItems: List<String>
) {
    var selectedCategory by remember { mutableStateOf("hat") }
    val categories = listOf("hat" to "🎩 Голова", "face" to "👓 Лицо", "cloth" to "🧥 Одежда", "hand" to "🌂 Рука")

    val filteredItems = remember(selectedCategory) {
        viewModel.shopItems.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // Tab Headers category selection
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            categories.forEach { (catId, catLabel) ->
                val isSelected = selectedCategory == catId
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color.White else Color.White.copy(alpha = 0.15f))
                        .clickable { selectedCategory = catId }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = catLabel,
                        color = if (isSelected) Color(0xFF2C3E50) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Grid listing items
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .testTag("wardrobe_items_grid"),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredItems) { item ->
                val isUnlocked = unlockedItems.contains(item.id)
                val isEquipped = when (item.category) {
                    "hat" -> profile.equippedHat == item.id
                    "face" -> profile.equippedFace == item.id
                    "cloth" -> profile.equippedTorso == item.id
                    "hand" -> profile.equippedHandheld == item.id
                    else -> false
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) Color.White else Color.White.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isEquipped) 3.dp else 0.dp,
                            color = if (isEquipped) Color(0xFF2ECC71) else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Drawing icon representation based on item ID
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val graphicEmoji = getShopItemEmoji(item.id)
                            Text(graphicEmoji, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Title Text
                        Text(
                            text = item.rsnName,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = if (isEquipped) Color(0xFF2C3E50) else Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.name,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.sp,
                            color = if (isEquipped) Color(0xFF7F8C8D) else Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Small detailed descriptive text
                        Text(
                            text = item.rsnDescription,
                            fontSize = 9.sp,
                            color = if (isEquipped) Color(0xFF2C3E50) else Color.White.copy(alpha = 0.8f),
                            lineHeight = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.height(24.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Unlocking or Equipping states
                        if (isUnlocked) {
                            Button(
                                onClick = { viewModel.equipItem(item.id, item.category) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) Color(0xFFE74C3C) else Color(0xFF2ECC71)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {
                                Text(
                                    text = if (isEquipped) "Снять" else "Надеть",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        } else {
                            // Locked item - Show Buy button
                            val balanceRich = profile.coins >= item.cost
                            Button(
                                onClick = { viewModel.buyItem(item) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (balanceRich) Color(0xFFFFCC00) else Color.Gray.copy(alpha = 0.4f)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${item.cost}",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (balanceRich) Color(0xFF5D4037) else Color.White
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("🪙", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardTab(
    viewModel: WeahtyViewModel,
    profile: UserProfile,
    friends: List<Friend>,
    achievements: List<Achievement>,
    onAddFriendClick: () -> Unit
) {
    var showAchievementsTab by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // Toggle tabs headers: Achievements vs Leaderboard
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!showAchievementsTab) Color.White else Color.White.copy(alpha = 0.15f))
                    .clickable { showAchievementsTab = false }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🏆 Таблица лидеров",
                    color = if (!showAchievementsTab) Color(0xFF2C3E50) else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (showAchievementsTab) Color.White else Color.White.copy(alpha = 0.15f))
                    .clickable { showAchievementsTab = true }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🎖️ Достижения",
                    color = if (showAchievementsTab) Color(0xFF2C3E50) else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (showAchievementsTab) {
            // Achievements scrolling block
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .testTag("achievements_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(achievements) { ach ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (ach.isCompleted) Color(0xFF2ECC71).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Badge medal icon
                            val badgeColor = if (ach.isClaimed) Color(0xFF7F8C8D) else if (ach.isCompleted) Color(0xFFFFD700) else Color.White.copy(alpha = 0.3f)
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Achievement medal",
                                tint = badgeColor,
                                modifier = Modifier.size(38.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = ach.title,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = ach.description,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    lineHeight = 13.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Progress tracker bar
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { ach.progress.toFloat() / ach.maxProgress.toFloat() },
                                        color = Color(0xFF2ECC71),
                                        trackColor = Color.White.copy(alpha = 0.15f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${ach.progress}/${ach.maxProgress}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Claim Button
                            if (ach.isCompleted && !ach.isClaimed) {
                                Button(
                                    onClick = { viewModel.claimAchievementReward(ach.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F)),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text(
                                        text = "Забрать",
                                        color = Color(0xFF5D4037),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            } else if (ach.isClaimed) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Claimed reward success",
                                    tint = Color(0xFF2ECC71)
                                )
                            } else {
                                // Locked state reward display
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("+${ach.coinReward}", color = Color(0xFFFFEE58), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    Text("🪙", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Leaderboard and User Rank ranking listing
            val rankedList = remember(friends, profile.styleScore) {
                val fullList = friends.toMutableList()
                val userAsFriend = Friend(
                    id = -1,
                    name = "Ты (Мр. Вэйти)",
                    styleScore = profile.styleScore,
                    equippedHat = profile.equippedHat,
                    equippedFace = profile.equippedFace,
                    equippedTorso = profile.equippedTorso,
                    equippedHandheld = profile.equippedHandheld,
                    avatarColorHex = "#E74C3C",
                    status = "Я покоряю облака! ☁️☀️"
                )
                fullList.add(userAsFriend)
                fullList.sortByDescending { it.styleScore }
                fullList
            }

            val userRank = rankedList.indexOfFirst { friend -> friend.id == -1 } + 1

            // User Leader Position Indicator
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "User rank trophie",
                        tint = when (userRank) {
                            1 -> Color(0xFFFFD700)
                            2 -> Color(0xFFC0C0C0)
                            else -> Color(0xFFCD7F32)
                        },
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Твое текущее место:", color = Color.White, fontSize = 11.sp)
                        Text(
                            text = "#$userRank место в рейтинге стиля!",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Competitor list with standard Row Cards
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("leaderboard_friends_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 70.dp)
                ) {
                    items(rankedList) { friend ->
                        val isSelf = friend.id == -1
                        val styleColor = Color(android.graphics.Color.parseColor(friend.avatarColorHex))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelf) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelf) 2.dp else 0.dp,
                                    color = if (isSelf) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Competitor index number
                                val index = rankedList.indexOf(friend) + 1
                                Text(
                                    text = "$index",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(28.dp)
                                )

                                // Micro custom drawn representation of character
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(styleColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val topPiece = getShopItemEmoji(friend.equippedHat)
                                    Text(topPiece, fontSize = 18.sp)
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Friends name & status description
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = friend.name,
                                        fontWeight = if (isSelf) FontWeight.Black else FontWeight.Bold,
                                        color = if (isSelf) Color(0xFFFFD54F) else Color.White,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = friend.status,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Friend Style score
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${friend.styleScore}",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("⭐", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                // Call to actions add Friend floating button
                Button(
                    onClick = onAddFriendClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 16.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .testTag("add_friend_floating_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Friend")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Добавить друга", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// Dialog implementation to add companion friends manually
@Composable
fun AddFriendDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var scoreInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Добавить соперника 🥊",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF2C3E50)
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Имя друга") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF2C3E50),
                        unfocusedTextColor = Color(0xFF2C3E50)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friend_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = scoreInput,
                    onValueChange = { scoreInput = it },
                    label = { Text("Очки вкуса (необяз.)") },
                    singleLine = true,
                    placeholder = { Text("от 100 до 600") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF2C3E50),
                        unfocusedTextColor = Color(0xFF2C3E50)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friend_score_input")
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Отмена", color = Color(0xFF7F8C8D), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onSubmit(nameInput, scoreInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3498DB))
                    ) {
                        Text("Добавить", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

// Helpers for displaying specific weather types
private fun getWeatherDescriptionRussian(code: Int): Pair<String, String> {
    return when (code) {
        0 -> "Ясно" to "☀️"
        1, 2, 3 -> "Переменная облачность" to "⛅"
        45, 48 -> "Туман" to "🌫️"
        51, 53, 55 -> "Моросящий дождь" to "🌧️"
        61, 63, 65 -> "Ливневый дождь" to "🌧️☔"
        71, 73, 75, 77 -> "Снегопад" to "❄️☃️"
        80, 81, 82 -> "Дождь со шквалом" to "🌧️⛈️"
        85, 86 -> "Метель" to "❄️🎿"
        95, 96, 99 -> "Сильная гроза" to "⛈️⚡"
        else -> "Хорошая погода" to "✨"
    }
}

// Map Shop Accessory Item IDs to Cute Emojis
private fun getShopItemEmoji(id: String): String {
    return when (id) {
        // HATS
        "hat_beanie" -> "🧶"
        "hat_fedora" -> "🎩"
        "hat_propeller" -> "🪁"
        "hat_sombrero" -> "👒"
        "hat_crown" -> "👑"

        // FACE
        "face_geek" -> "👓"
        "face_shades" -> "🕶"
        "face_monocle" -> "🧐"
        "face_goggles" -> "🥽"

        // CLOTHES
        "cloth_scarf" -> "🧣"
        "cloth_raincoat" -> "🧥"
        "cloth_bowtie" -> "🎀"
        "cloth_hawaii" -> "👕"
        "cloth_goldchain" -> "🪙"

        // HANDHELD
        "hand_umbrella" -> "🌂"
        "hand_ice_cream" -> "🍦"
        "hand_coffee" -> "☕"
        "hand_wand" -> "🪄"
        else -> "🌟"
    }
}

@Composable
fun CaptchaDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var number1 by remember { mutableStateOf((2..9).random()) }
    var number2 by remember { mutableStateOf((2..9).random()) }
    val correctAnswer = number1 + number2
    var inputVal by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Подтверждение человека 🤖",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color(0xFF2C3E50),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Пожалуйста, докажите, что вы реальный человек. Решите простую задачу:",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF7F8C8D),
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                
                Text(
                    text = "$number1 + $number2 = ?",
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = Color(0xFF3498DB)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = inputVal,
                    onValueChange = { 
                        inputVal = it 
                        isError = false
                    },
                    label = { Text("Ответ") },
                    singleLine = true,
                    isError = isError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF2C3E50),
                        unfocusedTextColor = Color(0xFF2C3E50)
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captcha_input")
                )
                
                if (isError) {
                    Text(
                        text = "Неверный ответ! Задача обновлена.",
                        color = Color.Red,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 4.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Отмена", color = Color(0xFF7F8C8D), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71)),
                        onClick = {
                            if (inputVal.trim().toIntOrNull() == correctAnswer) {
                                onSuccess()
                            } else {
                                isError = true
                                number1 = (2..9).random()
                                number2 = (2..9).random()
                                inputVal = ""
                            }
                        }
                    ) {
                        Text("Проверить", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
