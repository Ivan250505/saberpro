-- ============================================================
-- INSERTAR CONFIGURACIÓN DE INCENTIVOS
-- ============================================================
-- Este script inserta los rangos de puntaje y beneficios
-- según el Acuerdo No. 01-009 de la UTS

USE saber_pro_uts;

-- Verificar si ya existen datos
SELECT 'Configuración actual:' AS mensaje;
SELECT * FROM configuracion_incentivo;

-- Limpiar tabla (opcional - descomentar si quieres reiniciar)
-- DELETE FROM configuracion_incentivo;

-- Insertar configuración de incentivos
INSERT INTO configuracion_incentivo (puntaje_minimo, puntaje_maximo, nota_asignada, porcentaje_beca_derechos, descripcion, activo) VALUES
(180, 210, 4.5, 0, 'Nivel Básico - Exoneración con nota 4.5 sin beca', TRUE),
(211, 240, 4.7, 50, 'Nivel Intermedio - Exoneración con nota 4.7 y 50% de beca', TRUE),
(241, 300, 5.0, 100, 'Nivel Superior - Exoneración con nota 5.0 y 100% de beca', TRUE);

-- Verificar que se insertaron correctamente
SELECT 'Configuración insertada:' AS mensaje;
SELECT * FROM configuracion_incentivo;

-- Mostrar cuántos estudiantes califican para cada rango
SELECT 'Estudiantes por rango de beneficios:' AS mensaje;
SELECT
    CASE
        WHEN r.puntaje_global >= 241 THEN '241-300 (5.0 + 100% beca)'
        WHEN r.puntaje_global >= 211 THEN '211-240 (4.7 + 50% beca)'
        WHEN r.puntaje_global >= 180 THEN '180-210 (4.5 sin beca)'
        WHEN r.puntaje_global >= 80 THEN '80-179 (Sin beneficios)'
        ELSE 'Menos de 80 (No puede graduarse)'
    END AS rango,
    COUNT(*) AS cantidad
FROM resultado_saber_pro r
WHERE r.anulado = FALSE
GROUP BY rango
ORDER BY MIN(r.puntaje_global) DESC;
