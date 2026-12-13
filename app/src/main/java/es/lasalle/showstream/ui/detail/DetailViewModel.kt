package es.lasalle.showstream.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.lasalle.showstream.ShowStreamApp
import es.lasalle.showstream.data.repository.ShowRepository
import es.lasalle.showstream.domain.Show
import es.lasalle.showstream.ui.navigation.AppDestination
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DetailState { LOADING, SUCCESS, ERROR }

data class DetailUiState(
    val state: DetailState = DetailState.LOADING,
    val show: Show? = null,
)

sealed interface DetailEvent {
    data object Retry : DetailEvent
    data object OpenOfficialSite : DetailEvent
}

sealed interface DetailEffect {
    data class OpenUrl(val url: String) : DetailEffect
}

class DetailViewModel(
    private val showRepository: ShowRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // El id llega como argumento de navegación (se recupera del SavedStateHandle).
    private val showId: Int? = savedStateHandle.get<Int>(AppDestination.Detail.ARG_SHOW_ID)

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<DetailEffect>(Channel.BUFFERED)
    val effect: Flow<DetailEffect> = _effect.receiveAsFlow()

    init {
        load()
    }

    fun onEvent(event: DetailEvent) {
        when (event) {
            DetailEvent.Retry -> load()
            DetailEvent.OpenOfficialSite ->
                _uiState.value.show?.officialSite?.let { _effect.trySend(DetailEffect.OpenUrl(it)) }
        }
    }

    private fun load() {
        val id = showId
        if (id == null) { // argumento inválido: error claro en vez de pantalla en blanco
            _uiState.update { it.copy(state = DetailState.ERROR) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(state = DetailState.LOADING) }
            showRepository.getShow(id)
                .onSuccess { show -> _uiState.update { DetailUiState(DetailState.SUCCESS, show) } }
                .onFailure { _uiState.update { it.copy(state = DetailState.ERROR) } }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ShowStreamApp
                DetailViewModel(app.container.showRepository, createSavedStateHandle())
            }
        }
    }
}
