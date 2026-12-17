package cl.ryodantech.amigodocente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun TutorialOverlay(
    pasoActual: Int,
    onFinish: () -> Unit,
    onAtras: () -> Unit,
    targetOffset: Offset,
    targetSize: Size,
) {
    val density = LocalDensity.current
    // Dentro de TutorialOverlay, antes del Surface:
    val alineacionTarjeta = if (pasoActual == 1) Alignment.TopCenter else Alignment.BottomCenter

    val pasos = listOf(
        Pair(
            "1. Tus Cursos",
            "Aquí verás los cursos que elegiste. Puedes tocar uno para comenzar a crear o revisar tus tablas de notas."
        ),
        Pair(
            "2. Añadir o Editar",
            "Usa el botón de abajo para añadir un curso nuevo. Mantén presionado el curso si quieres editar su nombre."
        ),
        Pair(
            "3. Configuración",
            "En la esquina superior derecha está el botón de ajustes. Allí puedes cambiar la exigencia de las notas, la nota mínima y otros ajustes."
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    // 1. Pintamos el fondo negro completo
                    drawRect(Color.Black.copy(alpha = 0.85f))
                    // 2. Borramos el hueco
                    if (targetSize.width > 0f && targetSize.height > 0f) {
                        val cornerRadiusPx = with(density) { 16.dp.toPx() }
                        drawRoundRect(
                            color = Color.Black,
                            topLeft = targetOffset,
                            size = targetSize,
                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                            style = androidx.compose.ui.graphics.drawscope.Fill,
                            blendMode = BlendMode.Clear
                        )
                    }
                }
        )

        // 2. Tarjeta con el texto
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .align(alineacionTarjeta)
                .fillMaxWidth()
                .systemBarsPadding()
                .wrapContentHeight(),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = pasos[pasoActual].first,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = pasos[pasoActual].second,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón Atrás (solo visible desde el paso 2)
                    if (pasoActual > 0) {
                        TextButton(onClick = { onAtras() }) {
                            Text("Atrás")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Text(
                        text = "Paso ${pasoActual + 1} de ${pasos.size}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Button(onClick = { onFinish() }) {
                        Text(if (pasoActual < 2) "Siguiente" else "¡Entendido!")
                    }
                }
            }
        }
    }
}