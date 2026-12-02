package com.karolina.studenteats

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.karolina.studenteats.ui.navigation.StudentEatsApp
import com.karolina.studenteats.ui.theme.StudentEatsTheme

/**
 * Główna aktywność aplikacji „Stołówka Studencka” (StudentEats).
 * Odpowiada za uruchomienie interfejsu Jetpack Compose oraz nałożenie wspólnego motywu Material 3.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Włączenie trybu pełnoekranowego (edge-to-edge) z jasnym paskiem statusu i nawigacji,
        // ponieważ aplikacja korzysta z jasnego tła (#FFFFFF).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
        )

        // Ustawienie głównego widoku aplikacji w Jetpack Compose
        setContent {
            StudentEatsTheme {
                StudentEatsApp()
            }
        }
    }
}

/**
 * Podgląd całej aplikacji w Android Studio dla standardowego wąskiego ekranu telefonu (360 x 800 dp).
 */
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun StudentEatsStartPreview() {
    StudentEatsTheme {
        StudentEatsApp()
    }
}
