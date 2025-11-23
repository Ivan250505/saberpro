package com.sgsESP.app.repository;

import com.sgsESP.app.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, String> {

    // Buscar estudiante por correo electrónico
    Optional<Estudiante> findByCorreoElectronico(String correoElectronico);

    // Buscar estudiante por número de registro ICFES
    Optional<Estudiante> findByNumRegistroIcfes(String numRegistroIcfes);

    // Buscar estudiantes por programa académico
    List<Estudiante> findByProgramaAcademico(String programaAcademico);

    // Buscar estudiantes con propuesta TG aprobada
    List<Estudiante> findByPropuestaTgAprobada(Boolean aprobada);

    // Buscar estudiantes por nombre (búsqueda parcial)
    @Query("SELECT e FROM Estudiante e WHERE LOWER(CONCAT(e.primerNombre, ' ', COALESCE(e.segundoNombre, ''), ' ', e.primerApellido, ' ', COALESCE(e.segundoApellido, ''))) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Estudiante> buscarPorNombre(String nombre);
    @Query("SELECT e FROM Estudiante e WHERE e.numRegistroIcfes NOT IN (SELECT r.numRegistroIcfes FROM ResultadoSaberPro r)")
    List<Estudiante> findEstudiantesSinResultados();

    // Verificar si existe estudiante por documento
    boolean existsByNumDocumento(String numDocumento);

    // Verificar si existe estudiante por registro ICFES
    boolean existsByNumRegistroIcfes(String numRegistroIcfes);

    // Verificar si existe estudiante por correo
    boolean existsByCorreoElectronico(String correoElectronico);
}
