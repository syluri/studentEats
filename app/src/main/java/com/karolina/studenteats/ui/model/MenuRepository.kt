package com.karolina.studenteats.ui.model

import android.content.Context
import org.json.JSONArray

/**
 * Proste repozytorium danych jadłospisu.
 * Odpowiada za jednorazowe wczytanie listy dań z pliku assets/menu.json przy użyciu
 * wbudowanej klasy org.json.JSONArray oraz udostępnianie dań po identyfikatorze (id).
 */
object MenuRepository {

    private const val MENU_ASSET_FILE = "menu.json"

    // Pamięć podręczna wczytanych dań – dzięki niej nie czytamy pliku JSON z dysku przy każdym odświeżeniu ekranu
    private var cachedDishes: List<Dish>? = null

    /**
     * Wczytuje listę dań z pliku app/src/main/assets/menu.json.
     * Jeśli lista została już wcześniej wczytana do pamięci, zwraca gotową listę.
     */
    fun loadDishes(context: Context): List<Dish> {
        val existingDishes = cachedDishes
        if (existingDishes != null) {
            return existingDishes
        }

        // Otwieramy strumień do pliku menu.json w folderze assets i odczytujemy cały tekst w kodowaniu UTF-8
        val jsonText = context.assets
            .open(MENU_ASSET_FILE)
            .bufferedReader(Charsets.UTF_8)
            .use { reader -> reader.readText() }

        val parsedDishes = parseMenuJson(jsonText)
        cachedDishes = parsedDishes
        return parsedDishes
    }

    /**
     * Wyszukuje pojedyncze danie na podstawie jego unikalnego identyfikatora id
     * wśród dań wczytanych wcześniej do pamięci.
     */
    fun getDishById(id: Int): Dish? {
        val dishes = cachedDishes ?: return null
        for (dish in dishes) {
            if (dish.id == id) {
                return dish
            }
        }
        return null
    }

    /**
     * Wersja wyszukiwania po id z przekazaniem Context – przydatna np. po obrocie ekranu,
     * gdy chcemy mieć pewność, że plik menu.json został już wczytany.
     */
    fun getDishById(context: Context, id: Int): Dish? {
        if (cachedDishes == null) {
            loadDishes(context)
        }
        return getDishById(id)
    }

    /**
     * Aktualizuje dane wybranego dania w pamięci aplikacji (np. po dodaniu nowej oceny
     * lub zgłoszeniu brakującego alergenu w formularzu oceny).
     */
    fun updateDishInMemory(updatedDish: Dish): List<Dish> {
        val currentList = cachedDishes ?: emptyList()
        val newList = mutableListOf<Dish>()

        for (dish in currentList) {
            if (dish.id == updatedDish.id) {
                newList.add(updatedDish)
            } else {
                newList.add(dish)
            }
        }

        cachedDishes = newList
        return newList
    }

    /**
     * Zamienia tekst w formacie JSON na listę obiektów Dish przy użyciu wbudowanego JSONArray.
     */
    private fun parseMenuJson(jsonString: String): List<Dish> {
        val jsonArray = JSONArray(jsonString)
        val dishesList = mutableListOf<Dish>()

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)

            val id = jsonObject.getInt("id")
            val name = jsonObject.getString("nazwa")
            val categoryText = jsonObject.getString("kategoria")
            val price = jsonObject.getDouble("cena")
            val kcal = jsonObject.getInt("kcal")
            val isWege = jsonObject.getBoolean("wege")
            val averageRating = jsonObject.getDouble("ocenaSrednia")
            val reviewCount = jsonObject.getInt("liczbaOcen")

            // Odczyt tablic tekstowych: alergeny oraz składniki
            val allergensArray = jsonObject.getJSONArray("alergeny")
            val allergens = readStringListFromJsonArray(allergensArray)

            val ingredientsArray = jsonObject.getJSONArray("skladniki")
            val ingredients = readStringListFromJsonArray(ingredientsArray)

            // Obsługa pola "zdjecie", które w pliku JSON może mieć wartość null (przypadek brzegowy)
            val photo: String? = if (jsonObject.isNull("zdjecie")) {
                null
            } else {
                val rawPhoto = jsonObject.getString("zdjecie").trim()
                if (rawPhoto.isEmpty()) null else rawPhoto
            }

            val dish = Dish(
                id = id,
                name = name,
                category = DishCategory.fromJsonValue(categoryText),
                price = price,
                kcal = kcal,
                isWege = isWege,
                averageRating = averageRating,
                reviewCount = reviewCount,
                allergens = allergens,
                ingredients = ingredients,
                photo = photo,
            )

