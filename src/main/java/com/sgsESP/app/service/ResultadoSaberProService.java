package com.sgsESP.app.service;

import com.sgsESP.app.model.Estudiante;
import com.sgsESP.app.model.ResultadoSaberPro;
import com.sgsESP.app.repository.EstudianteRepository;
import com.sgsESP.app.repository.ResultadoSaberProRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ResultadoSaberProService {

    @Autowired
    private ResultadoSaberProRepository resultadoRepository;

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private IncentivoService incentivoService;

    /**
     * Obtener todos los resultados
     */
    public List<ResultadoSaberPro> obtenerTodos() {
        return resultadoRepository.findAll();
    }

    /**
     * Obtener resultado por número de registro ICFES
     */
    public Optional<ResultadoSaberPro> obtenerPorRegistroIcfes(String numRegistroIcfes) {
        return resultadoRepository.findByNumRegistroIcfes(numRegistroIcfes);
    }

    /**
     * Crear o actualizar resultado (calcula incentivos automáticamente)
     */
    @Transactional
    public ResultadoSaberPro guardarResultado(ResultadoSaberPro resultado) {
        // Verificar que el estudiante existe
        Estudiante estudiante = estudianteRepository.findByNumRegistroIcfes(resultado.getNumRegistroIcfes())
            .orElseThrow(() -> new IllegalArgumentException("No existe un estudiante con ese número de registro ICFES"));

        // Si no es anulado, calcular niveles automáticamente
        if (resultado.getAnulado() == null || !resultado.getAnulado()) {
            calcularNiveles(resultado);
        }

        // Guardar resultado
        ResultadoSaberPro resultadoGuardado = resultadoRepository.save(resultado);

        // Calcular incentivos automáticamente (solo si no está anulado)
        if (!resultado.getAnulado()) {
            incentivoService.calcularYGuardarIncentivo(resultado.getNumRegistroIcfes(), resultado.getPuntajeGlobal());
        }

        return resultadoGuardado;
    }

    /**
     * Calcular niveles automáticamente según puntajes
     */
    private void calcularNiveles(ResultadoSaberPro resultado) {
        // Nivel global
        resultado.setNivelGlobal(calcularNivel(resultado.getPuntajeGlobal()));

        // Nivel por módulo
        if (resultado.getPuntajeComunicacionEscrita() != null) {
            resultado.setNivelComunicacionEscrita(calcularNivel(resultado.getPuntajeComunicacionEscrita()));
        }
        if (resultado.getPuntajeRazonamientoCuantitativo() != null) {
            resultado.setNivelRazonamientoCuantitativo(calcularNivel(resultado.getPuntajeRazonamientoCuantitativo()));
        }
        if (resultado.getPuntajeLecturaCritica() != null) {
            resultado.setNivelLecturaCritica(calcularNivel(resultado.getPuntajeLecturaCritica()));
        }
        if (resultado.getPuntajeCompetenciasCiudadanas() != null) {
            resultado.setNivelCompetenciasCiudadanas(calcularNivel(resultado.getPuntajeCompetenciasCiudadanas()));
        }
        if (resultado.getPuntajeFormulacionProyectos() != null) {
            resultado.setNivelFormulacionProyectos(calcularNivel(resultado.getPuntajeFormulacionProyectos()));
        }
        if (resultado.getPuntajePensamientoCientifico() != null) {
            resultado.setNivelPensamientoCientifico(calcularNivel(resultado.getPuntajePensamientoCientifico()));
        }
        if (resultado.getPuntajeDisenoSoftware() != null) {
            resultado.setNivelDisenoSoftware(calcularNivel(resultado.getPuntajeDisenoSoftware()));
        }
    }

    /**
     * Calcular nivel según puntaje
     * Nivel 1: 0-135
     * Nivel 2: 136-150
     * Nivel 3: 151-170
     * Nivel 4: 171-300
     */
    private String calcularNivel(Integer puntaje) {
    // 1. Manejo de Puntaje Nulo
    if (puntaje == null) {
        return "Nivel 1"; // Manteniendo la lógica que tenías para puntaje nulo
    }
    // 2. Nivel 4: 191 a 300
    if (puntaje >= 191 && puntaje <= 300) {
        return "Nivel 4";
    }
    // 3. Nivel 3: 156 a 190
    if (puntaje >= 156 && puntaje <= 190) {
        return "Nivel 3";
    }
    // 4. Nivel 2: 126 a 155 (Aquí estaba la inconsistencia principal en tu código original)
    if (puntaje >= 126 && puntaje <= 155) {
        return "Nivel 2";
    }
    // 5. Nivel 1: 0 a 125
    if (puntaje >= 0 && puntaje <= 125) {
        return "Nivel 1";
    }
    // 6. Si el puntaje está fuera de 0-300
    // La fórmula de Excel devuelve "Error" si no cae en Nivel 1, 2, 3 o 4.
    return "Error"; 
}

    /**
     * Eliminar resultado
     */
    @Transactional
    public void eliminarResultado(String numRegistroIcfes) {
        ResultadoSaberPro resultado = resultadoRepository.findByNumRegistroIcfes(numRegistroIcfes)
            .orElseThrow(() -> new IllegalArgumentException("Resultado no encontrado"));
        resultadoRepository.delete(resultado);
    }

    /**
     * Obtener resultados por rango de puntaje
     */
    public List<ResultadoSaberPro> obtenerPorRangoPuntaje(Integer min, Integer max) {
        return resultadoRepository.findByPuntajeGlobalBetween(min, max);
    }

    /**
     * Obtener resultados por nivel
     */
    public List<ResultadoSaberPro> obtenerPorNivel(String nivel) {
        return resultadoRepository.findByNivelGlobal(nivel);
    }

    /**
     * Obtener estadísticas generales
     */
    public EstadisticasResultados obtenerEstadisticas() {
        EstadisticasResultados stats = new EstadisticasResultados();
        stats.promedioGlobal = resultadoRepository.obtenerPromedioPuntajeGlobal();
        stats.puntajeMaximo = resultadoRepository.obtenerPuntajeMaximo();
        stats.puntajeMinimo = resultadoRepository.obtenerPuntajeMinimo();
        stats.totalResultados = resultadoRepository.count();
        return stats;
    }

    /**
     * Clase interna para estadísticas
     */
    public static class EstadisticasResultados {
        public Double promedioGlobal;
        public Integer puntajeMaximo;
        public Integer puntajeMinimo;
        public Long totalResultados;
    }
}
