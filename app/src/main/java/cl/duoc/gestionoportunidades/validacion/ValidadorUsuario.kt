package cl.duoc.gestionoportunidades.validacion

enum class CampoUsuario { USUARIO, NOMBRE, CORREO, CLAVE, CONFIRMAR, ZONA, CODIGO }

object ValidadorUsuario {
    const val MIN_CLAVE = 8
    private val USUARIO = Regex("^[a-zA-Z0-9._]+$")
    private val CODIGO = Regex("^\\d{6}$")

    fun validarRegistro(
        usuario: String,
        nombre: String,
        correo: String,
        clave: String,
        confirmar: String,
        zona: String
    ): ResultadoValidacion<CampoUsuario> {
        val e = mutableMapOf<CampoUsuario, String>()
        val u = usuario.trim()
        when {
            u.isEmpty() -> e[CampoUsuario.USUARIO] = "Ingresa un nombre de usuario"
            u.length < 4 || u.length > 30 -> e[CampoUsuario.USUARIO] = "El usuario debe tener entre 4 y 30 caracteres"
            !USUARIO.matches(u) -> e[CampoUsuario.USUARIO] = "Usa solo letras, números, punto o guion bajo"
        }
        validarDatosPersonales(nombre, correo, zona, e)
        validarClave(clave, confirmar, e)
        return ResultadoValidacion(e)
    }

    fun validarPerfil(nombre: String, correo: String, zona: String): ResultadoValidacion<CampoUsuario> {
        val e = mutableMapOf<CampoUsuario, String>()
        validarDatosPersonales(nombre, correo, zona, e)
        return ResultadoValidacion(e)
    }

    fun validarCorreo(correo: String): ResultadoValidacion<CampoUsuario> {
        val e = mutableMapOf<CampoUsuario, String>()
        revisarCorreo(correo, e)
        return ResultadoValidacion(e)
    }

    fun validarRestablecer(codigo: String, clave: String, confirmar: String): ResultadoValidacion<CampoUsuario> {
        val e = mutableMapOf<CampoUsuario, String>()
        when {
            codigo.isBlank() -> e[CampoUsuario.CODIGO] = "Ingresa el código que recibiste"
            !CODIGO.matches(codigo.trim()) -> e[CampoUsuario.CODIGO] = "El código tiene 6 dígitos"
        }
        validarClave(clave, confirmar, e)
        return ResultadoValidacion(e)
    }

    private fun validarDatosPersonales(nombre: String, correo: String, zona: String, e: MutableMap<CampoUsuario, String>) {
        val n = nombre.trim()
        when {
            n.isEmpty() -> e[CampoUsuario.NOMBRE] = "Ingresa tu nombre"
            n.length < 3 || n.length > 80 -> e[CampoUsuario.NOMBRE] = "El nombre debe tener entre 3 y 80 caracteres"
            !Reglas.nombrePersonaValido(n) -> e[CampoUsuario.NOMBRE] = "El nombre solo admite letras y espacios"
        }
        revisarCorreo(correo, e)
        if (zona.trim().length > 80) e[CampoUsuario.ZONA] = "La zona admite máximo 80 caracteres"
    }

    private fun revisarCorreo(correo: String, e: MutableMap<CampoUsuario, String>) {
        when {
            correo.isBlank() -> e[CampoUsuario.CORREO] = "Ingresa tu correo"
            !Reglas.correoValido(correo) -> e[CampoUsuario.CORREO] = "El correo no tiene un formato válido"
        }
    }

    private fun validarClave(clave: String, confirmar: String, e: MutableMap<CampoUsuario, String>) {
        when {
            clave.isEmpty() -> e[CampoUsuario.CLAVE] = "Ingresa una contraseña"
            clave.length < MIN_CLAVE -> e[CampoUsuario.CLAVE] = "La contraseña debe tener al menos $MIN_CLAVE caracteres"
            clave.none { it.isLetter() } || clave.none { it.isDigit() } ->
                e[CampoUsuario.CLAVE] = "La contraseña debe combinar letras y números"
        }
        when {
            confirmar.isEmpty() -> e[CampoUsuario.CONFIRMAR] = "Repite la contraseña"
            confirmar != clave -> e[CampoUsuario.CONFIRMAR] = "Las contraseñas no coinciden"
        }
    }
}

fun erroresDelServidor(errores: Map<String, String>): Map<CampoUsuario, String> =
    errores.mapNotNull { (campo, mensaje) ->
        val c = when (campo) {
            "usuario" -> CampoUsuario.USUARIO
            "nombre" -> CampoUsuario.NOMBRE
            "correo" -> CampoUsuario.CORREO
            "clave", "nuevaClave" -> CampoUsuario.CLAVE
            "zona" -> CampoUsuario.ZONA
            "codigo" -> CampoUsuario.CODIGO
            else -> null
        }
        c?.let { it to mensaje }
    }.toMap()
