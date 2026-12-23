package cl.ryodantech.amigodocente.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cl.ryodantech.amigodocente.database.EvaluacionEntity
import cl.ryodantech.amigodocente.viewmodels.ConfiguracionViewModel

@Composable
fun DialogoTablaNotas(
    evaluacion: EvaluacionEntity,
    configViewModel: ConfiguracionViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val configState by configViewModel.configuracion.collectAsState()

    LaunchedEffect(Unit) {
        configViewModel.cargarConfiguracion()
    }

    if (configState == null) {
        Dialog(onDismissRequest = onDismiss) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(32.dp),
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
        return
    }

    val configEntity = configState!!

    val configModel = cl.ryodantech.amigodocente.models.ConfiguracionUTP().apply {
        this.exigencia = configEntity.exigencia
        this.notaMinima = configEntity.notaMinima
        this.notaMaxima = configEntity.notaMaxima
        this.notaAprobacion = configEntity.notaAprobacion
    }

    val evalModel = cl.ryodantech.amigodocente.models.Evaluacion().apply {
        this.id = evaluacion.id
        this.nombre = evaluacion.nombre
        this.puntajeMaximo = evaluacion.puntajeMaximo
    }

    val tabla = cl.ryodantech.amigodocente.services.GeneradorTablaService.generar(evalModel, configModel)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Escala de notas de: ${evaluacion.nombre}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // ENCABEZADOS DE LA TABLA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Puntaje", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Nota", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Puntaje", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Nota", modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant)

                val totalItems = tabla.items.size
                val mitad = (totalItems + 1) / 2

                val itemsIzquierda = tabla.items.take(mitad)
                val itemsDerecha = tabla.items.drop(mitad)

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(mitad) { index ->
                        val itemIzq = itemsIzquierda[index]
                        val itemDer = if (index < itemsDerecha.size) itemsDerecha[index] else null

                        val colorFondo = if (index % 2 == 0) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                        } else {
                            Color.Transparent
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colorFondo)
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${itemIzq.puntaje}",
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${itemIzq.nota}",
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (itemIzq.nota < 4.0) Color.Red else MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(24.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                            if (itemDer != null) {
                                Text(
                                    text = "${itemDer.puntaje}",
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${itemDer.nota}",
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (itemDer.nota < 4.0) Color.Red else MaterialTheme.colorScheme.onSurface
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        try {
                            cl.ryodantech.amigodocente.services.PdfGeneratorService
                                .exportarYCompartir(context, evalModel, tabla, configModel)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Exportar a PDF")
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Cerrar Tabla")
                }
            }
        }
    }
}