-- ============================================================
-- RECALCULAR INCENTIVOS MANUALMENTE
-- ============================================================
-- Este script recalcula los incentivos para todos los estudiantes
-- basándose en sus resultados SABER PRO

USE saber_pro_uts;

-- PASO 1: Limpiar tabla de incentivos (para recalcular todo)
DELETE FROM incentivo_uts;

-- PASO 2: Insertar incentivos calculados automáticamente
-- para cada estudiante que tiene resultado

-- Estudiantes con puntaje < 80 (No pueden graduarse)
INSERT INTO incentivo_uts (num_registro_icfes, puede_graduarse, motivo_restriccion, exonerado_seminario, nota_seminario_asignada, porcentaje_beca_derechos, vigencia_hasta)
SELECT
    r.num_registro_icfes,
    FALSE AS puede_graduarse,
    CONCAT('Puntaje global inferior a 80 puntos - No cumple requisito mínimo de graduación') AS motivo_restriccion,
    FALSE AS exonerado_seminario,
    NULL AS nota_seminario_asignada,
    0 AS porcentaje_beca_derechos,
    NULL AS vigencia_hasta
FROM resultado_saber_pro r
WHERE r.puntaje_global < 80
  AND r.anulado = FALSE;

-- Estudiantes con puntaje 80-179 (Pueden graduarse pero sin beneficios)
INSERT INTO incentivo_uts (num_registro_icfes, puede_graduarse, motivo_restriccion, exonerado_seminario, nota_seminario_asignada, porcentaje_beca_derechos, vigencia_hasta)
SELECT
    r.num_registro_icfes,
    TRUE AS puede_graduarse,
    NULL AS motivo_restriccion,
    FALSE AS exonerado_seminario,
    NULL AS nota_seminario_asignada,
    0 AS porcentaje_beca_derechos,
    NULL AS vigencia_hasta
FROM resultado_saber_pro r
WHERE r.puntaje_global >= 80
  AND r.puntaje_global < 180
  AND r.anulado = FALSE;

-- Estudiantes con puntaje 180-210 (Nivel Básico: nota 4.5, sin beca)
INSERT INTO incentivo_uts (num_registro_icfes, puede_graduarse, motivo_restriccion, exonerado_seminario, nota_seminario_asignada, porcentaje_beca_derechos, vigencia_hasta)
SELECT
    r.num_registro_icfes,
    TRUE AS puede_graduarse,
    NULL AS motivo_restriccion,
    TRUE AS exonerado_seminario,
    4.5 AS nota_seminario_asignada,
    0 AS porcentaje_beca_derechos,
    DATE_ADD(CURRENT_DATE, INTERVAL 1 YEAR) AS vigencia_hasta
FROM resultado_saber_pro r
WHERE r.puntaje_global >= 180
  AND r.puntaje_global <= 210
  AND r.anulado = FALSE;

-- Estudiantes con puntaje 211-240 (Nivel Intermedio: nota 4.7, 50% beca)
INSERT INTO incentivo_uts (num_registro_icfes, puede_graduarse, motivo_restriccion, exonerado_seminario, nota_seminario_asignada, porcentaje_beca_derechos, vigencia_hasta)
SELECT
    r.num_registro_icfes,
    TRUE AS puede_graduarse,
    NULL AS motivo_restriccion,
    TRUE AS exonerado_seminario,
    4.7 AS nota_seminario_asignada,
    50 AS porcentaje_beca_derechos,
    DATE_ADD(CURRENT_DATE, INTERVAL 1 YEAR) AS vigencia_hasta
FROM resultado_saber_pro r
WHERE r.puntaje_global >= 211
  AND r.puntaje_global <= 240
  AND r.anulado = FALSE;

-- Estudiantes con puntaje 241-300 (Nivel Superior: nota 5.0, 100% beca)
INSERT INTO incentivo_uts (num_registro_icfes, puede_graduarse, motivo_restriccion, exonerado_seminario, nota_seminario_asignada, porcentaje_beca_derechos, vigencia_hasta)
SELECT
    r.num_registro_icfes,
    TRUE AS puede_graduarse,
    NULL AS motivo_restriccion,
    TRUE AS exonerado_seminario,
    5.0 AS nota_seminario_asignada,
    100 AS porcentaje_beca_derechos,
    DATE_ADD(CURRENT_DATE, INTERVAL 1 YEAR) AS vigencia_hasta
FROM resultado_saber_pro r
WHERE r.puntaje_global >= 241
  AND r.anulado = FALSE;

-- PASO 3: Verificar resultados
SELECT 'RESUMEN DE INCENTIVOS CALCULADOS:' AS mensaje;

SELECT
    'Total con incentivos' AS categoria,
    COUNT(*) AS cantidad
FROM incentivo_uts
WHERE exonerado_seminario = TRUE
UNION ALL
SELECT
    'Total sin beneficios pero pueden graduarse' AS categoria,
    COUNT(*) AS cantidad
FROM incentivo_uts
WHERE exonerado_seminario = FALSE AND puede_graduarse = TRUE
UNION ALL
SELECT
    'Total NO pueden graduarse' AS categoria,
    COUNT(*) AS cantidad
FROM incentivo_uts
WHERE puede_graduarse = FALSE;

-- Detalle por rango
SELECT 'DETALLE POR RANGO:' AS mensaje;
SELECT
    CASE
        WHEN nota_seminario_asignada = 5.0 THEN 'Nivel Superior (5.0 + 100% beca)'
        WHEN nota_seminario_asignada = 4.7 THEN 'Nivel Intermedio (4.7 + 50% beca)'
        WHEN nota_seminario_asignada = 4.5 THEN 'Nivel Básico (4.5 sin beca)'
        WHEN puede_graduarse = TRUE THEN 'Sin beneficios (puede graduarse)'
        ELSE 'No puede graduarse'
    END AS rango,
    COUNT(*) AS cantidad
FROM incentivo_uts
GROUP BY rango
ORDER BY MAX(COALESCE(nota_seminario_asignada, 0)) DESC;
