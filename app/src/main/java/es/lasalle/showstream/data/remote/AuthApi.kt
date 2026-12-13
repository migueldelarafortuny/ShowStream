package es.lasalle.showstream.data.remote

import es.lasalle.showstream.data.remote.dto.AuthRequest
import es.lasalle.showstream.data.remote.dto.AuthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Servicio de login y registro. La cabecera X-Api-Key la añade
 * [ApiKeyInterceptor] a todas las peticiones de esta instancia de Retrofit.
 * Se devuelve Response<> para poder leer el código (401, 409...) y el cuerpo de error.
 */
interface AuthApi {
    @POST("login")
    suspend fun login(@Body body: AuthRequest): Response<AuthResponse>

    @POST("register")
    suspend fun register(@Body body: AuthRequest): Response<AuthResponse>
}
