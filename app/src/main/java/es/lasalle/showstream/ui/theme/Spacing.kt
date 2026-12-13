package es.lasalle.showstream.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tokens de espaciado: sustituyen a los "magic numbers" en las pantallas. */
data class Spacing(
    val xs: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val xl: Dp = 32.dp,
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }

@Composable
fun ProvideTokens(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) { content() }
}
