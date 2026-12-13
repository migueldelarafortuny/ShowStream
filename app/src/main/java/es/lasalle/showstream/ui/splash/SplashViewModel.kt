package es.lasalle.showstream.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.lasalle.showstream.ShowStreamApp
import es.lasalle.showstream.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Efectos de una sola vez: a dónde navegar tras el Splash. */
sealed interface SplashEffect {
    data object GoToLogin : SplashEffect
    data object GoToShows : SplashEffect
}

class SplashViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // Channel: si la pantalla se recrea justo al emitir, el efecto espera y no se pierde.
    private val _effect = Channel<SplashEffect>(Channel.BUFFERED)
    val effect: Flow<SplashEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            val effect = if (authRepository.isLoggedIn()) SplashEffect.GoToShows else SplashEffect.GoToLogin
            _effect.send(effect)
        }
    }

    companion object {
        const val SPLASH_DURATION_MS = 2_000L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ShowStreamApp
                SplashViewModel(app.container.authRepository)
            }
        }
    }
}
