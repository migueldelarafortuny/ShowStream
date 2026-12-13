package es.lasalle.showstream.di

import android.content.Context
import es.lasalle.showstream.BuildConfig
import es.lasalle.showstream.data.local.AppDatabase
import es.lasalle.showstream.data.local.SessionDataSource
import es.lasalle.showstream.data.remote.ApiKeyInterceptor
import es.lasalle.showstream.data.remote.AuthApi
import es.lasalle.showstream.data.remote.TvMazeApi
import es.lasalle.showstream.data.repository.AuthRepository
import es.lasalle.showstream.data.repository.DefaultAuthRepository
import es.lasalle.showstream.data.repository.DefaultShowRepository
import es.lasalle.showstream.data.repository.ShowRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Inyección de dependencias manual (sin Hilt): crea una sola vez cada pieza
 * y la comparte. Hay dos instancias de Retrofit, una por servicio.
 */
class AppContainer(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    private val logging = HttpLoggingInterceptor().apply {
        // BASIC no imprime cabeceras: la API key no aparece en el Logcat.
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
        else HttpLoggingInterceptor.Level.NONE
    }

    private val baseClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    private val authClient = baseClient.newBuilder()
        .addInterceptor(ApiKeyInterceptor(BuildConfig.AUTH_API_KEY))
        .build()

    private val converter = json.asConverterFactory("application/json".toMediaType())

    private val tvMazeApi: TvMazeApi = Retrofit.Builder()
        .baseUrl(BuildConfig.TVMAZE_BASE_URL)
        .client(baseClient)
        .addConverterFactory(converter)
        .build()
        .create(TvMazeApi::class.java)

    private val authApi: AuthApi = Retrofit.Builder()
        .baseUrl(BuildConfig.AUTH_BASE_URL)
        .client(authClient)
        .addConverterFactory(converter)
        .build()
        .create(AuthApi::class.java)

    private val database = AppDatabase.getInstance(context)
    private val session = SessionDataSource(context)

    val showRepository: ShowRepository = DefaultShowRepository(tvMazeApi, database.showDao())

    val authRepository: AuthRepository =
        DefaultAuthRepository(authApi, session, showRepository, json)
}
