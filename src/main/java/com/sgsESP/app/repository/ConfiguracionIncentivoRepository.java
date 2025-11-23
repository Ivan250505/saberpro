package com.sgsESP.app.repository;

import com.sgsESP.app.model.ConfiguracionIncentivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConfiguracionIncentivoRepository extends JpaRepository<ConfiguracionIncentivo, Integer> {

    // Buscar configuraciones activas
    List<ConfiguracionIncentivo> findByActivo(Boolean activo);

    // Buscar configuraciones activas ordenadas por puntaje mínimo
    List<ConfiguracionIncentivo> findByActivoOrderByPuntajeMinimoAsc(Boolean activo);

    // Buscar configuración que corresponde a un puntaje específico
    @Query("SELECT c FROM ConfiguracionIncentivo c WHERE c.activo = true AND :puntaje BETWEEN c.puntajeMinimo AND c.puntajeMaximo")
    Optional<ConfiguracionIncentivo> findConfiguracionPorPuntaje(@Param("puntaje") Integer puntaje);

    // Verificar si existe configuración para un rango de puntaje
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM ConfiguracionIncentivo c WHERE c.activo = true AND ((c.puntajeMinimo <= :puntajeMax AND c.puntajeMaximo >= :puntajeMin))")
    boolean existeConfiguracionEnRango(@Param("puntajeMin") Integer puntajeMin, @Param("puntajeMax") Integer puntajeMax);
}
