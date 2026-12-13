package es.lasalle.showstream.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/**
 * Sesión persistente en DataStore (almacenamiento interno de la app).
 * Dura hasta que se hace logout o se desinstala la aplicación.
 */
class SessionDataSource(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    val token: Flow<String?> = dataStore.data.map { it[KEY_TOKEN] }
    val email: Flow<String?> = dataStore.data.map { it[KEY_EMAIL] }

    suspend fun save(token: String, email: String) {
        dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_EMAIL] = email
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_EMAIL = stringPreferencesKey("email")
    }
}
