package com.sgsESP.app.service;

import com.sgsESP.app.model.ConfiguracionIncentivo;
import com.sgsESP.app.model.IncentivoUTS;
import com.sgsESP.app.repository.ConfiguracionIncentivoRepository;
import com.sgsESP.app.repository.IncentivoUTSRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class IncentivoService {

    @Autowired
    private IncentivoUTSRepository incentivoRepository;

    @Autowired
    private ConfiguracionIncentivoRepository configuracionRepository;

    // Constante: Puntaje mínimo para graduarse
    private static final Integer PUNTAJE_MINIMO_GRADUACION = 80;

    /**
     * Obtener todos los incentivos
     */
    public List<IncentivoUTS> obtenerTodos() {
        return incentivoRepository.findAll();
    }

    /**
     * Obtener incentivo por número de registro ICFES
     */
    public Optional<IncentivoUTS> obtenerPorRegistroIcfes(String numRegistroIcfes) {
        return incentivoRepository.findByNumRegistroIcfes(numRegistroIcfes);
    }

    /**
     * Obtener estudiantes con beneficios
     */
    public List<IncentivoUTS> obtenerEstudiantesConBeneficios() {
        return incentivoRepository.findEstudiantesConBeneficios();
    }

    /**
     * Obtener estudiantes que no pueden graduarse
     */
    public List<IncentivoUTS> obtenerEstudiantesNoPuedenGraduarse() {
        return incentivoRepository.findByPuedeGraduarse(false);
    }

    /**
     * LÓGICA PRINCIPAL: Calcular y guardar incentivo automáticamente
     * Según el Acuerdo No. 01-009
     * 
     * MEJORADO: Ahora maneja correctamente casos de puntaje null, 0, o "anulado"
     */
    @Transactional
    public IncentivoUTS calcularYGuardarIncentivo(String numRegistroIcfes, Integer puntajeGlobal) {
        // Buscar si ya existe un incentivo para actualizar
        Optional<IncentivoUTS> incentivoExistente = incentivoRepository.findByNumRegistroIcfes(numRegistroIcfes);

        IncentivoUTS incentivo;
        if (incentivoExistente.isPresent()) {
            incentivo = incentivoExistente.get();
        } else {
            incentivo = new IncentivoUTS();
            incentivo.setNumRegistroIcfes(numRegistroIcfes);
        }

        // VERIFICACIÓN MEJORADA: Manejar casos de puntaje null, 0 o inválido
        // Si el puntaje es null o 0, se considera como examen no válido
        if (puntajeGlobal == null || puntajeGlobal <= 0) {
            incentivo.setPuedeGraduarse(false);
            
            // Mensaje específico según el caso
            if (puntajeGlobal == null) {
                incentivo.setMotivoRestriccion("Examen SABER PRO no registrado o anulado - No se puede procesar graduación");
            } else if (puntajeGlobal == 0) {
                incentivo.setMotivoRestriccion("Puntaje global de 0 puntos - Examen anulado o no presentado - No cumple requisito de graduación");
            }
            
            incentivo.setExoneradoSeminario(false);
            incentivo.setNotaSeminarioAsignada(null);
            incentivo.setPorcentajeBecaDerechos(0);
            incentivo.setVigenciaHasta(null);
            
            return incentivoRepository.save(incentivo);
        }

        // REGLA 1: Verificar requisito mínimo de graduación (< 80 puntos)
        if (puntajeGlobal < PUNTAJE_MINIMO_GRADUACION) {
            incentivo.setPuedeGraduarse(false);
            incentivo.setMotivoRestriccion("Puntaje global de " + puntajeGlobal + " puntos - Inferior al mínimo requerido (" + PUNTAJE_MINIMO_GRADUACION + " puntos) - No cumple requisito de graduación");
            incentivo.setExoneradoSeminario(false);
            incentivo.setNotaSeminarioAsignada(null);
            incentivo.setPorcentajeBecaDerechos(0);
            incentivo.setVigenciaHasta(null);
        } else {
            // Puede graduarse
            incentivo.setPuedeGraduarse(true);
            incentivo.setMotivoRestriccion(null);

            // REGLA 2: Buscar configuración de incentivo según puntaje
            Optional<ConfiguracionIncentivo> configuracion = configuracionRepository.findConfiguracionPorPuntaje(puntajeGlobal);

            if (configuracion.isPresent()) {
                ConfiguracionIncentivo config = configuracion.get();

                // Asignar beneficios según configuración
                incentivo.setExoneradoSeminario(true);
                incentivo.setNotaSeminarioAsignada(config.getNotaAsignada());
                incentivo.setPorcentajeBecaDerechos(config.getPorcentajeBecaDerechos());

                // Vigencia: 1 año desde hoy
                incentivo.setVigenciaHasta(LocalDate.now().plusYears(1));
            } else {
                // No hay incentivos pero puede graduarse
                incentivo.setExoneradoSeminario(false);
                incentivo.setNotaSeminarioAsignada(null);
                incentivo.setPorcentajeBecaDerechos(0);
                incentivo.setVigenciaHasta(null);
            }
        }

        return incentivoRepository.save(incentivo);
    }

    /**
     * Contar estudiantes exonerados
     */
    public Long contarExonerados() {
        return incentivoRepository.contarExonerados();
    }

    /**
     * Contar estudiantes que no pueden graduarse
     */
    public Long contarNoPuedenGraduarse() {
        return incentivoRepository.contarNoPuedenGraduarse();
    }

    /**
     * Obtener estadísticas de becas
     */
    public List<Object[]> obtenerEstadisticasBecas() {
        return incentivoRepository.contarPorTipoBeca();
    }
}