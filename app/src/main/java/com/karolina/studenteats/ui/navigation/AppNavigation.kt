package com.karolina.studenteats.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.icons.AppIcons
import com.karolina.studenteats.ui.model.MenuRepository
import com.karolina.studenteats.ui.model.UserReviewItem
import com.karolina.studenteats.ui.screens.DishDetailsScreen
import com.karolina.studenteats.ui.screens.MyReviewsScreen
import com.karolina.studenteats.ui.screens.ProfileScreen
import com.karolina.studenteats.ui.screens.RatingFormScreen
import com.karolina.studenteats.ui.screens.StartScreen
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.StudentEatsTheme
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Trzy główne ekrany aplikacji widoczne na dolnym pasku nawigacji (NavigationBar).
 * Zgodnie z mapą ekranów z K1 ekrany główne NIE posiadają strzałki „Wstecz”.
 */
enum class MainTab(
    val route: String,
    val label: String,
    val contentDescription: String,
    @param:DrawableRes val iconResId: Int,
) {
    START(
        route = "start",
        label = "Start",
        contentDescription = "Start – dzisiejsze menu",
        iconResId = AppIcons.Restaurant,
    ),
    MY_REVIEWS(
        route = "my_reviews",
        label = "Moje oceny",
        contentDescription = "Moje oceny – historia ocen",
        iconResId = AppIcons.RateReview,
    ),
    PROFILE(
        route = "profile",
        label = "Profil",
        contentDescription = "Profil – preferencje użytkownika",
        iconResId = AppIcons.Person,
    );

    companion object {
        /**
         * Sprawdza, czy podana trasa odpowiada jednemu z 3 ekranów głównych.
         * Jeśli użytkownik jest na ekranie podrzędnym (np. "dish/4"), funkcja zwróci null.
         */
        fun fromRoute(route: String): MainTab? {
            for (tab in entries) {
                if (tab.route == route) {
                    return tab
                }
            }
            return null
        }
    }
}

/**
 * Pomocniczy obiekt do budowania i odczytywania tras ekranów podrzędnych:
 * - Szczegóły dania: "dish/{id}" (np. "dish/4")
 * - Formularz oceny: "dish/{id}/rate" (np. "dish/4/rate")
 *
 * Przekazywanie samego identyfikatora (id) w trasie sprawia, że po obrocie telefonu
 * aplikacja nadal wie, które danie ma wyświetlić.
 */
object AppRoutes {

    fun dishDetails(id: Int): String {
        return "dish/$id"
    }

    fun ratingForm(id: Int): String {
        return "dish/$id/rate"
    }

    /**
     * Wyciąga numer id z trasy szczegółów dania (np. "dish/4" -> 4).
     * Jeśli trasa nie prowadzi do szczegółów dania, zwraca null.
     */
    fun parseDishDetailsId(route: String): Int? {
        if (!route.startsWith("dish/")) {
            return null
        }
        if (route.endsWith("/rate")) {
            return null
        }
        val idText = route.removePrefix("dish/")
        return idText.toIntOrNull()
    }

    /**
     * Wyciąga numer id z trasy formularza oceny (np. "dish/4/rate" -> 4).
     * Jeśli trasa nie prowadzi do formularza oceny, zwraca null.
     */
    fun parseRatingFormId(route: String): Int? {
        if (!route.startsWith("dish/") || !route.endsWith("/rate")) {
            return null
        }
        val idText = route.removePrefix("dish/").removeSuffix("/rate")
        return idText.toIntOrNull()
    }
}

/**
 * Główny komponent aplikacji zarządzający 5-ekranową nawigacją oraz wspólnym stanem.
 */
