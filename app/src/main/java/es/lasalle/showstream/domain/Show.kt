package es.lasalle.showstream.domain

/** Modelo que consume la UI: no depende ni de Retrofit ni de Room. */
data class Show(
    val id: Int,
    val name: String,
    val imageMedium: String?,
    val imageOriginal: String?,
    val summary: String?,
    val genres: List<String>,
    val premiered: String?,
    val status: String?,
    val ratingAverage: Double?,
    val language: String?,
    val networkName: String?,
    val runtime: Int?,
    val officialSite: String?,
)
