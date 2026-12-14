package cl.duoc.gestionoportunidades.repository

import cl.duoc.gestionoportunidades.data.local.SesionManager
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.model.Usuario
import cl.duoc.gestionoportunidades.data.remote.LoginPeticion
import cl.duoc.gestionoportunidades.data.remote.PerfilPeticion
import cl.duoc.gestionoportunidades.data.remote.RecuperarPeticion
import cl.duoc.gestionoportunidades.data.remote.RegistroPeticion
import cl.duoc.gestionoportunidades.data.remote.RestablecerPeticion
import cl.duoc.gestionoportunidades.data.remote.RolPeticion
import cl.duoc.gestionoportunidades.data.remote.UsuariosApiService
import cl.duoc.gestionoportunidades.data.remote.aUsuario
import com.google.gson.JsonParser
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

class AuthRepository(
    private val sesion: SesionManager,
    private val api: UsuariosApiService
) {
    private data class Cuenta(val clave: String, val usuario: Usuario)

    private val cuentasSinConexion = mapOf(
        "admin" to Cuenta(CLAVE_DEMO, Usuario("admin", "Administración Demo", Perfil.ADMINISTRADOR.etiqueta, "Región Metropolitana")),
        "supervisor" to Cuenta(CLAVE_DEMO, Usuario("supervisor", "Supervisor Demo", Perfil.SUPERVISOR.etiqueta, "Región Metropolitana")),
        "ejecutivo" to Cuenta(CLAVE_DEMO, Usuario("ejecutivo", "Ejecutiva Demo", Perfil.EJECUTIVO.etiqueta, "Santiago Sur")),
        "marketing" to Cuenta(CLAVE_DEMO, Usuario("marketing", "Marketing Demo", Perfil.MARKETING.etiqueta, "Región Metropolitana"))
    )

    suspend fun iniciarSesion(usuario: String, contrasena: String): Usuario? {
        val nombre = usuario.trim().lowercase()
        val encontrado = try {
            api.login(LoginPeticion(nombre, contrasena)).aUsuario()
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401) null else cuentaSinConexion(nombre, contrasena)
        } catch (e: IOException) {
            cuentaSinConexion(nombre, contrasena)
        }
        encontrado?.let { sesion.guardar(it) }
        return encontrado
    }

    suspend fun registrar(usuario: String, nombre: String, correo: String, clave: String, zona: String): Resultado<Usuario> =
        llamar {
            api.registrar(RegistroPeticion(usuario.trim().lowercase(), nombre.trim(), correo.trim().lowercase(), clave, zona.trim())).aUsuario()
        }

    suspend fun solicitarRecuperacion(correo: String): Resultado<String> =
        llamar { api.recuperar(RecuperarPeticion(correo.trim().lowercase())).codigo.orEmpty() }

    suspend fun restablecerClave(correo: String, codigo: String, nuevaClave: String): Resultado<Unit> =
        llamar { api.restablecer(RestablecerPeticion(correo.trim().lowercase(), codigo.trim(), nuevaClave)); Unit }

    suspend fun actualizarPerfil(nombre: String, correo: String, zona: String): Resultado<Usuario> {
        val actual = usuarioActual() ?: return Resultado.Error(SIN_SESION)
        if (!actual.esCuentaDelServidor) return Resultado.Error(SOLO_CON_SERVIDOR)
        val resultado = llamar {
            api.actualizarPerfil(actual.id, PerfilPeticion(nombre.trim(), correo.trim().lowercase(), zona.trim())).aUsuario()
        }
        if (resultado is Resultado.Exito) sesion.guardar(resultado.valor)
        return resultado
    }

    suspend fun listarUsuarios(): Resultado<List<Usuario>> =
        llamar { api.listar().map { it.aUsuario() } }

    suspend fun cambiarRol(id: Long, perfil: Perfil): Resultado<Usuario> =
        llamar { api.cambiarRol(id, RolPeticion(perfil.name)).aUsuario() }

    suspend fun eliminarUsuario(id: Long): Resultado<Unit> = llamar {
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        Unit
    }

    fun usuarioActual(): Usuario? = sesion.usuarioActual()

    fun cerrarSesion() = sesion.cerrar()

    private fun cuentaSinConexion(usuario: String, clave: String): Usuario? =
        cuentasSinConexion[usuario]?.takeIf { it.clave == clave }?.usuario

    private suspend fun <T> llamar(bloque: suspend () -> T): Resultado<T> = try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        errorDelServidor(e)
    } catch (e: IOException) {
        Resultado.Error(SIN_CONEXION)
    }

    private fun errorDelServidor(e: HttpException): Resultado.Error = try {
        val cuerpo = JsonParser.parseString(e.response()?.errorBody()?.string().orEmpty()).asJsonObject
        val errores = cuerpo.getAsJsonObject("errores")?.entrySet()?.associate { it.key to it.value.asString }.orEmpty()
        Resultado.Error(cuerpo.get("mensaje")?.asString ?: ERROR_GENERICO, errores)
    } catch (ex: Exception) {
        Resultado.Error(ERROR_GENERICO)
    }

    companion object {
        const val CLAVE_DEMO = "Atenas2026"
        const val SIN_CONEXION = "Sin conexión con el servidor de usuarios. Revisa que usuarios-api esté encendido."
        const val SIN_SESION = "No hay una sesión iniciada"
        const val SOLO_CON_SERVIDOR = "Para editar tu perfil inicia sesión con el servidor de usuarios encendido"
        const val ERROR_GENERICO = "El servidor no pudo procesar la solicitud"
    }
}
