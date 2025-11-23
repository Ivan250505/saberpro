package com.sgsESP.app.service;

import com.sgsESP.app.model.Estudiante;
import com.sgsESP.app.model.Usuario;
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
public class CargaMasivaService {

    @Autowired
    private EstudianteService estudianteService;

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
     * Procesar archivo Excel de estudiantes
     *
     * Columnas esperadas (en orden):
     * 1. Tipo de documento (CC, CE, TI, PAS)
     * 2. Número de documento
     * 3. Primer apellido
     * 4. Segundo apellido
     * 5. Primer nombre
     * 6. Segundo nombre
     * 7. Correo electrónico
     * 8. Número de teléfono
     * 9. Número de registro ICFES
     */
    public ResultadoCarga procesarArchivoEstudiantes(MultipartFile archivo) throws IOException {
        ResultadoCarga resultado = new ResultadoCarga();

        if (archivo.isEmpty()) {
            resultado.agregarError("El archivo está vacío");
            return resultado;
        }

        try (InputStream is = archivo.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int filaInicio = 1; // Asumimos que la fila 0 es el encabezado

            for (int i = filaInicio; i <= sheet.getLastRowNum(); i++) {
                Row fila = sheet.getRow(i);
                if (fila == null) continue;

                resultado.totalProcesados++;

                try {
                    Estudiante estudiante = procesarFila(fila, i + 1);
                    estudianteService.crearEstudiante(estudiante);
                    resultado.agregarExito("Fila " + (i + 1) + ": " + estudiante.getNombreCompleto() + " - " + estudiante.getNumDocumento());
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
     * Procesar una fila del Excel
     */
    private Estudiante procesarFila(Row fila, int numeroFila) {
        Estudiante estudiante = new Estudiante();

        try {
            // Columna 0: Tipo de documento
            String tipoDoc = obtenerValorCelda(fila.getCell(0));
            if (tipoDoc != null && !tipoDoc.isEmpty()) {
                estudiante.setTipoDocumento(Estudiante.TipoDocumento.valueOf(tipoDoc.toUpperCase().trim()));
            }

            // Columna 1: Número de documento
            String numDoc = obtenerValorCelda(fila.getCell(1));
            if (numDoc == null || numDoc.isEmpty()) {
                throw new IllegalArgumentException("Número de documento es obligatorio");
            }
            estudiante.setNumDocumento(numDoc.trim());

            // Columna 2: Primer apellido
            String primerApellido = obtenerValorCelda(fila.getCell(2));
            if (primerApellido == null || primerApellido.isEmpty()) {
                throw new IllegalArgumentException("Primer apellido es obligatorio");
            }
            estudiante.setPrimerApellido(primerApellido.trim());

            // Columna 3: Segundo apellido
            String segundoApellido = obtenerValorCelda(fila.getCell(3));
            estudiante.setSegundoApellido(segundoApellido != null ? segundoApellido.trim() : null);

            // Columna 4: Primer nombre
            String primerNombre = obtenerValorCelda(fila.getCell(4));
            if (primerNombre == null || primerNombre.isEmpty()) {
                throw new IllegalArgumentException("Primer nombre es obligatorio");
            }
            estudiante.setPrimerNombre(primerNombre.trim());

            // Columna 5: Segundo nombre
            String segundoNombre = obtenerValorCelda(fila.getCell(5));
            estudiante.setSegundoNombre(segundoNombre != null ? segundoNombre.trim() : null);

            // Columna 6: Correo electrónico
            String correo = obtenerValorCelda(fila.getCell(6));
            if (correo == null || correo.isEmpty()) {
                throw new IllegalArgumentException("Correo electrónico es obligatorio");
            }
            estudiante.setCorreoElectronico(correo.trim());

            // Columna 7: Número de teléfono
            String telefono = obtenerValorCelda(fila.getCell(7));
            // Limpiar espacios del teléfono para cumplir con el constraint de BD
            estudiante.setNumTelefono(telefono != null ? telefono.replaceAll("\\s+", "") : null);

            // Columna 8: Número de registro ICFES
            String registroIcfes = obtenerValorCelda(fila.getCell(8));
            if (registroIcfes == null || registroIcfes.isEmpty()) {
                throw new IllegalArgumentException("Número de registro ICFES es obligatorio");
            }
            estudiante.setNumRegistroIcfes(registroIcfes.trim());

            // Programa académico por defecto (puede ser nulo)
            estudiante.setProgramaAcademico(null);

            // Propuesta TG no aprobada por defecto
            estudiante.setPropuestaTgAprobada(false);

            return estudiante;

        } catch (Exception e) {
            throw new IllegalArgumentException("Error en la fila " + numeroFila + ": " + e.getMessage());
        }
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
                // Si es numérico, convertir a String sin decimales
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
