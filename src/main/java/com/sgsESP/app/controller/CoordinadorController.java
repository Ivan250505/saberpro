package com.sgsESP.app.controller;

import com.sgsESP.app.model.Estudiante;
import com.sgsESP.app.model.IncentivoUTS;
import com.sgsESP.app.model.ResultadoSaberPro;
import com.sgsESP.app.model.Usuario;
import com.sgsESP.app.service.EstudianteService;
import com.sgsESP.app.service.IncentivoService;
import com.sgsESP.app.service.ResultadoSaberProService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/coordinador")
public class CoordinadorController {

    @Autowired
    private EstudianteService estudianteService;

    @Autowired
    private ResultadoSaberProService resultadoService;

    @Autowired
    private IncentivoService incentivoService;

    @Autowired
    private com.sgsESP.app.service.CargaMasivaService cargaMasivaService;

    @Autowired
    private com.sgsESP.app.service.CargaMasivaResultadosService cargaMasivaResultadosService;
    @Autowired
    private com.sgsESP.app.service.AutenticacionService autenticacionService;

    /**
     * Verificar que el usuario es coordinador
     */
    private boolean verificarCoordinador(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.getRol() == Usuario.Rol.COORDINADOR;
    }

    /**
     * Dashboard del coordinador
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        ResultadoSaberProService.EstadisticasResultados stats = resultadoService.obtenerEstadisticas();

        model.addAttribute("usuario", usuario);
        model.addAttribute("totalEstudiantes", estudianteService.contarEstudiantes());
        model.addAttribute("totalResultados", stats.totalResultados);
        model.addAttribute("promedioGlobal", stats.promedioGlobal);
        model.addAttribute("totalExonerados", incentivoService.contarExonerados());

        return "coordinador/dashboard";
    }

    /**
     * CRUD DE ESTUDIANTES
     */

    @GetMapping("/estudiantes")
    public String listarEstudiantes(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        List<Estudiante> estudiantes = estudianteService.obtenerTodos();
        model.addAttribute("estudiantes", estudiantes);
        return "coordinador/estudiantes";
    }

    @GetMapping("/estudiantes/nuevo")
    public String formularioNuevoEstudiante(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        model.addAttribute("estudiante", new Estudiante());
        return "coordinador/estudiante-form";
    }

