package com.sgsESP.app.service;

import com.sgsESP.app.model.Estudiante;
import com.sgsESP.app.model.Usuario;
import com.sgsESP.app.repository.EstudianteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EstudianteService {

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Autowired
    private AutenticacionService autenticacionService;

    /**
     * Obtener todos los estudiantes
     */
    public List<Estudiante> obtenerTodos() {
        return estudianteRepository.findAll();
    }

    /**
     * Obtener estudiante por número de documento
     */
    public Optional<Estudiante> obtenerPorDocumento(String numDocumento) {
        return estudianteRepository.findById(numDocumento);
    }

    /**
     * Obtener estudiante por número de registro ICFES
     */
    public Optional<Estudiante> obtenerPorRegistroIcfes(String numRegistroIcfes) {
        return estudianteRepository.findByNumRegistroIcfes(numRegistroIcfes);
    }

    /**
     * Obtener estudiante por correo electrónico
     */
    public Optional<Estudiante> obtenerPorCorreo(String correo) {
        return estudianteRepository.findByCorreoElectronico(correo);
    }

    /**
     * Buscar estudiantes por nombre
     */
    public List<Estudiante> buscarPorNombre(String nombre) {
        return estudianteRepository.buscarPorNombre(nombre);
    }

    /**
     * Buscar estudiante por número de documento (retorna null si no existe)
     */
    public Estudiante buscarPorDocumento(String numDocumento) {
        return estudianteRepository.findById(numDocumento).orElse(null);
    }

    /**
     * Buscar estudiante por registro ICFES (retorna null si no existe)
     */
    public Estudiante buscarPorRegistroIcfes(String numRegistroIcfes) {
        return estudianteRepository.findByNumRegistroIcfes(numRegistroIcfes).orElse(null);
    }
    public List<Estudiante> obtenerEstudiantesSinResultados() {
    return estudianteRepository.findEstudiantesSinResultados();
}

    /**
     * Crear nuevo estudiante (con usuario automático)
     */
    @Transactional
    public Estudiante crearEstudiante(Estudiante estudiante) {
        // Validar que no exista
        if (estudianteRepository.existsByNumDocumento(estudiante.getNumDocumento())) {
            throw new IllegalArgumentException("Ya existe un estudiante con ese número de documento");
        }
        if (estudianteRepository.existsByNumRegistroIcfes(estudiante.getNumRegistroIcfes())) {
            throw new IllegalArgumentException("Ya existe un estudiante con ese número de registro ICFES");
        }
        if (estudianteRepository.existsByCorreoElectronico(estudiante.getCorreoElectronico())) {
            throw new IllegalArgumentException("Ya existe un estudiante con ese correo electrónico");
        }

        // Crear usuario automáticamente (password = número de documento)
        autenticacionService.crearUsuario(
            estudiante.getCorreoElectronico(),
            estudiante.getNumDocumento(),
            Usuario.Rol.ESTUDIANTE
        );

        // Guardar estudiante
        return estudianteRepository.save(estudiante);
    }

    /**
     * Actualizar estudiante
     */
    @Transactional
    public Estudiante actualizarEstudiante(String numDocumento, Estudiante estudianteActualizado) {
        Estudiante estudiante = estudianteRepository.findById(numDocumento)
            .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));

        // Actualizar campos
        estudiante.setTipoDocumento(estudianteActualizado.getTipoDocumento());
        estudiante.setPrimerApellido(estudianteActualizado.getPrimerApellido());
        estudiante.setSegundoApellido(estudianteActualizado.getSegundoApellido());
        estudiante.setPrimerNombre(estudianteActualizado.getPrimerNombre());
        estudiante.setSegundoNombre(estudianteActualizado.getSegundoNombre());
        estudiante.setNumTelefono(estudianteActualizado.getNumTelefono());
        estudiante.setPropuestaTgAprobada(estudianteActualizado.getPropuestaTgAprobada());
        estudiante.setProgramaAcademico(estudianteActualizado.getProgramaAcademico());

        return estudianteRepository.save(estudiante);
    }

    /**
     * Eliminar estudiante
     */
    @Transactional
    public void eliminarEstudiante(String numDocumento) {
        if (!estudianteRepository.existsByNumDocumento(numDocumento)) {
            throw new IllegalArgumentException("Estudiante no encontrado");
        }
        estudianteRepository.deleteById(numDocumento);
    }

    /**
     * Obtener estudiantes por programa académico
     */
    public List<Estudiante> obtenerPorPrograma(String programa) {
        return estudianteRepository.findByProgramaAcademico(programa);
    }

    /**
     * Contar total de estudiantes
     */
    public long contarEstudiantes() {
        return estudianteRepository.count();
    }
}
