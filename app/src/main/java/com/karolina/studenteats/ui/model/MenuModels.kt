package com.karolina.studenteats.ui.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Kategorie posiłków dostępnych w stołówce studenckiej.
 *
 * @property title Nagłówek sekcji wyświetlany wielkimi literami na ekranie Start.
 * @property jsonValue Dokładna nazwa kategorii zapisana w pliku assets/menu.json.
 */
enum class DishCategory(
    val title: String,
    val jsonValue: String,
) {
    SOUPS(title = "ZUPY", jsonValue = "Zupy"),
    MAIN_COURSES(title = "DANIA GŁÓWNE", jsonValue = "Dania główne"),
    DESSERTS(title = "DESERY", jsonValue = "Desery"),
    DRINKS(title = "NAPOJE", jsonValue = "Napoje");

    companion object {
        /**
         * Zamienia tekst kategorii z pliku JSON (np. "Zupy") na odpowiednią wartość wyliczeniową.
         * Jeśli w pliku pojawiłaby się nieznana nazwa, domyślnie przypisujemy danie główne.
         */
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

/**
 * Model pojedynczego dania wczytywanego z pliku assets/menu.json.
 */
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
    /**
     * Formatuje cenę do czytelnej postaci w złotówkach:
     * - dla ceny 0.0 zwraca "0 zł",
     * - dla pełnych kwot (np. 8.0) zwraca "8 zł" bez zbędnych zer po przecinku,
     * - dla kwot z groszami (np. 9.5) zwraca "9,50 zł" z polskim przecinkiem.
     */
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

    /**
     * Formatuje średnią ocenę oraz liczbę opinii do postaci np. "4.6/5 (34)".
     */
    val formattedRating: String
        get() {
            val roundedAverage = String.format(Locale.US, "%.1f", averageRating)
            return "$roundedAverage/5 ($reviewCount)"
        }
}

/**
 * Model pojedynczej opinii studenta wyświetlanej na ekranie „Moje oceny”
 * oraz w sekcji komentarzy na ekranie „Szczegóły dania”.
 */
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

/**
 * Słownik najczęstszych alergenów pokarmowych używany w profilu studenta
 * oraz jako podpowiedzi podczas zgłaszania brakującego alergenu w formularzu oceny.
 */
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
