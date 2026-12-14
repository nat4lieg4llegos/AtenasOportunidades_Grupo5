package cl.duoc.gestionoportunidades.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestionoportunidades.ui.components.AvisoError
import cl.duoc.gestionoportunidades.ui.components.BotonPrincipal
import cl.duoc.gestionoportunidades.ui.components.CampoClave
import cl.duoc.gestionoportunidades.ui.components.CampoTexto
import cl.duoc.gestionoportunidades.ui.components.TarjetaExito
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import cl.duoc.gestionoportunidades.validacion.ValidadorUsuario
import cl.duoc.gestionoportunidades.viewmodels.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(alVolver: () -> Unit, vm: RegistroViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val err = estado.errores

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(visible = estado.registrado, enter = fadeIn() + scaleIn()) {
                TarjetaExito(
                    titulo = "Cuenta creada",
                    detalle = "Ya puedes iniciar sesión. Tu cuenta parte con el perfil Equipo de marketing; el administrador puede cambiarlo.",
                    textoBoton = "Ir a iniciar sesión",
                    alPresionar = alVolver
                )
            }
            if (!estado.registrado) {
                Text(
                    "Los campos con * son obligatorios. Usa solo datos ficticios.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CampoTexto("Usuario", estado.usuario, { vm.onCambio(CampoUsuario.USUARIO, it) }, Icons.Filled.AccountCircle,
                    err[CampoUsuario.USUARIO], obligatorio = true, ayuda = "Entre 4 y 30 caracteres, sin espacios")
                CampoTexto("Nombre completo", estado.nombre, { vm.onCambio(CampoUsuario.NOMBRE, it) }, Icons.Filled.Person,
                    err[CampoUsuario.NOMBRE], obligatorio = true)
                CampoTexto("Correo", estado.correo, { vm.onCambio(CampoUsuario.CORREO, it) }, Icons.Filled.Email,
                    err[CampoUsuario.CORREO], obligatorio = true, teclado = KeyboardType.Email)
                CampoTexto("Zona o comuna", estado.zona, { vm.onCambio(CampoUsuario.ZONA, it) }, Icons.Filled.LocationOn,
                    err[CampoUsuario.ZONA])
                CampoClave("Contraseña", estado.clave, { vm.onCambio(CampoUsuario.CLAVE, it) }, err[CampoUsuario.CLAVE],
                    estado.mostrarClave, vm::alternarClave, ayuda = "Mínimo ${ValidadorUsuario.MIN_CLAVE} caracteres, con letras y números")
                CampoClave("Repetir contraseña", estado.confirmar, { vm.onCambio(CampoUsuario.CONFIRMAR, it) }, err[CampoUsuario.CONFIRMAR],
                    estado.mostrarClave, vm::alternarClave)
                AvisoError(estado.errorGeneral)
                BotonPrincipal("Registrarme", estado.cargando, vm::registrar)
            }
        }
    }
}
