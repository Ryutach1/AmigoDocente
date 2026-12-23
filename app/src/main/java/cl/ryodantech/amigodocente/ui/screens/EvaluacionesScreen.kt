package cl.ryodantech.amigodocente.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ryodantech.amigodocente.database.EvaluacionEntity
import cl.ryodantech.amigodocente.database.NivelEntity
import cl.ryodantech.amigodocente.ui.dialogs.DialogoNuevaEvaluacion
import cl.ryodantech.amigodocente.ui.dialogs.DialogoTablaNotas
import androidx.activity.compose.BackHandler
import cl.ryodantech.amigodocente.viewmodels.ConfiguracionViewModel
import cl.ryodantech.amigodocente.viewmodels.EvaluacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEvaluacionesPorNivel(
    nivel: NivelEntity,
    onVolver: () -> Unit,
    configViewModel: ConfiguracionViewModel = viewModel(),
    evalViewModel: EvaluacionViewModel = viewModel()
) {
    BackHandler {
        onVolver()
    }
    var evaluacionAEditar by remember { mutableStateOf<EvaluacionEntity?>(null) }
    val listaEvaluaciones by evalViewModel.evaluaciones.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var evaluacionSeleccionada by remember { mutableStateOf<EvaluacionEntity?>(null) }

    val cargando by evalViewModel.isLoading.collectAsState()

    LaunchedEffect(nivel.id) {
        evalViewModel.cargarEvaluacionesPorNivel(nivel.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(nivel.nombre, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { mostrarDialogo = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Nueva") },
                text = { Text("Nueva Evaluación") },
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    ) { padding ->
        if (cargando) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (listaEvaluaciones.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No hay evaluaciones para ${nivel.nombre}.\n¡Crea una nueva!",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(listaEvaluaciones) { eval ->
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .fillMaxWidth()
                            .clickable { evaluacionSeleccionada = eval },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = eval.nombre,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Puntaje: " + eval.puntajeMaximo,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { evaluacionAEditar = eval }) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { evalViewModel.eliminarEvaluacion(eval, nivel.id) }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Eliminar Evaluación",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoNuevaEvaluacion(
            nombreNivel = nivel.nombre,
            onDismiss = { mostrarDialogo = false },
            onGuardar = { nombre, puntaje ->
                val nuevaEval = EvaluacionEntity().apply {
                    this.nombre = nombre
                    this.puntajeMaximo = puntaje
                    this.nivelAcademicoId = nivel.id
                    this.configuracionId = 1
                    this.fecha = "2026-10-30"
                }
                evalViewModel.guardarEvaluacion(nuevaEval, nivel.id)
                mostrarDialogo = false
            }
        )
    }

    if (evaluacionAEditar != null) {
        DialogoNuevaEvaluacion(
            nombreNivel = nivel.nombre,
            evaluacionAEditar = evaluacionAEditar,
            onDismiss = { evaluacionAEditar = null },
            onGuardar = { nombre, puntaje ->
                val evalModificada = EvaluacionEntity().apply {
                    this.id = evaluacionAEditar!!.id
                    this.nombre = nombre
                    this.puntajeMaximo = puntaje
                    this.nivelAcademicoId = nivel.id
                    this.configuracionId = evaluacionAEditar!!.configuracionId
                    this.fecha = evaluacionAEditar!!.fecha
                }
                evalViewModel.editarEvaluacion(evalModificada, nivel.id)
                evaluacionAEditar = null
            }
        )
    }

    if (evaluacionSeleccionada != null) {
        DialogoTablaNotas(
            evaluacion = evaluacionSeleccionada!!,
            configViewModel = configViewModel,
            onDismiss = { evaluacionSeleccionada = null }
        )
    }
}