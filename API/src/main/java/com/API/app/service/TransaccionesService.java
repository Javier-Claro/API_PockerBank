package com.API.app.service;

import com.API.app.model.Transacciones;
import com.API.app.model.Cuentas;
import com.API.app.repository.TransaccionesRepository;
import com.API.app.repository.CuentasRepository;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

@Service
public class TransaccionesService {

    private final TransaccionesRepository transaccionesRepository;
    private final CuentasRepository cuentasRepository;

    public TransaccionesService(TransaccionesRepository transaccionesRepository, CuentasRepository cuentasRepository) {
        this.transaccionesRepository = transaccionesRepository;
        this.cuentasRepository = cuentasRepository;
    }

    /** Devuelve todas las transacciones. */
    public List<Transacciones> findAll() {
        return transaccionesRepository.findAll();
    }

    /** Busca transacciones por cuenta. */
    public List<Transacciones> findByCuenta(Cuentas cuenta) {
        return transaccionesRepository.findByCuenta(cuenta);
    }

    /** Busca una transacción por su id. */
    public Optional<Transacciones> findById(@NonNull Long id) {
        return transaccionesRepository.findById(id);
    }

    /** Crea o actualiza una transacción. */
    public Transacciones save(@NonNull Transacciones t) {
        return transaccionesRepository.save(t);
    }

    /** Busca una cuenta por número de cuenta y crea transacción. */
    public Transacciones crearTransaccion(String numeroCuenta, String tipoMovimiento, Double cantidad) {
        Optional<Cuentas> cuenta = cuentasRepository.findByNumeroCuenta(numeroCuenta);
        if (cuenta.isPresent()) {
            Transacciones t = new Transacciones();
            t.setCuenta(cuenta.get());
            t.setTipoMovimiento(tipoMovimiento);
            t.setCantidad(cantidad);
            return transaccionesRepository.save(t);
        }
        return null;
    }

    /** Elimina una transacción por su id. */
    public void deleteById(@NonNull Long id) {
        transaccionesRepository.deleteById(id);
    }

}
