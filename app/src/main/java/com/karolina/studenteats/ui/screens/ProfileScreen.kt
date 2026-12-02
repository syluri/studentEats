package com.karolina.studenteats.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.karolina.studenteats.ui.model.AllergenCatalog
import com.karolina.studenteats.ui.theme.BackgroundWhite
import com.karolina.studenteats.ui.theme.ErrorRed
import com.karolina.studenteats.ui.theme.OutlineSubtle
import com.karolina.studenteats.ui.theme.PrimaryGreen
import com.karolina.studenteats.ui.theme.SurfaceHighlightGreen
import com.karolina.studenteats.ui.theme.TextPrimary
import com.karolina.studenteats.ui.theme.TextSecondary

/**
 * Ekran główny E5 – „Profil”.
 * Pozwala studentowi zapisać preferencje żywieniowe (dieta WEGE) oraz własne alergeny,
 * które są wykorzystywane do filtrowania menu oraz wyświetlania ostrzeżeń w szczegółach dania.
 */
@Composable
fun ProfileScreen(
    wegePreferred: Boolean,
    onWegePreferredChange: (Boolean) -> Unit,
    userAllergens: Set<String>,
    onToggleAllergen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Nagłówek ekranu głównego (bez przycisku Wstecz)
        Surface(
            color = BackgroundWhite,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Preferencje żywieniowe i alergeny użytkownika",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        HorizontalDivider(color = OutlineSubtle, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Karta z przełącznikiem diety wegetariańskiej
            WegePreferenceCard(
                wegePreferred = wegePreferred,
                onWegePreferredChange = onWegePreferredChange,
            )

            // 2. Karta z wyborem alergenów użytkownika
            UserAllergensCard(
                userAllergens = userAllergens,
                onToggleAllergen = onToggleAllergen,
            )
        }
    }
}

/**
 * Karta z przełącznikiem (Switch) włączającym domyślne filtrowanie dań bezmięsnych.
 */
@Composable
private fun WegePreferenceCard(
    wegePreferred: Boolean,
    onWegePreferredChange: (Boolean) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dieta wegetariańska (WEGE)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "Domyślnie filtruj dania bezmięsne na ekranie Start",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Switch(
                checked = wegePreferred,
                onCheckedChange = onWegePreferredChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BackgroundWhite,
                    checkedTrackColor = PrimaryGreen,
                    uncheckedTrackColor = SurfaceHighlightGreen,
                ),
            )
        }
    }
}

/**
 * Karta pozwalająca zaznaczyć własne alergeny za pomocą przycisków FilterChip.
 */
@Composable
private fun UserAllergensCard(
    userAllergens: Set<String>,
    onToggleAllergen: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Text(
                text = "Moje alergeny",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Zaznaczone alergeny wyświetlą ostrzeżenie w szczegółach dania i pozwolą odfiltrować je na liście:",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (allergen in AllergenCatalog.commonAllergens) {
                    val isSelected = userAllergens.contains(allergen)

                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleAllergen(allergen) },
                        label = {
                            Text(
                                text = allergen,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BackgroundWhite,
                            labelColor = TextPrimary,
                            selectedContainerColor = BackgroundWhite,
                            selectedLabelColor = ErrorRed,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = OutlineSubtle,
                            selectedBorderColor = ErrorRed,
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    )
                }
            }
        }
    }
}
