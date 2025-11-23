package com.sgsESP.app.service;

import com.sgsESP.app.model.ConfiguracionIncentivo;
import com.sgsESP.app.repository.ConfiguracionIncentivoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ConfiguracionIncentivoService {

    @Autowired
    private ConfiguracionIncentivoRepository configuracionRepository;

    /**
     * Obtener todas las configuraciones
     */
    public List<ConfiguracionIncentivo> obtenerTodas() {
        return configuracionRepository.findAll();
    }

    /**
     * Obtener configuraciones activas
     */
    public List<ConfiguracionIncentivo> obtenerActivas() {
        return configuracionRepository.findByActivoOrderByPuntajeMinimoAsc(true);
    }

    /**
     * Obtener configuración por ID
     */
    public Optional<ConfiguracionIncentivo> obtenerPorId(Integer id) {
        return configuracionRepository.findById(id);
    }

    /**
     * Crear nueva configuración
     */
    @Transactional
    public ConfiguracionIncentivo crearConfiguracion(ConfiguracionIncentivo configuracion) {
        // Validar rangos
        if (configuracion.getPuntajeMinimo() >= configuracion.getPuntajeMaximo()) {
            throw new IllegalArgumentException("El puntaje mínimo debe ser menor que el puntaje máximo");
        }

        return configuracionRepository.save(configuracion);
    }

    /**
     * Actualizar configuración
     */
    @Transactional
    public ConfiguracionIncentivo actualizarConfiguracion(Integer id, ConfiguracionIncentivo configuracionActualizada) {
        ConfiguracionIncentivo configuracion = configuracionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Configuración no encontrada"));

        configuracion.setPuntajeMinimo(configuracionActualizada.getPuntajeMinimo());
        configuracion.setPuntajeMaximo(configuracionActualizada.getPuntajeMaximo());
        configuracion.setNotaAsignada(configuracionActualizada.getNotaAsignada());
        configuracion.setPorcentajeBecaDerechos(configuracionActualizada.getPorcentajeBecaDerechos());
        configuracion.setDescripcion(configuracionActualizada.getDescripcion());
        configuracion.setActivo(configuracionActualizada.getActivo());

        return configuracionRepository.save(configuracion);
    }

    /**
     * Eliminar configuración
     */
    @Transactional
    public void eliminarConfiguracion(Integer id) {
        if (!configuracionRepository.existsById(id)) {
            throw new IllegalArgumentException("Configuración no encontrada");
        }
        configuracionRepository.deleteById(id);
    }

    /**
     * Activar/Desactivar configuración
     */
    @Transactional
    public ConfiguracionIncentivo cambiarEstado(Integer id, Boolean activo) {
        ConfiguracionIncentivo configuracion = configuracionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Configuración no encontrada"));

        configuracion.setActivo(activo);
        return configuracionRepository.save(configuracion);
    }
}
