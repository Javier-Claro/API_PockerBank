package com.API.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO para Transacciones
 * Contiene la información de una transacción sin exponer la entidad de Cuenta completa
 */
public class TransaccionDTO {
    private Long id;
    private Long cuentaId;
    private String numeroCuenta;
    private Long usuarioId;
    private String tipoMovimiento;
    private Double cantidad;
    private LocalDate fechaOperacion;
    private LocalTime horaOperacion;

    public TransaccionDTO() {
    }

    public TransaccionDTO(Long id, Long cuentaId, String numeroCuenta, Long usuarioId, String tipoMovimiento, 
                         Double cantidad, LocalDate fechaOperacion, LocalTime horaOperacion) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.numeroCuenta = numeroCuenta;
        this.usuarioId = usuarioId;
        this.tipoMovimiento = tipoMovimiento;
        this.cantidad = cantidad;
        this.fechaOperacion = fechaOperacion;
        this.horaOperacion = horaOperacion;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCuentaId() {
        return cuentaId;
    }

    public void setCuentaId(Long cuentaId) {
        this.cuentaId = cuentaId;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public Double getCantidad() {
        return cantidad;
    }

    public void setCantidad(Double cantidad) {
        this.cantidad = cantidad;
    }

    public LocalDate getFechaOperacion() {
        return fechaOperacion;
    }

    public void setFechaOperacion(LocalDate fechaOperacion) {
        this.fechaOperacion = fechaOperacion;
    }

    public LocalTime getHoraOperacion() {
        return horaOperacion;
    }

    public void setHoraOperacion(LocalTime horaOperacion) {
        this.horaOperacion = horaOperacion;
    }
}

