package cl.duoc.gestionoportunidades.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestionoportunidades.data.model.Oportunidad
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.model.Seguimiento
import cl.duoc.gestionoportunidades.di.AppContainer
import cl.duoc.gestionoportunidades.repository.AuthRepository
import cl.duoc.gestionoportunidades.repository.OportunidadRepository
import cl.duoc.gestionoportunidades.nativo.Recordatorios
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleUiState(
    val oportunidad: Oportunidad? = null,
    val seguimientos: List<Seguimiento> = emptyList(),
    val cargando: Boolean = true,
    val eliminada: Boolean = false,
    val mensaje: String? = null,
    val permisos: Perfil = Perfil.MARKETING
)

class DetalleViewModel @JvmOverloads constructor(
    app: Application,
    private val repo: OportunidadRepository = AppContainer.oportunidades(app),
    private val auth: AuthRepository = AppContainer.auth(app)
) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow(DetalleUiState())
    val estado: StateFlow<DetalleUiState> = _estado.asStateFlow()
    private var observacion: Job? = null

    init {
        _estado.update { it.copy(permisos = Perfil.desde(auth.usuarioActual()?.perfil)) }
    }

    fun cargar(id: Long) {
        if (observacion != null) return
        observacion = viewModelScope.launch {
            repo.oportunidades.collect { lista ->
                if (_estado.value.eliminada) return@collect
                val o = lista.firstOrNull { it.id == id } ?: repo.obtener(id)
                val historial = if (o != null) repo.seguimientos(id) else emptyList()
                _estado.update { it.copy(oportunidad = o, seguimientos = historial, cargando = false) }
            }
        }
    }

    fun cambiarEstado(nuevo: String) {
        if (!_estado.value.permisos.puedeCambiarEstado) return
        val o = _estado.value.oportunidad ?: return
        viewModelScope.launch {
            repo.cambiarEstado(o, nuevo, responsable = auth.usuarioActual()?.nombre ?: o.responsable)
            _estado.update { it.copy(mensaje = "Estado actualizado a \"$nuevo\"") }
        }
    }

    fun eliminar() {
        if (!_estado.value.permisos.puedeEliminar) return
        val o = _estado.value.oportunidad ?: return
        viewModelScope.launch {
            _estado.update { it.copy(eliminada = true) }
            repo.eliminar(o)
        }
    }

    fun probarRecordatorio() {
        val o = _estado.value.oportunidad ?: return
        val app = getApplication<Application>()
        if (!Recordatorios.tienePermiso(app)) {
            permisoNotificacionDenegado()
            return
        }
        Recordatorios.crearCanal(app)
        Recordatorios.programarPrueba(
            app, o.id,
            titulo = "Seguimiento: ${o.nombre}",
            texto = "Recuerda contactar a ${o.organizacion}. Estado actual: ${o.estado}."
        )
        _estado.update { it.copy(mensaje = "Recordatorio programado: llegará en 10 segundos") }
    }

    fun permisoNotificacionDenegado() = _estado.update {
        it.copy(mensaje = "Sin permiso de notificaciones: los recordatorios se verán solo en el panel de alertas")
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
