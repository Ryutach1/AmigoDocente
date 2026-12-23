package cl.ryodantech.amigodocente.repositories;

import android.content.Context;

import java.util.List;

import cl.ryodantech.amigodocente.database.AppDatabase;
import cl.ryodantech.amigodocente.database.ConfiguracionDao;
import cl.ryodantech.amigodocente.database.ConfiguracionEntity;
import cl.ryodantech.amigodocente.database.NivelDao;
import cl.ryodantech.amigodocente.database.NivelEntity;

public class ConfiguracionRepository {

    private final ConfiguracionDao configuracionDao;
    private final NivelDao nivelDao;

    public ConfiguracionRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        this.configuracionDao = db.configuracionDao();
        this.nivelDao = db.nivelDao();
    }

    /**
     * Se llama al iniciar la app. Verifica que exista la configuración base
     */
    public void inicializarDatosBase() {
        if (configuracionDao.obtenerConfiguracion() == null) {
            ConfiguracionEntity configDefault = new ConfiguracionEntity();
            configDefault.notaMinima = 1.0;
            configDefault.notaMaxima = 7.0;
            configDefault.notaAprobacion = 4.0;
            configDefault.exigencia = 0.60; // 60% por defecto
            configDefault.decimales = 1;
            configDefault.modoRedondeo = "NORMAL";
            configuracionDao.insertar(configDefault);
        }
    }

    // Métodos para que la interfaz consulte los datos
    public ConfiguracionEntity obtenerConfiguracion() {
        return configuracionDao.obtenerConfiguracion();
    }

    public void guardarConfiguracion(ConfiguracionEntity config) {
        configuracionDao.actualizar(config);
    }

    public List<NivelEntity> obtenerNiveles() {
        return nivelDao.obtenerTodos();
    }

    public NivelEntity buscarNivelPorNombre(String nombre) {
        return nivelDao.buscarPorNombre(nombre);
    }

    public void agregarNivel(String nombre) {
        NivelEntity nuevo = new NivelEntity();
        nuevo.nombre = nombre;
        nivelDao.insertar(nuevo);
    }

    public void actualizarNivel(NivelEntity nivel) {
        nivelDao.actualizar(nivel);
    }

    public void eliminarNivel(NivelEntity nivel) {
        nivelDao.eliminar(nivel);
    }
}