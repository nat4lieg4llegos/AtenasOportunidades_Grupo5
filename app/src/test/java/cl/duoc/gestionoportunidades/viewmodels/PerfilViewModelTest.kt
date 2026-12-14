package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import cl.duoc.gestionoportunidades.util.ReglaDispatcherPrincipal
import cl.duoc.gestionoportunidades.util.USUARIO_ADMIN
import cl.duoc.gestionoportunidades.util.USUARIO_DEMO
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PerfilViewModelTest {

    @get:Rule
    val regla = ReglaDispatcherPrincipal()

    private val app: Application = mockk(relaxed = true)
    private val auth: AuthRepository = mockk()

    @Test
    fun alAbrir_cargaLosDatosDelUsuario() {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        val vm = PerfilViewModel(app, auth)

        assertEquals("Administración Demo", vm.estado.value.nombre)
        assertEquals("admin.demo@ejemplo.cl", vm.estado.value.correo)
        assertTrue(vm.estado.value.editable)
    }

    @Test
    fun cuentaSinConexion_noSePuedeEditar() {
        every { auth.usuarioActual() } returns USUARIO_DEMO
        val vm = PerfilViewModel(app, auth)

        vm.guardar()

        assertFalse(vm.estado.value.editable)
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun datosInvalidos_marcanErroresPorCampo() {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        val vm = PerfilViewModel(app, auth)
        vm.onCambio(CampoUsuario.NOMBRE, "")
        vm.onCambio(CampoUsuario.CORREO, "malo")

        vm.guardar()

        assertEquals(setOf(CampoUsuario.NOMBRE, CampoUsuario.CORREO), vm.estado.value.errores.keys)
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun guardar_actualizaElPerfilYAvisa() {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        coEvery { auth.actualizarPerfil("Nombre Nuevo", "admin.demo@ejemplo.cl", "Maipú") } returns
            Resultado.Exito(USUARIO_ADMIN.copy(nombre = "Nombre Nuevo", zona = "Maipú"))
        val vm = PerfilViewModel(app, auth)
        vm.onCambio(CampoUsuario.NOMBRE, "Nombre Nuevo")
        vm.onCambio(CampoUsuario.ZONA, "Maipú")
        vm.onCambio(CampoUsuario.CODIGO, "ignorado")

        vm.guardar()

        assertEquals("Nombre Nuevo", vm.estado.value.usuario?.nombre)
        assertEquals("Perfil actualizado", vm.estado.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.estado.value.mensaje)
    }

    @Test
    fun errorDelServidor_seMuestra() {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        coEvery { auth.actualizarPerfil(any(), any(), any()) } returns
            Resultado.Error("Ese correo ya está registrado", mapOf("correo" to "Ese correo ya está registrado"))
        val vm = PerfilViewModel(app, auth)

        vm.guardar()

        assertEquals("Ese correo ya está registrado", vm.estado.value.errorGeneral)
        assertEquals("Ese correo ya está registrado", vm.estado.value.errores[CampoUsuario.CORREO])
    }
}
