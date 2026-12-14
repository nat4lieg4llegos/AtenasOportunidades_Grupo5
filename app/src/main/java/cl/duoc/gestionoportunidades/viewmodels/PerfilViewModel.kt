package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestionoportunidades.data.model.Usuario
import cl.duoc.gestionoportunidades.di.AppContainer
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.Resultado
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import cl.duoc.gestionoportunidades.validacion.ValidadorUsuario
import cl.duoc.gestionoportunidades.validacion.erroresDelServidor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val usuario: Usuario? = null,
    val nombre: String = "",
    val correo: String = "",
    val zona: String = "",
    val editable: Boolean = false,
    val errores: Map<CampoUsuario, String> = emptyMap(),
    val errorGeneral: String? = null,
    val mensaje: String? = null,
    val cargando: Boolean = false
)

class PerfilViewModel @JvmOverloads constructor(
    app: Application,
    private val auth: AuthRepository = AppContainer.auth(app)
) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    init {
        val u = auth.usuarioActual()
        _estado.value = PerfilUiState(
            usuario = u,
            nombre = u?.nombre.orEmpty(),
            correo = u?.correo.orEmpty(),
            zona = u?.zona.orEmpty(),
            editable = u?.esCuentaDelServidor == true
        )
    }

    fun onCambio(campo: CampoUsuario, valor: String) = _estado.update { s ->
        val nuevo = when (campo) {
            CampoUsuario.NOMBRE -> s.copy(nombre = valor)
            CampoUsuario.CORREO -> s.copy(correo = valor.trim())
            CampoUsuario.ZONA -> s.copy(zona = valor)
            else -> s
        }
        nuevo.copy(errores = nuevo.errores - campo, errorGeneral = null)
    }

    fun guardar() {
        val s = _estado.value
        if (!s.editable) return
        val validacion = ValidadorUsuario.validarPerfil(s.nombre, s.correo, s.zona)
        if (!validacion.esValido) {
            _estado.update { it.copy(errores = validacion.errores) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            when (val r = auth.actualizarPerfil(s.nombre, s.correo, s.zona)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(cargando = false, usuario = r.valor, mensaje = "Perfil actualizado")
                }
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, errorGeneral = r.mensaje, errores = erroresDelServidor(r.errores))
                }
            }
        }
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