            dishesList.add(dish)
        }

        return dishesList
    }

    /**
     * Pomocnicza funkcja przepisująca elementy tablicy JSONArray do zwykłej listy Stringów w Kotlinie.
     */
    private fun readStringListFromJsonArray(jsonArray: JSONArray): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            list.add(jsonArray.getString(i))
        }
        return list
    }

    /**
     * Przykładowa historia ocen wystawionych wcześniej przez zalogowanego studenta (ekran „Moje oceny”).
     */
    val initialUserReviews: List<UserReviewItem> = listOf(
        UserReviewItem(
            id = 101,
            dishId = 4,
            dishName = "Tradycyjny domowy kotlet schabowy z kością panierowany w bułce tartej podawany z młodymi ziemniakami z koperkiem i zasmażaną kapustą",
            userStars = 5,
            dateLabel = "Dzisiaj, 13:15",
            commentPreview = "Chrupiąca panierka i duża porcja młodych ziemniaków z koperkiem.",
            authorName = "Ty",
        ),
        UserReviewItem(
            id = 102,
            dishId = 1,
            dishName = "Zupa pomidorowa z makaronem",
            userStars = 4,
            dateLabel = "Wczoraj, 12:40",
            commentPreview = "Dobra i gorąca zupa w sam raz na krótką przerwę między wykładami.",
            authorName = "Ty",
        ),
        UserReviewItem(
            id = 103,
            dishId = 10,
            dishName = "Drożdżówka z serem",
            userStars = 5,
            dateLabel = "28.11.2026",
            commentPreview = "Świeża, miękka i z dużą ilością twarogu.",
            authorName = "Ty",
        ),
    )

    /**
     * Zwraca listę komentarzy do wyświetlenia na ekranie szczegółów dania:
     * najpierw własne oceny użytkownika dla tego dania, a następnie przykładowe opinie innych studentów.
     */
    fun getSampleCommentsForDish(
        dish: Dish,
        userReviews: List<UserReviewItem>,
    ): List<UserReviewItem> {
        val combinedReviews = mutableListOf<UserReviewItem>()

        // 1. Dodajemy oceny wystawione przez bieżącego użytkownika dla tego konkretnego dania
        for (review in userReviews) {
            if (review.dishId == dish.id) {
                combinedReviews.add(review)
            }
        }

        // 2. Dodajemy przykładowe komentarze innych studentów dopasowane do kategorii posiłku
        val otherStudentsReviews = when (dish.category) {
            DishCategory.SOUPS -> listOf(
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 1,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 5,
                    dateLabel = "Marta, II rok • 12:20",
                    commentPreview = "Podawana bardzo ciepła, fajnie doprawiona i bez czekania w kolejce.",
                    authorName = "Marta",
                ),
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 2,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 4,
                    dateLabel = "Kamil, III rok • wczoraj",
                    commentPreview = "Solidna porcja jak na cenę studencką.",
                    authorName = "Kamil",
                ),
            )

            DishCategory.MAIN_COURSES -> listOf(
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 1,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 5,
                    dateLabel = "Piotr, I rok • 13:05",
                    commentPreview = "Sycąca porcja obiadowa, spokojnie wystarcza do wieczornych laboratoriów.",
                    authorName = "Piotr",
                ),
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 2,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 4,
                    dateLabel = "Ola, II rok • 2 dni temu",
                    commentPreview = "Świeże dodatki i szybkie wydawanie na stołówce.",
                    authorName = "Ola",
                ),
            )

            DishCategory.DESSERTS -> listOf(
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 1,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 5,
                    dateLabel = "Natalia, III rok • 11:45",
                    commentPreview = "Idealny dodatek do kawy między zajęciami, nie za słodki.",
                    authorName = "Natalia",
                ),
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 2,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 4,
                    dateLabel = "Michał, I rok • wczoraj",
                    commentPreview = "Zawsze świeże przed południem, polecam.",
                    authorName = "Michał",
                ),
            )

            DishCategory.DRINKS -> listOf(
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 1,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 5,
                    dateLabel = "Zuzanna, II rok • 12:50",
                    commentPreview = "Świetna opcja do obiadu na uczelnianej stołówce.",
                    authorName = "Zuzanna",
                ),
                UserReviewItem(
                    id = 1000 + dish.id * 10 + 2,
                    dishId = dish.id,
                    dishName = dish.name,
                    userStars = 5,
                    dateLabel = "Dawid, IV rok • 3 dni temu",
                    commentPreview = "Naturalny smak i zawsze dostępne przy okienku.",
                    authorName = "Dawid",
                ),
            )
        }

        combinedReviews.addAll(otherStudentsReviews)
        return combinedReviews
    }
}
