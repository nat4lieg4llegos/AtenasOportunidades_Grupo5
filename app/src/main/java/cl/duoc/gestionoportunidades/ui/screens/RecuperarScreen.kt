package cl.duoc.gestionoportunidades.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import cl.duoc.gestionoportunidades.viewmodels.RecuperarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(alVolver: () -> Unit, vm: RecuperarViewModel = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val err = estado.errores
    val pantalla = when {
        estado.listo -> 3
        else -> estado.paso
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") } }
            )
        }
    ) { padding ->
        AnimatedContent(
            targetState = pantalla,
            transitionSpec = { (slideInHorizontally { it / 2 } + fadeIn()) togetherWith fadeOut() },
            label = "pasoRecuperacion",
            modifier = Modifier.fillMaxSize().padding(padding)
        ) { paso ->
            Column(
                Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (paso) {
                    1 -> {
                        Text("Paso 1 de 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Escribe el correo de tu cuenta y te generamos un código para crear una contraseña nueva.")
                        CampoTexto("Correo", estado.correo, { vm.onCambio(CampoUsuario.CORREO, it) }, Icons.Filled.Email,
                            err[CampoUsuario.CORREO], obligatorio = true, teclado = KeyboardType.Email)
                        AvisoError(estado.errorGeneral)
                        BotonPrincipal("Enviar código", estado.cargando, vm::solicitarCodigo)
                    }
                    2 -> {
                        Text("Paso 2 de 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        estado.codigoDePrueba?.let { codigo ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Info, contentDescription = null)
                                    Column(Modifier.padding(start = 12.dp)) {
                                        Text("Código de prueba: $codigo", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "En un sistema real llegaría a ${estado.correo}. Vence en 15 minutos.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        CampoTexto("Código de 6 dígitos", estado.codigo, { vm.onCambio(CampoUsuario.CODIGO, it) }, Icons.Filled.Lock,
                            err[CampoUsuario.CODIGO], obligatorio = true, teclado = KeyboardType.Number)
                        CampoClave("Contraseña nueva", estado.clave, { vm.onCambio(CampoUsuario.CLAVE, it) }, err[CampoUsuario.CLAVE],
                            estado.mostrarClave, vm::alternarClave, ayuda = "Mínimo ${ValidadorUsuario.MIN_CLAVE} caracteres, con letras y números")
                        CampoClave("Repetir contraseña", estado.confirmar, { vm.onCambio(CampoUsuario.CONFIRMAR, it) }, err[CampoUsuario.CONFIRMAR],
                            estado.mostrarClave, vm::alternarClave)
                        AvisoError(estado.errorGeneral)
                        BotonPrincipal("Cambiar contraseña", estado.cargando, vm::restablecer)
                        TextButton(onClick = vm::volverAlCorreo) { Text("Usar otro correo") }
                    }
                    else -> TarjetaExito(
                        titulo = "Contraseña actualizada",
                        detalle = "Ya puedes entrar con tu contraseña nueva.",
                        textoBoton = "Volver a iniciar sesión",
                        alPresionar = alVolver
                    )
                }
            }
        }
    }
}
