package cl.duoc.gestionoportunidades.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestionoportunidades.ui.components.AvisoError
import cl.duoc.gestionoportunidades.ui.components.BotonPrincipal
import cl.duoc.gestionoportunidades.ui.components.CampoTexto
import cl.duoc.gestionoportunidades.ui.components.FilaDato
import cl.duoc.gestionoportunidades.ui.components.Iniciales
import cl.duoc.gestionoportunidades.validacion.CampoUsuario
import cl.duoc.gestionoportunidades.viewmodels.PerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(alVolver: () -> Unit, vm: PerfilViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val err = estado.errores
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Iniciales(estado.usuario?.nombre.orEmpty())
                Text(estado.usuario?.nombre.orEmpty(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            }
            FilaDato("Usuario", estado.usuario?.usuario)
            FilaDato("Perfil", estado.usuario?.perfil)

            if (!estado.editable) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null)
                        Text(
                            "Entraste en modo sin conexión. Para editar tu perfil inicia sesión con el servidor de usuarios encendido.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }

            CampoTexto("Nombre completo", estado.nombre, { vm.onCambio(CampoUsuario.NOMBRE, it) }, Icons.Filled.Person,
                err[CampoUsuario.NOMBRE], obligatorio = true)
            CampoTexto("Correo", estado.correo, { vm.onCambio(CampoUsuario.CORREO, it) }, Icons.Filled.Email,
                err[CampoUsuario.CORREO], obligatorio = true, teclado = KeyboardType.Email)
            CampoTexto("Zona o comuna", estado.zona, { vm.onCambio(CampoUsuario.ZONA, it) }, Icons.Filled.LocationOn,
                err[CampoUsuario.ZONA])
            AvisoError(estado.errorGeneral)
            if (estado.editable) {
                BotonPrincipal("Guardar cambios", estado.cargando, vm::guardar)
            }
        }
    }
}