    @PostMapping("/estudiantes/crear")
    public String crearEstudiante(
            @ModelAttribute Estudiante estudiante,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        try {
            // Validar que no exista otro estudiante con el mismo correo
            Optional<Estudiante> estudiantePorCorreo = estudianteService.obtenerPorCorreo(estudiante.getCorreoElectronico());
            if (estudiantePorCorreo.isPresent()) {
                return "redirect:/coordinador/estudiantes/nuevo?error=email";
            }

            // Validar que no exista otro estudiante con el mismo documento
            Optional<Estudiante> estudiantePorDocumento = estudianteService.obtenerPorDocumento(estudiante.getNumDocumento());
            if (estudiantePorDocumento.isPresent()) {
                return "redirect:/coordinador/estudiantes/nuevo?error=documento";
            }

            // Validar que no exista otro estudiante con el mismo registro ICFES
            Optional<Estudiante> estudiantePorIcfes = estudianteService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());
            if (estudiantePorIcfes.isPresent()) {
                return "redirect:/coordinador/estudiantes/nuevo?error=icfes";
            }

            // Si todo está bien, crear el estudiante
            estudianteService.crearEstudiante(estudiante);
            return "redirect:/coordinador/estudiantes?success=true";
            
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("estudiante", estudiante);
            return "coordinador/estudiante-form";
        }
    }

    @GetMapping("/estudiantes/editar/{numDocumento}")
    public String formularioEditarEstudiante(
            @PathVariable String numDocumento,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        Optional<Estudiante> estudiante = estudianteService.obtenerPorDocumento(numDocumento);
        if (estudiante.isEmpty()) {
            return "redirect:/coordinador/estudiantes?error=notfound";
        }

        model.addAttribute("estudiante", estudiante.get());
        return "coordinador/estudiante-form";
    }

   
    @PostMapping("/estudiantes/actualizar/{numDocumento}")
    public String actualizarEstudiante(
            @PathVariable String numDocumento,
            @ModelAttribute Estudiante estudiante,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        try {
            // Verificar que el estudiante existe
            Optional<Estudiante> estudianteExistenteOpt = estudianteService.obtenerPorDocumento(numDocumento);
            if (estudianteExistenteOpt.isEmpty()) {
                return "redirect:/coordinador/estudiantes?error=notfound";
            }
            
            Estudiante estudianteExistente = estudianteExistenteOpt.get();

            // Validar que el correo no esté siendo usado por otro estudiante
            Optional<Estudiante> estudiantePorCorreo = estudianteService.obtenerPorCorreo(estudiante.getCorreoElectronico());
            if (estudiantePorCorreo.isPresent() && 
                !estudiantePorCorreo.get().getNumDocumento().equals(numDocumento)) {
                return "redirect:/coordinador/estudiantes/editar/" + numDocumento + "?error=email";
            }

            // Preservar campos que no deben cambiar
            estudiante.setNumDocumento(numDocumento);
            estudiante.setNumRegistroIcfes(estudianteExistente.getNumRegistroIcfes());
            
            // Actualizar
            estudianteService.actualizarEstudiante(numDocumento, estudiante);
            return "redirect:/coordinador/estudiantes?updated=true";
            
        } catch (IllegalArgumentException e) {
            return "redirect:/coordinador/estudiantes?error=notfound";
        } catch (Exception e) {
            model.addAttribute("error", "Error al actualizar: " + e.getMessage());
            model.addAttribute("estudiante", estudiante);
            return "coordinador/estudiante-form";
        }
    }

    @PostMapping("/estudiantes/eliminar/{numDocumento}")
    public String eliminarEstudiante(
            @PathVariable String numDocumento,
            HttpSession session
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        estudianteService.eliminarEstudiante(numDocumento);
        return "redirect:/coordinador/estudiantes?deleted=true";
    }
    @GetMapping("/informes/general")
    public String informeGeneral(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        // Puedes cargar datos si quieres mostrar estadísticas
        List<ResultadoSaberPro> resultados = resultadoService.obtenerTodos();
        model.addAttribute("resultados", resultados);

        return "coordinador/informe-general";
    }


    /**
     * CARGA MASIVA DE ESTUDIANTES DESDE EXCEL
     */
    @PostMapping("/estudiantes/carga-masiva")
    public String cargaMasivaEstudiantes(
            @RequestParam("archivo") org.springframework.web.multipart.MultipartFile archivo,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        try {
            com.sgsESP.app.service.CargaMasivaService.ResultadoCarga resultado =
                    cargaMasivaService.procesarArchivoEstudiantes(archivo);

            model.addAttribute("resultado", resultado);
            model.addAttribute("estudiantes", estudianteService.obtenerTodos());
            return "coordinador/resultado-carga-masiva";

        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar el archivo: " + e.getMessage());
            model.addAttribute("estudiantes", estudianteService.obtenerTodos());
            return "coordinador/estudiantes";
        }
    }

    /**
     * CRUD DE RESULTADOS
     */

    @GetMapping("/resultados")
    public String listarResultados(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        List<ResultadoSaberPro> resultados = resultadoService.obtenerTodos();
        model.addAttribute("resultados", resultados);
        return "coordinador/resultados";
    }

    /**
     * CARGA MASIVA DE RESULTADOS DESDE EXCEL
     */
    @PostMapping("/resultados/carga-masiva")
    public String cargaMasivaResultados(
            @RequestParam("archivo") org.springframework.web.multipart.MultipartFile archivo,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        try {
            com.sgsESP.app.service.CargaMasivaResultadosService.ResultadoCarga resultado =
                    cargaMasivaResultadosService.procesarArchivoResultados(archivo);

            model.addAttribute("resultado", resultado);
            return "coordinador/resultado-carga-masiva-resultados";

        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar el archivo: " + e.getMessage());
            return "redirect:/coordinador/resultados?error";
        }
    }

    @GetMapping("/resultados/nuevo")
    public String formularioNuevoResultado(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        // Obtener solo estudiantes SIN resultados
        List<Estudiante> estudiantesSinResultados = estudianteService.obtenerEstudiantesSinResultados();
        
        model.addAttribute("resultado", new ResultadoSaberPro());
        model.addAttribute("estudiantesSinResultados", estudiantesSinResultados);
        
        return "coordinador/resultado-form";
    }

    @PostMapping("/resultados/crear")
    public String crearResultado(
            @ModelAttribute ResultadoSaberPro resultado,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        try {
            resultadoService.guardarResultado(resultado);
            return "redirect:/coordinador/informes/general?success=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("resultado", resultado);
            model.addAttribute("estudiantesSinResultados", estudianteService.obtenerEstudiantesSinResultados());
            return "coordinador/resultado-form";
        }
    }

    /**
     * Formulario para editar resultado existente
     */
    @GetMapping("/resultados/editar/{numRegistroIcfes}")
    public String formularioEditarResultado(
            @PathVariable String numRegistroIcfes,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        Optional<ResultadoSaberPro> resultado = resultadoService.obtenerPorRegistroIcfes(numRegistroIcfes);
        if (resultado.isEmpty()) {
            return "redirect:/coordinador/informes/general?error=notfound";
        }
        
        model.addAttribute("resultado", resultado.get());
        
        return "coordinador/resultado-edit";
    }

    /**
     * Actualizar resultado existente
     */
   @PostMapping("/resultados/actualizar/{numRegistroIcfes}")
