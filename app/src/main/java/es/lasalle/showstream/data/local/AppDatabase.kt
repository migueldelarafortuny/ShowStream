package es.lasalle.showstream.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ShowEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun showDao(): ShowDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        /** Crear la base de datos es costoso: una sola instancia (singleton). */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "showstream.db",
                ).build().also { instance = it }
            }
    }
}
