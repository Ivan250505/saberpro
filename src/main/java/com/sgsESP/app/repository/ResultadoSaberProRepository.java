package com.sgsESP.app.repository;

import com.sgsESP.app.model.ResultadoSaberPro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoSaberProRepository extends JpaRepository<ResultadoSaberPro, Integer> {

    // Buscar resultado por número de registro ICFES
    Optional<ResultadoSaberPro> findByNumRegistroIcfes(String numRegistroIcfes);

    // Buscar resultados por nivel global
    List<ResultadoSaberPro> findByNivelGlobal(String nivelGlobal);

    // Buscar resultados por rango de puntaje global
    List<ResultadoSaberPro> findByPuntajeGlobalBetween(Integer min, Integer max);

    // Buscar resultados con puntaje global mayor o igual a un valor
    List<ResultadoSaberPro> findByPuntajeGlobalGreaterThanEqual(Integer puntaje);

    // Buscar resultados con puntaje global menor a un valor
    List<ResultadoSaberPro> findByPuntajeGlobalLessThan(Integer puntaje);

    // Obtener estadísticas de puntajes
    @Query("SELECT AVG(r.puntajeGlobal) FROM ResultadoSaberPro r")
    Double obtenerPromedioPuntajeGlobal();

    @Query("SELECT MAX(r.puntajeGlobal) FROM ResultadoSaberPro r")
    Integer obtenerPuntajeMaximo();

    @Query("SELECT MIN(r.puntajeGlobal) FROM ResultadoSaberPro r")
    Integer obtenerPuntajeMinimo();

    // Contar resultados por nivel
    @Query("SELECT r.nivelGlobal, COUNT(r) FROM ResultadoSaberPro r GROUP BY r.nivelGlobal")
    List<Object[]> contarPorNivel();

    // Verificar si existe resultado para un registro ICFES
    boolean existsByNumRegistroIcfes(String numRegistroIcfes);
}
