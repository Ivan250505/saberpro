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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/estudiante")
public class EstudianteController {

    @Autowired
    private EstudianteService estudianteService;

    @Autowired
    private ResultadoSaberProService resultadoService;

    @Autowired
    private IncentivoService incentivoService;

    /**
     * Verificar que el usuario es estudiante y obtener sus datos
     */
    private Optional<Estudiante> verificarYObtenerEstudiante(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || usuario.getRol() != Usuario.Rol.ESTUDIANTE) {
            return Optional.empty();
        }
        return estudianteService.obtenerPorCorreo(usuario.getCorreoElectronico());
    }

    /**
     * Dashboard del estudiante
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Optional<Estudiante> estudianteOpt = verificarYObtenerEstudiante(session);
        if (estudianteOpt.isEmpty()) {
            return "redirect:/login";
        }

        Estudiante estudiante = estudianteOpt.get();
        Optional<ResultadoSaberPro> resultado = resultadoService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());
        Optional<IncentivoUTS> incentivo = incentivoService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        model.addAttribute("usuario", usuario);
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("resultado", resultado.orElse(null));
        model.addAttribute("incentivo", incentivo.orElse(null));

        return "estudiante/dashboard";
    }

    /**
     * Ver resultados del estudiante
     */
    @GetMapping("/resultados")
    public String verResultados(HttpSession session, Model model) {
        Optional<Estudiante> estudianteOpt = verificarYObtenerEstudiante(session);
        if (estudianteOpt.isEmpty()) {
            return "redirect:/login";
        }

        Estudiante estudiante = estudianteOpt.get();
        Optional<ResultadoSaberPro> resultado = resultadoService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        model.addAttribute("usuario", usuario);
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("resultado", resultado.orElse(null));

        return "estudiante/resultados";
    }

    /**
     * Ver beneficios del estudiante
     */
    @GetMapping("/beneficios")
    public String verBeneficios(HttpSession session, Model model) {
        Optional<Estudiante> estudianteOpt = verificarYObtenerEstudiante(session);
        if (estudianteOpt.isEmpty()) {
            return "redirect:/login";
        }

        Estudiante estudiante = estudianteOpt.get();
        Optional<ResultadoSaberPro> resultado = resultadoService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());
        Optional<IncentivoUTS> incentivo = incentivoService.obtenerPorRegistroIcfes(estudiante.getNumRegistroIcfes());

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        model.addAttribute("usuario", usuario);
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("resultado", resultado.orElse(null));
        model.addAttribute("incentivo", incentivo.orElse(null));

        return "estudiante/beneficios";
    }
}