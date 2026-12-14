package es.lasalle.showstream.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import es.lasalle.showstream.ui.detail.DetailRoute
import es.lasalle.showstream.ui.login.LoginRoute
import es.lasalle.showstream.ui.register.RegisterRoute
import es.lasalle.showstream.ui.shows.ShowsRoute
import es.lasalle.showstream.ui.splash.SplashRoute

/**
 * Grafo de navegación. Solo este archivo conoce el NavController:
 * las pantallas emiten intenciones (callbacks) y aquí se decide a dónde ir.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Splash.route,
        modifier = modifier,
    ) {
        composable(AppDestination.Splash.route) {
            SplashRoute(
                onGoToLogin = { navController.navigateClearingBackStack(AppDestination.Login.createRoute()) },
                onGoToShows = { navController.navigateClearingBackStack(AppDestination.Shows.route) },
            )
        }

        composable(
            route = AppDestination.Login.route,
            arguments = listOf(
                navArgument(AppDestination.Login.ARG_REGISTERED) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            ),
        ) {
            LoginRoute(
                // Tras el login no se puede volver ni al formulario ni al Splash.
                onLoginSuccess = { navController.navigateClearingBackStack(AppDestination.Shows.route) },
                onGoToRegister = {
                    navController.navigate(AppDestination.Register.route) { launchSingleTop = true }
                },
            )
        }

        composable(AppDestination.Register.route) {
            RegisterRoute(
                // Registro correcto → Login nuevo; Registro y Login anterior salen de la pila,
                // así que el botón atrás no vuelve al formulario ni al Splash.
                onRegistered = {
                    navController.navigateClearingBackStack(AppDestination.Login.createRoute(registered = true))
                },
                onNavigateUp = { navController.navigateUp() },
            )
        }

        composable(AppDestination.Shows.route) {
            ShowsRoute(
                // Se pasa solo el id de la serie, nunca el objeto.
                onNavigateToDetail = { id ->
                    navController.navigate(AppDestination.Detail.createRoute(id)) { launchSingleTop = true }
                },
                // Tras el logout no se puede volver a la lista sin autenticarse.
                onLoggedOut = { navController.navigateClearingBackStack(AppDestination.Login.createRoute()) },
            )
        }

        composable(
            route = AppDestination.Detail.route,
            arguments = listOf(navArgument(AppDestination.Detail.ARG_SHOW_ID) { type = NavType.IntType }),
        ) {
            // El DetailViewModel lee el id de su SavedStateHandle.
            DetailRoute(onNavigateUp = { navController.navigateUp() })
        }
    }
}

/** Navega a [route] vaciando toda la pila: el botón atrás no puede volver a pantallas anteriores. */
private fun NavHostController.navigateClearingBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
