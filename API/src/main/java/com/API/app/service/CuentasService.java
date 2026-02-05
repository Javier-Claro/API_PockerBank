package com.API.app.service;

import com.API.app.model.Cuentas;
import com.API.app.model.Usuarios;
import com.API.app.repository.CuentasRepository;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Optional;

@Service
public class CuentasService {

    private final CuentasRepository cuentasRepository;

    public CuentasService(CuentasRepository cuentasRepository) {
        this.cuentasRepository = cuentasRepository;
    }

    /** Devuelve todas las cuentas. */
    public List<Cuentas> findAll() {
        return cuentasRepository.findAll();
    }

    /** Busca cuentas por usuario. */
    public List<Cuentas> findByUsuario(Usuarios usuario) {
        return cuentasRepository.findByUsuario(usuario);
    }

    /** Busca una cuenta por su id. */
    public Optional<Cuentas> findById(@Nullable Long id) {
        if (id == null) return Optional.empty();
        return cuentasRepository.findById(id);
    }

    /** Crea o actualiza una cuenta. */
    public Cuentas save(@NonNull Cuentas cuenta) {
        return cuentasRepository.save(cuenta);
    }

    /** Elimina una cuenta por su id. */
    public void deleteById(@Nullable Long id) {
        if (id != null) {
            cuentasRepository.deleteById(id);
        }
    }

}
