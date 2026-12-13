package es.lasalle.showstream.data.repository

import es.lasalle.showstream.data.local.SessionDataSource
import es.lasalle.showstream.data.remote.AuthApi
import es.lasalle.showstream.data.remote.dto.AuthRequest
import es.lasalle.showstream.data.remote.dto.AuthResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.io.IOException

/** Resultado de login/registro, ya traducido a casos que entiende la UI. */
sealed interface AuthResult {
    data object Success : AuthResult
    data object InvalidCredentials : AuthResult       // 401
    data object EmailAlreadyRegistered : AuthResult   // 409
    data class ServerError(val message: String?) : AuthResult
    data object NetworkError : AuthResult
}

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(email: String, password: String): AuthResult
    suspend fun isLoggedIn(): Boolean
    suspend fun logout()
}

class DefaultAuthRepository(
    private val api: AuthApi,
    private val session: SessionDataSource,
    private val showRepository: ShowRepository,
    private val json: Json,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult =
        call {
            val response = api.login(AuthRequest(email.trim(), password))
            val body = response.body()
            when {
                response.isSuccessful && body?.ok == true -> {
                    session.save(token = body.token.orEmpty(), email = email.trim())
                    AuthResult.Success
                }
                response.code() == 401 -> AuthResult.InvalidCredentials
                else -> AuthResult.ServerError(errorMessage(response.errorBody()?.string()))
            }
        }

    override suspend fun register(email: String, password: String): AuthResult =
        call {
            val response = api.register(AuthRequest(email.trim(), password))
            when {
                response.isSuccessful && response.body()?.ok == true -> AuthResult.Success
                response.code() == 409 -> AuthResult.EmailAlreadyRegistered
                else -> AuthResult.ServerError(errorMessage(response.errorBody()?.string()))
            }
        }

    override suspend fun isLoggedIn(): Boolean = !session.token.first().isNullOrBlank()

    /** Logout: se borran todos los datos locales (sesión y caché de series). */
    override suspend fun logout() {
        session.clear()
        showRepository.clear()
    }

    private fun errorMessage(raw: String?): String? =
        raw?.let { runCatching { json.decodeFromString<AuthResponse>(it).error }.getOrNull() }

    private inline fun call(block: () -> AuthResult): AuthResult =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            AuthResult.NetworkError
        } catch (e: Exception) {
            AuthResult.ServerError(e.message)
        }
}
