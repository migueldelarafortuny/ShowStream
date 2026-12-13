package es.lasalle.showstream.data.repository

import es.lasalle.showstream.data.local.ShowDao
import es.lasalle.showstream.data.remote.TvMazeApi
import es.lasalle.showstream.domain.Show
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Fuente única de verdad: Room.
 * - La UI observa [shows], que sale siempre de la base de datos.
 * - [refresh] pide la lista a TV Maze y la guarda en Room; si falla, la UI
 *   sigue viendo lo que hubiera guardado (modo offline).
 */
interface ShowRepository {
    val shows: Flow<List<Show>>
    suspend fun refresh(): Result<Unit>
    suspend fun getShow(id: Int): Result<Show>
    suspend fun hasCachedShows(): Boolean
    suspend fun clear()
}

class DefaultShowRepository(
    private val api: TvMazeApi,
    private val dao: ShowDao,
) : ShowRepository {

    override val shows: Flow<List<Show>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun refresh(): Result<Unit> = safeCall {
        val remote = api.getShows()
        dao.replaceAll(remote.mapIndexed { index, dto -> dto.toEntity(index) })
    }

    /** Detalle: primero Room (funciona offline); si no está, se pide a la API. */
    override suspend fun getShow(id: Int): Result<Show> = safeCall {
        dao.getById(id)?.toDomain() ?: run {
            val entity = api.getShow(id).toEntity(position = Int.MAX_VALUE)
            dao.upsert(entity)
            entity.toDomain()
        }
    }

    override suspend fun hasCachedShows(): Boolean = dao.count() > 0

    override suspend fun clear() = dao.deleteAll()

    private inline fun <T> safeCall(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e // no tragarse la cancelación de la corrutina
        } catch (e: Exception) {
            Result.failure(e)
        }
}
