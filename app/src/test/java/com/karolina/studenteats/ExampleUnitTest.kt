package com.karolina.studenteats

import com.karolina.studenteats.ui.model.Dish
import com.karolina.studenteats.ui.model.DishCategory
import com.karolina.studenteats.ui.navigation.AppRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Podstawowe testy jednostkowe sprawdzające formatowanie cen dań (w tym przypadku brzegowego 0 zł)
 * oraz odczytywanie identyfikatora dania z tras nawigacji.
 */
class ExampleUnitTest {

    @Test
    fun formattedPrice_handlesZeroWholeAndDecimalPrices() {
        val freeWater = createSampleDish(price = 0.0)
        val wholePriceSoup = createSampleDish(price = 8.0)
        val decimalPriceMain = createSampleDish(price = 14.5)

        assertEquals("0 zł", freeWater.formattedPrice)
        assertEquals("8 zł", wholePriceSoup.formattedPrice)
        assertEquals("14,50 zł", decimalPriceMain.formattedPrice)
    }

    @Test
    fun appRoutes_parsesDishDetailsAndRatingFormIds() {
        val detailsRoute = AppRoutes.dishDetails(4)
        val ratingRoute = AppRoutes.ratingForm(4)

        assertEquals("dish/4", detailsRoute)
        assertEquals(4, AppRoutes.parseDishDetailsId(detailsRoute))
        assertNull(AppRoutes.parseRatingFormId(detailsRoute))

        assertEquals("dish/4/rate", ratingRoute)
        assertEquals(4, AppRoutes.parseRatingFormId(ratingRoute))
        assertNull(AppRoutes.parseDishDetailsId(ratingRoute))
    }

    private fun createSampleDish(price: Double): Dish {
        return Dish(
            id = 1,
            name = "Testowe danie",
            category = DishCategory.MAIN_COURSES,
            price = price,
            kcal = 400,
            isWege = true,
            averageRating = 4.5,
            reviewCount = 10,
            allergens = emptyList(),
            ingredients = listOf("składnik"),
            photo = null,
        )
    }
}
