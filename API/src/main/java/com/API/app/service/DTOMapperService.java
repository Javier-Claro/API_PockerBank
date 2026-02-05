package com.API.app.service;

import com.API.app.dto.*;
import com.API.app.model.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de mapeo entre modelos y DTOs
 * Centraliza la lógica de conversión para evitar duplicidad y mejorar mantenibilidad
 */
@Service
public class DTOMapperService {

    // ==================== USUARIOS ====================
    
    public UsuariosDTO usuarioToDTO(Usuarios usuario) {
        if (usuario == null) return null;
        
        // Map cuentas to DTOs
        List<CuentasDTO> cuentasDTO = usuario.getCuentas() != null ? 
            usuario.getCuentas().stream()
                .map(this::cuentaToDTO)
                .collect(Collectors.toList()) 
            : null;
        
        return new UsuariosDTO(
            usuario.getId(),
            usuario.getNombreCompleto(),
            usuario.getEmail(),
            usuario.getTipoUsuario(),
            usuario.getMovil(),
            usuario.getDni(),
            usuario.getConfirmado(),
            cuentasDTO
        );
    }

    public Usuarios dtoToUsuario(UsuariosDTO dto, Usuarios existing) {
        if (dto == null) return existing;
        if (dto.getNombreCompleto() != null) existing.setNombreCompleto(dto.getNombreCompleto());
        if (dto.getEmail() != null) existing.setEmail(dto.getEmail());
        if (dto.getMovil() != null) existing.setMovil(dto.getMovil());
        if (dto.getDni() != null) existing.setDni(dto.getDni());
        if (dto.getTipoUsuario() != null) existing.setTipoUsuario(dto.getTipoUsuario());
        if (dto.getConfirmado() != null) existing.setConfirmado(dto.getConfirmado());
        return existing;
    }

    // ==================== CUENTAS ====================

    public CuentasDTO cuentaToDTO(Cuentas cuenta) {
        if (cuenta == null) return null;
        return new CuentasDTO(
            cuenta.getId(),
            cuenta.getNumeroCuenta(),
            cuenta.getUsuario() != null ? cuenta.getUsuario().getId() : null,
            cuenta.getBalance()
        );
    }

    public Cuentas dtoToCuenta(CuentasDTO dto, Usuarios usuario) {
        if (dto == null) return null;
        Cuentas cuenta = new Cuentas();
        cuenta.setId(dto.getId());
        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setUsuario(usuario);
        cuenta.setBalance(dto.getBalance());
        return cuenta;
    }

    // ==================== TRANSACCIONES ====================

    public TransaccionDTO transaccionToDTO(Transacciones transaccion) {
        if (transaccion == null) return null;
        return new TransaccionDTO(
            transaccion.getId(),
            transaccion.getCuenta() != null ? transaccion.getCuenta().getId() : null,
            transaccion.getCuenta() != null ? transaccion.getCuenta().getNumeroCuenta() : null,
            transaccion.getCuenta() != null && transaccion.getCuenta().getUsuario() != null ? transaccion.getCuenta().getUsuario().getId() : null,
            transaccion.getTipoMovimiento(),
            transaccion.getCantidad(),
            transaccion.getFechaOperacion(),
            transaccion.getHoraOperacion()
        );
    }

    public Transacciones dtoToTransaccion(TransaccionDTO dto, Cuentas cuenta) {
        if (dto == null) return null;
        Transacciones transaccion = new Transacciones();
        transaccion.setId(dto.getId());
        transaccion.setCuenta(cuenta);
        transaccion.setTipoMovimiento(dto.getTipoMovimiento());
        transaccion.setCantidad(dto.getCantidad());
        transaccion.setFechaOperacion(dto.getFechaOperacion());
        transaccion.setHoraOperacion(dto.getHoraOperacion());
        return transaccion;
    }

    // ==================== TRANSFERENCIAS ====================

    public TransferenciaDTO transferenciaToDTO(Transferencias transferencia) {
        if (transferencia == null) return null;
        return new TransferenciaDTO(
            transferencia.getId(),
            transferencia.getCuenta() != null ? transferencia.getCuenta().getId() : null,
            transferencia.getCuenta() != null ? transferencia.getCuenta().getNumeroCuenta() : null,
            transferencia.getCuenta() != null && transferencia.getCuenta().getUsuario() != null ? transferencia.getCuenta().getUsuario().getId() : null,
            transferencia.getCantidad(),
            transferencia.getConcepto(),
            transferencia.getTipoMovimiento(),
            transferencia.getFechaOperacion(),
            transferencia.getHoraOperacion()
        );
    }

    public Transferencias dtoToTransferencia(TransferenciaDTO dto, Cuentas cuenta) {
        if (dto == null) return null;
        Transferencias transferencia = new Transferencias();
        transferencia.setId(dto.getId());
        transferencia.setCuenta(cuenta);
        transferencia.setCantidad(dto.getCantidad());
        transferencia.setConcepto(dto.getConcepto());
        transferencia.setTipoMovimiento(dto.getTipoMovimiento());
        transferencia.setFechaOperacion(dto.getFechaOperacion());
        transferencia.setHoraOperacion(dto.getHoraOperacion());
        return transferencia;
    }

}
