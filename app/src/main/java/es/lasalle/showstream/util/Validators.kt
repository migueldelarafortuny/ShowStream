package es.lasalle.showstream.util

/** Errores de validación de formulario (la UI los traduce a textos de strings.xml). */
enum class FieldError { EMPTY, INVALID_EMAIL, TOO_SHORT, MISMATCH }

/**
 * Validación en Kotlin puro (sin android.util.Patterns) para poder
 * probarla con tests unitarios en la JVM.
 */
object Validators {

    const val MIN_PASSWORD_LENGTH = 8

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): FieldError? = when {
        email.isBlank() -> FieldError.EMPTY
        !EMAIL_REGEX.matches(email.trim()) -> FieldError.INVALID_EMAIL
        else -> null
    }

    /** Login: la contraseña no puede estar vacía. */
    fun validateLoginPassword(password: String): FieldError? =
        if (password.isEmpty()) FieldError.EMPTY else null

    /** Registro: el servicio exige un mínimo de 8 caracteres. */
    fun validateNewPassword(password: String): FieldError? = when {
        password.isEmpty() -> FieldError.EMPTY
        password.length < MIN_PASSWORD_LENGTH -> FieldError.TOO_SHORT
        else -> null
    }

    fun validateRepeatPassword(password: String, repeat: String): FieldError? = when {
        repeat.isEmpty() -> FieldError.EMPTY
        repeat != password -> FieldError.MISMATCH
        else -> null
    }
}
