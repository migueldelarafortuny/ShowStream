package es.lasalle.showstream.data.remote.dto

import kotlinx.serialization.Serializable

/** Cuerpo JSON de /login y /register: { "email": "...", "password": "..." } */
@Serializable
data class AuthRequest(
    val email: String,
    val password: String,
)

/**
 * Respuesta del servicio de autenticación.
 * Éxito: { "ok": true, "message": "Login OK.", "token": "..." }
 * Error: { "ok": false, "error": "Invalid email or password." }
 */
@Serializable
data class AuthResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val token: String? = null,
    val error: String? = null,
)
