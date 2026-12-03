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
import com.karolina.studenteats.ui.model.DishCategory
import com.karolina.studenteats.ui.model.MenuRepository
import com.karolina.studenteats.ui.model.UserReviewItem
import com.karolina.studenteats.ui.screens.DishDetailsScreen
import com.karolina.studenteats.ui.screens.DishListScreen
import com.karolina.studenteats.ui.screens.MyReviewsScreen
import com.karolina.studenteats.ui.screens.ProfileScreen
import com.karolina.studenteats.ui.screens.RatingFormScreen
import com.karolina.studenteats.ui.screens.StartScreen
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Główne ekrany nawigacji aplikacji widoczne na dolnym pasku (NavigationBar).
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
        contentDescription = "Start – cel użytkownika i punkty startowe",
        iconResId = AppIcons.Restaurant,
    ),
    LISTA(
        route = "lista",
        label = "Lista dań",
        contentDescription = "Lista – pełny jadłospis z pliku",
        iconResId = AppIcons.FilterList,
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
 * Obiekt do budowania i parsowania tras podrzędnych (własne adresy ekranów z identyfikatorem po ID):
 * - Szczegóły: "dish/{id}" (np. "dish/4")
 * - Formularz: "dish/{id}/rate" (np. "dish/4/rate")
 */
object AppRoutes {

    fun dishDetails(id: Int): String {
        return "dish/$id"
    }

    fun ratingForm(id: Int): String {
        return "dish/$id/rate"
    }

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

    fun parseRatingFormId(route: String): Int? {
        if (!route.startsWith("dish/") || !route.endsWith("/rate")) {
            return null
        }
        val idText = route.removePrefix("dish/").removeSuffix("/rate")
        return idText.toIntOrNull()
    }
}

/**
 * Główny komponent aplikacji z pełnym ramowym interfejsem (nagłówek, nawigacja, stopka w jednym miejscu).
 */
@Composable
fun StudentEatsApp() {
    val context = LocalContext.current

    var currentRoute by rememberSaveable { mutableStateOf(MainTab.START.route) }
    var detailsOriginRoute by rememberSaveable { mutableStateOf(MainTab.START.route) }
    var initialListCategoryFilter by remember { mutableStateOf<DishCategory?>(null) }

    var dishes by remember { mutableStateOf(MenuRepository.loadDishes(context)) }
    var dataVersion by remember { mutableIntStateOf(0) }
    var reviews by remember { mutableStateOf(MenuRepository.initialUserReviews) }

    var wegeFilterActive by rememberSaveable { mutableStateOf(false) }
    var maxPrice15Active by rememberSaveable { mutableStateOf(false) }
    var excludeUserAllergens by rememberSaveable { mutableStateOf(false) }
    var userAllergensList by rememberSaveable { mutableStateOf(listOf("jaja")) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val userAllergens = userAllergensList.toSet()

    val activeMainTab = MainTab.fromRoute(currentRoute)
    val dishDetailsId = AppRoutes.parseDishDetailsId(currentRoute)
    val ratingFormDishId = AppRoutes.parseRatingFormId(currentRoute)
    val isOnSubScreen = (activeMainTab == null)

    // Funkcja powrotu na ekran startowy z każdego miejsca aplikacji
    val navigateToStart: () -> Unit = {
        currentRoute = MainTab.START.route
    }

    // Funkcja powrotu krok po kroku
    val handleNavigateBack: () -> Unit = {
        if (ratingFormDishId != null) {
            currentRoute = AppRoutes.dishDetails(ratingFormDishId)
        } else if (dishDetailsId != null) {
            currentRoute = detailsOriginRoute
        } else {
            navigateToStart()
        }
    }

    BackHandler(enabled = isOnSubScreen) {
        handleNavigateBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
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
            StudentEatsBottomBar(
                selectedTab = activeMainTab ?: MainTab.START,
                onTabSelected = { clickedTab ->
                    currentRoute = clickedTab.route
                },
            )
        },
    ) { innerPadding ->

        when {
            activeMainTab == MainTab.START -> {
                // Ekran 1: Start (Cel użytkownika, 2-4 punkty startowe, wyróżnione polecenie główne)
                StartScreen(
                    dishes = dishes,
                    onNavigateToList = { categoryFilter ->
                        initialListCategoryFilter = categoryFilter
                        detailsOriginRoute = MainTab.LISTA.route
                        currentRoute = MainTab.LISTA.route
                    },
                    onDishClick = { selectedDish ->
                        detailsOriginRoute = MainTab.START.route
                        currentRoute = AppRoutes.dishDetails(selectedDish.id)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }

            activeMainTab == MainTab.LISTA -> {
                // Ekran 2: Lista (Wszystkie rekordy z pliku menu.json)
                DishListScreen(
                    dishes = dishes,
                    wegeFilterActive = wegeFilterActive,
                    onWegeFilterChange = { isChecked -> wegeFilterActive = isChecked },
                    maxPrice15Active = maxPrice15Active,
                    onMaxPrice15Change = { isChecked -> maxPrice15Active = isChecked },
                    excludeUserAllergens = excludeUserAllergens,
                    onExcludeUserAllergensChange = { isChecked -> excludeUserAllergens = isChecked },
                    userAllergens = userAllergens,
                    onDishClick = { selectedDish ->
                        detailsOriginRoute = MainTab.LISTA.route
                        currentRoute = AppRoutes.dishDetails(selectedDish.id)
                    },
                    initialCategoryFilter = initialListCategoryFilter,
                    modifier = Modifier.padding(innerPadding),
                )
            }

            activeMainTab == MainTab.MY_REVIEWS -> {
                // Ekran: Moje oceny
                MyReviewsScreen(
                    reviews = reviews,
                    onReviewClick = { clickedReview ->
                        detailsOriginRoute = MainTab.MY_REVIEWS.route
                        currentRoute = AppRoutes.dishDetails(clickedReview.dishId)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }

            activeMainTab == MainTab.PROFILE -> {
                // Ekran: Profil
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
                    modifier = Modifier.padding(innerPadding),
                )
            }

            dishDetailsId != null -> {
                // Ekran 3: Szczegóły dania (po id)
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
            }

            ratingFormDishId != null -> {
                // Ekran 4: Formularz oceny
                RatingFormScreen(
                    dishId = ratingFormDishId,
                    onSubmitRating = { stars, comment, missingAllergen ->
                        val ratedDish = MenuRepository.getDishById(context, ratingFormDishId)

                        if (ratedDish != null) {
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

                            val newReviewCount = ratedDish.reviewCount + 1
                            val totalPoints = (ratedDish.averageRating * ratedDish.reviewCount) + stars
                            val newAverageRating = totalPoints / newReviewCount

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

                            val updatedDish = ratedDish.copy(
                                averageRating = newAverageRating,
                                reviewCount = newReviewCount,
                                allergens = updatedAllergens,
                            )
                            dishes = MenuRepository.updateDishInMemory(updatedDish)
                            dataVersion += 1

                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Wysłano ocenę ($stars/5) dla: ${ratedDish.name}",
                                )
                            }
                        }

                        currentRoute = MainTab.START.route
                    },
                    onCancelClick = {
                        currentRoute = AppRoutes.dishDetails(ratingFormDishId)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

/**
 * Górny pasek nawigacji z nagłówkiem dla ekranów podrzędnych.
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
                    color = TextPrimary,
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.ArrowBack),
                        contentDescription = "Wstecz",
                        tint = TextPrimary,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = BackgroundWhite,
                titleContentColor = TextPrimary,
                navigationIconContentColor = TextPrimary,
            ),
        )
        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)
    }
}

/**
 * Dolna stopka / nawigacja zdefiniowana w jednym miejscu.
 */
@Composable
fun StudentEatsBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)
        NavigationBar(
            containerColor = BackgroundWhite,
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
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = TextPrimary,
                        indicatorColor = SurfaceHighlightGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                    ),
                )
            }
        }
    }
}
