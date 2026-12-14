package cl.duoc.gestionoportunidades.model

import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.util.USUARIO_ADMIN
import cl.duoc.gestionoportunidades.util.USUARIO_DEMO
import cl.duoc.gestionoportunidades.util.USUARIO_MARKETING
import cl.duoc.gestionoportunidades.util.USUARIO_SUPERVISOR
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfilTest {

    @Test
    fun administrador_esElUnicoQueGestionaUsuarios() {
        assertEquals(Perfil.ADMINISTRADOR, USUARIO_ADMIN.permisos)
        assertTrue(USUARIO_ADMIN.permisos.puedeGestionarUsuarios)
        assertFalse(USUARIO_SUPERVISOR.permisos.puedeGestionarUsuarios)
        assertFalse(USUARIO_DEMO.permisos.puedeGestionarUsuarios)
        assertFalse(USUARIO_MARKETING.permisos.puedeGestionarUsuarios)
    }

    @Test
    fun supervisor_puedeHacerTodo() {
        val p = USUARIO_SUPERVISOR.permisos
        assertEquals(Perfil.SUPERVISOR, p)
        assertTrue(p.puedeCrear && p.puedeEditar && p.puedeCambiarEstado && p.puedeEliminar)
    }

    @Test
    fun ejecutivo_gestionaPeroNoElimina() {
        val p = USUARIO_DEMO.permisos
        assertEquals(Perfil.EJECUTIVO, p)
        assertTrue(p.puedeCrear && p.puedeEditar && p.puedeCambiarEstado)
        assertFalse(p.puedeEliminar)
    }

    @Test
    fun marketing_soloConsulta() {
        val p = USUARIO_MARKETING.permisos
        assertEquals(Perfil.MARKETING, p)
        assertFalse(p.puedeCrear || p.puedeEditar || p.puedeCambiarEstado || p.puedeEliminar)
    }

    @Test
    fun perfilDesconocido_quedaConLosPermisosMinimos() {
        assertEquals(Perfil.MARKETING, Perfil.desde("Otro perfil"))
        assertEquals(Perfil.MARKETING, Perfil.desde(null))
    }
}
