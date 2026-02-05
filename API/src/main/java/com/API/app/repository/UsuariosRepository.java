package com.API.app.repository;

import com.API.app.model.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio para la entidad Usuarios.
 * Proporciona métodos de acceso a datos para operaciones CRUD y consultas personalizadas
 * relacionadas con usuarios del sistema bancario.
 * 
 * Extiende JpaRepository para operaciones básicas y agrega métodos de consulta por email,
 * móvil y token de confirmación.
 */
public interface UsuariosRepository extends JpaRepository<Usuarios, Long> {

    /**
     * Busca un usuario por su email.
     * @param email El email del usuario a buscar.
     * @return Optional con el usuario si existe, vacío en caso contrario.
     */
    Optional<Usuarios> findByEmail(String email);

    /**
     * Busca un usuario por su número de móvil.
     * @param movil El número de móvil del usuario a buscar.
     * @return Optional con el usuario si existe, vacío en caso contrario.
     */
    Optional<Usuarios> findByMovil(String movil);

    /**
     * Busca un usuario por su token de confirmación.
     * @param token El token de confirmación a buscar.
     * @return Optional con el usuario si existe, vacío en caso contrario.
     */
    Optional<Usuarios> findByTokenConfirmacion(String token);

    Optional<Usuarios> findByTokenRecuperacion(String token);
}


