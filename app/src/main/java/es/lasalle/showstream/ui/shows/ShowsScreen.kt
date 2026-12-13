package es.lasalle.showstream.ui.shows

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

/** Route: crea el ViewModel, recoge el estado, escucha los efectos y conecta los eventos. */
@Composable
fun ShowsRoute(
    onNavigateToDetail: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ShowsViewModel = viewModel(factory = ShowsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ShowsEffect.NavigateToDetail -> onNavigateToDetail(effect.id)
                ShowsEffect.NavigateToLogin -> onLoggedOut()
            }
        }
    }

    ShowsScreen(uiState = uiState, onEvent = viewModel::onEvent)
}

/** Screen: solo pinta el estado y avisa de los eventos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowsScreen(
    uiState: ShowsUiState,
    onEvent: (ShowsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.testTag(TestTags.SHOWS_SCREEN),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.shows_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
                actions = {
                    TextButton(
                        onClick = { onEvent(ShowsEvent.Logout) },
                        modifier = Modifier.testTag(TestTags.LOGOUT),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                        Text(
                            text = stringResource(R.string.action_logout),
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState.screenState) {
            ScreenState.LOADING -> LoadingView(
                message = stringResource(R.string.loading_shows),
                modifier = contentModifier,
            )
            ScreenState.ERROR -> ErrorView(
                message = stringResource(R.string.error_loading_shows),
                onRetry = { onEvent(ShowsEvent.Retry) },
                modifier = contentModifier,
            )
            ScreenState.SUCCESS -> ShowsList(
                shows = uiState.shows,
                onShowClick = { onEvent(ShowsEvent.ShowClicked(it)) },
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ShowsList(shows: List<Show>, onShowClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val spacing = LocalSpacing.current
    LazyColumn(
        modifier = modifier.testTag(TestTags.SHOWS_LIST),
        contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        items(shows, key = { it.id }) { show ->
            ShowItem(show = show, onClick = { onShowClick(show.id) })
        }
    }
}

/** Cada ítem: miniatura (o imagen por defecto) + nombre de la serie. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowItem(show: Show, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = LocalSpacing.current
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag(TestTags.SHOW_ITEM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PosterImage(
                url = show.imageMedium,
                contentDescription = stringResource(R.string.poster_description, show.name),
                modifier = Modifier
                    .size(width = 64.dp, height = 90.dp)
                    .clip(MaterialTheme.shapes.small),
            )
            Text(
                text = show.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = spacing.medium),
            )
        }
    }
}

// ---------- Previews ----------

private val previewShows = listOf(
    Show(1, "Under the Dome", null, null, null, listOf("Drama"), null, null, null, null, null, null, null),
    Show(2, "Person of Interest", null, null, null, listOf("Action"), null, null, null, null, null, null, null),
)

@Preview(showBackground = true, name = "Lista")
@Composable
private fun ShowsSuccessPreview() {
    ShowStreamTheme { ShowsScreen(ShowsUiState(ScreenState.SUCCESS, previewShows), {}) }
}

@Preview(showBackground = true, name = "Error")
@Composable
private fun ShowsErrorPreview() {
    ShowStreamTheme { ShowsScreen(ShowsUiState(ScreenState.ERROR), {}) }
}
