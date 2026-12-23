package cl.ryodantech.amigodocente.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.ryodantech.amigodocente.database.EvaluacionEntity

@Composable
fun DialogoNuevaEvaluacion(
    nombreNivel: String,
    evaluacionAEditar: EvaluacionEntity? = null,
    onDismiss: () -> Unit,
    onGuardar: (String, Int) -> Unit
) {
    var nombre by remember(evaluacionAEditar) { mutableStateOf(evaluacionAEditar?.nombre ?: "") }
    var puntaje by remember(evaluacionAEditar) { mutableStateOf(evaluacionAEditar?.puntajeMaximo?.toString() ?: "") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (evaluacionAEditar == null) "Nueva Evaluación" else "Editar Evaluación") },
        text = {
            Column {
                Text(
                    text = "Nivel: $nombreNivel",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la evaluación (ej. Prueba Marzo)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = puntaje,
                    onValueChange = { puntaje = it },
                    label = { Text("Puntaje Máximo") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val p = puntaje.toIntOrNull() ?: 0
                    if (nombre.isNotBlank() && p > 0) {
                        onGuardar(nombre, p)
                        val mensaje = if (evaluacionAEditar == null) {
                            "Evaluación creada correctamente"
                        } else {
                            "Evaluación editada correctamente"
                        }
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Ingresa un nombre y un puntaje mayor a 0", Toast.LENGTH_SHORT).show()
                    }
                }
            ) { Text(if (evaluacionAEditar == null) "Guardar" else "Actualizar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}