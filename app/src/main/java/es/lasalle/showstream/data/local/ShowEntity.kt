package es.lasalle.showstream.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "shows". Guarda todo lo necesario para pintar la lista y el detalle
 * sin conexión. Los géneros se guardan como texto separado por "|" para no
 * necesitar un TypeConverter.
 */
@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @ColumnInfo(name = "image_medium") val imageMedium: String?,
    @ColumnInfo(name = "image_original") val imageOriginal: String?,
    val summary: String?,
    val genres: String,
    val premiered: String?,
    val status: String?,
    @ColumnInfo(name = "rating_average") val ratingAverage: Double?,
    val language: String?,
    @ColumnInfo(name = "network_name") val networkName: String?,
    val runtime: Int?,
    @ColumnInfo(name = "official_site") val officialSite: String?,
    /** Posición en la respuesta de la API, para mantener el mismo orden offline. */
    val position: Int,
)
