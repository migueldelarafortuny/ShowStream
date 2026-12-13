package es.lasalle.showstream.data.remote

import es.lasalle.showstream.data.remote.dto.ShowDto
import retrofit2.http.GET
import retrofit2.http.Path

/** API pública de TV Maze (no requiere autenticación). */
interface TvMazeApi {
    @GET("shows")
    suspend fun getShows(): List<ShowDto>

    @GET("shows/{id}")
    suspend fun getShow(@Path("id") id: Int): ShowDto
}
