package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.model.Usuario
import cl.duoc.gestionoportunidades.di.AppContainer
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val mensaje: String? = null,
    val idActual: Long = 0
)

class UsuariosViewModel @JvmOverloads constructor(
    app: Application,
    private val auth: AuthRepository = AppContainer.auth(app)
) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    private val esAdministrador: Boolean
        get() = auth.usuarioActual()?.permisos?.puedeGestionarUsuarios == true

    init {
        cargar()
    }

    fun cargar() {
        if (!esAdministrador) {
            _estado.update { it.copy(cargando = false, error = SIN_PERMISO) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, idActual = auth.usuarioActual()?.id ?: 0) }
            when (val r = auth.listarUsuarios()) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, usuarios = r.valor) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    fun cambiarRol(usuario: Usuario, perfil: Perfil) {
        if (!esAdministrador || usuario.permisos == perfil) return
        viewModelScope.launch {
            when (val r = auth.cambiarRol(usuario.id, perfil)) {
                is Resultado.Exito -> _estado.update { s ->
                    s.copy(
                        usuarios = s.usuarios.map { if (it.id == usuario.id) r.valor else it },
                        mensaje = "${r.valor.nombre} ahora es ${r.valor.perfil}"
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        if (!esAdministrador) return
        if (usuario.id == _estado.value.idActual) {
            _estado.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        viewModelScope.launch {
            when (val r = auth.eliminarUsuario(usuario.id)) {
                is Resultado.Exito -> _estado.update { s ->
                    s.copy(usuarios = s.usuarios.filterNot { it.id == usuario.id }, mensaje = "Cuenta de ${usuario.nombre} eliminada")
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }

    companion object {
        const val SIN_PERMISO = "Solo el administrador puede gestionar usuarios"
    }
}
