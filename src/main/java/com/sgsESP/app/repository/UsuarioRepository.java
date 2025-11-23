package com.sgsESP.app.repository;

import com.sgsESP.app.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    // Buscar usuario por correo electrónico
    Optional<Usuario> findByCorreoElectronico(String correoElectronico);

    // Buscar usuario por correo y password (para login)
    Optional<Usuario> findByCorreoElectronicoAndPassword(String correoElectronico, String password);

    // Buscar usuarios por rol
    List<Usuario> findByRol(Usuario.Rol rol);

    // Buscar usuarios activos por rol
    List<Usuario> findByRolAndActivo(Usuario.Rol rol, Boolean activo);

    // Verificar si existe un usuario por correo
    boolean existsByCorreoElectronico(String correoElectronico);
}
