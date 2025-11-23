package com.sgsESP.app.service;

import com.sgsESP.app.model.Estudiante;
import com.sgsESP.app.model.ResultadoSaberPro;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class CargaMasivaResultadosService {

    @Autowired
    private EstudianteService estudianteService;

    @Autowired
    private ResultadoSaberProService resultadoService;

    /**
     * Resultado de la carga masiva
     */
    public static class ResultadoCarga {
        public int totalProcesados = 0;
        public int exitosos = 0;
        public int errores = 0;
        public List<String> mensajes = new ArrayList<>();

        public void agregarExito(String mensaje) {
            exitosos++;
            mensajes.add("✓ " + mensaje);
        }

        public void agregarError(String mensaje) {
            errores++;
            mensajes.add("✗ " + mensaje);
        }
    }

    /**
     * Tipos de formato detectados
     */
    private enum TipoFormato {
        RESULTADOS_CON_NIVELES,      // 20 columnas: registro + puntajes + niveles
        RESULTADOS_SIN_NIVELES,      // 11 columnas: registro + puntajes (sin niveles)
        COMPLETO_CON_NIVELES,        // 28 columnas: estudiante + puntajes + niveles
        COMPLETO_SIN_NIVELES         // 20 columnas: estudiante + puntajes (sin niveles)
    }

    /**
     * Procesar archivo Excel de resultados
     */
    public ResultadoCarga procesarArchivoResultados(MultipartFile archivo) throws IOException {
        ResultadoCarga resultado = new ResultadoCarga();

        if (archivo.isEmpty()) {
            resultado.agregarError("El archivo está vacío");
            return resultado;
        }

        try (InputStream is = archivo.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            // Detectar formato según número de columnas
            Row primeraFila = sheet.getRow(1); // Fila después del encabezado
            if (primeraFila == null) {
                resultado.agregarError("El archivo no tiene datos");
                return resultado;
            }

            int numColumnas = primeraFila.getLastCellNum();
            TipoFormato formato = detectarFormato(numColumnas);

            int filaInicio = 1; // Fila 0 es encabezado

            for (int i = filaInicio; i <= sheet.getLastRowNum(); i++) {
                Row fila = sheet.getRow(i);
                if (fila == null) continue;

                resultado.totalProcesados++;

                try {
                    procesarFilaSegunFormato(fila, formato, i + 1, resultado);
                } catch (Exception e) {
                    resultado.agregarError("Fila " + (i + 1) + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            resultado.agregarError("Error al procesar el archivo: " + e.getMessage());
        }

        return resultado;
    }

    /**
     * Detectar formato según número de columnas
     */
    private TipoFormato detectarFormato(int numColumnas) {
        if (numColumnas >= 28) {
            return TipoFormato.COMPLETO_CON_NIVELES;  // 28 columnas
        } else if (numColumnas >= 20 && numColumnas < 28) {
            return TipoFormato.COMPLETO_SIN_NIVELES;   // 20 columnas
        } else if (numColumnas >= 19 && numColumnas < 20) {
            return TipoFormato.RESULTADOS_CON_NIVELES; // 20 columnas (solo resultados)
        } else {
            return TipoFormato.RESULTADOS_SIN_NIVELES; // 11 columnas
        }
    }

    /**
     * Procesar fila según el formato detectado
     */
    private void procesarFilaSegunFormato(Row fila, TipoFormato formato, int numeroFila, ResultadoCarga resultado) {
        switch (formato) {
            case RESULTADOS_CON_NIVELES:
                procesarResultadosConNiveles(fila, numeroFila, resultado, false);
                break;
            case RESULTADOS_SIN_NIVELES:
                procesarResultadosSinNiveles(fila, numeroFila, resultado, false);
                break;
            case COMPLETO_CON_NIVELES:
                procesarCompletoConNiveles(fila, numeroFila, resultado);
                break;
            case COMPLETO_SIN_NIVELES:
                procesarCompletoSinNiveles(fila, numeroFila, resultado);
                break;
        }
    }

    /**
     * Procesar FORMATO 1: Solo resultados CON niveles (20 columnas)
     */
    private void procesarResultadosConNiveles(Row fila, int numeroFila, ResultadoCarga resultado, boolean incluirEstudiante) {
        String numRegistro = obtenerValorCelda(fila.getCell(0));
        if (numRegistro == null || numRegistro.isEmpty()) {
            throw new IllegalArgumentException("Número de registro es obligatorio");
        }

        // Validar que el estudiante exista
        Estudiante estudiante = estudianteService.buscarPorRegistroIcfes(numRegistro);
        if (estudiante == null) {
            throw new IllegalArgumentException("No existe estudiante con registro ICFES: " + numRegistro);
        }

        // Verificar si es ANULADO
        String puntajeStr = obtenerValorCelda(fila.getCell(1));
        if ("ANULADO".equalsIgnoreCase(puntajeStr)) {
            ResultadoSaberPro resultadoAnulado = crearResultadoAnulado(numRegistro);
            resultadoService.guardarResultado(resultadoAnulado);
            resultado.agregarExito("Fila " + numeroFila + ": Resultado ANULADO registrado para " + numRegistro);
            return;
        }

        // Crear resultado
        ResultadoSaberPro resultadoSaber = new ResultadoSaberPro();
        resultadoSaber.setNumRegistroIcfes(numRegistro);
        resultadoSaber.setAnulado(false);
        resultadoSaber.setPuntajeGlobal(Integer.parseInt(puntajeStr));
        resultadoSaber.setPuntajeComunicacionEscrita(Integer.parseInt(obtenerValorCelda(fila.getCell(3))));
        resultadoSaber.setPuntajeRazonamientoCuantitativo(Integer.parseInt(obtenerValorCelda(fila.getCell(5))));
        resultadoSaber.setPuntajeLecturaCritica(Integer.parseInt(obtenerValorCelda(fila.getCell(7))));
        resultadoSaber.setPuntajeCompetenciasCiudadanas(Integer.parseInt(obtenerValorCelda(fila.getCell(9))));
        resultadoSaber.setPuntajeIngles(Integer.parseInt(obtenerValorCelda(fila.getCell(11))));
        resultadoSaber.setPuntajeFormulacionProyectos(Integer.parseInt(obtenerValorCelda(fila.getCell(13))));
        resultadoSaber.setPuntajePensamientoCientifico(Integer.parseInt(obtenerValorCelda(fila.getCell(15))));
        resultadoSaber.setPuntajeDisenoSoftware(Integer.parseInt(obtenerValorCelda(fila.getCell(17))));
        resultadoSaber.setNivelIngles(obtenerValorCelda(fila.getCell(19)));

        // Guardar resultado (niveles se calculan automáticamente)
        resultadoService.guardarResultado(resultadoSaber);

        resultado.agregarExito("Fila " + numeroFila + ": Resultado guardado para " + estudiante.getNombreCompleto() + " - " + numRegistro);
    }

    /**
     * Procesar FORMATO 2: Solo resultados SIN niveles (11 columnas)
     */
    private void procesarResultadosSinNiveles(Row fila, int numeroFila, ResultadoCarga resultado, boolean incluirEstudiante) {
        String numRegistro = obtenerValorCelda(fila.getCell(0));
        if (numRegistro == null || numRegistro.isEmpty()) {
            throw new IllegalArgumentException("Número de registro es obligatorio");
        }

        // Validar que el estudiante exista
        Estudiante estudiante = estudianteService.buscarPorRegistroIcfes(numRegistro);
        if (estudiante == null) {
            throw new IllegalArgumentException("No existe estudiante con registro ICFES: " + numRegistro);
        }

        // Verificar si es ANULADO
        String puntajeStr = obtenerValorCelda(fila.getCell(1));
        if ("ANULADO".equalsIgnoreCase(puntajeStr)) {
            ResultadoSaberPro resultadoAnulado = crearResultadoAnulado(numRegistro);
            resultadoService.guardarResultado(resultadoAnulado);
            resultado.agregarExito("Fila " + numeroFila + ": Resultado ANULADO registrado para " + numRegistro);
            return;
        }

        // Crear resultado (niveles se calculan automáticamente)
        ResultadoSaberPro resultadoSaber = new ResultadoSaberPro();
        resultadoSaber.setNumRegistroIcfes(numRegistro);
        resultadoSaber.setAnulado(false);
        resultadoSaber.setPuntajeGlobal(Integer.parseInt(puntajeStr));
        resultadoSaber.setPuntajeComunicacionEscrita(Integer.parseInt(obtenerValorCelda(fila.getCell(2))));
        resultadoSaber.setPuntajeRazonamientoCuantitativo(Integer.parseInt(obtenerValorCelda(fila.getCell(3))));
        resultadoSaber.setPuntajeLecturaCritica(Integer.parseInt(obtenerValorCelda(fila.getCell(4))));
        resultadoSaber.setPuntajeCompetenciasCiudadanas(Integer.parseInt(obtenerValorCelda(fila.getCell(5))));
        resultadoSaber.setPuntajeIngles(Integer.parseInt(obtenerValorCelda(fila.getCell(6))));
        resultadoSaber.setPuntajeFormulacionProyectos(Integer.parseInt(obtenerValorCelda(fila.getCell(7))));
        resultadoSaber.setPuntajePensamientoCientifico(Integer.parseInt(obtenerValorCelda(fila.getCell(8))));
        resultadoSaber.setPuntajeDisenoSoftware(Integer.parseInt(obtenerValorCelda(fila.getCell(9))));
        resultadoSaber.setNivelIngles(obtenerValorCelda(fila.getCell(10)));

        // Guardar resultado (niveles se calculan automáticamente)
        resultadoService.guardarResultado(resultadoSaber);

        resultado.agregarExito("Fila " + numeroFila + ": Resultado guardado para " + estudiante.getNombreCompleto() + " - " + numRegistro);
    }

    /**
     * Procesar FORMATO 3: Estudiante + Resultados CON niveles (28 columnas)
     */
    private void procesarCompletoConNiveles(Row fila, int numeroFila, ResultadoCarga resultado) {
        // Crear/validar estudiante
        crearEstudianteDesdeFila(fila, numeroFila);

        // Número de registro está en columna 8
        String numRegistro = obtenerValorCelda(fila.getCell(8));
        if (numRegistro == null || numRegistro.isEmpty()) {
            throw new IllegalArgumentException("Número de registro es obligatorio");
        }

        Estudiante estudiante = estudianteService.buscarPorRegistroIcfes(numRegistro);

        // Verificar si es ANULADO (columna 9)
        String puntajeStr = obtenerValorCelda(fila.getCell(9));
        if ("ANULADO".equalsIgnoreCase(puntajeStr)) {
            ResultadoSaberPro resultadoAnulado = crearResultadoAnulado(numRegistro);
            resultadoService.guardarResultado(resultadoAnulado);
            resultado.agregarExito("Fila " + numeroFila + ": Resultado ANULADO registrado para " + numRegistro);
            return;
        }

        // Crear resultado (columnas 9 en adelante son resultados)
        ResultadoSaberPro resultadoSaber = new ResultadoSaberPro();
        resultadoSaber.setNumRegistroIcfes(numRegistro);
        resultadoSaber.setAnulado(false);
        resultadoSaber.setPuntajeGlobal(Integer.parseInt(puntajeStr));
        resultadoSaber.setPuntajeComunicacionEscrita(Integer.parseInt(obtenerValorCelda(fila.getCell(11))));
        resultadoSaber.setPuntajeRazonamientoCuantitativo(Integer.parseInt(obtenerValorCelda(fila.getCell(13))));
        resultadoSaber.setPuntajeLecturaCritica(Integer.parseInt(obtenerValorCelda(fila.getCell(15))));
        resultadoSaber.setPuntajeCompetenciasCiudadanas(Integer.parseInt(obtenerValorCelda(fila.getCell(17))));
        resultadoSaber.setPuntajeIngles(Integer.parseInt(obtenerValorCelda(fila.getCell(19))));
        resultadoSaber.setPuntajeFormulacionProyectos(Integer.parseInt(obtenerValorCelda(fila.getCell(21))));
        resultadoSaber.setPuntajePensamientoCientifico(Integer.parseInt(obtenerValorCelda(fila.getCell(23))));
        resultadoSaber.setPuntajeDisenoSoftware(Integer.parseInt(obtenerValorCelda(fila.getCell(25))));
        resultadoSaber.setNivelIngles(obtenerValorCelda(fila.getCell(27)));

        // Guardar resultado
        resultadoService.guardarResultado(resultadoSaber);

        resultado.agregarExito("Fila " + numeroFila + ": Estudiante y resultado guardados para " + estudiante.getNombreCompleto() + " - " + numRegistro);
    }

    /**
     * Procesar FORMATO 4: Estudiante + Resultados SIN niveles (20 columnas)
     */
    private void procesarCompletoSinNiveles(Row fila, int numeroFila, ResultadoCarga resultado) {
        // Crear/validar estudiante
        crearEstudianteDesdeFila(fila, numeroFila);

        // Número de registro duplicado en columnas 8 y 9 (usar columna 9)
        String numRegistro = obtenerValorCelda(fila.getCell(9));
        if (numRegistro == null || numRegistro.isEmpty()) {
            throw new IllegalArgumentException("Número de registro es obligatorio");
        }

        Estudiante estudiante = estudianteService.buscarPorRegistroIcfes(numRegistro);

        // Verificar si es ANULADO (columna 10)
        String puntajeStr = obtenerValorCelda(fila.getCell(10));
        if ("ANULADO".equalsIgnoreCase(puntajeStr)) {
            ResultadoSaberPro resultadoAnulado = crearResultadoAnulado(numRegistro);
            resultadoService.guardarResultado(resultadoAnulado);
            resultado.agregarExito("Fila " + numeroFila + ": Resultado ANULADO registrado para " + numRegistro);
            return;
        }

        // Crear resultado (columnas 10 en adelante son resultados)
        ResultadoSaberPro resultadoSaber = new ResultadoSaberPro();
        resultadoSaber.setNumRegistroIcfes(numRegistro);
        resultadoSaber.setAnulado(false);
        resultadoSaber.setPuntajeGlobal(Integer.parseInt(puntajeStr));
        resultadoSaber.setPuntajeComunicacionEscrita(Integer.parseInt(obtenerValorCelda(fila.getCell(11))));
        resultadoSaber.setPuntajeRazonamientoCuantitativo(Integer.parseInt(obtenerValorCelda(fila.getCell(12))));
        resultadoSaber.setPuntajeLecturaCritica(Integer.parseInt(obtenerValorCelda(fila.getCell(13))));
        resultadoSaber.setPuntajeCompetenciasCiudadanas(Integer.parseInt(obtenerValorCelda(fila.getCell(14))));
        resultadoSaber.setPuntajeIngles(Integer.parseInt(obtenerValorCelda(fila.getCell(15))));
        resultadoSaber.setPuntajeFormulacionProyectos(Integer.parseInt(obtenerValorCelda(fila.getCell(16))));
        resultadoSaber.setPuntajePensamientoCientifico(Integer.parseInt(obtenerValorCelda(fila.getCell(17))));
        resultadoSaber.setPuntajeDisenoSoftware(Integer.parseInt(obtenerValorCelda(fila.getCell(18))));
        resultadoSaber.setNivelIngles(obtenerValorCelda(fila.getCell(19)));

        // Guardar resultado (niveles se calculan automáticamente)
        resultadoService.guardarResultado(resultadoSaber);

        resultado.agregarExito("Fila " + numeroFila + ": Estudiante y resultado guardados para " + estudiante.getNombreCompleto() + " - " + numRegistro);
    }

    /**
     * Crear estudiante desde las primeras 9 columnas de la fila
     */
    private void crearEstudianteDesdeFila(Row fila, int numeroFila) {
        String numDoc = obtenerValorCelda(fila.getCell(1));
        if (numDoc == null || numDoc.isEmpty()) {
            throw new IllegalArgumentException("Número de documento es obligatorio");
        }

        // Verificar si el estudiante ya existe
        Estudiante existente = estudianteService.buscarPorDocumento(numDoc);
        if (existente != null) {
            return; // Ya existe, no crear de nuevo
        }

        // Crear nuevo estudiante
        Estudiante estudiante = new Estudiante();

        String tipoDoc = obtenerValorCelda(fila.getCell(0));
        if (tipoDoc != null && !tipoDoc.isEmpty()) {
            estudiante.setTipoDocumento(Estudiante.TipoDocumento.valueOf(tipoDoc.toUpperCase().trim()));
        }

        estudiante.setNumDocumento(numDoc.trim());
        estudiante.setPrimerApellido(obtenerValorCelda(fila.getCell(2)).trim());
        estudiante.setSegundoApellido(obtenerValorCelda(fila.getCell(3)));
        estudiante.setPrimerNombre(obtenerValorCelda(fila.getCell(4)).trim());
        estudiante.setSegundoNombre(obtenerValorCelda(fila.getCell(5)));

        String correo = obtenerValorCelda(fila.getCell(6));
        if (correo == null || correo.isEmpty()) {
            throw new IllegalArgumentException("Correo electrónico es obligatorio");
        }
        estudiante.setCorreoElectronico(correo.trim());

        String telefono = obtenerValorCelda(fila.getCell(7));
        estudiante.setNumTelefono(telefono != null ? telefono.replaceAll("\\s+", "") : null);

        String registroIcfes = obtenerValorCelda(fila.getCell(8));
        if (registroIcfes == null || registroIcfes.isEmpty()) {
            throw new IllegalArgumentException("Número de registro ICFES es obligatorio");
        }
        estudiante.setNumRegistroIcfes(registroIcfes.trim());

        estudiante.setProgramaAcademico(null);
        estudiante.setPropuestaTgAprobada(false);

        estudianteService.crearEstudiante(estudiante);
    }

    /**
     * Crear resultado ANULADO con valores por defecto para campos NOT NULL
     */
    private ResultadoSaberPro crearResultadoAnulado(String numRegistroIcfes) {
        ResultadoSaberPro resultado = new ResultadoSaberPro();
        resultado.setNumRegistroIcfes(numRegistroIcfes);
        resultado.setAnulado(true);

        // Establecer valores por defecto para campos NOT NULL
        resultado.setPuntajeGlobal(0);
        resultado.setPuntajeComunicacionEscrita(0);
        resultado.setPuntajeRazonamientoCuantitativo(0);
        resultado.setPuntajeLecturaCritica(0);
        resultado.setPuntajeCompetenciasCiudadanas(0);
        resultado.setPuntajeIngles(0);

        // Niveles por defecto
        resultado.setNivelGlobal("Nivel 1");
        resultado.setNivelComunicacionEscrita("Nivel 1");
        resultado.setNivelRazonamientoCuantitativo("Nivel 1");
        resultado.setNivelLecturaCritica("Nivel 1");
        resultado.setNivelCompetenciasCiudadanas("Nivel 1");
        resultado.setNivelIngles("A-");

        return resultado;
    }

    /**
     * Obtener valor de una celda como String
     */
    private String obtenerValorCelda(Cell celda) {
        if (celda == null) {
            return null;
        }

        switch (celda.getCellType()) {
            case STRING:
                return celda.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(celda)) {
                    return celda.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) celda.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(celda.getBooleanCellValue());
            case FORMULA:
                return celda.getCellFormula();
            default:
                return null;
        }
    }
}
