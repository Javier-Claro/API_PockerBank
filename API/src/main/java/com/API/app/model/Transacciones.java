package com.API.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad `Transacciones` que representa un movimiento financiero en una cuenta bancaria.
 * Esta clase mapea la tabla 'transacciones' y registra operaciones como depósitos, retiros, etc.,
 * asociadas a una cuenta específica con fecha y hora.
 * 
 * Relaciones:
 * - Many-to-One con Cuentas: Cada transacción pertenece a una cuenta.
 * 
 * Campos importantes:
 * - id: Identificador único generado automáticamente.
 * - cuenta: Cuenta bancaria asociada (requerido).
 * - tipoMovimiento: Tipo de movimiento (retiro o ingreso).
 * - cantidad: Monto de la transacción (requerido).
 * - fechaOperacion: Fecha en que ocurrió la transacción.
 * - horaOperacion: Hora en que ocurrió la transacción.
 */
@Entity
@Table(name = "transacciones")
public class Transacciones {

	/** Identificador único de la transacción, generado automáticamente. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * Relación Many-to-One con Cuentas.
	 * Cada transacción está asociada a una cuenta bancaria.
	 * Join column 'cuenta_id' referencia la tabla cuentas.
	 */
	@ManyToOne
	@JoinColumn(name = "cuenta_id", nullable = false)
	@JsonIgnore
	private Cuentas cuenta;

	/** Tipo de movimiento: "retiro" o "ingreso" */
	@Column(name = "tipo_movimiento")
	private String tipoMovimiento;

	/** Cantidad o monto implicado en la transacción. Campo requerido. */
	@Column(nullable = false)
	private Double cantidad;

	/** Fecha en que se realizó la operación. */
	@Column(name = "fecha_operacion")
	private LocalDate fechaOperacion;

	/** Hora en que se realizó la operación. */
	@Column(name = "hora_operacion")
	private LocalTime horaOperacion;

	/** Constructor por defecto requerido por JPA. */
	public Transacciones() {
	}

	/** Devuelve el identificador de la transacción. */
	public Long getId() {
		return id;
	}

	/** Asigna el identificador de la transacción. */
	public void setId(Long id) {
		this.id = id;
	}

	/** Devuelve la cuenta asociada a la transacción. */
	public Cuentas getCuenta() {
		return cuenta;
	}

	/** Asigna la cuenta asociada a la transacción. */
	public void setCuenta(Cuentas cuenta) {
		this.cuenta = cuenta;
	}

	/** Devuelve el tipo de movimiento (retiro o ingreso). */
	public String getTipoMovimiento() {
		return tipoMovimiento;
	}

	/** Asigna el tipo de movimiento. */
	public void setTipoMovimiento(String tipoMovimiento) {
		this.tipoMovimiento = tipoMovimiento;
	}

	/** Devuelve la cantidad implicada en la transacción. */
	public Double getCantidad() {
		return cantidad;
	}

	/** Asigna la cantidad de la transacción. */
	public void setCantidad(Double cantidad) {
		this.cantidad = cantidad;
	}

	/** Devuelve la fecha de la operación. */
	public LocalDate getFechaOperacion() {
		return fechaOperacion;
	}

	/** Asigna la fecha de la operación. */
	public void setFechaOperacion(LocalDate fechaOperacion) {
		this.fechaOperacion = fechaOperacion;
	}

	/** Devuelve la hora de la operación. */
	public LocalTime getHoraOperacion() {
		return horaOperacion;
	}

	/** Asigna la hora de la operación. */
	public void setHoraOperacion(LocalTime horaOperacion) {
		this.horaOperacion = horaOperacion;
	}

}
