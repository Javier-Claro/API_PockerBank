package com.API.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO para Transferencias
 * Cada transferencia se registra como dos movimientos: uno con tipoMovimiento="retiro" (benefactor)
 * y otro con tipoMovimiento="ingreso" (beneficiario). Este DTO representa un movimiento individual.
 */
public class TransferenciaDTO {
    private Long id;
    private Long cuentaId;
    private String cuentaNumero;
    private Long usuarioId;
    private Double cantidad;
    private String concepto;
    private String tipoMovimiento;
    private LocalDate fechaOperacion;
    private LocalTime horaOperacion;

    public TransferenciaDTO() {
    }

    public TransferenciaDTO(Long id, Long cuentaId, String cuentaNumero, Long usuarioId, Double cantidad, 
                           String concepto, String tipoMovimiento, LocalDate fechaOperacion, LocalTime horaOperacion) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.cuentaNumero = cuentaNumero;
        this.usuarioId = usuarioId;
        this.cantidad = cantidad;
        this.concepto = concepto;
        this.tipoMovimiento = tipoMovimiento;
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

    public String getCuentaNumero() {
        return cuentaNumero;
    }

    public void setCuentaNumero(String cuentaNumero) {
        this.cuentaNumero = cuentaNumero;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Double getCantidad() {
        return cantidad;
    }

    public void setCantidad(Double cantidad) {
        this.cantidad = cantidad;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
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

