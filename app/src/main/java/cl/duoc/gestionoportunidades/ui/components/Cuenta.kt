package cl.duoc.gestionoportunidades.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun CampoClave(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    error: String?,
    visible: Boolean,
    alAlternar: () -> Unit,
    ayuda: String? = null
) {
    CampoTexto(
        etiqueta = etiqueta,
        valor = valor,
        alCambiar = alCambiar,
        icono = Icons.Filled.Lock,
        error = error,
        obligatorio = true,
        ayuda = ayuda,
        teclado = KeyboardType.Password,
        transformacion = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        iconoFinal = {
            TextButton(onClick = alAlternar) { Text(if (visible) "Ocultar" else "Ver") }
        }
    )
}

@Composable
fun AvisoError(mensaje: String?) {
    AnimatedVisibility(visible = mensaje != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text(mensaje.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, cargando: Boolean, alPresionar: () -> Unit) {
    Button(onClick = alPresionar, enabled = !cargando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
        } else {
            Text(texto, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun TarjetaExito(titulo: String, detalle: String, textoBoton: String, alPresionar: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(48.dp))
            Text(titulo, style = MaterialTheme.typography.titleLarge)
            Text(detalle, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = alPresionar) { Text(textoBoton) }
        }
    }
}

@Composable
fun Iniciales(nombre: String, modifier: Modifier = Modifier) {
    val letras = nombre.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = modifier.size(72.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(letras.ifEmpty { "?" }, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}
