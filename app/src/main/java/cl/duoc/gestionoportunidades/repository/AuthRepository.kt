package cl.duoc.gestionoportunidades.repository

import cl.duoc.gestionoportunidades.data.local.SesionManager
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.model.Usuario

class AuthRepository(private val sesion: SesionManager) {
    private data class Cuenta(val clave: String, val usuario: Usuario)

    private val cuentas = mapOf(
        "ejecutivo" to Cuenta("Atenas2026", Usuario("ejecutivo", "Ejecutiva Demo", Perfil.EJECUTIVO.etiqueta, "Santiago Sur")),
        "supervisor" to Cuenta("Atenas2026", Usuario("supervisor", "Supervisor Demo", Perfil.SUPERVISOR.etiqueta, "Región Metropolitana")),
        "marketing" to Cuenta("Atenas2026", Usuario("marketing", "Marketing Demo", Perfil.MARKETING.etiqueta, "Región Metropolitana"))
    )

    fun iniciarSesion(usuario: String, contrasena: String): Usuario? {
        val cuenta = cuentas[usuario.trim().lowercase()] ?: return null
        if (cuenta.clave != contrasena) return null
        sesion.guardar(cuenta.usuario)
        return cuenta.usuario
    }

    fun usuarioActual(): Usuario? = sesion.usuarioActual()

    fun cerrarSesion() = sesion.cerrar()
}
