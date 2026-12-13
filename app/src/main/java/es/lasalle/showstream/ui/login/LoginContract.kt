package es.lasalle.showstream.ui.login

import androidx.annotation.StringRes
import es.lasalle.showstream.util.FieldError

/** Estado inmutable de la pantalla de Login. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: FieldError? = null,
    val passwordError: FieldError? = null,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
)

/** Intenciones del usuario (UI → ViewModel). */
sealed interface LoginEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object Submit : LoginEvent
}

/** Efectos de una sola vez (ViewModel → UI). */
sealed interface LoginEffect {
    data object NavigateToShows : LoginEffect
    data class ShowMessage(@StringRes val messageRes: Int) : LoginEffect
}
