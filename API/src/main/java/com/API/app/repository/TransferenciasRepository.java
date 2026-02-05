package com.API.app.repository;

import com.API.app.model.Transferencias;
import com.API.app.model.Cuentas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio para la entidad Transferencias.
 * Proporciona métodos de acceso a datos para operaciones CRUD y consultas personalizadas
 * relacionadas con movimientos de transferencia.
 * 
 * Extiende JpaRepository para operaciones básicas y agrega métodos de consulta por cuenta.
 */
public interface TransferenciasRepository extends JpaRepository<Transferencias, Long> {

    /**
     * Busca todas las transferencias para una cuenta específica.
     * @param cuenta La cuenta a buscar.
     * @return Lista de transferencias para esa cuenta.
     */
    List<Transferencias> findByCuenta(Cuentas cuenta);

    /**
     * Elimina todas las transferencias de una cuenta.
     * @param cuenta La cuenta cuyas transferencias se van a eliminar.
     */
    void deleteByCuenta(Cuentas cuenta);
}
