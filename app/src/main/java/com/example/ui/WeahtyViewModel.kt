package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WeatherUIState(
    val cityName: String = "",
    val temp: Double = 18.0,
    val humidity: Double = 50.0,
    val windSpeed: Double = 10.0,
    val weatherCode: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val dailyRewardClaimed: Boolean = false
)

data class AutocompleteSuggestion(
    val fullTitle: String,
    val cityName: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val placeId: String? = null
)

data class ShopItem(
    val id: String,
    val name: String,
    val rsnName: String,
    val category: String, // "hat", "face", "cloth", "hand"
    val cost: Int,
    val description: String,
    val rsnDescription: String
)

class WeahtyViewModel(
    application: Application,
    private val gameDao: GameDao
) : AndroidViewModel(application) {

    // Shop Items Definition
    val shopItems = listOf(
        // HATS
        ShopItem("hat_beanie", "Warm Beanie", "Теплая шапочка", "hat", 100, "Excellent choice for cold winter, increases coziness.", "Теплая вязаная шапка с помпоном. Спасает в холода!"),
        ShopItem("hat_fedora", "Stylish Fedora", "Стильная федора", "hat", 220, "Look smart and classy in this brown wool fedora.", "Ретро-федора истинного джентльмена. Добавляет солидности."),
        ShopItem("hat_propeller", "Propeller Cap", "Кепка-вертолетик", "hat", 160, "Fun cap that makes Mr. Weahty feel lighter on breezy days.", "Веселая разноцветная кепка с пропеллером на макушке!"),
        ShopItem("hat_sombrero", "Sunny Sombrero", "Сомбреро", "hat", 185, "Large brim sombrero that shades from intense direct sun.", "Огромная широкополая мексиканская шляпа. Идеально от солнца!"),
        ShopItem("hat_crown", "Royal Crown", "Королевская корона", "hat", 450, "Only for the wealthiest. Sparkles with real rubies.", "Настоящая корона из чистого золота. Подчеркивает превосходство."),

        // FACE
        ShopItem("face_geek", "Geek Glasses", "Очки ботаника", "face", 80, "Smart black frames. Makes you look academically advanced.", "Стильные круглые очки. Подчеркивают выдающийся ум."),
        ShopItem("face_shades", "Cool Sunglasses", "Солнечные очки", "face", 130, "Sleek black sunglasses to beat the glare in style.", "Крутые темные очки для жарких деньков и защиты от солнца."),
        ShopItem("face_monocle", "Golden Monocle", "Монокль", "face", 240, "A single lens with golden chain. Fits perfectly with a crown.", "Элегантный золотой монокль на цепочке. Выглядит богато!"),
        ShopItem("face_goggles", "Ski Goggles", "Горнолыжная маска", "face", 175, "Excellent eyes protection from blizzards or snow storms.", "Прочная оранжевая маска. Спасение от бури и снегопада."),

        // CLOTHES / TORSO
        ShopItem("cloth_scarf", "Cozy Scarf", "Вязаный шарф", "cloth", 90, "Cozy knitted striped scarf. Great to pair with the beanie.", "Длинный полосатый шарф. Тепло, уютно и красиво."),
        ShopItem("cloth_raincoat", "Yellow Raincoat", "Желтый дождевик", "cloth", 150, "Shiny waterproof slicker for heavy rain storms.", "Стильный непромокаемый плащ яркого желтого цвета."),
        ShopItem("cloth_bowtie", "Elegant Bowtie", "Красная бабочка", "cloth", 110, "A classic red bowtie for official dressing.", "Очаровательная красная бабочка для особых случаев!"),
        ShopItem("cloth_hawaii", "Hawaii Beach Shirt", "Гавайская рубашка", "cloth", 160, "Colorful sky blue beach print shirt. Perfect for heat.", "Легкая рубашка с пальмами. Навевает мысли об отпуске!"),
        ShopItem("cloth_goldchain", "Executive Gold Chain", "Золотая цепочка", "cloth", 300, "Heavy-duty pure gold chain. Extremely wealthy vibe.", "Уверенная золотая цепь с кулоном. Мр. Вэйти одобряет!"),

        // HANDHELD
        ShopItem("hand_umbrella", "Rain Umbrella", "Зонтик от дождя", "hand", 140, "Striped rain umbrella to stay dry under storms.", "Прочный зонт. Залог сухости вашей макушки во время грозы."),
        ShopItem("hand_ice_cream", "Strawberry Ice", "Клубничный рожок", "hand", 70, "Cool sweet strawberry ice cream cone.", "Тающее холодное лакомство. Охлаждает в зной."),
        ShopItem("hand_coffee", "Steaming Espresso", "Горячий эспрессо", "hand", 65, "Warm paper cup of freshly brewed black espresso.", "Бодрящий крепкий напиток с ароматным паром."),
        ShopItem("hand_wand", "Wizard Star Wand", "Волшебная палочка", "hand", 350, "Magic wand that sparkles with raw celestial stars.", "Магический жезл, исполняющий мелкие метеорологические желания.")
    )

    // UI States
    private val _weatherState = MutableStateFlow(WeatherUIState())
    val weatherState: StateFlow<WeatherUIState> = _weatherState.asStateFlow()

    val profileFlow: StateFlow<UserProfile> = gameDao.getProfileFlow()
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val unlockedItemsFlow: StateFlow<List<String>> = gameDao.getUnlockedItemsFlow()
        .map { list -> list.map { it.itemId } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val friendsFlow: StateFlow<List<Friend>> = gameDao.getFriendsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val achievementsFlow: StateFlow<List<Achievement>> = gameDao.getAchievementsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // AI generated stylist advice / critique
    private val _stylingVerdict = MutableStateFlow("Одень меня по погоде! 🌟 Нажми кнопки в гардеробе и проверь прогноз!")
    val stylingVerdict: StateFlow<String> = _stylingVerdict.asStateFlow()

    // Autocomplete Suggestions
    private val _autocompleteSuggestions = MutableStateFlow<List<AutocompleteSuggestion>>(emptyList())
    val autocompleteSuggestions: StateFlow<List<AutocompleteSuggestion>> = _autocompleteSuggestions.asStateFlow()

    // Visited Cities list for auto-tracking achievements
    private val visitedCities = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            initializeDatabaseIfEmpty()
            // Load weather for default saved city
            val currentProfile = gameDao.getProfile() ?: UserProfile()
            fetchWeather(currentProfile.selectedCity)
        }
    }

    private suspend fun initializeDatabaseIfEmpty() {
        withContext(Dispatchers.IO) {
            // 1. Core Profile
            val existingProfile = gameDao.getProfile()
            if (existingProfile == null) {
                gameDao.saveProfile(UserProfile())
            }

            // 2. Default free unlocked items (start with default "none")
            val unlocked = gameDao.getUnlockedItems()
            if (unlocked.isEmpty()) {
                gameDao.unlockItem(UnlockedItem("none"))
            }

            // 3. Prepopulate default achievements
            val databaseAchievements = gameDao.getAchievementsFlow().first()
            if (databaseAchievements.isEmpty()) {
                gameDao.saveAchievements(
                    listOf(
                        Achievement("prepared_3_cities", "Метеоролог-профи", "Посмотреть погоду в 3 разных городах", 0, 3, false, false, 150),
                        Achievement("rain_rider", "Непромокаемый", "Экипировать дождевик или зонтик во время дождя", 0, 1, false, false, 200),
                        Achievement("extreme_rich", "Запредельная роскошь", "Надеть легендарную Корону и Золотую цепь одновременно!", 0, 1, false, false, 350),
                        Achievement("desert_vibes", "Жара нипочем", "Покорить жару (>26°C) в шляпе Сомбреро и Гавайской рубашке!", 0, 1, false, false, 250),
                        Achievement("leader_of_style", "Король подиума", "Одеться идеально и занять 1-е место в рейтинге!", 0, 1, false, false, 400),
                        Achievement("shopper", "Гардеробный магнат", "Разблокировать как минимум 5 платных вещей гардероба", 0, 5, false, false, 300)
                    )
                )
            }

            // 4. Prepopulate friendly competitor Friends
            val existingFriends = gameDao.getFriends()
            if (existingFriends.isEmpty()) {
                gameDao.insertFriend(Friend(name = "Стильный Сильвестр", styleScore = 320, equippedHat = "hat_fedora", equippedTorso = "cloth_bowtie", avatarColorHex = "#9B59B6", status = "Стильно или никак 🕶️"))
                gameDao.insertFriend(Friend(name = "Ветреная Виктория", styleScore = 210, equippedHat = "hat_propeller", equippedTorso = "cloth_hawaii", avatarColorHex = "#E67E22", status = "Улечу вместе с ветром 🪁"))
                gameDao.insertFriend(Friend(name = "Морозный Михаил", styleScore = 150, equippedHat = "hat_beanie", equippedTorso = "cloth_scarf", equippedHandheld = "hand_coffee", avatarColorHex = "#3498DB", status = "Греюсь горячим кофе... 🧣"))
                gameDao.insertFriend(Friend(name = "Солнечная София", styleScore = 410, equippedHat = "hat_sombrero", equippedFace = "face_shades", equippedTorso = "cloth_hawaii", equippedHandheld = "hand_ice_cream", avatarColorHex = "#F1C40F", status = "Ловлю летний вайб! 🔥☀️"))
                gameDao.insertFriend(Friend(name = "Мр. Вэйти (Клон)", styleScore = 120, equippedFace = "face_geek", equippedTorso = "cloth_goldchain", avatarColorHex = "#2ECC71", status = "Просто красавчик! ✨"))
            }
        }
    }

    private var searchJob: kotlinx.coroutines.Job? = null

    fun clearSuggestions() {
        _autocompleteSuggestions.value = emptyList()
    }

    fun queryCitySuggestions(query: String) {
        searchJob?.cancel()
        if (query.trim().length <= 1) {
            _autocompleteSuggestions.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(300) // Debounce typing input
            try {
                // Completely free and fast geocoding search via Open-Meteo
                val response = withContext(Dispatchers.IO) {
                    WeatherRetrofitClient.geocodingApi.searchCity(query.trim(), count = 5, language = "ru")
                }
                val results = response.results
                if (!results.isNullOrEmpty()) {
                    _autocompleteSuggestions.value = results.map {
                        val displayCountry = if (!it.country.isNullOrEmpty()) ", ${it.country}" else ""
                        val displayAdmin = if (!it.admin1.isNullOrEmpty()) " (${it.admin1})" else ""
                        val fullTitle = "${it.name}$displayCountry$displayAdmin 🗺️"
                        AutocompleteSuggestion(
                            fullTitle = fullTitle,
                            cityName = it.name,
                            latitude = it.latitude,
                            longitude = it.longitude
                        )
                    }
                } else {
                    _autocompleteSuggestions.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("WeahtyViewModel", "Error fetching autocomplete suggestions", e)
                _autocompleteSuggestions.value = emptyList()
            }
        }
    }

    fun selectSuggestion(suggestion: AutocompleteSuggestion) {
        viewModelScope.launch {
            _weatherState.update { it.copy(isLoading = true, error = null) }
            _autocompleteSuggestions.value = emptyList() // clear lists on choose
            try {
                // Free, immediate, and direct coordinate resolution
                val lat = suggestion.latitude
                val lons = suggestion.longitude
                
                val realCityName = suggestion.fullTitle.removeSuffix(" 🗺️")
                fetchWeatherForCoordinates(lat, lons, realCityName)
            } catch (e: Exception) {
                Log.e("WeahtyViewModel", "Error in selecting suggestion", e)
                _weatherState.update { it.copy(isLoading = false, error = "Ошибка поиска города 🌧️") }
            }
        }
    }

    private suspend fun fetchWeatherForCoordinates(lat: Double, lon: Double, displayName: String) {
        try {
            val forecast = withContext(Dispatchers.IO) {
                WeatherRetrofitClient.forecastApi.getForecast(lat, lon)
            }
            val current = forecast.current
            if (current == null) {
                _weatherState.update { it.copy(isLoading = false, error = "Сбой чтения прогноза") }
                return
            }

            _weatherState.update {
                WeatherUIState(
                    cityName = displayName,
                    temp = current.temperature_2m,
                    humidity = current.relative_humidity_2m,
                    windSpeed = current.wind_speed_10m,
                    weatherCode = current.weather_code,
                    isLoading = false,
                    error = null
                )
            }

            visitedCities.add(displayName)

            val currentProfile = gameDao.getProfile() ?: UserProfile()
            val updatedProfile = currentProfile.copy(
                selectedCity = displayName,
                weatherChecksCount = currentProfile.weatherChecksCount + 1
            )
            gameDao.saveProfile(updatedProfile)

            evaluateStyling(updatedProfile, current.temperature_2m, current.weather_code)
            updateAchievements(updatedProfile, displayName, current.temperature_2m, current.weather_code)

        } catch (e: Exception) {
            Log.e("WeahtyViewModel", "fetchWeatherForCoordinates error", e)
            _weatherState.update { it.copy(isLoading = false, error = "Ошибка загрузки погоды") }
        }
    }

    // Network Call to fetch Weather info based on search query
    fun fetchWeather(city: String) {
        viewModelScope.launch {
            _weatherState.update { it.copy(isLoading = true, error = null) }
            _autocompleteSuggestions.value = emptyList()
            try {
                // 1. Geocode lookup
                val geoResponse = withContext(Dispatchers.IO) {
                    WeatherRetrofitClient.geocodingApi.searchCity(city.trim())
                }
                val results = geoResponse.results
                if (results.isNullOrEmpty()) {
                    _weatherState.update { it.copy(isLoading = false, error = "Город не найден... 🗺️") }
                    return@launch
                }
                
                val bestMatch = results.first()
                val lat = bestMatch.latitude
                val lon = bestMatch.longitude
                val realCityName = bestMatch.name + (if (!bestMatch.country.isNullOrEmpty()) ", ${bestMatch.country}" else "")

                // 2. Fetch current forecast
                val forecast = withContext(Dispatchers.IO) {
                    WeatherRetrofitClient.forecastApi.getForecast(lat, lon)
                }
                val current = forecast.current
                if (current == null) {
                    _weatherState.update { it.copy(isLoading = false, error = "Ошибка прогноза") }
                    return@launch
                }

                _weatherState.update {
                    WeatherUIState(
                        cityName = realCityName,
                        temp = current.temperature_2m,
                        humidity = current.relative_humidity_2m,
                        windSpeed = current.wind_speed_10m,
                        weatherCode = current.weather_code,
                        isLoading = false,
                        error = null
                    )
                }

                // Add to visited list
                visitedCities.add(realCityName)

                // Update Profile Selected City and checks
                val currentProfile = gameDao.getProfile() ?: UserProfile()
                val updatedProfile = currentProfile.copy(
                    selectedCity = realCityName,
                    weatherChecksCount = currentProfile.weatherChecksCount + 1
                )
                gameDao.saveProfile(updatedProfile)

                // Evaluate styling and generate comments!
                evaluateStyling(updatedProfile, current.temperature_2m, current.weather_code)
                updateAchievements(updatedProfile, realCityName, current.temperature_2m, current.weather_code)

            } catch (e: Exception) {
                Log.e("WeahtyViewModel", "Weather fetch error", e)
                _weatherState.update {
                    it.copy(isLoading = false, error = "Сбой сети (Open-Meteo). Проверьте интернет!")
                }
                // Fallback style check in case lookup failed so app stays fully playable with current state
                val currentProfile = gameDao.getProfile() ?: UserProfile()
                evaluateStyling(currentProfile, _weatherState.value.temp, _weatherState.value.weatherCode)
            }
        }
    }

    // Toggle items equipped selection
    fun equipItem(itemId: String, category: String) {
        viewModelScope.launch {
            val profile = gameDao.getProfile() ?: UserProfile()
            val updated = when (category) {
                "hat" -> {
                    val next = if (profile.equippedHat == itemId) "none" else itemId
                    profile.copy(equippedHat = next)
                }
                "face" -> {
                    val next = if (profile.equippedFace == itemId) "none" else itemId
                    profile.copy(equippedFace = next)
                }
                "cloth" -> {
                    val next = if (profile.equippedTorso == itemId) "none" else itemId
                    profile.copy(equippedTorso = next)
                }
                "hand" -> {
                    val next = if (profile.equippedHandheld == itemId) "none" else itemId
                    profile.copy(equippedHandheld = next)
                }
                else -> profile
            }
            gameDao.saveProfile(updated)

            // Re-evaluate styling immediately
            evaluateStyling(updated, _weatherState.value.temp, _weatherState.value.weatherCode)
            updateAchievements(updated, _weatherState.value.cityName, _weatherState.value.temp, _weatherState.value.weatherCode)
        }
    }

    // Purchase Wardrobe Unlock
    fun buyItem(item: ShopItem) {
        viewModelScope.launch {
            val profile = gameDao.getProfile() ?: UserProfile()
            val unlocked = gameDao.getUnlockedItems().map { it.itemId }
            if (unlocked.contains(item.id)) return@launch

            if (profile.coins >= item.cost) {
                val updatedProfile = profile.copy(coins = profile.coins - item.cost)
                gameDao.saveProfile(updatedProfile)
                gameDao.unlockItem(UnlockedItem(item.id))
                
                // Track shopper progress
                val nextUnlockedCount = gameDao.getUnlockedItems().size - 1 // subtract default "none"
                val shopperAch = gameDao.getAchievement("shopper")
                if (shopperAch != null && !shopperAch.isCompleted) {
                    val completed = nextUnlockedCount >= shopperAch.maxProgress
                    gameDao.saveAchievement(
                        shopperAch.copy(
                            progress = nextUnlockedCount.coerceAtMost(shopperAch.maxProgress),
                            isCompleted = completed
                        )
                    )
                }
            }
        }
    }

    // Claim Award Coins
    fun claimAchievementReward(achId: String) {
        viewModelScope.launch {
            val ach = gameDao.getAchievement(achId) ?: return@launch
            if (ach.isCompleted && !ach.isClaimed) {
                val profile = gameDao.getProfile() ?: UserProfile()
                gameDao.saveProfile(profile.copy(coins = profile.coins + ach.coinReward))
                gameDao.saveAchievement(ach.copy(isClaimed = true))
            }
        }
    }

    // Allows user to manually add a simulated friend
    fun addLeaderboardFriend(name: String, scoreStr: String) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) return@launch
            val score = scoreStr.toIntOrNull() ?: (100..500).random()
            
            // Random equipment choices for competitor
            val randomHat = listOf("none", "hat_beanie", "hat_fedora", "hat_propeller", "hat_sombrero", "hat_crown").random()
            val randomFace = listOf("none", "face_geek", "face_shades", "face_monocle", "face_goggles").random()
            val randomTorso = listOf("none", "cloth_scarf", "cloth_raincoat", "cloth_bowtie", "cloth_hawaii", "cloth_goldchain").random()
            val randomHand = listOf("none", "hand_umbrella", "hand_ice_cream", "hand_coffee", "hand_wand").random()
            
            val colors = listOf("#E74C3C", "#3498DB", "#2ECC71", "#F1C40F", "#9B59B6", "#1ABC9C", "#E67E22")
            val statuses = listOf(
                "Ты бросаешь мне вызов? 🔥",
                "Мой стиль безупречен. ✨",
                "Мр. Вэйти просто супер!",
                "Прогноз обещает победу! 🌦️",
                "Погода шепчет: одевайся круто!"
            )

            gameDao.insertFriend(
                Friend(
                    name = trimmed,
                    styleScore = score,
                    equippedHat = randomHat,
                    equippedFace = randomFace,
                    equippedTorso = randomTorso,
                    equippedHandheld = randomHand,
                    avatarColorHex = colors.random(),
                    status = statuses.random()
                )
            )
        }
    }

    // Dynamic style calculation engine
    private fun evaluateStyling(profile: UserProfile, temp: Double, code: Int) {
        viewModelScope.launch {
            val isRaining = isWeatherRaining(code)
            val isClear = isWeatherClear(code)
            val isSnow = isWeatherSnow(code)

            var score = 50 // Base style score

            // 1. Premium pieces additions
            if (profile.equippedHat == "hat_crown") score += 120
            if (profile.equippedFace == "face_monocle") score += 60
            if (profile.equippedFace == "face_geek") score += 20
            if (profile.equippedTorso == "cloth_goldchain") score += 100
            if (profile.equippedTorso == "cloth_bowtie") score += 40

            // 2. Weather Specific styling logic
            var weatherModifier = 0
            var localizedVerdict = "Я чувствую себя отлично! 😊 Комбинация одежды просто супер."

            if (isRaining) {
                val hasUmbrella = profile.equippedHandheld == "hand_umbrella"
                val hasRaincoat = profile.equippedTorso == "cloth_raincoat"
                if (hasUmbrella && hasRaincoat) {
                    weatherModifier += 250
                    localizedVerdict = "Полная штормовая экипировка! 🌧️👑 Вода скатывается с дождевика, а зонт держит корону в сухости. 10/10!"
                } else if (hasUmbrella) {
                    weatherModifier += 140
                    localizedVerdict = "Зонтик спасает мой стиль от ливня! 🌧️ Я выгляжу прелестно, прохожие оборачиваются!"
                } else if (hasRaincoat) {
                    weatherModifier += 130
                    localizedVerdict = "Крутой желтый дождевик не боится капель! Идеальный выбор для дождливого дня. ☔"
                } else {
                    weatherModifier -= 80
                    localizedVerdict = " О Боже, льет как из ведра! 😭 Я весь до нитки промок! Срочно дай мне желтый дождевик или зонтик!"
                }
            } else if (isSnow) {
                val hasBeanie = profile.equippedHat == "hat_beanie"
                val hasScarf = profile.equippedTorso == "cloth_scarf"
                val hasGoggles = profile.equippedFace == "face_goggles"
                
                if (hasBeanie && hasScarf && hasGoggles) {
                    weatherModifier += 240
                    localizedVerdict = "Вау! Готов покорять Эверест! 🏔️⛷️ Маска защищает глаза от метели, а шарф с шапкой согревают на все 100%!"
                } else if (hasBeanie || hasScarf) {
                    weatherModifier += 120
                    localizedVerdict = "Тепло и модно! ❄️ Зима не страшна, когда уши и шея согреты. Ты умеешь сочетать!"
                } else {
                    weatherModifier -= 70
                    localizedVerdict = " Слишком х-холодно... Снежинки летят в лицо! Мои щечки синеют, одень на меня маску лыжника и шапку! 🥶☃️"
                }
            } else {
                // Regular sun or dry weather conditions
                if (temp < 13.0) {
                    // Cold weather
                    val hasBeanie = profile.equippedHat == "hat_beanie"
                    val hasScarf = profile.equippedTorso == "cloth_scarf"
                    val hasCoffee = profile.equippedHandheld == "hand_coffee"

                    if (hasBeanie && hasScarf) {
                        weatherModifier += 160
                        localizedVerdict = "Какая теплая и уютная связка шапки и шарфа! 🧣🍂 Отличный баланс в прохладный денек."
                    } else if (hasCoffee) {
                        weatherModifier += 100
                        localizedVerdict = "Горячий эспрессо греет пальчики! ☕🍂 Прохладная погода — лучший повод прогуляться с кофе."
                    } else if (profile.equippedTorso == "cloth_hawaii") {
                        weatherModifier -= 60
                        localizedVerdict = " Бр-р... Гавайская рубашка в такой холод?! 🥶 Ты издеваешься? Срочно утепли меня теплыми вещами!"
                    } else {
                        weatherModifier -= 20
                        localizedVerdict = "На улице прохладно. 🧣 Не помешает накинуть теплый шарф или угостить меня горячим кофе!"
                    }
                } else if (temp > 25.0) {
                    // Hot weather
                    val hasShades = profile.equippedFace == "face_shades"
                    val hasSombrero = profile.equippedHat == "hat_sombrero"
                    val hasHawaii = profile.equippedTorso == "cloth_hawaii"
                    val hasIcecream = profile.equippedHandheld == "hand_ice_cream"

                    if (hasSombrero && hasHawaii && hasShades) {
                        weatherModifier += 240
                        localizedVerdict = "Абсолютный король солнечного пляжа! 🏖️🔥 Сомбреро, гавайская рубашка и темные очки — это запредельный шик!"
                    } else if (hasShades || hasHawaii) {
                        weatherModifier += 130
                        localizedVerdict = " Жара не помеха для стиля! Очки защищают от блеска солнца, а рубашка дышит свежестью."
                    } else if (hasIcecream) {
                        weatherModifier += 110
                        localizedVerdict = "М-м, тающее клубничное объедение! 🍦☀️ Самый лучший способ спастись от летней духоты!"
                    } else if (profile.equippedHat == "hat_beanie" || profile.equippedTorso == "cloth_scarf") {
                        weatherModifier -= 90
                        localizedVerdict = " О господи... Шарф и теплая шапка в такую жарищу?! С меня ручьем льет пот! Это модное преступление! 🥵🔥"
                    } else {
                        weatherModifier -= 10
                        localizedVerdict = "Жарковато! ☀️ Очки и рожок холодного мороженого пришлись бы к моему образу идеально!"
                    }
                } else {
                    // Nice spring/autumn mild day (13 - 25 °C)
                    val hasFedora = profile.equippedHat == "hat_fedora"
                    val hasBowtie = profile.equippedTorso == "cloth_bowtie"
                    val hasPropeller = profile.equippedHat == "hat_propeller"

                    if (hasFedora && hasBowtie) {
                        weatherModifier += 150
                        localizedVerdict = "Какой галантный джентльмен! 🎩 Ретро федора и красная бабочка идеально подходят для весеннего променада!"
                    } else if (hasPropeller) {
                        weatherModifier += 80
                        localizedVerdict = "Ветерок крутит мой пропеллер, какое веселое и весеннее настроение! Хе-хе! 🪁🎈"
                    } else {
                        weatherModifier += 50
                        localizedVerdict = "Какая прекрасная погода! Самое время надеть стильную фетровую шляпу или бабочку для красоты. ✨🌸"
                    }
                }
            }

            val finalScore = (score + weatherModifier).coerceIn(10, 1000)

            // Update user style metrics in database
            val updatedHighScore = if (finalScore > profile.highScore) finalScore else profile.highScore
            gameDao.saveProfile(profile.copy(styleScore = finalScore, highScore = updatedHighScore))

            // Choose either AI text or customized feedback
            val finalFeedback = queryGeminiOrGetLocal(profile, temp, code, localizedVerdict)
            _stylingVerdict.value = finalFeedback
        }
    }

    private suspend fun queryGeminiOrGetLocal(
        profile: UserProfile,
        temp: Double,
        code: Int,
        fallbackText: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return fallbackText
        }

        return withContext(Dispatchers.IO) {
            try {
                // Build clothing prompt for Gemini
                val activeOutfit = buildString {
                    append(if (profile.equippedHat != "none") "Hat: ${profile.equippedHat}, " else "No Hat, ")
                    append(if (profile.equippedFace != "none") "Face: ${profile.equippedFace}, " else "No Eyewear, ")
                    append(if (profile.equippedTorso != "none") "Torso: ${profile.equippedTorso}, " else "No Clothes, ")
                    append(if (profile.equippedHandheld != "none") "Handheld: ${profile.equippedHandheld}" else "Nothing in hand")
                }

                val systemPrompt = "Вы — Мр. Вэйти (Mr. Weahty), забавный, харизматичный и острый на язык виртуальный стилист в погодной игре. Пользователь одел своего круглого персонажа, и вы должны оценить его стиль НА РУССКОМ ЯЗЫКЕ в зависимости от текущей реальной погоды. Нажмите на юмор, сарказм или сильную похвалу! Соблюдайте погодный контекст (например, глупо носить шарф в мега-жару +30°C, или гавайскую рубашку при -5°C). Ответ должен быть ярким, кратким (РОВНО 2-3 коротких предложения!) и содержать много смайликов."
                val userPrompt = "Погода: температура $temp°C, код WMO: $code. Текущий надетый гардероб: $activeOutfit. Пожалуйста, прокомментируй мой стиль!"

                val requestBody = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))),
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
                    generationConfig = GeminiConfig(temperature = 0.85f)
                )

                val response = GeminiRetrofitClient.api.generateContent(apiKey, requestBody)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!responseText.isNullOrBlank()) {
                    responseText.trim()
                } else {
                    fallbackText
                }
            } catch (e: Exception) {
                Log.e("WeahtyViewModel", "Gemini API Call error, reverting to local fallback", e)
                fallbackText
            }
        }
    }

    // Helper checking methods
    private fun isWeatherRaining(code: Int): Boolean {
        // Drizzle, Rain, Showers, Thunderstorm codes
        return code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
    }

    private fun isWeatherClear(code: Int): Boolean {
        return code in listOf(0, 1)
    }

    private fun isWeatherSnow(code: Int): Boolean {
        return code in listOf(71, 73, 75, 77, 85, 86)
    }

    // Achievements state checking loop
    private fun updateAchievements(profile: UserProfile, city: String, temp: Double, code: Int) {
        viewModelScope.launch {
            val achievements = gameDao.getAchievementsFlow().first()
            if (achievements.isEmpty()) return@launch

            // 1. Weather Checks (Meteorologist)
            val prepAch = achievements.find { it.id == "prepared_3_cities" }
            if (prepAch != null && !prepAch.isCompleted) {
                val count = visitedCities.size
                val completed = count >= prepAch.maxProgress
                gameDao.saveAchievement(
                    prepAch.copy(
                        progress = count.coerceAtMost(prepAch.maxProgress),
                        isCompleted = completed
                    )
                )
            }

            // 2. Rain Rider
            val rainAch = achievements.find { it.id == "rain_rider" }
            if (rainAch != null && !rainAch.isCompleted && isWeatherRaining(code)) {
                val hasProtection = profile.equippedTorso == "cloth_raincoat" || profile.equippedHandheld == "hand_umbrella"
                if (hasProtection) {
                    gameDao.saveAchievement(rainAch.copy(progress = 1, isCompleted = true))
                }
            }

            // 3. Extreme Luxury
            val richAch = achievements.find { it.id == "extreme_rich" }
            if (richAch != null && !richAch.isCompleted) {
                val luxuryEquipped = profile.equippedHat == "hat_crown" && profile.equippedTorso == "cloth_goldchain"
                if (luxuryEquipped) {
                    gameDao.saveAchievement(richAch.copy(progress = 1, isCompleted = true))
                }
            }

            // 4. desert_vibes
            val desertAch = achievements.find { it.id == "desert_vibes" }
            if (desertAch != null && !desertAch.isCompleted && temp > 26.0) {
                val correctEquip = profile.equippedHat == "hat_sombrero" && profile.equippedTorso == "cloth_hawaii"
                if (correctEquip) {
                    gameDao.saveAchievement(desertAch.copy(progress = 1, isCompleted = true))
                }
            }

            // 5. Leader of style
            val leaderAch = achievements.find { it.id == "leader_of_style" }
            if (leaderAch != null && !leaderAch.isCompleted) {
                val friends = gameDao.getFriends()
                val topScore = friends.maxOfOrNull { it.styleScore } ?: 0
                if (profile.styleScore > topScore) {
                    gameDao.saveAchievement(leaderAch.copy(progress = 1, isCompleted = true))
                }
            }
        }
    }

    // Daily checks award claim mechanics
    fun collectDailyCheckReward() {
        viewModelScope.launch {
            val profile = gameDao.getProfile() ?: UserProfile()
            val currentTime = System.currentTimeMillis()
            val timePassed = currentTime - profile.lastDailyCollectTime
            if (timePassed < 24 * 60 * 60 * 1000L) {
                // Prevent repeated claims within 24 hours
                return@launch
            }
            val rewardAmount = (60..120).random()
            
            // Give free coins and update state
            gameDao.saveProfile(profile.copy(
                coins = profile.coins + rewardAmount,
                lastDailyCollectTime = currentTime
            ))
            _weatherState.update { it.copy(dailyRewardClaimed = true) }
            
            // Revert reward claim display state after 3 seconds for visual feedback
            delay(3000)
            _weatherState.update { it.copy(dailyRewardClaimed = false) }
        }
    }
}

// Custom viewmodel provider factory to bypass room arguments
class WeahtyViewModelFactory(
    private val application: Application,
    private val gameDao: GameDao
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeahtyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeahtyViewModel(application, gameDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
