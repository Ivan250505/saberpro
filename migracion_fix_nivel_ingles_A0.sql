-- ============================================================
-- MIGRACIÓN: Agregar "A0" al constraint de nivel_ingles
-- ============================================================
-- Este script modifica el constraint para aceptar el nivel A0 de inglés
-- que aparece en algunos resultados SABER PRO

USE saber_pro_uts;

-- Eliminar el constraint antiguo
ALTER TABLE resultado_saber_pro
DROP CONSTRAINT chk_nivel_ingles;

-- Agregar el nuevo constraint que incluye A0
ALTER TABLE resultado_saber_pro
ADD CONSTRAINT chk_nivel_ingles
CHECK (nivel_ingles IN ('A-', 'A0', 'A1', 'A2', 'B1', 'B2', 'C1', 'C2'));

-- Verificar el cambio
SELECT CONSTRAINT_NAME, CHECK_CLAUSE
FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'saber_pro_uts'
  AND CONSTRAINT_NAME = 'chk_nivel_ingles';
