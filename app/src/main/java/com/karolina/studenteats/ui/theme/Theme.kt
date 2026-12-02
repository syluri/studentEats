package com.karolina.studenteats.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Konfiguracja jasnego schematu kolorów Material Design 3 dla całej aplikacji.
 * Nie używamy dynamicznych kolorów systemowych (Dynamic Color), aby zachować spójną
 * zielono-białą kolorystykę stołówki studenckiej na każdym telefonie.
 */
private val StudentEatsColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryWhite,
    primaryContainer = SurfaceHighlightGreen,
    onPrimaryContainer = TextPrimary,
    secondary = PrimaryGreen,
    onSecondary = OnPrimaryWhite,
    secondaryContainer = SurfaceHighlightGreen,
    onSecondaryContainer = TextPrimary,
    tertiary = PrimaryGreen,
    onTertiary = OnPrimaryWhite,
    background = BackgroundWhite,
    onBackground = TextPrimary,
    surface = BackgroundWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHighlightGreen,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = OnPrimaryWhite,
    outline = OutlineSubtle,
)

/**
 * Wspólny motyw aplikacji opakowujący wszystkie ekrany w spójne kolory i typografię.
 */
@Composable
fun StudentEatsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StudentEatsColorScheme,
        typography = Typography,
        content = content,
    )
}
