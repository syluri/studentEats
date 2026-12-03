package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.icons.AppIcons
import com.karolina.studenteats.ui.model.Dish
import com.karolina.studenteats.ui.model.DishCategory
import com.karolina.studenteats.ui.model.MenuRepository
import com.karolina.studenteats.ui.navigation.MainTab
import com.karolina.studenteats.ui.navigation.StudentEatsBottomBar
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.OnPrimaryWhite
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.StarAmber
import com.karolina.studenteats.ui.theme.StudentEatsTheme
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary

/**
 * Ekran startowy E1 – „Start”.
 * Zgodnie z wytycznymi:
 * 1. Zaczyna się od CELU użytkownika (znalezienie i zamówienie dzisiejszego posiłku), a nie od powitania.
 * 2. Posiada 4 wyraźne punkty startowe (Dania główne, Zupy, Dania WEGE, Desery i napoje).
 * 3. Zawiera wyróżnione polecenie główne („Przeglądaj pełne menu (14 dań)”) prowadzące do pełnej listy.
 */
@Composable
fun StartScreen(
    dishes: List<Dish>,
    onNavigateToList: (DishCategory?) -> Unit,
    onDishClick: (Dish) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Górny baner z celem użytkownika
        Surface(
            color = SurfaceHighlightGreen,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryGreen,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = AppIcons.Restaurant),
                            contentDescription = "Stołówka Studencka",
                            tint = OnPrimaryWhite,
                            modifier = Modifier.padding(7.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Stołówka Studencka",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                }

                Text(
                    text = "Znajdź i oceń dzisiejszy obiad na uczelni",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = "Wybierz z listy 14 świeżych posiłków z opcjami WEGE i ceną od 0 zł.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        // Wyróżnione polecenie główne
        Button(
            onClick = { onNavigateToList(null) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryWhite,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp),
        ) {
            Icon(
                painter = painterResource(id = AppIcons.Search),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Przeglądaj pełną listę dań (${dishes.size})",
                style = MaterialTheme.typography.labelLarge,
            )
        }

        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)

        // 4 wyraźne punkty startowe
        Text(
            text = "Punkty startowe – Wybierz kategorię:",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                StartingPointCard(
                    title = "Dania główne",
                    description = "Syte posiłki obiadowe od 14 zł",
                    iconRes = AppIcons.Restaurant,
                    onClick = { onNavigateToList(DishCategory.MAIN_COURSES) },
                    modifier = Modifier.weight(1f),
                )
                StartingPointCard(
                    title = "Zupy",
                    description = "Gorące zupy i kremy od 8 zł",
                    iconRes = AppIcons.SoupBowl,
                    onClick = { onNavigateToList(DishCategory.SOUPS) },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                StartingPointCard(
                    title = "Dania WEGE",
                    description = "Bezmiesne obiady i zupy",
                    iconRes = AppIcons.Restaurant,
                    onClick = { onNavigateToList(null) },
                    modifier = Modifier.weight(1f),
                )
                StartingPointCard(
                    title = "Desery & Napoje",
                    description = "Słodkości i woda 0 zł",
                    iconRes = AppIcons.Dessert,
                    onClick = { onNavigateToList(DishCategory.DESSERTS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)

        // Sekcja rekomendacji dań
        Text(
            text = "Dzisiejsze polecane dania:",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (dish in dishes.take(4)) {
                DishMenuCard(
                    dish = dish,
                    onClick = { onDishClick(dish) },
                )
            }
        }
    }
}

/**
 * Karta pojedynczego punktu startowego na ekranie Start.
 */
@Composable
private fun StartingPointCard(
    title: String,
    description: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = modifier.defaultMinSize(minHeight = 100.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SurfaceHighlightGreen,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.padding(6.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}

/**
 * Nagłówek sekcji z polem wyszukiwania i filtrami.
 */
@Composable
fun StartHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    filtersExpanded: Boolean,
    activeFiltersCount: Int,
    onFiltersClick: () -> Unit,
    wegeFilterActive: Boolean,
    onWegeFilterChange: (Boolean) -> Unit,
    maxPrice15Active: Boolean,
    onMaxPrice15Change: (Boolean) -> Unit,
    excludeUserAllergens: Boolean,
    onExcludeUserAllergensChange: (Boolean) -> Unit,
    hasUserAllergens: Boolean,
) {
    val highlightFiltersButton = filtersExpanded || activeFiltersCount > 0

    Surface(
        color = BackgroundWhite,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Wyszukaj danie lub składnik...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = AppIcons.Search),
                            contentDescription = "Wyszukaj danie",
                            tint = TextSecondary,
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = AppIcons.Close),
                                    contentDescription = "Wyczyść wyszukiwanie",
                                    tint = TextSecondary,
                                )
                            }
                        }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedContainerColor = BackgroundWhite,
                        unfocusedContainerColor = BackgroundWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 56.dp),
                )

                val filterButtonLabel = if (activeFiltersCount > 0) {
                    "Filtry ($activeFiltersCount)"
                } else {
                    "Filtry"
                }

                OutlinedButton(
                    onClick = onFiltersClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (highlightFiltersButton) PrimaryGreen else OutlineSubtle,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (highlightFiltersButton) SurfaceHighlightGreen else BackgroundWhite,
                        contentColor = if (highlightFiltersButton) PrimaryGreen else TextPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 56.dp),
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.FilterList),
                        contentDescription = "Filtry menu",
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = filterButtonLabel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            if (filtersExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    MenuFilterChip(
                        label = "Tylko WEGE",
                        selected = wegeFilterActive,
                        onClick = { onWegeFilterChange(!wegeFilterActive) },
                    )
                    MenuFilterChip(
                        label = "Do 15 zł",
                        selected = maxPrice15Active,
                        onClick = { onMaxPrice15Change(!maxPrice15Active) },
                    )
                    if (hasUserAllergens) {
                        MenuFilterChip(
                            label = "Bez moich alergenów",
                            selected = excludeUserAllergens,
                            onClick = { onExcludeUserAllergensChange(!excludeUserAllergens) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = BackgroundWhite,
            labelColor = TextPrimary,
            selectedContainerColor = SurfaceHighlightGreen,
            selectedLabelColor = PrimaryGreen,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = OutlineSubtle,
            selectedBorderColor = PrimaryGreen,
        ),
        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
    )
}

@Composable
fun EmptyMenuState(
    onResetFilters: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = "Brak dań spełniających wybrane kryteria.",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onResetFilters,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = "Wyczyść wyszukiwanie i filtry",
                style = MaterialTheme.typography.labelLarge,
                color = PrimaryGreen,
            )
        }
    }
}

