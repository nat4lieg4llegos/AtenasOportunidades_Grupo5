package cl.duoc.gestionoportunidades.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorUsuarioTest {

    @Test
    fun registroCompleto_esValido() {
        val r = ValidadorUsuario.validarRegistro("nueva.cuenta", "Persona Nueva", "nueva@ejemplo.cl", "Clave1234", "Clave1234", "Puente Alto")
        assertTrue(r.esValido)
    }

    @Test
    fun registroVacio_marcaTodosLosCamposObligatorios() {
        val r = ValidadorUsuario.validarRegistro("", "", "", "", "", "")
        assertEquals(
            setOf(CampoUsuario.USUARIO, CampoUsuario.NOMBRE, CampoUsuario.CORREO, CampoUsuario.CLAVE, CampoUsuario.CONFIRMAR),
            r.errores.keys
        )
    }

    @Test
    fun usuarioConEspaciosOCaracteresRaros_esRechazado() {
        val r = ValidadorUsuario.validarRegistro("mi usuario", "Persona", "a@b.cl", "Clave1234", "Clave1234", "")
        assertEquals("Usa solo letras, números, punto o guion bajo", r.error(CampoUsuario.USUARIO))
    }

    @Test
    fun claveSinNumeros_yConfirmacionDistinta_marcanSusErrores() {
        val r = ValidadorUsuario.validarRegistro("nueva", "Persona", "a@b.cl", "SoloLetras", "OtraCosa", "")
        assertEquals("La contraseña debe combinar letras y números", r.error(CampoUsuario.CLAVE))
        assertEquals("Las contraseñas no coinciden", r.error(CampoUsuario.CONFIRMAR))
    }

    @Test
    fun claveCorta_avisaElMinimo() {
        val r = ValidadorUsuario.validarRegistro("nueva", "Persona", "a@b.cl", "ab1", "ab1", "")
        assertEquals("La contraseña debe tener al menos 8 caracteres", r.error(CampoUsuario.CLAVE))
    }

    @Test
    fun perfil_revisaNombreCorreoYZona() {
        val r = ValidadorUsuario.validarPerfil("J4", "correo-malo", "x".repeat(81))
        assertEquals(setOf(CampoUsuario.NOMBRE, CampoUsuario.CORREO, CampoUsuario.ZONA), r.errores.keys)
    }

    @Test
    fun correoDeRecuperacion() {
        assertTrue(ValidadorUsuario.validarCorreo("admin.demo@ejemplo.cl").esValido)
        assertEquals("Ingresa tu correo", ValidadorUsuario.validarCorreo(" ").error(CampoUsuario.CORREO))
    }

    @Test
    fun restablecer_exigeCodigoDeSeisDigitos() {
        assertEquals("El código tiene 6 dígitos", ValidadorUsuario.validarRestablecer("123", "Clave1234", "Clave1234").error(CampoUsuario.CODIGO))
        assertTrue(ValidadorUsuario.validarRestablecer("123456", "Clave1234", "Clave1234").esValido)
    }

    @Test
    fun erroresDelServidor_seTraducenACampos() {
        val r = erroresDelServidor(mapOf("usuario" to "Ya existe", "nuevaClave" to "Corta", "otro" to "x"))
        assertEquals(mapOf(CampoUsuario.USUARIO to "Ya existe", CampoUsuario.CLAVE to "Corta"), r)
    }
}
