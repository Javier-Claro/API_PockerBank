package com.API.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

/**
 * Entidad `Cuentas` que representa una cuenta bancaria en el sistema.
 * Esta clase mapea la tabla 'cuentas' y gestiona la información financiera de las cuentas,
 * incluyendo balance, número de cuenta único y relaciones con transacciones y transferencias.
 * 
 * Relaciones:
 * - Many-to-One con Usuarios: Cada cuenta pertenece a un usuario.
 * - One-to-Many con Transacciones: Una cuenta puede tener múltiples transacciones.
 * - One-to-Many con Transferencias: Una cuenta puede participar en múltiples movimientos de transferencia.
 * 
 * Campos importantes:
 * - id: Identificador único generado automáticamente.
 * - numeroCuenta: Número único de la cuenta bancaria (requerido, único).
 * - usuario: Usuario propietario de la cuenta (requerido).
 * - balance: Saldo actual de la cuenta (requerido).
 * - transacciones: Lista de transacciones asociadas.
 * - transferencias: Movimientos de transferencia donde esta cuenta participa.
 */
@Entity
@Table(name = "cuentas")
public class Cuentas {

    /** Identificador único de la cuenta, generado automáticamente. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número único de la cuenta bancaria. Campo requerido y único. */
    @Column(name = "numero_cuenta", nullable = false, unique = true)
    private String numeroCuenta;

    /**
     * Relación Many-to-One con Usuarios.
     * Cada cuenta pertenece a un usuario específico.
     * Join column 'usuario_id' referencia la tabla usuarios.
     */
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuarios usuario;

    /** Balance o saldo actual de la cuenta. Campo requerido. */
    @Column(nullable = false)
    private Double balance;

    /**
     * Relación One-to-Many con Transacciones.
     * Una cuenta puede tener múltiples transacciones.
     * Cascade ALL y orphan removal para mantener integridad.
     */
    @OneToMany(mappedBy = "cuenta", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Transacciones> transacciones;

    /**
     * Relación One-to-Many con Transferencias.
     * Una cuenta puede tener múltiples movimientos de transferencia (como retiro o ingreso).
     */
    @OneToMany(mappedBy = "cuenta", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Transferencias> transferencias;

    /** Constructor por defecto requerido por JPA. */
    public Cuentas() {
    }

    /** Devuelve el identificador de la cuenta. */
    public Long getId() {
        return id;
    }

    /** Asigna el identificador de la cuenta. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Devuelve el número de la cuenta. */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /** Asigna el número de la cuenta. */
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    /** Devuelve el usuario propietario de la cuenta. */
    public Usuarios getUsuario() {
        return usuario;
    }

    /** Asigna el usuario propietario de la cuenta. */
    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }

    /** Devuelve el balance actual de la cuenta. */
    public Double getBalance() {
        return balance;
    }

    /** Asigna el balance de la cuenta. */
    public void setBalance(Double balance) {
        this.balance = balance;
    }

    /** Devuelve la lista de transacciones de la cuenta. */
    public List<Transacciones> getTransacciones() {
        return transacciones;
    }

    /** Asigna la lista de transacciones de la cuenta. */
    public void setTransacciones(List<Transacciones> transacciones) {
        this.transacciones = transacciones;
    }

    /** Devuelve la lista de transferencias de la cuenta. */
    public List<Transferencias> getTransferencias() {
        return transferencias;
    }

    /** Asigna la lista de transferencias de la cuenta. */
    public void setTransferencias(List<Transferencias> transferencias) {
        this.transferencias = transferencias;
    }

}
