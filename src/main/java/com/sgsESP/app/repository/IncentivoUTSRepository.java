package com.sgsESP.app.repository;

import com.sgsESP.app.model.IncentivoUTS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncentivoUTSRepository extends JpaRepository<IncentivoUTS, Integer> {

    // Buscar incentivo por número de registro ICFES
    Optional<IncentivoUTS> findByNumRegistroIcfes(String numRegistroIcfes);

    // Buscar estudiantes exonerados
    List<IncentivoUTS> findByExoneradoSeminario(Boolean exonerado);

    // Buscar estudiantes con beca
    List<IncentivoUTS> findByPorcentajeBecaDerechosGreaterThan(Integer porcentaje);

    // Buscar estudiantes con beca específica
    List<IncentivoUTS> findByPorcentajeBecaDerechos(Integer porcentaje);

    // Buscar estudiantes que no pueden graduarse
    List<IncentivoUTS> findByPuedeGraduarse(Boolean puedeGraduarse);

    // Buscar estudiantes con algún incentivo (con EAGER FETCH de estudiante)
    @Query("SELECT DISTINCT i FROM IncentivoUTS i LEFT JOIN FETCH i.estudiante e LEFT JOIN FETCH e.resultadoSaberPro WHERE i.exoneradoSeminario = true OR i.porcentajeBecaDerechos > 0")
    List<IncentivoUTS> findEstudiantesConBeneficios();

    // Contar estudiantes por tipo de beca
    @Query("SELECT i.porcentajeBecaDerechos, COUNT(i) FROM IncentivoUTS i GROUP BY i.porcentajeBecaDerechos")
    List<Object[]> contarPorTipoBeca();

    // Contar estudiantes exonerados
    @Query("SELECT COUNT(i) FROM IncentivoUTS i WHERE i.exoneradoSeminario = true")
    Long contarExonerados();

    // Contar estudiantes que no pueden graduarse
    @Query("SELECT COUNT(i) FROM IncentivoUTS i WHERE i.puedeGraduarse = false")
    Long contarNoPuedenGraduarse();

    // Verificar si existe incentivo para un registro ICFES
    boolean existsByNumRegistroIcfes(String numRegistroIcfes);
}
