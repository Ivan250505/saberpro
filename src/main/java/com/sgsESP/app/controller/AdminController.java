package com.sgsESP.app.controller;

import com.sgsESP.app.model.ConfiguracionIncentivo;
import com.sgsESP.app.model.Usuario;
import com.sgsESP.app.service.AutenticacionService;
import com.sgsESP.app.service.ConfiguracionIncentivoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AutenticacionService autenticacionService;

    @Autowired
    private ConfiguracionIncentivoService configuracionService;

    /**
     * Verificar que el usuario es admin
     */
    private boolean verificarAdmin(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.getRol() == Usuario.Rol.ADMIN;
    }

    /**
     * Dashboard del administrador
     */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        model.addAttribute("usuario", usuario);
        return "admin/dashboard";
    }

    /**
     * Listar coordinadores
     */
    @GetMapping("/coordinadores")
    public String listarCoordinadores(HttpSession session, Model model) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        List<Usuario> coordinadores = autenticacionService.obtenerCoordinadores();
        model.addAttribute("coordinadores", coordinadores);
        return "admin/coordinadores";
    }

    /**
     * Crear coordinador
     */
    @PostMapping("/coordinadores/crear")
    public String crearCoordinador(
            @RequestParam String correo,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        try {
            autenticacionService.crearUsuario(correo, password, Usuario.Rol.COORDINADOR);
            return "redirect:/admin/coordinadores?success=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/coordinadores";
        }
    }

    /**
     * Configuración de incentivos
     */
    @GetMapping("/configuracion-incentivos")
    public String configuracionIncentivos(HttpSession session, Model model) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        List<ConfiguracionIncentivo> configuraciones = configuracionService.obtenerTodas();
        model.addAttribute("configuraciones", configuraciones);
        return "admin/configuracion-incentivos";
    }

    /**
     * Crear configuración de incentivo
     */
    @PostMapping("/configuracion-incentivos/crear")
    public String crearConfiguracion(
            @ModelAttribute ConfiguracionIncentivo configuracion,
            HttpSession session
    ) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        configuracionService.crearConfiguracion(configuracion);
        return "redirect:/admin/configuracion-incentivos?success=true";
    }

    /**
     * Actualizar configuración de incentivo
     */
    @PostMapping("/configuracion-incentivos/actualizar/{id}")
    public String actualizarConfiguracion(
            @PathVariable Integer id,
            @ModelAttribute ConfiguracionIncentivo configuracion,
            HttpSession session
    ) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        configuracionService.actualizarConfiguracion(id, configuracion);
        return "redirect:/admin/configuracion-incentivos?updated=true";
    }

    /**
     * Eliminar configuración de incentivo
     */
    @PostMapping("/configuracion-incentivos/eliminar/{id}")
    public String eliminarConfiguracion(
            @PathVariable Integer id,
            HttpSession session
    ) {
        if (!verificarAdmin(session)) {
            return "redirect:/login";
        }

        configuracionService.eliminarConfiguracion(id);
        return "redirect:/admin/configuracion-incentivos?deleted=true";
    }
}
