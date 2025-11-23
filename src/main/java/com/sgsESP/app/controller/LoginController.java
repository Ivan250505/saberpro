package com.sgsESP.app.controller;

import com.sgsESP.app.model.Usuario;
import com.sgsESP.app.service.AutenticacionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {

    @Autowired
    private AutenticacionService autenticacionService;

    /**
     * Página de inicio / Login
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    /**
     * Mostrar formulario de login
     */
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        // Si ya está autenticado, redirigir según rol
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario != null) {
            return redirigirSegunRol(usuario);
        }
        return "login";
    }

    /**
     * Procesar login
     */
    @PostMapping("/login")
    public String procesarLogin(
            @RequestParam String correo,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        Optional<Usuario> usuario = autenticacionService.autenticar(correo, password);

        if (usuario.isPresent()) {
            // Guardar usuario en sesión
            session.setAttribute("usuario", usuario.get());
            return redirigirSegunRol(usuario.get());
        } else {
            model.addAttribute("error", "Correo o contraseña incorrectos");
            return "login";
        }
    }

    /**
     * Cerrar sesión
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }

    /**
     * Redirigir según el rol del usuario
     */
    private String redirigirSegunRol(Usuario usuario) {
        return switch (usuario.getRol()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case COORDINADOR -> "redirect:/coordinador/dashboard";
            case ESTUDIANTE -> "redirect:/estudiante/dashboard";
        };
    }
}
