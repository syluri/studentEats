package com.karolina.studenteats.ui.model

import java.util.Locale
import kotlin.math.roundToInt

enum class DishCategory(
    val title: String,
    val jsonValue: String,
) {
    SOUPS(title = "ZUPY", jsonValue = "Zupy"),
    MAIN_COURSES(title = "DANIA GŁÓWNE", jsonValue = "Dania główne"),
    DESSERTS(title = "DESERY", jsonValue = "Desery"),
    DRINKS(title = "NAPOJE", jsonValue = "Napoje");

    companion object {
        fun fromJsonValue(value: String): DishCategory {
            val cleanedValue = value.trim()
            for (category in entries) {
                if (category.jsonValue.equals(cleanedValue, ignoreCase = true)) {
                    return category
                }
            }
            return MAIN_COURSES
        }
    }
}

data class Dish(
    val id: Int,
    val name: String,
    val category: DishCategory,
    val price: Double,
    val kcal: Int,
    val isWege: Boolean,
    val averageRating: Double,
    val reviewCount: Int,
    val allergens: List<String>,
    val ingredients: List<String>,
    val photo: String?,
) {
    val formattedPrice: String
        get() {
            val priceInGrosze = (price * 100).roundToInt()

            return if (priceInGrosze <= 0) {
                "0 zł"
            } else if (priceInGrosze % 100 == 0) {
                val wholeZloty = priceInGrosze / 100
                "$wholeZloty zł"
            } else {
                val polishLocale = Locale.forLanguageTag("pl-PL")
                String.format(polishLocale, "%.2f zł", price)
            }
        }

    val formattedRating: String
        get() {
            val roundedAverage = String.format(Locale.US, "%.1f", averageRating)
            return "$roundedAverage/5 ($reviewCount)"
        }
}

data class UserReviewItem(
    val id: Int,
    val dishId: Int,
    val dishName: String,
    val userStars: Int,
    val dateLabel: String,
    val commentPreview: String,
    val authorName: String = "Ty",
    val reportedAllergen: String? = null,
)

object AllergenCatalog {
    val commonAllergens: List<String> = listOf(
        "gluten",
        "mleko",
        "jaja",
        "seler",
        "orzechy",
        "soja",
        "ryby",
        "gorczyca",
        "sezam",
    )
}
