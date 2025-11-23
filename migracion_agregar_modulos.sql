-- ===============================================================================
-- MIGRACIÓN: Agregar módulos faltantes a resultado_saber_pro
-- ===============================================================================

USE saber_pro_uts;

-- Agregar columnas para Formulación de Proyectos de Ingeniería
ALTER TABLE resultado_saber_pro
ADD COLUMN puntaje_formulacion_proyectos INT NULL AFTER nivel_ingles,
ADD COLUMN nivel_formulacion_proyectos VARCHAR(10) NULL AFTER puntaje_formulacion_proyectos;

-- Agregar columnas para Pensamiento Científico
ALTER TABLE resultado_saber_pro
ADD COLUMN puntaje_pensamiento_cientifico INT NULL AFTER nivel_formulacion_proyectos,
ADD COLUMN nivel_pensamiento_cientifico VARCHAR(10) NULL AFTER puntaje_pensamiento_cientifico;

-- Agregar columnas para Diseño de Software
ALTER TABLE resultado_saber_pro
ADD COLUMN puntaje_diseno_software INT NULL AFTER nivel_pensamiento_cientifico,
ADD COLUMN nivel_diseno_software VARCHAR(10) NULL AFTER puntaje_diseno_software;

-- Agregar columna para indicar si el resultado está anulado
ALTER TABLE resultado_saber_pro
ADD COLUMN anulado BOOLEAN DEFAULT FALSE AFTER fecha_carga;

-- Agregar constraints de validación
ALTER TABLE resultado_saber_pro
ADD CONSTRAINT chk_puntaje_form_proyectos CHECK (puntaje_formulacion_proyectos IS NULL OR (puntaje_formulacion_proyectos >= 0 AND puntaje_formulacion_proyectos <= 300)),
ADD CONSTRAINT chk_puntaje_pensam_cient CHECK (puntaje_pensamiento_cientifico IS NULL OR (puntaje_pensamiento_cientifico >= 0 AND puntaje_pensamiento_cientifico <= 300)),
ADD CONSTRAINT chk_puntaje_diseno_sw CHECK (puntaje_diseno_software IS NULL OR (puntaje_diseno_software >= 0 AND puntaje_diseno_software <= 300));

-- Actualizar registros existentes para que los nuevos campos sean compatibles con resultados sin estos módulos
UPDATE resultado_saber_pro
SET anulado = FALSE
WHERE anulado IS NULL;

-- Si hay resultados existentes, puedes setear valores por defecto si es necesario
-- UPDATE resultado_saber_pro
-- SET puntaje_formulacion_proyectos = 0, nivel_formulacion_proyectos = 'Nivel 1'
-- WHERE puntaje_formulacion_proyectos IS NULL;
