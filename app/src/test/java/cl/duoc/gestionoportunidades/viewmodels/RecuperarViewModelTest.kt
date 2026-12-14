package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import cl.duoc.gestionoportunidades.util.ReglaDispatcherPrincipal
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RecuperarViewModelTest {

    @get:Rule
    val regla = ReglaDispatcherPrincipal()

    private val app: Application = mockk(relaxed = true)
    private val auth: AuthRepository = mockk()

    private fun enPaso2(): RecuperarViewModel {
        coEvery { auth.solicitarRecuperacion("admin.demo@ejemplo.cl") } returns Resultado.Exito("123456")
        val vm = RecuperarViewModel(app, auth)
        vm.onCambio(CampoUsuario.CORREO, "admin.demo@ejemplo.cl")
        vm.solicitarCodigo()
        return vm
    }

    @Test
    fun correoInvalido_noPideCodigo() {
        val vm = RecuperarViewModel(app, auth)
        vm.onCambio(CampoUsuario.CORREO, "no-es-correo")

        vm.solicitarCodigo()

        assertEquals("El correo no tiene un formato válido", vm.estado.value.errores[CampoUsuario.CORREO])
        coVerify(exactly = 0) { auth.solicitarRecuperacion(any()) }
    }

    @Test
    fun correoValido_pasaAlPaso2ConElCodigoDePrueba() {
        val vm = enPaso2()

        assertEquals(2, vm.estado.value.paso)
        assertEquals("123456", vm.estado.value.codigoDePrueba)
    }

    @Test
    fun correoQueNoExiste_muestraElError() {
        coEvery { auth.solicitarRecuperacion(any()) } returns
            Resultado.Error("No hay una cuenta con ese correo", mapOf("correo" to "No hay una cuenta con ese correo"))
        val vm = RecuperarViewModel(app, auth)
        vm.onCambio(CampoUsuario.CORREO, "nadie@ejemplo.cl")

        vm.solicitarCodigo()

        assertEquals(1, vm.estado.value.paso)
        assertEquals("No hay una cuenta con ese correo", vm.estado.value.errores[CampoUsuario.CORREO])
    }

    @Test
    fun codigoYClaveValidos_restablecenLaContrasena() {
        coEvery { auth.restablecerClave("admin.demo@ejemplo.cl", "123456", "NuevaClave22") } returns Resultado.Exito(Unit)
        val vm = enPaso2()
        vm.onCambio(CampoUsuario.CODIGO, "12a3456789")
        vm.onCambio(CampoUsuario.CLAVE, "NuevaClave22")
        vm.onCambio(CampoUsuario.CONFIRMAR, "NuevaClave22")

        vm.restablecer()

        assertEquals("123456", vm.estado.value.codigo)
        assertTrue(vm.estado.value.listo)
    }

    @Test
    fun codigoIncorrecto_seMarcaEnElCampo() {
        coEvery { auth.restablecerClave(any(), any(), any()) } returns
            Resultado.Error("El código no es válido o ya venció", mapOf("codigo" to "El código no es válido o ya venció"))
        val vm = enPaso2()
        vm.onCambio(CampoUsuario.CODIGO, "000000")
        vm.onCambio(CampoUsuario.CLAVE, "NuevaClave22")
        vm.onCambio(CampoUsuario.CONFIRMAR, "NuevaClave22")

        vm.restablecer()

        assertEquals("El código no es válido o ya venció", vm.estado.value.errores[CampoUsuario.CODIGO])
    }

    @Test
    fun formularioIncompleto_noLlamaAlServidor_yVolverReiniciaElPaso() {
        val vm = enPaso2()

        vm.restablecer()
        assertTrue(CampoUsuario.CODIGO in vm.estado.value.errores)
        coVerify(exactly = 0) { auth.restablecerClave(any(), any(), any()) }

        vm.alternarClave()
        vm.volverAlCorreo()
        assertEquals(1, vm.estado.value.paso)
        assertNull(vm.estado.value.codigoDePrueba)
    }
}