@Composable
fun StudentEatsApp() {
    val context = LocalContext.current

    // Aktualna trasa nawigacji zapisana w rememberSaveable przetrwa obrót ekranu (zmianę konfiguracji).
    var currentRoute by rememberSaveable { mutableStateOf(MainTab.START.route) }

    // Zapamiętujemy, z którego ekranu głównego (Start czy Moje oceny) użytkownik wszedł w szczegóły dania,
    // aby przycisk „Wstecz” wrócił dokładnie w to samo miejsce (zgodnie z mapą nawigacji K1).
    var detailsOriginRoute by rememberSaveable { mutableStateOf(MainTab.START.route) }

    // Dane jadłospisu wczytywane z pliku assets/menu.json oraz historia ocen użytkownika
    var dishes by remember { mutableStateOf(MenuRepository.loadDishes(context)) }
    var dataVersion by remember { mutableIntStateOf(0) }
    var reviews by remember { mutableStateOf(MenuRepository.initialUserReviews) }

    // Stany filtrów i preferencji użytkownika (zachowywane przy obrocie ekranu)
    var wegeFilterActive by rememberSaveable { mutableStateOf(false) }
    var maxPrice15Active by rememberSaveable { mutableStateOf(false) }
    var excludeUserAllergens by rememberSaveable { mutableStateOf(false) }
    var userAllergensList by rememberSaveable { mutableStateOf(listOf("jaja")) }
    var darkTheme by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val userAllergens = userAllergensList.toSet()

    // Rozpoznajemy, na którym ekranie aktualnie znajduje się użytkownik
    val activeMainTab = MainTab.fromRoute(currentRoute)
    val dishDetailsId = AppRoutes.parseDishDetailsId(currentRoute)
    val ratingFormDishId = AppRoutes.parseRatingFormId(currentRoute)
    val isOnSubScreen = (activeMainTab == null)

    // Wspólna funkcja powrotu dla górnej strzałki „Wstecz” oraz systemowego przycisku Wstecz w telefonie
    val handleNavigateBack: () -> Unit = {
        if (ratingFormDishId != null) {
            // Z formularza oceny wracamy do szczegółów ocenianego dania
            currentRoute = AppRoutes.dishDetails(ratingFormDishId)
        } else if (dishDetailsId != null) {
            // Ze szczegółów dania wracamy na zakładkę, z której przyszliśmy (Start albo Moje oceny)
            currentRoute = detailsOriginRoute
        }
    }

    // Obsługa systemowego gestu / przycisku „Wstecz” na ekranach podrzędnych
    BackHandler(enabled = isOnSubScreen) {
        handleNavigateBack()
    }

    StudentEatsTheme(darkTheme = darkTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            topBar = {
                // Górny pasek TopAppBar ze strzałką „Wstecz” pojawia się TYLKO na ekranach podrzędnych (E2 i E3)
                if (dishDetailsId != null) {
                    SubScreenTopBar(
                        title = "Szczegóły dania",
                        onBackClick = handleNavigateBack,
                    )
                } else if (ratingFormDishId != null) {
                    SubScreenTopBar(
                        title = "Formularz oceny",
                        onBackClick = handleNavigateBack,
                    )
                }
            },
            bottomBar = {
                // Dolny pasek nawigacji pojawia się TYLKO na 3 ekranach głównych (Start, Moje oceny, Profil)
                if (activeMainTab != null) {
                    StudentEatsBottomBar(
                        selectedTab = activeMainTab,
                        onTabSelected = { clickedTab ->
                            currentRoute = clickedTab.route
                        },
                    )
                }
            },
        ) { innerPadding ->

            // Wyświetlenie odpowiedniego ekranu na podstawie aktualnej trasy
            if (activeMainTab == MainTab.START) {
                // E1: Ekran startowy z dzisiejszym menu i filtrami
                StartScreen(
                    dishes = dishes,
                    wegeFilterActive = wegeFilterActive,
                    onWegeFilterChange = { isChecked -> wegeFilterActive = isChecked },
                    maxPrice15Active = maxPrice15Active,
                    onMaxPrice15Change = { isChecked -> maxPrice15Active = isChecked },
                    excludeUserAllergens = excludeUserAllergens,
                    onExcludeUserAllergensChange = { isChecked -> excludeUserAllergens = isChecked },
                    userAllergens = userAllergens,
                    onDishClick = { selectedDish ->
                        detailsOriginRoute = MainTab.START.route
                        currentRoute = AppRoutes.dishDetails(selectedDish.id)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            } else if (activeMainTab == MainTab.MY_REVIEWS) {
                // E4: Historia ocen wystawionych przez użytkownika
                MyReviewsScreen(
                    reviews = reviews,
                    onReviewClick = { clickedReview ->
                        detailsOriginRoute = MainTab.MY_REVIEWS.route
                        currentRoute = AppRoutes.dishDetails(clickedReview.dishId)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            } else if (activeMainTab == MainTab.PROFILE) {
                // E5: Profil użytkownika – dieta WEGE, alergeny oraz motyw ciemny
                ProfileScreen(
                    wegePreferred = wegeFilterActive,
                    onWegePreferredChange = { isChecked -> wegeFilterActive = isChecked },
                    userAllergens = userAllergens,
                    onToggleAllergen = { clickedAllergen ->
                        if (userAllergens.contains(clickedAllergen)) {
                            userAllergensList = userAllergensList - clickedAllergen
                        } else {
                            userAllergensList = userAllergensList + clickedAllergen
                        }
                    },
                    darkTheme = darkTheme,
                    onDarkThemeChange = { isChecked -> darkTheme = isChecked },
                    modifier = Modifier.padding(innerPadding),
                )
            } else if (dishDetailsId != null) {
            // E2: Szczegóły wybranego dania (pobierane po id z trasy "dish/{id}")
            DishDetailsScreen(
                dishId = dishDetailsId,
                userReviews = reviews,
                userAllergens = userAllergens,
                dataVersion = dataVersion,
                onRateDishClick = { idToRate ->
                    currentRoute = AppRoutes.ratingForm(idToRate)
                },
                modifier = Modifier.padding(innerPadding),
            )
        } else if (ratingFormDishId != null) {
            // E3: Formularz wystawiania oceny dla wybranego dania ("dish/{id}/rate")
            RatingFormScreen(
                dishId = ratingFormDishId,
                onSubmitRating = { stars, comment, missingAllergen ->
                    val ratedDish = MenuRepository.getDishById(context, ratingFormDishId)

                    if (ratedDish != null) {
                        // 1. Wyznaczamy nowe ID dla opinii i dodajemy ją na początek listy „Moje oceny”
                        var maxExistingId = 100
                        for (item in reviews) {
                            if (item.id > maxExistingId) {
                                maxExistingId = item.id
                            }
                        }
                        val nextReviewId = maxExistingId + 1
                        val savedComment = if (comment.isBlank()) {
                            "Wystawiono ocenę bez komentarza."
                        } else {
                            comment
                        }

                        val newReview = UserReviewItem(
                            id = nextReviewId,
                            dishId = ratedDish.id,
                            dishName = ratedDish.name,
                            userStars = stars,
                            dateLabel = "Przed chwilą",
                            commentPreview = savedComment,
                            reportedAllergen = missingAllergen,
                        )
                        reviews = listOf(newReview) + reviews

                        // 2. Przeliczamy nową średnią ocenę oraz liczbę ocen dania
                        val newReviewCount = ratedDish.reviewCount + 1
                        val totalPoints = (ratedDish.averageRating * ratedDish.reviewCount) + stars
                        val newAverageRating = totalPoints / newReviewCount

                        // 3. Jeśli student zgłosił brakujący alergen, dopisujemy go do dania (jeśli jeszcze go tam nie ma)
                        val updatedAllergens = ratedDish.allergens.toMutableList()
                        if (!missingAllergen.isNullOrBlank()) {
                            var alreadyExists = false
                            for (existing in updatedAllergens) {
                                if (existing.equals(missingAllergen, ignoreCase = true)) {
                                    alreadyExists = true
                                    break
                                }
                            }
                            if (!alreadyExists) {
                                updatedAllergens.add(missingAllergen)
                            }
                        }

                        // 4. Zapisujemy zaktualizowane danie w pamięci repozytorium
                        val updatedDish = ratedDish.copy(
                            averageRating = newAverageRating,
                            reviewCount = newReviewCount,
                            allergens = updatedAllergens,
                        )
                        dishes = MenuRepository.updateDishInMemory(updatedDish)
                        dataVersion += 1

                        // 5. Wyświetlamy krótkie potwierdzenie na dole ekranu (Snackbar)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Wysłano ocenę ($stars/5) dla: ${ratedDish.name}",
                            )
                        }
                    }

                    // Zgodnie z mapą ekranów K1 po wysłaniu oceny wracamy na ekran główny START
                    currentRoute = MainTab.START.route
                },
                onCancelClick = {
                    // Zgodnie z mapą ekranów K1 przycisk „Anuluj” cofa do ekranu Szczegóły dania
                    currentRoute = AppRoutes.dishDetails(ratingFormDishId)
                },
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
}

/**
 * Górny pasek nawigacji (TopAppBar) używany na ekranach podrzędnych:
 * „Szczegóły dania” oraz „Formularz oceny”.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubScreenTopBar(
    title: String,
    onBackClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            navigationIcon = {
                // Pole dotykowe min. 48 x 48 dp dla wygodnego kliknięcia kciukiem
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.ArrowBack),
                        contentDescription = "Wstecz",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
    }
}

/**
 * Dolny pasek nawigacji (NavigationBar) wyświetlany na trzech głównych zakładkach aplikacji.
 */
@Composable
fun StudentEatsBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            for (tab in MainTab.entries) {
                val isSelected = (tab == selectedTab)

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            painter = painterResource(id = tab.iconResId),
                            contentDescription = tab.contentDescription,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}
