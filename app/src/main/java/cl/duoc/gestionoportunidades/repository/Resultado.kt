package cl.duoc.gestionoportunidades.repository

sealed class Resultado<out T> {
    data class Exito<out T>(val valor: T) : Resultado<T>()

    data class Error(val mensaje: String, val errores: Map<String, String> = emptyMap()) : Resultado<Nothing>()
}
