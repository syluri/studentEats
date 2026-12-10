package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.icons.AppIcons
import com.karolina.studenteats.ui.model.MenuRepository
import com.karolina.studenteats.ui.model.UserReviewItem
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.StarAmber

/**
 * Ekran podrzędny E2 – „Szczegóły dania”.
 * Pobiera danie z MenuRepository wyłącznie na podstawie przekazanego parametru dishId (z trasy "dish/{id}"),
 * dzięki czemu po obróceniu ekranu nadal wyświetla dokładnie to samo danie.
 */
@Composable
fun DishDetailsScreen(
    dishId: Int,
    userReviews: List<UserReviewItem>,
    userAllergens: Set<String>,
    onRateDishClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dataVersion: Int = 0,
) {
    val context = LocalContext.current

    // Pobieramy obiekt dania na podstawie samego identyfikatora id
    val dish = remember(dishId, dataVersion) {
        MenuRepository.getDishById(context, dishId)
    }

    // Zabezpieczenie na wypadek nieprawidłowego identyfikatora
    if (dish == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(
                text = "Nie znaleziono wybranego dania.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    // Sprawdzamy, czy danie zawiera którykolwiek z alergenów zaznaczonych w profilu studenta
    val conflictingAllergens = mutableListOf<String>()
    for (allergen in dish.allergens) {
        if (userAllergens.contains(allergen)) {
            conflictingAllergens.add(allergen)
        }
    }

    // Dynamicznie wyszukujemy identyfikator zasobu zdjęcia z folderu res/drawable po nazwie z pliku JSON
    val imageResId = remember(dish.photo) {
        if (dish.photo.isNullOrBlank()) 0 else {
            context.resources.getIdentifier(
                dish.photo,
                "drawable",
                context.packageName,
            )
        }
    }

    // Pobieramy komentarze (opinie użytkownika + przykładowe komentarze innych studentów)
    val dishComments = remember(dish, userReviews) {
        MenuRepository.getSampleCommentsForDish(dish, userReviews)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Sekcja zdjęcia (wyświetla wklejone zdjęcie z drawable lub kartę zastępczą dla braku zdjęcia)
        if (imageResId != 0) {
            Card(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = "Zdjęcie ${dish.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            MissingDishPhotoCard()
        }


        // 2. Dodatkowy alert ostrzegawczy, jeśli danie zawiera alergen z profilu użytkownika
        if (conflictingAllergens.isNotEmpty()) {
            ProfileAllergenWarningCard(conflictingAllergens = conflictingAllergens)
        }

        // 3. Pełna nazwa dania (zawijana do wielu linii) oraz cena po prawej stronie
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = dish.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = dish.formattedPrice,
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryGreen,
                softWrap = false,
                maxLines = 1,
            )
        }

        // 4. Podsumowanie: średnia ocena, kaloryczność (kcal) i plakietka WEGE
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = AppIcons.StarFilled),
                    contentDescription = "Średnia ocena użytkowników",
                    tint = StarAmber,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dish.formattedRating,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = "• ${dish.kcal} kcal",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (dish.isWege) {
                WegeBadge()
            }
        }

        // 5. Karta ze składnikami dania
        IngredientsCard(ingredients = dish.ingredients)

        // 6. Wyróżniona karta z wykazem alergenów
        AllergensCard(allergens = dish.allergens)

        // 7. Sekcja z komentarzami studentów
        StudentCommentsCard(comments = dishComments)

        Spacer(modifier = Modifier.height(4.dp))

        // 8. Główny, wyróżniony przycisk „Oceń danie” przechodzący do formularza E3
        Button(
            onClick = { onRateDishClick(dish.id) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp),
        ) {
            Text(
                text = "Oceń danie",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/**
 * Estetyczny baner wizualny dla dań posiadających przypisany klucz zdjęcia w menu.json.
 * Wyświetla ikonę odpowiadającą kategorii posiłku oraz nazwę kategorii i dania.
 * I guess do wywalenia - na razie zostawiam zakomentowane
 */
//@Composable
//private fun DishVisualBanner(dish: Dish) {
//    Surface(
//        color = MaterialTheme.colorScheme.primaryContainer,
//        shape = RoundedCornerShape(14.dp),
//        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
//        modifier = Modifier
//            .fillMaxWidth()
//            .defaultMinSize(minHeight = 164.dp),
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center,
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 20.dp, vertical = 18.dp),
//        ) {
//            Surface(
//                shape = CircleShape,
//                color = MaterialTheme.colorScheme.surface,
//                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
//                modifier = Modifier.size(56.dp),
//            ) {
//                Box(contentAlignment = Alignment.Center) {
//                    Icon(
//                        painter = painterResource(id = getCategoryIconRes(dish.category)),
//                        contentDescription = "Ikona kategorii ${dish.category.jsonValue}",
//                        tint = PrimaryGreen,
//                        modifier = Modifier.size(30.dp),
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            Text(
//                text = dish.category.title,
//                style = MaterialTheme.typography.labelMedium,
//                color = PrimaryGreen,
//            )
//
//            Spacer(modifier = Modifier.height(4.dp))
//
//            Text(
//                text = dish.name,
//                style = MaterialTheme.typography.titleMedium,
//                color = MaterialTheme.colorScheme.onSurface,
//                textAlign = TextAlign.Center,
//                maxLines = 3,
//                overflow = TextOverflow.Ellipsis,
//            )
//        }
//    }
//}


/** mock karta */
@Composable
private fun MissingDishPhotoCard() {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "Brak zdjęcia",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Czerwona ramka ostrzegawcza informująca, że danie zawiera alergen wybrany przez studenta w zakładce „Profil”.
 */
@Composable
private fun ProfileAllergenWarningCard(conflictingAllergens: List<String>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Icon(
                painter = painterResource(id = AppIcons.Warning),
                contentDescription = "Ostrzeżenie o alergenach z profilu",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "UWAGA: zawiera ${conflictingAllergens.joinToString(", ")} (z Twoich preferencji)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * Karta prezentująca listę składników wybranego posiłku.
 */
@Composable
private fun IngredientsCard(ingredients: List<String>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Składniki",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = ingredients.joinToString(separator = ", "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Wyróżniona sekcja alergenów – czerwone obramowanie i ikona ostrzeżenia zwracają uwagę alergików.
 */
@Composable
private fun AllergensCard(allergens: List<String>) {
    val hasAllergens = allergens.isNotEmpty()
    val errorColor = MaterialTheme.colorScheme.error

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasAllergens) errorColor else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasAllergens) {
                    Icon(
                        painter = painterResource(id = AppIcons.Warning),
                        contentDescription = "Wykaz alergenów",
                        tint = errorColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = "Alergeny",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasAllergens) errorColor else MaterialTheme.colorScheme.onSurface,
                )
            }

            val allergensDescription = if (hasAllergens) {
                allergens.joinToString(separator = ", ")
            } else {
                "Brak alergenów z listy głównych alergenów pokarmowych."
            }

            Text(
                text = allergensDescription,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (hasAllergens) FontWeight.SemiBold else FontWeight.Normal,
                color = if (hasAllergens) errorColor else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Karta wyświetlająca listę komentarzy wystawionych temu daniu przez studentów.
 */
@Composable
private fun StudentCommentsCard(comments: List<UserReviewItem>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Komentarze studentów",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            for (index in comments.indices) {
                val review = comments[index]

                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = AppIcons.StarFilled),
                            contentDescription = "Ocena studenta",
                            tint = StarAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${review.userStars}/5 • ${review.dateLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    if (review.commentPreview.isNotBlank()) {
                        Text(
                            text = review.commentPreview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dobiera odpowiednią ikonę z zasobów drawable dla danej kategorii posiłku.
 * tez do wywalenia - moze kiedys sie to przyda przy dodawaniu wiekszej ilosci dan
 */
//@DrawableRes
//private fun getCategoryIconRes(category: DishCategory): Int {
//    return when (category) {
//        DishCategory.SOUPS -> AppIcons.SoupBowl
//        DishCategory.MAIN_COURSES -> AppIcons.Restaurant
//        DishCategory.DESSERTS -> AppIcons.Dessert
//        DishCategory.DRINKS -> AppIcons.DrinkCup
//    }
//}
