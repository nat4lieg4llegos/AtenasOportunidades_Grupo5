package cl.duoc.gestionoportunidades.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.gestionoportunidades.data.model.Perfil
import cl.duoc.gestionoportunidades.data.model.Usuario
import cl.duoc.gestionoportunidades.ui.components.Iniciales
import cl.duoc.gestionoportunidades.viewmodels.UsuariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(alVolver: () -> Unit, vm: UsuariosViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let { snackbar.showSnackbar(it); vm.mensajeMostrado() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Usuarios y roles") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") } },
                actions = { IconButton(onClick = vm::cargar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        when {
            estado.cargando -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            estado.error != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(estado.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::cargar, modifier = Modifier.padding(top = 12.dp)) { Text("Reintentar") }
            }
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${estado.usuarios.size} cuentas. Cambia el rol para dar o quitar privilegios.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(estado.usuarios, key = { it.id }) { u ->
                    TarjetaUsuario(
                        usuario = u,
                        esUnoMismo = u.id == estado.idActual,
                        alCambiarRol = { perfil -> vm.cambiarRol(u, perfil) },
                        alEliminar = { porEliminar = u }
                    )
                }
            }
        }
    }

    porEliminar?.let { u ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar cuenta") },
            text = { Text("¿Eliminar la cuenta de ${u.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { vm.eliminar(u); porEliminar = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esUnoMismo: Boolean,
    alCambiarRol: (Perfil) -> Unit,
    alEliminar: () -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Iniciales(usuario.nombre)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(if (esUnoMismo) "${usuario.nombre} (tú)" else usuario.nombre, style = MaterialTheme.typography.titleMedium)
                    Text("${usuario.usuario} · ${usuario.correo}", style = MaterialTheme.typography.bodySmall)
                }
                if (!esUnoMismo) {
                    IconButton(onClick = alEliminar) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${usuario.nombre}") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(usuario.perfil) })
                Box {
                    OutlinedButton(onClick = { menu = true }, enabled = !esUnoMismo) {
                        Text("Cambiar rol")
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        Perfil.entries.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.etiqueta) },
                                enabled = p != usuario.permisos,
                                onClick = { menu = false; alCambiarRol(p) }
                            )
                        }
                    }
                }
            }
        }
    }
}