@Composable
fun CategorySectionHeader(title: String) {
    Surface(
        color = SurfaceHighlightGreen,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = PrimaryGreen,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun DishMenuCard(
    dish: Dish,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = dish.formattedPrice,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        softWrap = false,
                        maxLines = 1,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = AppIcons.StarFilled),
                            contentDescription = "Średnia ocena",
                            tint = StarAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = dish.formattedRating,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }

                    if (dish.isWege) {
                        WegeBadge()
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                painter = painterResource(id = AppIcons.ChevronRight),
                contentDescription = "Zobacz szczegóły dania ${dish.name}",
                tint = TextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun WegeBadge(modifier: Modifier = Modifier) {
    Surface(
        color = SurfaceHighlightGreen,
        border = BorderStroke(1.dp, PrimaryGreen),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Text(
            text = "WEGE",
            style = MaterialTheme.typography.labelMedium,
            color = PrimaryGreen,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

fun countActiveFilters(
    wegeFilterActive: Boolean,
    maxPrice15Active: Boolean,
    excludeUserAllergens: Boolean,
    userAllergens: Set<String>,
): Int {
    var count = 0
    if (wegeFilterActive) count += 1
    if (maxPrice15Active) count += 1
    if (excludeUserAllergens && userAllergens.isNotEmpty()) count += 1
    return count
}

fun filterDishes(
    dishes: List<Dish>,
    searchQuery: String,
    wegeFilterActive: Boolean,
    maxPrice15Active: Boolean,
    excludeUserAllergens: Boolean,
    userAllergens: Set<String>,
): List<Dish> {
    val trimmedQuery = searchQuery.trim()
    val result = mutableListOf<Dish>()

    for (dish in dishes) {
        val matchesSearch = if (trimmedQuery.isEmpty()) {
            true
        } else {
            val nameMatches = dish.name.contains(trimmedQuery, ignoreCase = true)
            var ingredientMatches = false
            for (ingredient in dish.ingredients) {
                if (ingredient.contains(trimmedQuery, ignoreCase = true)) {
                    ingredientMatches = true
                    break
                }
            }
            nameMatches || ingredientMatches
        }

        val matchesWege = !wegeFilterActive || dish.isWege
        val matchesPrice = !maxPrice15Active || (dish.price <= 15.0)

        var containsUserAllergen = false
        if (excludeUserAllergens) {
            for (allergen in dish.allergens) {
                if (userAllergens.contains(allergen)) {
                    containsUserAllergen = true
                    break
                }
            }
        }
        val matchesAllergens = !containsUserAllergen

        if (matchesSearch && matchesWege && matchesPrice && matchesAllergens) {
            result.add(dish)
        }
    }

    return result
}

fun getDishesForCategory(
    dishes: List<Dish>,
    category: DishCategory,
): List<Dish> {
    val categoryDishes = mutableListOf<Dish>()
    for (dish in dishes) {
        if (dish.category == category) {
            categoryDishes.add(dish)
        }
    }
    return categoryDishes
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun StartScreenPreview() {
    val context = LocalContext.current
    val previewDishes = remember { MenuRepository.loadDishes(context) }

    StudentEatsTheme {
        Scaffold(
            containerColor = BackgroundWhite,
            bottomBar = {
                StudentEatsBottomBar(
                    selectedTab = MainTab.START,
                    onTabSelected = {},
                )
            },
        ) { innerPadding ->
            StartScreen(
                dishes = previewDishes,
                onNavigateToList = {},
                onDishClick = {},
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
