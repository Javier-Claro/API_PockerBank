package com.API.app.repository;

import com.API.app.model.Transacciones;
import com.API.app.model.Cuentas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio para la entidad Transacciones.
 * Proporciona métodos de acceso a datos para operaciones CRUD y consultas personalizadas
 * relacionadas con transacciones bancarias.
 * 
 * Extiende JpaRepository para operaciones básicas y agrega métodos de consulta por cuenta.
 */
public interface TransaccionesRepository extends JpaRepository<Transacciones, Long> {

    /**
     * Busca todas las transacciones asociadas a una cuenta específica.
     * @param cuenta La cuenta bancaria cuyas transacciones se buscan.
     * @return Lista de transacciones de la cuenta.
     */
    List<Transacciones> findByCuenta(Cuentas cuenta);

    List<Transacciones> findByCuentaUsuarioId(Long usuarioId);

    // Spring JPA entrará en la relación Cuenta -> Usuario -> Id
    List<Transacciones> findByCuenta_Usuario_Id(Long usuarioId);
    /**
     * Elimina todas las transacciones asociadas a una cuenta.
     * @param cuenta La cuenta de la que eliminar transacciones.
     */
    void deleteByCuenta(Cuentas cuenta);

}
