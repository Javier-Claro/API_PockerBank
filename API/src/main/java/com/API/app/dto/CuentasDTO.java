package com.API.app.dto;

/**
 * DTO para Cuentas
 * Contiene la información de la cuenta sin exponer relaciones complejas
 * No incluye: usuario completo (solo usuarioId), listas de transacciones/transferencias
 */
public class CuentasDTO {
    private Long id;
    private String numeroCuenta;
    private Long usuarioId;
    private Double balance;

    public CuentasDTO() {
    }

    public CuentasDTO(Long id, String numeroCuenta, Long usuarioId, Double balance) {
        this.id = id;
        this.numeroCuenta = numeroCuenta;
        this.usuarioId = usuarioId;
        this.balance = balance;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
