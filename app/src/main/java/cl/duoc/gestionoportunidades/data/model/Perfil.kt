package cl.duoc.gestionoportunidades.data.model

enum class Perfil(
    val etiqueta: String,
    val puedeCrear: Boolean,
    val puedeEditar: Boolean,
    val puedeCambiarEstado: Boolean,
    val puedeEliminar: Boolean
) {
    EJECUTIVO("Ejecutivo comercial", puedeCrear = true, puedeEditar = true, puedeCambiarEstado = true, puedeEliminar = false),
    SUPERVISOR("Supervisor comercial", puedeCrear = true, puedeEditar = true, puedeCambiarEstado = true, puedeEliminar = true),
    MARKETING("Equipo de marketing", puedeCrear = false, puedeEditar = false, puedeCambiarEstado = false, puedeEliminar = false);

    companion object {
        fun desde(etiqueta: String?): Perfil = entries.firstOrNull { it.etiqueta == etiqueta } ?: MARKETING
    }
}
