package es.lasalle.showstream

import android.app.Application
import es.lasalle.showstream.di.AppContainer

/** Application: crea el contenedor de dependencias una sola vez para toda la app. */
class ShowStreamApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
