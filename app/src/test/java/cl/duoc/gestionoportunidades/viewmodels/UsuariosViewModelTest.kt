package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import cl.duoc.gestionoportunidades.util.ReglaDispatcherPrincipal
import cl.duoc.gestionoportunidades.util.USUARIO_ADMIN
import cl.duoc.gestionoportunidades.util.USUARIO_SUPERVISOR
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {

    @get:Rule
    val regla = ReglaDispatcherPrincipal()

    private val app: Application = mockk(relaxed = true)
    private val auth: AuthRepository = mockk()

    private val ejecutiva = USUARIO_ADMIN.copy(id = 2, usuario = "ejecutivo", nombre = "Ejecutiva Demo", perfil = Perfil.EJECUTIVO.etiqueta)

    private fun comoAdmin(): UsuariosViewModel {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        coEvery { auth.listarUsuarios() } returns Resultado.Exito(listOf(USUARIO_ADMIN, ejecutiva))
        return UsuariosViewModel(app, auth)
    }

    @Test
    fun quienNoEsAdministrador_noVeLaLista() {
        every { auth.usuarioActual() } returns USUARIO_SUPERVISOR
        val vm = UsuariosViewModel(app, auth)

        assertEquals(UsuariosViewModel.SIN_PERMISO, vm.estado.value.error)
        coVerify(exactly = 0) { auth.listarUsuarios() }
    }

    @Test
    fun administrador_cargaLosUsuarios() {
        val vm = comoAdmin()

        assertEquals(2, vm.estado.value.usuarios.size)
        assertEquals(1L, vm.estado.value.idActual)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun errorAlListar_muestraElMensaje() {
        every { auth.usuarioActual() } returns USUARIO_ADMIN
        coEvery { auth.listarUsuarios() } returns Resultado.Error(AuthRepository.SIN_CONEXION)
        val vm = UsuariosViewModel(app, auth)

        assertEquals(AuthRepository.SIN_CONEXION, vm.estado.value.error)
    }

    @Test
    fun cambiarRol_actualizaLaListaYAvisa() {
        val vm = comoAdmin()
        coEvery { auth.cambiarRol(2, Perfil.SUPERVISOR) } returns Resultado.Exito(ejecutiva.copy(perfil = Perfil.SUPERVISOR.etiqueta))

        vm.cambiarRol(ejecutiva, Perfil.SUPERVISOR)

        assertEquals(Perfil.SUPERVISOR, vm.estado.value.usuarios.first { it.id == 2L }.permisos)
        assertEquals("Ejecutiva Demo ahora es Supervisor comercial", vm.estado.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.estado.value.mensaje)
    }

    @Test
    fun cambiarAlMismoRol_noLlamaAlServidor_yLosErroresSeMuestran() {
        val vm = comoAdmin()
        coEvery { auth.cambiarRol(2, Perfil.MARKETING) } returns Resultado.Error("Sin conexión")

        vm.cambiarRol(ejecutiva, Perfil.EJECUTIVO)
        coVerify(exactly = 0) { auth.cambiarRol(any(), any()) }

        vm.cambiarRol(ejecutiva, Perfil.MARKETING)
        assertEquals("Sin conexión", vm.estado.value.mensaje)
    }

    @Test
    fun noSePuedeEliminarLaPropiaCuenta() {
        val vm = comoAdmin()

        vm.eliminar(USUARIO_ADMIN)

        assertEquals("No puedes eliminar tu propia cuenta", vm.estado.value.mensaje)
        coVerify(exactly = 0) { auth.eliminarUsuario(any()) }
    }

    @Test
    fun eliminarOtraCuenta_laQuitaDeLaLista() {
        val vm = comoAdmin()
        coEvery { auth.eliminarUsuario(2) } returns Resultado.Exito(Unit)

        vm.eliminar(ejecutiva)

        assertEquals(listOf(USUARIO_ADMIN), vm.estado.value.usuarios)
    }

    @Test
    fun errorAlEliminar_seInforma() {
        val vm = comoAdmin()
        coEvery { auth.eliminarUsuario(2) } returns Resultado.Error("No se pudo eliminar")

        vm.eliminar(ejecutiva)

        assertEquals("No se pudo eliminar", vm.estado.value.mensaje)
        assertEquals(2, vm.estado.value.usuarios.size)
    }
}
