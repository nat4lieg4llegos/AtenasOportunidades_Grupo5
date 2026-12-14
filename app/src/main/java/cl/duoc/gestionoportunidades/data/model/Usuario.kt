package cl.duoc.gestionoportunidades.data.model

data class Usuario(
    val usuario: String,
    val nombre: String,
    val perfil: String,
    val zona: String,
    val id: Long = 0,
    val correo: String = ""
) {
    val permisos: Perfil get() = Perfil.desde(perfil)
    val esCuentaDelServidor: Boolean get() = id > 0
}
