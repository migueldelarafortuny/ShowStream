package es.lasalle.showstream.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Campos de https://api.tvmaze.com/shows que usa la app.
 * El resto se ignora gracias a `ignoreUnknownKeys = true` en el Json.
 * Todos los campos opcionales son nullable porque la API puede devolver null.
 */
@Serializable
data class ShowDto(
    val id: Int,
    val name: String,
    val language: String? = null,
    val genres: List<String> = emptyList(),
    val status: String? = null,
    val runtime: Int? = null,
    val averageRuntime: Int? = null,
    val premiered: String? = null,
    val officialSite: String? = null,
    val rating: RatingDto? = null,
    val network: NetworkDto? = null,
    val webChannel: NetworkDto? = null,
    val image: ImageDto? = null,
    val summary: String? = null,
)

@Serializable
data class RatingDto(val average: Double? = null)

@Serializable
data class NetworkDto(val name: String? = null)

@Serializable
data class ImageDto(
    val medium: String? = null,
    val original: String? = null,
)
