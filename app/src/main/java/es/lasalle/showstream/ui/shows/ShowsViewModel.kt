package es.lasalle.showstream.ui.shows

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.lasalle.showstream.ShowStreamApp
import es.lasalle.showstream.data.repository.AuthRepository
import es.lasalle.showstream.data.repository.ShowRepository
import es.lasalle.showstream.domain.Show
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenState { LOADING, SUCCESS, ERROR }

data class ShowsUiState(
    val screenState: ScreenState = ScreenState.LOADING,
    val shows: List<Show> = emptyList(),
)

sealed interface ShowsEvent {
    data class ShowClicked(val id: Int) : ShowsEvent
    data object Retry : ShowsEvent
    data object Logout : ShowsEvent
}

sealed interface ShowsEffect {
    data class NavigateToDetail(val id: Int) : ShowsEffect
    data object NavigateToLogin : ShowsEffect
}

/** Estado de la última petición a la red (los datos vienen siempre de Room). */
private enum class RemoteStatus { LOADING, OK, FAILED }

class ShowsViewModel(
    private val showRepository: ShowRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val remoteStatus = MutableStateFlow(RemoteStatus.LOADING)

    /**
     * El estado sale de combinar lo que hay en Room con el estado de la red:
     * - Room tiene series → se muestran (también sin conexión).
     * - Room vacío y la red cargando → indicador de carga.
     * - Room vacío y la red ha fallado → error con «Reintentar».
     */
    val uiState: StateFlow<ShowsUiState> = combine(
        showRepository.shows,
        remoteStatus,
    ) { shows, status ->
        val screenState = when {
            shows.isNotEmpty() -> ScreenState.SUCCESS
            status == RemoteStatus.FAILED -> ScreenState.ERROR
            else -> ScreenState.LOADING
        }
        ShowsUiState(screenState = screenState, shows = shows)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShowsUiState(),
    )

    private val _effect = Channel<ShowsEffect>(Channel.BUFFERED)
    val effect: Flow<ShowsEffect> = _effect.receiveAsFlow()

    init {
        refresh()
    }

    fun onEvent(event: ShowsEvent) {
        when (event) {
            is ShowsEvent.ShowClicked -> _effect.trySend(ShowsEffect.NavigateToDetail(event.id))
            ShowsEvent.Retry -> refresh()
            ShowsEvent.Logout -> logout()
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            remoteStatus.value = RemoteStatus.LOADING
            val result = showRepository.refresh()
            remoteStatus.value = if (result.isSuccess) RemoteStatus.OK else RemoteStatus.FAILED
        }
    }

    /** Logout: borra la sesión y todos los datos locales, y vuelve al Login. */
    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _effect.send(ShowsEffect.NavigateToLogin)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ShowStreamApp
                ShowsViewModel(app.container.showRepository, app.container.authRepository)
            }
        }
    }
}
