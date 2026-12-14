package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import cl.duoc.gestionoportunidades.util.ReglaDispatcherPrincipal
import cl.duoc.gestionoportunidades.util.USUARIO_MARKETING
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegistroViewModelTest {

    @get:Rule
    val regla = ReglaDispatcherPrincipal()

    private val app: Application = mockk(relaxed = true)
    private val auth: AuthRepository = mockk()

    private fun completar(vm: RegistroViewModel) {
        vm.onCambio(CampoUsuario.USUARIO, "nueva")
        vm.onCambio(CampoUsuario.NOMBRE, "Persona Nueva")
        vm.onCambio(CampoUsuario.CORREO, "nueva@ejemplo.cl")
        vm.onCambio(CampoUsuario.ZONA, "Puente Alto")
        vm.onCambio(CampoUsuario.CLAVE, "Clave1234")
        vm.onCambio(CampoUsuario.CONFIRMAR, "Clave1234")
    }

    @Test
    fun camposVacios_marcanErroresSinLlamarAlServidor() {
        val vm = RegistroViewModel(app, auth)

        vm.registrar()

        assertTrue(CampoUsuario.USUARIO in vm.estado.value.errores)
        assertTrue(CampoUsuario.CLAVE in vm.estado.value.errores)
        coVerify(exactly = 0) { auth.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun datosValidos_creanLaCuenta() {
        coEvery { auth.registrar("nueva", "Persona Nueva", "nueva@ejemplo.cl", "Clave1234", "Puente Alto") } returns
            Resultado.Exito(USUARIO_MARKETING)
        val vm = RegistroViewModel(app, auth)
        completar(vm)

        vm.registrar()

        assertTrue(vm.estado.value.registrado)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun errorDelServidor_seMuestraEnSuCampo() {
        coEvery { auth.registrar(any(), any(), any(), any(), any()) } returns
            Resultado.Error("Ese usuario ya existe", mapOf("usuario" to "Ese usuario ya existe"))
        val vm = RegistroViewModel(app, auth)
        completar(vm)

        vm.registrar()

        assertEquals("Ese usuario ya existe", vm.estado.value.errores[CampoUsuario.USUARIO])
        assertEquals("Ese usuario ya existe", vm.estado.value.errorGeneral)
        assertFalse(vm.estado.value.registrado)
    }

    @Test
    fun escribir_quitaElErrorDeEseCampoYSeAlternaLaClave() {
        val vm = RegistroViewModel(app, auth)
        vm.registrar()

        vm.onCambio(CampoUsuario.NOMBRE, "Persona")
        vm.onCambio(CampoUsuario.CODIGO, "123")
        vm.alternarClave()

        assertNull(vm.estado.value.errores[CampoUsuario.NOMBRE])
        assertTrue(CampoUsuario.CORREO in vm.estado.value.errores)
        assertTrue(vm.estado.value.mostrarClave)
    }
}