public String actualizarResultado(
        @PathVariable String numRegistroIcfes,
        @ModelAttribute ResultadoSaberPro resultado,
        HttpSession session,
        Model model
) {
    if (!verificarCoordinador(session)) {
        return "redirect:/login";
    }

    try {
        // Obtener el resultado existente
        Optional<ResultadoSaberPro> resultadoExistenteOpt = resultadoService.obtenerPorRegistroIcfes(numRegistroIcfes);
        
        if (resultadoExistenteOpt.isEmpty()) {
            model.addAttribute("error", "Resultado no encontrado");
            return "coordinador/resultado-edit";
        }
        
        ResultadoSaberPro resultadoExistente = resultadoExistenteOpt.get();
        
        // Preservar campos que no deben cambiar
        resultado.setIdResultado(resultadoExistente.getIdResultado());
        resultado.setNumRegistroIcfes(numRegistroIcfes);
        resultado.setFechaCarga(resultadoExistente.getFechaCarga());
        
        // Si la fecha de presentación viene null del formulario, mantener la existente
        if (resultado.getFechaPresentacion() == null && resultadoExistente.getFechaPresentacion() != null) {
            resultado.setFechaPresentacion(resultadoExistente.getFechaPresentacion());
        }
        
        // Verificar que los campos obligatorios no sean null
        if (resultado.getPuntajePensamientoCientifico() == null) {
            resultado.setPuntajePensamientoCientifico(0);
        }
        if (resultado.getPuntajeFormulacionProyectos() == null) {
            resultado.setPuntajeFormulacionProyectos(0);
        }
        if (resultado.getPuntajeDisenoSoftware() == null) {
            resultado.setPuntajeDisenoSoftware(0);
        }
        
        // Actualizar resultado (esto recalculará los niveles e incentivos)
        resultadoService.guardarResultado(resultado);
        
        return "redirect:/coordinador/informes/general?updated=true";
        
    } catch (Exception e) {
        model.addAttribute("error", "Error al actualizar: " + e.getMessage());
        model.addAttribute("resultado", resultado);
        return "coordinador/resultado-edit";
    }
}
    /**
     * INFORMES
     */

   

    @GetMapping("/informes/beneficios")
    public String informeBeneficios(HttpSession session, Model model) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        List<IncentivoUTS> incentivos = incentivoService.obtenerEstudiantesConBeneficios();
        model.addAttribute("incentivos", incentivos);
        return "coordinador/informe-beneficios";
    }

    @GetMapping("/informes/estudiante/{numRegistroIcfes}")
    public String informeEstudiante(
            @PathVariable String numRegistroIcfes,
            HttpSession session,
            Model model
    ) {
        if (!verificarCoordinador(session)) {
            return "redirect:/login";
        }

        Optional<Estudiante> estudiante = estudianteService.obtenerPorRegistroIcfes(numRegistroIcfes);
        Optional<ResultadoSaberPro> resultado = resultadoService.obtenerPorRegistroIcfes(numRegistroIcfes);
        Optional<IncentivoUTS> incentivo = incentivoService.obtenerPorRegistroIcfes(numRegistroIcfes);

        if (estudiante.isEmpty()) {
            return "redirect:/coordinador/estudiantes?error=notfound";
        }

        model.addAttribute("estudiante", estudiante.get());
        model.addAttribute("resultado", resultado.orElse(null));
        model.addAttribute("incentivo", incentivo.orElse(null));

        return "coordinador/informe-estudiante";
    }
    @PostMapping("/estudiantes/cambiar-password/{numDocumento}")
    @ResponseBody
    public ResponseEntity<?> cambiarPasswordEstudiante(
            @PathVariable String numDocumento,
            @RequestBody java.util.Map<String, String> payload,
            HttpSession session
    ) {
        if (!verificarCoordinador(session)) {
            return ResponseEntity.status(403).body(java.util.Map.of("error", "No autorizado"));
        }

        try {
            String nuevaPassword = payload.get("nuevaPassword");
            
            if (nuevaPassword == null || nuevaPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "La contraseña no puede estar vacía"));
            }

            // Obtener estudiante
            Optional<Estudiante> estudianteOpt = estudianteService.obtenerPorDocumento(numDocumento);
            if (estudianteOpt.isEmpty()) {
                return ResponseEntity.status(404).body(java.util.Map.of("error", "Estudiante no encontrado"));
            }

            Estudiante estudiante = estudianteOpt.get();
            
            // Cambiar password del usuario asociado
            autenticacionService.cambiarPassword(estudiante.getCorreoElectronico(), nuevaPassword);
            
            return ResponseEntity.ok(java.util.Map.of(
                "success", true,
                "mensaje", "Contraseña actualizada exitosamente"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("error", "Error al cambiar contraseña: " + e.getMessage()));
        }
    }
}