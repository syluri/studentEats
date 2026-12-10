package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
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
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.StarAmber
import com.karolina.studenteats.ui.theme.StudentEatsTheme
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary

@Composable
fun StartScreen(
    dishes: List<Dish>,
    wegeFilterActive: Boolean,
    onWegeFilterChange: (Boolean) -> Unit,
    maxPrice15Active: Boolean,
    onMaxPrice15Change: (Boolean) -> Unit,
    excludeUserAllergens: Boolean,
    onExcludeUserAllergensChange: (Boolean) -> Unit,
    userAllergens: Set<String>,
    onDishClick: (Dish) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filtersExpanded by rememberSaveable { mutableStateOf(false) }

    val activeFiltersCount = countActiveFilters(
        wegeFilterActive = wegeFilterActive,
        maxPrice15Active = maxPrice15Active,
        excludeUserAllergens = excludeUserAllergens,
        userAllergens = userAllergens,
    )

    val filteredDishes = filterDishes(
        dishes = dishes,
        searchQuery = searchQuery,
        wegeFilterActive = wegeFilterActive,
        maxPrice15Active = maxPrice15Active,
        excludeUserAllergens = excludeUserAllergens,
        userAllergens = userAllergens,
    )

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        StartHeader(
            searchQuery = searchQuery,
            onSearchQueryChange = { newText -> searchQuery = newText },
            filtersExpanded = filtersExpanded,
            activeFiltersCount = activeFiltersCount,
            onFiltersClick = { filtersExpanded = !filtersExpanded },
            wegeFilterActive = wegeFilterActive,
            onWegeFilterChange = onWegeFilterChange,
            maxPrice15Active = maxPrice15Active,
            onMaxPrice15Change = onMaxPrice15Change,
            excludeUserAllergens = excludeUserAllergens,
            onExcludeUserAllergensChange = onExcludeUserAllergensChange,
            hasUserAllergens = userAllergens.isNotEmpty(),
        )

        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)

        if (filteredDishes.isEmpty()) {
            EmptyMenuState(
                onResetFilters = {
                    searchQuery = ""
                    onWegeFilterChange(false)
                    onMaxPrice15Change(false)
                    onExcludeUserAllergensChange(false)
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (category in DishCategory.entries) {
                    val categoryDishes = getDishesForCategory(filteredDishes, category)

                    if (categoryDishes.isNotEmpty()) {
                        item(key = "header_${category.name}") {
                            CategorySectionHeader(title = category.title)
                        }

                        items(
                            items = categoryDishes,
                            key = { dish -> dish.id },
                        ) { dish ->
                            DishMenuCard(
                                dish = dish,
                                onClick = { onDishClick(dish) },
                            )
                        }
                    }
                }
            }
        }
    }
}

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
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.Restaurant),
                        contentDescription = "Logo Stołówka Studencka",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(7.dp),
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "Stołówka Studencka",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Dzisiejsze menu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                            text = "Wyszukaj",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = AppIcons.Search),
                            contentDescription = "Wyszukaj danie",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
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
                        color = if (highlightFiltersButton) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (highlightFiltersButton) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (highlightFiltersButton) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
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
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onResetFilters,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        ) {
            Text(
                text = "Wyczyść wyszukiwanie i filtry",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun CategorySectionHeader(title: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = dish.formattedPrice,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun WegeBadge(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Text(
            text = "WEGE",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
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
    if (wegeFilterActive) {
        count += 1
    }
    if (maxPrice15Active) {
        count += 1
    }
    if (excludeUserAllergens && userAllergens.isNotEmpty()) {
        count += 1
    }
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
                wegeFilterActive = false,
                onWegeFilterChange = {},
                maxPrice15Active = false,
                onMaxPrice15Change = {},
                excludeUserAllergens = false,
                onExcludeUserAllergensChange = {},
                userAllergens = emptySet(),
                onDishClick = {},
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
