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

data class RecuperarUiState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val mostrarClave: Boolean = false,
    val codigoDePrueba: String? = null,
    val errores: Map<CampoUsuario, String> = emptyMap(),
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
    val listo: Boolean = false
)

class RecuperarViewModel @JvmOverloads constructor(
    app: Application,
    private val auth: AuthRepository = AppContainer.auth(app)
) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado.asStateFlow()

    fun onCambio(campo: CampoUsuario, valor: String) = _estado.update { s ->
        val nuevo = when (campo) {
            CampoUsuario.CORREO -> s.copy(correo = valor.trim())
            CampoUsuario.CODIGO -> s.copy(codigo = valor.filter { it.isDigit() }.take(6))
            CampoUsuario.CLAVE -> s.copy(clave = valor)
            CampoUsuario.CONFIRMAR -> s.copy(confirmar = valor)
            else -> s
        }
        nuevo.copy(errores = nuevo.errores - campo, errorGeneral = null)
    }

    fun alternarClave() = _estado.update { it.copy(mostrarClave = !it.mostrarClave) }

    fun solicitarCodigo() {
        val s = _estado.value
        val validacion = ValidadorUsuario.validarCorreo(s.correo)
        if (!validacion.esValido) {
            _estado.update { it.copy(errores = validacion.errores) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            when (val r = auth.solicitarRecuperacion(s.correo)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, paso = 2, codigoDePrueba = r.valor) }
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, errorGeneral = r.mensaje, errores = erroresDelServidor(r.errores))
                }
            }
        }
    }

    fun restablecer() {
        val s = _estado.value
        val validacion = ValidadorUsuario.validarRestablecer(s.codigo, s.clave, s.confirmar)
        if (!validacion.esValido) {
            _estado.update { it.copy(errores = validacion.errores) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            when (val r = auth.restablecerClave(s.correo, s.codigo, s.clave)) {
                is Resultado.Exito -> _estado.update { it.copy(cargando = false, listo = true) }
                is Resultado.Error -> _estado.update {
                    it.copy(cargando = false, errorGeneral = r.mensaje, errores = erroresDelServidor(r.errores))
                }
            }
        }
    }

    fun volverAlCorreo() = _estado.update {
        it.copy(paso = 1, codigo = "", clave = "", confirmar = "", codigoDePrueba = null, errores = emptyMap(), errorGeneral = null)
    }
}
