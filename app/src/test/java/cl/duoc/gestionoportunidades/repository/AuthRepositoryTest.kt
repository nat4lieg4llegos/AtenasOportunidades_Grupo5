package cl.duoc.gestionoportunidades.repository

import cl.duoc.gestionoportunidades.data.local.SesionManager
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.remote.LoginPeticion
import cl.duoc.gestionoportunidades.data.remote.PerfilPeticion
import cl.duoc.gestionoportunidades.data.remote.RecuperacionDto
import cl.duoc.gestionoportunidades.data.remote.RolPeticion
import cl.duoc.gestionoportunidades.data.remote.UsuarioDto
import cl.duoc.gestionoportunidades.data.remote.UsuariosApiService
import cl.duoc.gestionoportunidades.util.USUARIO_ADMIN
import cl.duoc.gestionoportunidades.util.USUARIO_DEMO
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthRepositoryTest {

    private val sesion: SesionManager = mockk(relaxed = true)
    private val api: UsuariosApiService = mockk()
    private val repo = AuthRepository(sesion, api)

    private val adminDto = UsuarioDto(
        id = 1, usuario = "admin", nombre = "Administración Demo", correo = "admin.demo@ejemplo.cl",
        rol = "ADMINISTRADOR", perfil = "Administrador", zona = "Región Metropolitana"
    )

    private fun errorHttp(codigo: Int, cuerpo: String = "{}") =
        HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))

    @Test
    fun loginConElServidor_guardaLaSesionConSuId() = runTest {
        coEvery { api.login(LoginPeticion("admin", "Atenas2026")) } returns adminDto

        val usuario = repo.iniciarSesion("  Admin ", "Atenas2026")

        assertEquals(1L, usuario?.id)
        assertEquals(Perfil.ADMINISTRADOR, usuario?.permisos)
        verify(exactly = 1) { sesion.guardar(usuario!!) }
    }

    @Test
    fun claveRechazadaPorElServidor_noUsaLasCuentasDePrueba() = runTest {
        coEvery { api.login(any()) } throws errorHttp(401)

        assertNull(repo.iniciarSesion("ejecutivo", "Atenas2026"))
        verify(exactly = 0) { sesion.guardar(any()) }
    }

    @Test
    fun sinConexion_entraConLasCuentasDePrueba() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        val usuario = repo.iniciarSesion("marketing", "Atenas2026")

        assertEquals("Marketing Demo", usuario?.nombre)
        assertEquals(0L, usuario?.id)
    }

    @Test
    fun sinConexionYClaveIncorrecta_devuelveNull() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        assertNull(repo.iniciarSesion("marketing", "OtraClave99"))
    }

    @Test
    fun errorInternoDelServidor_tambienUsaLasCuentasDePrueba() = runTest {
        coEvery { api.login(any()) } throws errorHttp(500)

        assertEquals("Administración Demo", repo.iniciarSesion("admin", "Atenas2026")?.nombre)
    }

    @Test
    fun registrar_devuelveLaCuentaCreada() = runTest {
        coEvery { api.registrar(any()) } returns adminDto.copy(id = 7, usuario = "nueva", perfil = "Equipo de marketing")

        val r = repo.registrar("Nueva ", "Persona Nueva", "NUEVA@ejemplo.cl", "ClaveSegura1", "Puente Alto")

        assertTrue(r is Resultado.Exito)
        assertEquals(7L, (r as Resultado.Exito).valor.id)
        coVerify { api.registrar(match { it.usuario == "nueva" && it.correo == "nueva@ejemplo.cl" }) }
    }

    @Test
    fun registrarDuplicado_traeElErrorPorCampo() = runTest {
        coEvery { api.registrar(any()) } throws errorHttp(
            400, """{"mensaje":"Ese usuario ya existe","errores":{"usuario":"Ese usuario ya existe"}}"""
        )

        val r = repo.registrar("admin", "Otra Persona", "otra@ejemplo.cl", "ClaveSegura1", "")

        assertEquals(Resultado.Error("Ese usuario ya existe", mapOf("usuario" to "Ese usuario ya existe")), r)
    }

    @Test
    fun registrarSinConexion_avisaQueElServidorNoResponde() = runTest {
        coEvery { api.registrar(any()) } throws IOException("sin red")

        assertEquals(Resultado.Error(AuthRepository.SIN_CONEXION), repo.registrar("nueva", "Persona", "a@b.cl", "Clave1234", ""))
    }

    @Test
    fun respuestaDeErrorQueNoEsJson_usaUnMensajeGenerico() = runTest {
        coEvery { api.registrar(any()) } throws errorHttp(502, "Bad gateway")

        assertEquals(Resultado.Error(AuthRepository.ERROR_GENERICO), repo.registrar("nueva", "Persona", "a@b.cl", "Clave1234", ""))
    }

    @Test
    fun recuperarYRestablecer_usanLosEndpointsDeAuth() = runTest {
        coEvery { api.recuperar(any()) } returns RecuperacionDto("Código generado", "123456")
        coEvery { api.restablecer(any()) } returns mapOf("mensaje" to "Contraseña actualizada")

        assertEquals(Resultado.Exito("123456"), repo.solicitarRecuperacion("Admin.Demo@Ejemplo.cl"))
        assertEquals(Resultado.Exito(Unit), repo.restablecerClave("admin.demo@ejemplo.cl", "123456", "NuevaClave22"))
        coVerify { api.recuperar(match { it.correo == "admin.demo@ejemplo.cl" }) }
    }

    @Test
    fun actualizarPerfil_sinSesion_noLlamaAlServidor() = runTest {
        every { sesion.usuarioActual() } returns null

        assertEquals(Resultado.Error(AuthRepository.SIN_SESION), repo.actualizarPerfil("Nombre", "a@b.cl", ""))
        coVerify(exactly = 0) { api.actualizarPerfil(any(), any()) }
    }

    @Test
    fun actualizarPerfil_conCuentaDePrueba_pideElServidor() = runTest {
        every { sesion.usuarioActual() } returns USUARIO_DEMO

        assertEquals(Resultado.Error(AuthRepository.SOLO_CON_SERVIDOR), repo.actualizarPerfil("Nombre", "a@b.cl", ""))
    }

    @Test
    fun actualizarPerfil_conElServidor_guardaLaSesionNueva() = runTest {
        every { sesion.usuarioActual() } returns USUARIO_ADMIN
        coEvery { api.actualizarPerfil(1, PerfilPeticion("Nombre Nuevo", "nuevo@ejemplo.cl", "Maipú")) } returns
            adminDto.copy(nombre = "Nombre Nuevo", correo = "nuevo@ejemplo.cl", zona = "Maipú")

        val r = repo.actualizarPerfil(" Nombre Nuevo ", "Nuevo@Ejemplo.cl", "Maipú")

        assertEquals("Nombre Nuevo", (r as Resultado.Exito).valor.nombre)
        verify { sesion.guardar(r.valor) }
    }

    @Test
    fun gestionDeUsuarios_listaCambiaRolYElimina() = runTest {
        coEvery { api.listar() } returns listOf(adminDto, adminDto.copy(id = 2, usuario = "ejecutivo", perfil = "Ejecutivo comercial"))
        coEvery { api.cambiarRol(2, RolPeticion("SUPERVISOR")) } returns adminDto.copy(id = 2, perfil = "Supervisor comercial")
        coEvery { api.eliminar(2) } returns Response.success(Unit)

        assertEquals(2, (repo.listarUsuarios() as Resultado.Exito).valor.size)
        assertEquals("Supervisor comercial", (repo.cambiarRol(2, Perfil.SUPERVISOR) as Resultado.Exito).valor.perfil)
        assertEquals(Resultado.Exito(Unit), repo.eliminarUsuario(2))
    }

    @Test
    fun eliminarConError_devuelveElMensajeDelServidor() = runTest {
        coEvery { api.eliminar(1) } returns Response.error(
            400, """{"mensaje":"No se puede eliminar al único administrador","errores":{}}""".toResponseBody("application/json".toMediaType())
        )

        assertEquals(Resultado.Error("No se puede eliminar al único administrador"), repo.eliminarUsuario(1))
    }

    @Test
    fun usuarioActualYCerrarSesion_usanElSesionManager() {
        every { sesion.usuarioActual() } returns USUARIO_DEMO

        assertEquals(USUARIO_DEMO, repo.usuarioActual())
        repo.cerrarSesion()
        verify(exactly = 1) { sesion.cerrar() }
    }
}
