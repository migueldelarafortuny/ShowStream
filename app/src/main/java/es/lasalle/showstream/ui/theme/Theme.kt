package es.lasalle.showstream.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    primaryContainer = BrandRedDark,
    onPrimaryContainer = Color.White,
    secondary = BrandRedLight,
    onSecondary = Ink,
    background = Ink,
    onBackground = OnInk,
    surface = Ink,
    onSurface = OnInk,
    surfaceVariant = InkSurfaceHigh,
    onSurfaceVariant = OnInkMuted,
    surfaceContainer = InkSurface,
    surfaceContainerHigh = InkSurfaceHigh,
    outline = InkOutline,
    error = ErrorDark,
    onError = Ink,
)

private val LightColorScheme = lightColorScheme(
    primary = BrandRedDark,          // más oscuro que BrandRed: mejor contraste sobre fondo claro
    onPrimary = Color.White,
    primaryContainer = BrandRedLight,
    onPrimaryContainer = OnPaper,
    secondary = BrandRed,
    background = Paper,
    onBackground = OnPaper,
    surface = Paper,
    onSurface = OnPaper,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = OnPaperMuted,
    surfaceContainer = PaperSurface,
    outline = OnPaperMuted,
    error = ErrorLight,
    onError = Color.White,
)

// Formas: small, medium y large (como en la demo de S02)
private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun ShowStreamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // false: la marca usa sus propios colores, no los del fondo de pantalla del usuario (Android 12+)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Los tokens de espaciado envuelven al tema para que cualquier pantalla los lea
    ProvideTokens {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
