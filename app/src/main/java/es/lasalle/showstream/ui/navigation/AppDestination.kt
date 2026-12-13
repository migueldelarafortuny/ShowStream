package es.lasalle.showstream.ui.navigation

/** Rutas centralizadas. Los nombres de argumento son constantes para usarlos igual en todos los sitios. */
sealed class AppDestination(val route: String) {

    data object Splash : AppDestination("splash")

    data object Login : AppDestination("login?registered={registered}") {
        const val ARG_REGISTERED = "registered"
        fun createRoute(registered: Boolean = false) = "login?$ARG_REGISTERED=$registered"
    }

    data object Register : AppDestination("register")

    data object Shows : AppDestination("shows")

    data object Detail : AppDestination("detail/{showId}") {
        const val ARG_SHOW_ID = "showId"
        fun createRoute(id: Int) = "detail/$id"
    }
}
