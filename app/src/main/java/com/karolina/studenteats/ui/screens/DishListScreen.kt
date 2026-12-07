package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.model.Dish
import com.karolina.studenteats.ui.model.DishCategory
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary

@Composable
fun DishListScreen(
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
    initialCategoryFilter: DishCategory? = null,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filtersExpanded by rememberSaveable { mutableStateOf(initialCategoryFilter != null) }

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

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "Lista dań stołówkowych",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Wszystkie pozycje z dzisiejszego jadłospisu (${filteredDishes.size} z ${dishes.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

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

        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)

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
