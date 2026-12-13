package es.lasalle.showstream.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.lasalle.showstream.R
import es.lasalle.showstream.domain.Show
import es.lasalle.showstream.ui.components.ErrorView
import es.lasalle.showstream.ui.components.LoadingView
import es.lasalle.showstream.ui.components.PosterImage
import es.lasalle.showstream.ui.components.TestTags
import es.lasalle.showstream.ui.theme.LocalSpacing
import es.lasalle.showstream.ui.theme.ShowStreamTheme
import es.lasalle.showstream.util.HtmlText
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DetailRoute(
    onNavigateUp: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DetailEffect.OpenUrl -> {
                    // Intent implícito: el sistema elige el navegador externo.
                    val intent = Intent(Intent.ACTION_VIEW, effect.url.toUri())
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        launch { snackbarHostState.showSnackbar(context.getString(R.string.error_no_browser)) }
                    }
                }
            }
        }
    }

    DetailScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onNavigateUp = onNavigateUp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (DetailEvent) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag(TestTags.DETAIL_SCREEN),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.show?.name ?: stringResource(R.string.detail_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                // La flecha está disponible siempre, también en carga y error.
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState.state) {
            DetailState.LOADING -> LoadingView(stringResource(R.string.loading_detail), contentModifier)
            DetailState.ERROR -> ErrorView(
                message = stringResource(R.string.error_loading_detail),
                onRetry = { onEvent(DetailEvent.Retry) },
                modifier = contentModifier,
            )
            DetailState.SUCCESS -> uiState.show?.let { show ->
                DetailContent(
                    show = show,
                    onOpenOfficialSite = { onEvent(DetailEvent.OpenOfficialSite) },
                    modifier = contentModifier,
                )
            }
        }
    }
}

@Composable
private fun DetailContent(show: Show, onOpenOfficialSite: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = LocalSpacing.current
    val notAvailable = stringResource(R.string.not_available)
    val summary = HtmlText.toPlainText(show.summary)

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(spacing.medium),
    ) {
        // Cabecera: póster grande a la izquierda; nombre y datos principales a la derecha.
        // Así imagen, nombre, datos, botón y el inicio de la sinopsis caben en una pantalla de móvil.
        Row(verticalAlignment = Alignment.Top) {
            PosterImage(
                url = show.imageOriginal,
                fallbackUrl = show.imageMedium, // sin conexión: la miniatura ya descargada en la lista
                contentDescription = stringResource(R.string.poster_description, show.name),
                modifier = Modifier
                    .weight(0.45f)
                    .aspectRatio(2f / 3f)
                    .clip(MaterialTheme.shapes.medium),
            )
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .padding(start = spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Text(
                    text = show.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .testTag(TestTags.DETAIL_TITLE)
                        .semantics { heading() },
                )
                InfoItem(stringResource(R.string.label_genres), show.genres.joinToString(", ").ifBlank { notAvailable })
                InfoItem(stringResource(R.string.label_premiered), formatDate(show.premiered) ?: notAvailable)
                InfoItem(
                    stringResource(R.string.label_rating),
                    show.ratingAverage?.let {
                        stringResource(R.string.rating_value, String.format(Locale.getDefault(), "%.1f", it))
                    } ?: notAvailable,
                )
                InfoItem(stringResource(R.string.label_status), translateStatus(show.status) ?: notAvailable)
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.medium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small)) {
                InfoRow(stringResource(R.string.label_language), show.language ?: notAvailable)
                InfoDivider()
                InfoRow(stringResource(R.string.label_network), show.networkName ?: notAvailable)
                InfoDivider()
                InfoRow(
                    stringResource(R.string.label_runtime),
                    show.runtime?.let { stringResource(R.string.runtime_minutes, it) } ?: notAvailable,
                )
            }
        }

        // El botón solo existe si la API trae officialSite.
        show.officialSite?.let {
            val buttonDescription = stringResource(R.string.official_site_description, show.name)
            Button(
                onClick = onOpenOfficialSite,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(top = spacing.medium)
                    .semantics { contentDescription = buttonDescription },
            ) {
                Text(stringResource(R.string.action_official_site))
            }
        }

        Text(
            text = stringResource(R.string.label_summary),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.medium)
                .semantics { heading() },
        )
        Text(
            text = summary.ifBlank { notAvailable },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.small, bottom = spacing.large),
        )
    }
}

/** Dato en vertical (etiqueta encima, valor debajo) para la columna junto al póster. */
@Composable
private fun InfoItem(label: String, value: String) {
    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(0.58f),
        )
    }
}

@Composable
private fun InfoDivider() = HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

private fun formatDate(raw: String?): String? = raw?.let {
    runCatching { LocalDate.parse(it).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(it)
}

/** Traduce el estado de emisión de la API (en inglés) con los textos de strings.xml. */
@Composable
private fun translateStatus(status: String?): String? = when (status) {
    "Running" -> stringResource(R.string.status_running)
    "Ended" -> stringResource(R.string.status_ended)
    "To Be Determined" -> stringResource(R.string.status_tbd)
    "In Development" -> stringResource(R.string.status_in_development)
    else -> status
}

@Preview(showBackground = true)
@Composable
private fun DetailPreview() {
    ShowStreamTheme {
        DetailScreen(
            uiState = DetailUiState(
                DetailState.SUCCESS,
                Show(1, "Under the Dome", null, null,
                    "<p><b>Under the Dome</b> is the story of a small town that is suddenly sealed off.</p>",
                    listOf("Drama", "Science-Fiction", "Thriller"), "2013-06-24", "Ended", 6.5,
                    "English", "CBS", 60, "http://www.cbs.com/shows/under-the-dome/"),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onNavigateUp = {},
        )
    }
}
