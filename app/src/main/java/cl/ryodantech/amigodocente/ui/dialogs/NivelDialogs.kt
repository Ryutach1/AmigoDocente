package cl.ryodantech.amigodocente.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import cl.ryodantech.amigodocente.database.NivelEntity

@Composable
fun DialogoNuevoNivel(
    onDismiss: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Nivel") },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Ej: 3° Medio C, 8° Básico") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (nombre.isNotBlank()) {
                    onGuardar(nombre)
                    Toast.makeText(context, "Curso añadido correctamente", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Agregar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun DialogoEditarNivel(
    nivelActual: NivelEntity,
    onDismiss: () -> Unit,
    onGuardar: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(nivelActual.nombre) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Nombre del Curso") },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre (ej. 3° Medio A)") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val trimNombre = nombre.trim()
                if (trimNombre.isNotBlank() && trimNombre != nivelActual.nombre) {
                    onGuardar(trimNombre)
                } else if (trimNombre.isBlank()) {
                    Toast.makeText(context, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "El nombre no ha cambiado", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}