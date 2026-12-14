package cl.duoc.gestionoportunidades.data.remote

import cl.duoc.gestionoportunidades.data.model.Usuario

data class UsuarioDto(
    val id: Long? = null,
    val usuario: String? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val rol: String? = null,
    val perfil: String? = null,
    val zona: String? = null
)

data class LoginPeticion(val usuario: String, val clave: String)

data class RegistroPeticion(val usuario: String, val nombre: String, val correo: String, val clave: String, val zona: String)

data class RecuperarPeticion(val correo: String)

data class RestablecerPeticion(val correo: String, val codigo: String, val nuevaClave: String)

data class PerfilPeticion(val nombre: String, val correo: String, val zona: String)

data class RolPeticion(val rol: String)

data class RecuperacionDto(val mensaje: String? = null, val codigo: String? = null)

fun UsuarioDto.aUsuario(): Usuario = Usuario(
    usuario = usuario.orEmpty(),
    nombre = nombre.orEmpty(),
    perfil = perfil.orEmpty(),
    zona = zona.orEmpty(),
    id = id ?: 0L,
    correo = correo.orEmpty()
)
