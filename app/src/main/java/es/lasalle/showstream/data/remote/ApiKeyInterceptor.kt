package es.lasalle.showstream.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Añade la cabecera X-Api-Key a cada petición del servicio de autenticación. */
class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("X-Api-Key", apiKey)
            .header("Content-Type", "application/json")
            .build()
        return chain.proceed(request)
    }
}
