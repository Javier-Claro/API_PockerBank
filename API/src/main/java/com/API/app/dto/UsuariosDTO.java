package com.API.app.dto;

import java.util.List;

/**
 * DTO para Usuarios
 * Contiene la información del usuario sin exponer entidades relacionadas
 * No incluye: contraseña (en respuestas públicas), tokens
 */
public class UsuariosDTO {
    private Long id;
    private String nombreCompleto;
    private String email;
    private String tipoUsuario;
    private String movil;
    private String dni;
    private Boolean confirmado;
    private List<CuentasDTO> cuentas;

    public UsuariosDTO() {
    }

    public UsuariosDTO(Long id, String nombreCompleto, String email, String tipoUsuario, 
                       String movil, String dni, Boolean confirmado, List<CuentasDTO> cuentas) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.tipoUsuario = tipoUsuario;
        this.movil = movil;
        this.dni = dni;
        this.confirmado = confirmado;
        this.cuentas = cuentas;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getMovil() {
        return movil;
    }

    public void setMovil(String movil) {
        this.movil = movil;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public Boolean getConfirmado() {
        return confirmado;
    }

    public void setConfirmado(Boolean confirmado) {
        this.confirmado = confirmado;
    }

    public List<CuentasDTO> getCuentas() {
        return cuentas;
    }

    public void setCuentas(List<CuentasDTO> cuentas) {
        this.cuentas = cuentas;
    }
}
