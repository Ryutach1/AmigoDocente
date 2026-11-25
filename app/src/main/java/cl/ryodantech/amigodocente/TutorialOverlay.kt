package cl.ryodantech.amigodocente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun TutorialOverlay(onFinish: () -> Unit) {
    var paso by remember { mutableStateOf(0) }

    val pasos = listOf(
        Pair("1. Tus Cursos 📚", "Aquí verás los cursos que elegiste. Puedes tocar uno para entrar a sus evaluaciones."),
        Pair("2. Añadir o Editar ➕", "Usa el botón de abajo para añadir un curso nuevo. Si mantienes presionada una tarjeta, puedes editar su nombre."),
        Pair("3. Configuración ⚙️", "Arriba a la derecha está el engranaje. Ahí puedes cambiar la exigencia de las notas o el modo oscuro.")
    )

    // Usamos un Dialog pero con propiedades especiales para que ocupe toda la pantalla
    Dialog(
        onDismissRequest = { /* No cerrar tocando afuera */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false, // <--- ESTO ES LA CLAVE
            dismissOnClickOutside = false,
            dismissOnBackPress = false
        )
    ) {
        // El fondo semitransparente
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f)),
            contentAlignment = Alignment.Center
        ) {
            // Tarjeta del tutorial (centrada)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .wrapContentHeight(),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = pasos[paso].first,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = pasos[paso].second,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Paso ${paso + 1} de ${pasos.size}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Button(
                            onClick = {
                                if (paso < pasos.size - 1) {
                                    paso++
                                } else {
                                    onFinish()
                                }
                            }
                        ) {
                            Text(if (paso < pasos.size - 1) "Siguiente" else "¡Entendido!")
                        }
                    }
                }
            }
        }
    }
}