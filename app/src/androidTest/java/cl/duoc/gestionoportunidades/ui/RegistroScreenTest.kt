package cl.duoc.gestionoportunidades.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.gestionoportunidades.ui.screens.RegistroScreen
import cl.duoc.gestionoportunidades.ui.theme.GestionOportunidadesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistroScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun registrarseConCamposVacios_muestraUnErrorPorCampo() {
        compose.setContent {
            GestionOportunidadesTheme {
                RegistroScreen(alVolver = {})
            }
        }

        compose.onNodeWithText("Registrarme").performScrollTo().performClick()

        compose.onNodeWithText("Ingresa un nombre de usuario").assertExists()
        compose.onNodeWithText("Ingresa tu nombre").assertExists()
        compose.onNodeWithText("Ingresa tu correo").assertExists()
        compose.onNodeWithText("Ingresa una contraseña").assertExists()
        compose.onNodeWithText("Repite la contraseña").assertExists()
    }
}
