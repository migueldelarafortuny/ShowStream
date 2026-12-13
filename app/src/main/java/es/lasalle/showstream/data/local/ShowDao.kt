package es.lasalle.showstream.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ShowDao {

    /** Flow: Room vuelve a emitir cada vez que cambia la tabla (UI reactiva). */
    @Query("SELECT * FROM shows ORDER BY position ASC")
    abstract fun observeAll(): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows WHERE id = :id")
    abstract suspend fun getById(id: Int): ShowEntity?

    @Query("SELECT COUNT(*) FROM shows")
    abstract suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertAll(shows: List<ShowEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(show: ShowEntity)

    @Query("DELETE FROM shows")
    abstract suspend fun deleteAll()

    /** Sustituye el catálogo completo en una única transacción. */
    @Transaction
    open suspend fun replaceAll(shows: List<ShowEntity>) {
        deleteAll()
        upsertAll(shows)
    }
}
