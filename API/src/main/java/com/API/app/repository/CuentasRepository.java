package com.API.app.repository;

import com.API.app.model.Cuentas;
import com.API.app.model.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Cuentas.
 * Proporciona métodos de acceso a datos para operaciones CRUD y consultas personalizadas
 * relacionadas con cuentas bancarias.
 * 
 * Extiende JpaRepository para operaciones básicas y agrega métodos de consulta por
 * número de cuenta y usuario propietario.
 */
public interface CuentasRepository extends JpaRepository<Cuentas, Long> {

    /**
     * Busca una cuenta por su número único.
     * @param numeroCuenta El número de cuenta a buscar.
     * @return Optional con la cuenta si existe, vacío en caso contrario.
     */
    Optional<Cuentas> findByNumeroCuenta(String numeroCuenta);

    /**
     * Busca todas las cuentas perteneciendo a un usuario específico.
     * @param usuario El usuario propietario de las cuentas.
     * @return Lista de cuentas del usuario.
     */
    List<Cuentas> findByUsuario(Usuarios usuario);

    /**
     * Elimina todas las cuentas de un usuario.
     * @param usuario El usuario propietario de las cuentas.
     */
    void deleteByUsuario(Usuarios usuario);

}
