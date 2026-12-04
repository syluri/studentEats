package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.icons.AppIcons
import com.karolina.studenteats.ui.model.AllergenCatalog
import com.karolina.studenteats.ui.model.MenuRepository
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.ErrorRed
import com.karolina.studenteats.ui.theme.OnPrimaryWhite
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.StarAmber
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary

@Composable
fun RatingFormScreen(
    dishId: Int,
    onSubmitRating: (stars: Int, comment: String, missingAllergen: String?) -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val dish = remember(dishId) {
        MenuRepository.getDishById(context, dishId)
    }

    if (dish == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(
                text = "Nie znaleziono dania do oceny.",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
            )
        }
        return
    }

    var selectedStars by rememberSaveable(dishId) { mutableIntStateOf(0) }
    var commentText by rememberSaveable(dishId) { mutableStateOf("") }
    var missingAllergenText by rememberSaveable(dishId) { mutableStateOf("") }
    var attemptedSubmit by rememberSaveable(dishId) { mutableStateOf(false) }

    val cleanedAllergen = missingAllergenText.trim().lowercase()
    val showStarsValidationError = attemptedSubmit && (selectedStars !in 1..5)

    val suggestedAllergens = findSuggestedAllergens(
        typedAllergen = cleanedAllergen,
        existingDishAllergens = dish.allergens,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Danie",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            OutlinedTextField(
                value = dish.name,
                onValueChange = {},
                readOnly = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OutlineSubtle,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedContainerColor = SurfaceHighlightGreen,
                    unfocusedContainerColor = SurfaceHighlightGreen,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Twoja ocena (1–5)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (starNumber in 1..5) {
                    val isStarFilled = (starNumber <= selectedStars)
                    val starIcon = if (isStarFilled) AppIcons.StarFilled else AppIcons.StarOutline
                    val starTint = if (isStarFilled) StarAmber else TextSecondary

                    IconButton(
                        onClick = { selectedStars = starNumber },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = starIcon),
                            contentDescription = "Ocena $starNumber z 5 gwiazdek",
                            tint = starTint,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }

            if (showStarsValidationError) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = AppIcons.Warning),
                        contentDescription = "Błąd walidacji",
                        tint = ErrorRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Wybierz ocenę od 1 do 5 gwiazdek przed wysłaniem.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Komentarz (opcjonalnie)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            OutlinedTextField(
                value = commentText,
                onValueChange = { newText -> commentText = newText },
                placeholder = {
                    Text(
                        text = "Podziel się krótką opinią o posiłku...",
                        color = TextSecondary,
                    )
                },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Dodaj brakujący alergen (opcjonalnie)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            OutlinedTextField(
                value = missingAllergenText,
                onValueChange = { newText -> missingAllergenText = newText },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "np. sezam, orzechy...",
                        color = TextSecondary,
                    )
                },
                supportingText = {
                    Text(
                        text = "Zgłaszaj tylko alergeny, których nie ma w opisie.",
                        color = TextSecondary,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedContainerColor = BackgroundWhite,
                    unfocusedContainerColor = BackgroundWhite,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (suggestedAllergens.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (suggestion in suggestedAllergens) {
                    SuggestionChip(
                        onClick = { missingAllergenText = suggestion },
                        label = { Text(text = suggestion) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = SurfaceHighlightGreen,
                            labelColor = PrimaryGreen,
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                attemptedSubmit = true
                if (selectedStars in 1..5) {
                    val allergenToSave = if (cleanedAllergen.isEmpty()) null else cleanedAllergen
                    onSubmitRating(
                        selectedStars,
                        commentText.trim(),
                        allergenToSave,
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = OnPrimaryWhite,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp),
        ) {
            Text(
                text = "Wyślij ocenę",
                style = MaterialTheme.typography.labelLarge,
            )
        }

        OutlinedButton(
            onClick = onCancelClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, OutlineSubtle),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = BackgroundWhite,
                contentColor = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp),
        ) {
            Text(
                text = "Anuluj",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun findSuggestedAllergens(
    typedAllergen: String,
    existingDishAllergens: List<String>,
): List<String> {
    if (typedAllergen.isEmpty()) {
        return emptyList()
    }

    val suggestions = mutableListOf<String>()

    for (candidate in AllergenCatalog.commonAllergens) {
        val matchesTypedText = candidate.contains(typedAllergen, ignoreCase = true)
        val isExactSameWord = candidate.equals(typedAllergen, ignoreCase = true)

        var alreadyInDish = false
        for (existing in existingDishAllergens) {
            if (existing.equals(candidate, ignoreCase = true)) {
                alreadyInDish = true
                break
            }
        }

        if (matchesTypedText && !isExactSameWord && !alreadyInDish) {
            suggestions.add(candidate)
        }
    }

    return suggestions
}
