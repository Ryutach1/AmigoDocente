package cl.ryodantech.amigodocente.ui.screens

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.ryodantech.amigodocente.PantallaAjustes
import cl.ryodantech.amigodocente.R
import cl.ryodantech.amigodocente.TutorialOverlay
import cl.ryodantech.amigodocente.database.NivelEntity
import cl.ryodantech.amigodocente.ui.dialogs.DialogoEditarNivel
import cl.ryodantech.amigodocente.ui.dialogs.DialogoNuevoNivel
import cl.ryodantech.amigodocente.utils.ThemeManager
import cl.ryodantech.amigodocente.viewmodels.ConfiguracionViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PantallaPrincipal(
    modifier: Modifier = Modifier,
    configViewModel: ConfiguracionViewModel = viewModel(),
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit
) {
    val listaNiveles by configViewModel.niveles.collectAsState()

    var nivelAEditar by remember { mutableStateOf<NivelEntity?>(null) }
    var nivelAEliminar by remember { mutableStateOf<NivelEntity?>(null) }
    var nivelActual by remember { mutableStateOf<NivelEntity?>(null) }

    var mostrarMenuAjustes by remember { mutableStateOf(false) }
    var mostrarDialogoNivel by remember { mutableStateOf(false) }

    var pasoActualTutorial by remember { mutableIntStateOf(0) }
    var ajustesOffset by remember { mutableStateOf(Offset.Zero) }
    var ajustesSize by remember { mutableStateOf(Size.Zero) }
    var fabOffset by remember { mutableStateOf(Offset.Zero) }
    var fabSize by remember { mutableStateOf(Size.Zero) }

    val context = LocalContext.current
    var mostrarTutorial by remember { mutableStateOf(!ThemeManager.hasSeenTutorial(context)) }

    val cargando by configViewModel.isLoading.collectAsState()

    if (cargando) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (listaNiveles.isEmpty()) {
        PantallaBienvenida { cursosElegidos ->
            for (curso in cursosElegidos) {
                configViewModel.agregarNivel(curso)
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (nivelActual == null) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painterResource(R.drawable.instalaciones_by_magnific_in_flaticon_com),
                                    contentDescription = "IconoInicial"
                                )
                                Text(
                                    "Amigo Docente",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { mostrarMenuAjustes = true },
                                modifier = Modifier.onGloballyPositioned { coordinates ->
                                    ajustesOffset = coordinates.positionInRoot()
                                    ajustesSize = coordinates.size.toSize()
                                }
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Configuración")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { mostrarDialogoNivel = true },
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            fabOffset = coordinates.positionInRoot()
                            fabSize = coordinates.size.toSize()
                        },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Agregar Nivel") },
                        text = { Text("Añadir Curso") },
                        shape = MaterialTheme.shapes.large,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Hola, Profe 👋",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Elige un curso para crear y gestionar las notas.",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 120.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(listaNiveles) { nivel ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { nivelActual = nivel },
                                        onLongClick = { nivelAEditar = nivel }
                                    ),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.libro_de_lectura_by_magnific_in_flaticon_com),
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp),
                                                tint = MaterialTheme.colorScheme.surface
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nivel.nombre,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TextoAnimadoAyuda()
                                    }
                                    IconButton(onClick = { nivelAEliminar = nivel }) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            PantallaEvaluacionesPorNivel(
                nivel = nivelActual!!,
                onVolver = { nivelActual = null },
                configViewModel = configViewModel
            )
        }

        if (mostrarTutorial) {
            val (offset, size) = when (pasoActualTutorial) {
                1 -> fabOffset to fabSize
                2 -> ajustesOffset to ajustesSize
                else -> Offset.Zero to Size.Zero
            }
            TutorialOverlay(
                pasoActual = pasoActualTutorial,
                targetOffset = offset,
                targetSize = size,
                onFinish = {
                    if (pasoActualTutorial < 2) pasoActualTutorial++ else {
                        mostrarTutorial = false
                        ThemeManager.setTutorialViewed(context)
                    }
                },
                onAtras = {
                    if (pasoActualTutorial > 0) pasoActualTutorial--
                }
            )
        }
    }

    if (mostrarMenuAjustes) {
        PantallaAjustes(
            onDismiss = { mostrarMenuAjustes = false },
            onReiniciarTutorial = {
                mostrarMenuAjustes = false
                pasoActualTutorial = 0
                ThemeManager.setTutorialViewed(context, false)
                mostrarTutorial = true
            },
            isDarkMode = isDarkMode,
            onToggleTheme = onToggleTheme,
            fontScale = fontScale,
            onFontScaleChange = onFontScaleChange
        )
    }

    if (mostrarDialogoNivel) {
        DialogoNuevoNivel(
            onDismiss = { mostrarDialogoNivel = false },
            onGuardar = { nombre ->
                configViewModel.agregarNivel(nombre) { exito, mensaje ->
                    if (mensaje != null) {
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                }
                mostrarDialogoNivel = false
            }
        )
    }

    if (nivelAEliminar != null) {
        AlertDialog(
            onDismissRequest = { nivelAEliminar = null },
            title = { Text("¿Desea eliminar el curso vigente?") },
            text = { Text("Si eliminas ${nivelAEliminar!!.nombre}, las tablas de notas asociadas ya no estarán disponibles. ¿Estás seguro?") },
            confirmButton = {
                TextButton(onClick = {
                    configViewModel.eliminarNivel(nivelAEliminar!!)
                    nivelAEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { nivelAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    if (nivelAEditar != null) {
        DialogoEditarNivel(
            nivelActual = nivelAEditar!!,
            onDismiss = { nivelAEditar = null },
            onGuardar = { nuevoNombre ->
                configViewModel.editarNivel(nivelAEditar!!, nuevoNombre) { exito, mensaje ->
                    if (mensaje != null) {
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                }
                nivelAEditar = null
            }
        )
    }
}

@Composable
fun TextoAnimadoAyuda() {
    val textos = listOf("Presiona para ver evaluaciones", "Mantén presionado para editar curso")
    var index by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            index = (index + 1) % textos.size
        }
    }

    Crossfade(targetState = index, label = "texto_ayuda") { i ->
        Text(text = textos[i], fontSize = 12.sp, color = Color.Gray)
    }
}