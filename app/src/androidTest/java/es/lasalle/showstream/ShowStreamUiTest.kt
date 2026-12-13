package es.lasalle.showstream

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import es.lasalle.showstream.ui.components.TestTags
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de interfaz con Compose Testing sobre la app real
 * (servicio de login real y API de TV Maze: el dispositivo necesita conexión).
 */
@RunWith(AndroidJUnit4::class)
class ShowStreamUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        // Se parte siempre sin sesión ni datos locales, antes de abrir la Activity.
        val app = ApplicationProvider.getApplicationContext<ShowStreamApp>()
        runBlocking { app.container.authRepository.logout() }
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    /** Caso 1: con admin@lasalle.es / admin1234 la app navega a la lista de series. */
    @Test
    fun loginWithValidCredentials_navigatesToShowsList() {
        loginAsAdmin()

        composeRule.waitUntilTagExists(TestTags.SHOWS_SCREEN)
        // Se espera a que termine la transición: el formulario de login desaparece.
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag(TestTags.LOGIN_SCREEN).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag(TestTags.SHOWS_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.LOGOUT).assertIsDisplayed()
        composeRule.onAllNodesWithTag(TestTags.LOGIN_SCREEN).assertCountEquals(0)
    }

    /** Caso 2: al pulsar un elemento del listado se accede a su detalle. */
    @Test
    fun clickOnShow_opensDetail() {
        loginAsAdmin()

        // La primera carga descarga y guarda en Room todo el catálogo: en el emulador puede tardar.
        composeRule.waitUntilTagExists(TestTags.SHOW_ITEM, timeoutMillis = 90_000)
        composeRule.onAllNodesWithTag(TestTags.SHOW_ITEM).onFirst().performClick()

        composeRule.waitUntilTagExists(TestTags.DETAIL_TITLE, timeoutMillis = 30_000)
        composeRule.onNodeWithTag(TestTags.DETAIL_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.DETAIL_TITLE).assertIsDisplayed()
    }

    // ---------- helpers ----------

    private fun loginAsAdmin() {
        // El Splash dura 2 s y después aparece el Login.
        composeRule.waitUntilTagExists(TestTags.LOGIN_SCREEN, timeoutMillis = 10_000)
        composeRule.onNodeWithTag(TestTags.LOGIN_EMAIL).performTextInput("admin@lasalle.es")
        composeRule.onNodeWithTag(TestTags.LOGIN_PASSWORD).performTextInput("admin1234")
        composeRule.onNodeWithTag(TestTags.LOGIN_BUTTON).performClick()
    }

    private fun ComposeTestRule.waitUntilTagExists(tag: String, timeoutMillis: Long = 20_000) {
        waitUntil(timeoutMillis) {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
