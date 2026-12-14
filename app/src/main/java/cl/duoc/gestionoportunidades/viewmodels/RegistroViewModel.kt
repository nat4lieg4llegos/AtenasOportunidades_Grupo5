package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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

data class RegistroUiState(
    val usuario: String = "",
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val zona: String = "",
    val mostrarClave: Boolean = false,
    val errores: Map<CampoUsuario, String> = emptyMap(),
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val registrado: Boolean = false
)

class RegistroViewModel @JvmOverloads constructor(
    app: Application,
    private val auth: AuthRepository = AppContainer.auth(app)
) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun onCambio(campo: CampoUsuario, valor: String) = _estado.update { s ->
        val nuevo = when (campo) {
            CampoUsuario.USUARIO -> s.copy(usuario = valor.trim())
            CampoUsuario.NOMBRE -> s.copy(nombre = valor)
            CampoUsuario.CORREO -> s.copy(correo = valor.trim())
            CampoUsuario.CLAVE -> s.copy(clave = valor)
            CampoUsuario.CONFIRMAR -> s.copy(confirmar = valor)
            CampoUsuario.ZONA -> s.copy(zona = valor)
            CampoUsuario.CODIGO -> s
        }
        nuevo.copy(errores = nuevo.errores - campo, errorGeneral = null)
    }

    fun alternarClave() = _estado.update { it.copy(mostrarClave = !it.mostrarClave) }

    fun registrar() {
        val s = _estado.value
        val validacion = ValidadorUsuario.validarRegistro(s.usuario, s.nombre, s.correo, s.clave, s.confirmar, s.zona)
        if (!validacion.esValido) {
            _estado.update { it.copy(errores = validacion.errores) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            when (val r = auth.registrar(s.usuario, s.nombre, s.correo, s.clave, s.zona)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, registrado = true) }
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, errorGeneral = r.mensaje, errores = erroresDelServidor(r.errores))
                }
            }
        }
    }
}
