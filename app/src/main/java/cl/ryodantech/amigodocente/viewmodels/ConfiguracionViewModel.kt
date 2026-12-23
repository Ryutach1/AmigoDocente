package cl.ryodantech.amigodocente.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.ryodantech.amigodocente.database.ConfiguracionEntity
import cl.ryodantech.amigodocente.database.NivelEntity
import cl.ryodantech.amigodocente.repositories.ConfiguracionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfiguracionViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ConfiguracionRepository(application)

    private val _configuracion = MutableStateFlow<ConfiguracionEntity?>(null)
    val configuracion: StateFlow<ConfiguracionEntity?> = _configuracion


    // StateFlow mantiene el estado de los niveles y notifica a la UI cuando cambian
    private val _niveles = MutableStateFlow<List<NivelEntity>>(emptyList())
    val niveles: StateFlow<List<NivelEntity>> = _niveles
    // NUEVO ESTADO DE CARGA
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.inicializarDatosBase()
            val config = repo.obtenerConfiguracion()
            _configuracion.value = config
            val lista = repo.obtenerNiveles()
            _niveles.value = lista
            _isLoading.value = false
        }
    }

    fun cargarNiveles() {
        _isLoading.value = true
        viewModelScope.launch {
            val lista = withContext(Dispatchers.IO) { repo.obtenerNiveles() }
            _niveles.value = lista
            _isLoading.value = false
        }
    }

    fun agregarNivel(nombre: String, onCallback: (exito: Boolean, mensaje: String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val trimNombre = nombre.trim()
            val existe = withContext(Dispatchers.IO) { repo.buscarNivelPorNombre(trimNombre) != null }
            if (existe) {
                onCallback(false, "El curso '$trimNombre' ya existe")
            } else {
                withContext(Dispatchers.IO) { repo.agregarNivel(trimNombre) }
                cargarNiveles()
                onCallback(true, "Curso '$trimNombre' añadido correctamente")
            }
        }
    }

    fun editarNivel(nivel: NivelEntity, nuevoNombre: String, onCallback: (exito: Boolean, mensaje: String?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val trimNombre = nuevoNombre.trim()
            if (trimNombre.equals(nivel.nombre, ignoreCase = true)) {
                onCallback(false, "El nombre no ha cambiado")
                return@launch
            }
            val existe = withContext(Dispatchers.IO) { repo.buscarNivelPorNombre(trimNombre) != null }
            if (existe) {
                onCallback(false, "Ya existe un curso con el nombre '$trimNombre'")
            } else {
                nivel.nombre = trimNombre
                withContext(Dispatchers.IO) { repo.actualizarNivel(nivel) }
                cargarNiveles()
                onCallback(true, "Nivel académico editado exitosamente")
            }
        }
    }

    fun eliminarNivel(nivel: NivelEntity) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.eliminarNivel(nivel) }
            cargarNiveles()
        }
    }

    fun cargarConfiguracion() {
        viewModelScope.launch {
            val config = withContext(Dispatchers.IO) { repo.obtenerConfiguracion() }
            _configuracion.value = config
        }
    }

    fun guardarConfiguracion(config: ConfiguracionEntity) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.guardarConfiguracion(config) }
            cargarConfiguracion() // Recarga para actualizar la UI
        }
    }
}