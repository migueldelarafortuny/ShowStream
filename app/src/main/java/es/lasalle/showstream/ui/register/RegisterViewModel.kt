package es.lasalle.showstream.ui.register

import androidx.annotation.StringRes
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
import es.lasalle.showstream.util.FieldError
import es.lasalle.showstream.util.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val repeatPasswordError: FieldError? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
)

sealed interface RegisterEvent {
    data class EmailChanged(val value: String) : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data class RepeatPasswordChanged(val value: String) : RegisterEvent
    data object TogglePasswordVisibility : RegisterEvent
    data object Submit : RegisterEvent
}

sealed interface RegisterEffect {
    data object NavigateToLogin : RegisterEffect
    data class ShowMessage(@StringRes val messageRes: Int) : RegisterEffect
}

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegisterUiState(email = savedStateHandle[KEY_EMAIL] ?: "")
    )
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect: Flow<RegisterEffect> = _effect.receiveAsFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.EmailChanged -> {
                savedStateHandle[KEY_EMAIL] = event.value
                _uiState.update { it.copy(email = event.value, emailError = null) }
            }
            is RegisterEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, passwordError = null) }
            is RegisterEvent.RepeatPasswordChanged ->
                _uiState.update { it.copy(repeatPassword = event.value, repeatPasswordError = null) }
            RegisterEvent.TogglePasswordVisibility ->
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            RegisterEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val emailError = Validators.validateEmail(state.email)
        val passwordError = Validators.validateNewPassword(state.password)
        val repeatError = Validators.validateRepeatPassword(state.password, state.repeatPassword)
        if (emailError != null || passwordError != null || repeatError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, repeatPasswordError = repeatError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.register(state.email, state.password)
            _uiState.update { it.copy(isLoading = false) }
            when (result) {
                AuthResult.Success -> _effect.send(RegisterEffect.NavigateToLogin)
                AuthResult.EmailAlreadyRegistered ->
                    _effect.send(RegisterEffect.ShowMessage(R.string.error_email_already_registered))
                AuthResult.NetworkError ->
                    _effect.send(RegisterEffect.ShowMessage(R.string.error_auth_network))
                AuthResult.InvalidCredentials, is AuthResult.ServerError ->
                    _effect.send(RegisterEffect.ShowMessage(R.string.error_auth_generic))
            }
        }
    }

    companion object {
        private const val KEY_EMAIL = "register_email"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ShowStreamApp
                RegisterViewModel(app.container.authRepository, createSavedStateHandle())
            }
        }
    }
}
