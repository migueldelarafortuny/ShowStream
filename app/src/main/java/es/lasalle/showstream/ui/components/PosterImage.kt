package es.lasalle.showstream.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import es.lasalle.showstream.R

/**
 * Póster con Coil. Si la serie no tiene imagen (url null) o falla la descarga,
 * se muestra la imagen predeterminada.
 *
 * [fallbackUrl]: imagen alternativa que se intenta si falla [url]. En el detalle,
 * la miniatura de la lista (ya guardada en la caché de Coil) sirve sin conexión
 * cuando la imagen grande no se puede descargar.
 */
@Composable
fun PosterImage(
    url: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fallbackUrl: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val placeholder = painterResource(R.drawable.ic_poster_placeholder)
    var useFallback by remember(url) { mutableStateOf(false) }
    val currentUrl = if (useFallback) fallbackUrl else url

    AsyncImage(
        model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(currentUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        onError = { if (!useFallback && fallbackUrl != null && fallbackUrl != url) useFallback = true },
        contentScale = contentScale,
        modifier = modifier,
    )
}
