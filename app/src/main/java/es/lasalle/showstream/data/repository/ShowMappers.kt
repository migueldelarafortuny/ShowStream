package es.lasalle.showstream.data.repository

import es.lasalle.showstream.data.local.ShowEntity
import es.lasalle.showstream.data.remote.dto.ShowDto
import es.lasalle.showstream.domain.Show

private const val GENRE_SEPARATOR = "|"

/** DTO de la API → fila de Room. */
fun ShowDto.toEntity(position: Int): ShowEntity = ShowEntity(
    id = id,
    name = name,
    imageMedium = image?.medium,
    imageOriginal = image?.original ?: image?.medium,
    summary = summary,
    genres = genres.joinToString(GENRE_SEPARATOR),
    premiered = premiered,
    status = status,
    ratingAverage = rating?.average,
    language = language,
    networkName = network?.name ?: webChannel?.name,
    runtime = runtime ?: averageRuntime,
    officialSite = officialSite?.takeIf { it.isNotBlank() },
    position = position,
)

/** Fila de Room → modelo de dominio que usa la UI. */
fun ShowEntity.toDomain(): Show = Show(
    id = id,
    name = name,
    imageMedium = imageMedium,
    imageOriginal = imageOriginal,
    summary = summary,
    genres = genres.split(GENRE_SEPARATOR).filter { it.isNotBlank() },
    premiered = premiered,
    status = status,
    ratingAverage = ratingAverage,
    language = language,
    networkName = networkName,
    runtime = runtime,
    officialSite = officialSite,
)
