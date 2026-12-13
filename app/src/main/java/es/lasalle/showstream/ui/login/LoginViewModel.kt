package es.lasalle.showstream.ui.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.lasalle.showstream.R
import es.lasalle.showstream.ShowStreamApp
import es.lasalle.showstream.data.repository.AuthRepository
import es.lasalle.showstream.data.repository.AuthResult
import es.lasalle.showstream.ui.navigation.AppDestination
import es.lasalle.showstream.util.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // El email se restaura tras process death; la contraseña no se guarda nunca en el Bundle.
    private val _uiState = MutableStateFlow(
        LoginUiState(email = savedStateHandle[KEY_EMAIL] ?: "")
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Channel: los efectos se guardan hasta que la UI los recoge y se entregan una sola vez.
    private val _effect = Channel<LoginEffect>(Channel.BUFFERED)
    val effect: Flow<LoginEffect> = _effect.receiveAsFlow()

    init {
        // Si venimos de un registro correcto, se avisa una sola vez.
        val fromRegister = savedStateHandle.get<Boolean>(AppDestination.Login.ARG_REGISTERED) ?: false
        val alreadyShown = savedStateHandle.get<Boolean>(KEY_REGISTER_MSG_SHOWN) ?: false
        if (fromRegister && !alreadyShown) {
            savedStateHandle[KEY_REGISTER_MSG_SHOWN] = true
            _effect.trySend(LoginEffect.ShowMessage(R.string.register_success))
        }
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> {
                savedStateHandle[KEY_EMAIL] = event.value
                _uiState.update { it.copy(email = event.value, emailError = null) }
            }
            is LoginEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, passwordError = null) }
            LoginEvent.TogglePasswordVisibility ->
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            LoginEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return // evita dobles envíos

        val emailError = Validators.validateEmail(state.email)
        val passwordError = Validators.validateLoginPassword(state.password)
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.login(state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }
            when (result) {
                AuthResult.Success -> _effect.send(LoginEffect.NavigateToShows)
                AuthResult.InvalidCredentials ->
                    _effect.send(LoginEffect.ShowMessage(R.string.error_invalid_credentials))
                AuthResult.NetworkError ->
                    _effect.send(LoginEffect.ShowMessage(R.string.error_auth_network))
                AuthResult.EmailAlreadyRegistered, is AuthResult.ServerError ->
                    _effect.send(LoginEffect.ShowMessage(R.string.error_auth_generic))
            }
        }
    }

    companion object {
        private const val KEY_EMAIL = "login_email"
        private const val KEY_REGISTER_MSG_SHOWN = "register_msg_shown"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ShowStreamApp
                LoginViewModel(app.container.authRepository, createSavedStateHandle())
            }
        }
    }
}
