package com.karolina.studenteats.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Konfiguracja schematów kolorów Material Design 3 dla jasnego i ciemnego motywu aplikacji.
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

private val StudentEatsDarkColorScheme = darkColorScheme(
    primary = PrimaryGreenDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = SurfaceHighlightGreenDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = PrimaryGreenDark,
    onSecondary = OnPrimaryDark,
    secondaryContainer = SurfaceHighlightGreenDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = PrimaryGreenDark,
    onTertiary = OnPrimaryDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceHighlightGreenDark,
    onSurfaceVariant = TextSecondaryDark,
    error = ErrorRedDark,
    onError = OnPrimaryDark,
    outline = OutlineSubtleDark,
)

/**
 * Wspólny motyw aplikacji opakowujący wszystkie ekrany w spójne kolory i typografię.
 * Obsługuje przełączanie między jasnym i ciemnym motywem (`darkTheme`).
 */
@Composable
fun StudentEatsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) StudentEatsDarkColorScheme else StudentEatsColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
