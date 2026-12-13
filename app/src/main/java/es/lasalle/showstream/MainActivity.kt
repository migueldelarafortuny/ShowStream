package es.lasalle.showstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import es.lasalle.showstream.ui.navigation.AppNavHost
import es.lasalle.showstream.ui.theme.ShowStreamTheme

/** Única Activity de la app: todas las pantallas son destinos de Compose Navigation. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShowStreamTheme {
                AppNavHost()
            }
        }
    }
}
