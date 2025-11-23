package com.sgsESP.app.service;

import com.sgsESP.app.model.Usuario;
import com.sgsESP.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacionService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Autenticar usuario con correo y contraseña (sin cifrado)
     */
    public Optional<Usuario> autenticar(String correoElectronico, String password) {
        Optional<Usuario> usuario = usuarioRepository.findByCorreoElectronicoAndPassword(correoElectronico, password);

        if (usuario.isPresent() && usuario.get().getActivo()) {
            // Actualizar fecha de último acceso
            Usuario user = usuario.get();
            user.setFechaUltimoAcceso(LocalDateTime.now());
            usuarioRepository.save(user);
            return Optional.of(user);
        }

        return Optional.empty();
    }

    /**
     * Verificar si el usuario tiene un rol específico
     */
    public boolean tieneRol(Usuario usuario, Usuario.Rol rol) {
        return usuario != null && usuario.getRol() == rol;
    }

    /**
     * Crear nuevo usuario
     */
    public Usuario crearUsuario(String correoElectronico, String password, Usuario.Rol rol) {
        if (usuarioRepository.existsByCorreoElectronico(correoElectronico)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo electrónico");
        }

        Usuario usuario = new Usuario(correoElectronico, password, rol);
        return usuarioRepository.save(usuario);
    }

    /**
     * Obtener usuario por correo
     */
    public Optional<Usuario> obtenerPorCorreo(String correoElectronico) {
        return usuarioRepository.findByCorreoElectronico(correoElectronico);
    }

    /**
     * Obtener todos los coordinadores
     */
    public java.util.List<Usuario> obtenerCoordinadores() {
        return usuarioRepository.findByRol(Usuario.Rol.COORDINADOR);
    }

    /**
     * Obtener todos los usuarios por rol
     */
    public java.util.List<Usuario> obtenerPorRol(Usuario.Rol rol) {
        return usuarioRepository.findByRol(rol);
    }

    /**
     * Obtener todos los usuarios
     */
    public java.util.List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }
        /**
     * Cambiar contraseña de un usuario por correo electrónico
     */
    @Transactional
    public void cambiarPassword(String correoElectronico, String nuevaPassword) {
        Usuario usuario = usuarioRepository.findByCorreoElectronico(correoElectronico)
            .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        
        usuario.setPassword(nuevaPassword);
        usuarioRepository.save(usuario);
    }
}
