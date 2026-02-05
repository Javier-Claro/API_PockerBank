package com.API.app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad `Transferencias` que representa un movimiento de transferencia.
 * Cada transferencia se registra como dos movimientos separados en la tabla:
 * - Uno con tipoMovimiento="retiro" para la cuenta que envía (benefactor)
 * - Uno con tipoMovimiento="ingreso" para la cuenta que recibe (beneficiario)
 * 
 * Relaciones:
 * - Many-to-One con Cuentas: Cuenta involucrada en el movimiento.
 * 
 * Campos importantes:
 * - id: Identificador único generado automáticamente.
 * - cuenta: Cuenta involucrada en el movimiento (quien envía o recibe según tipoMovimiento).
 * - tipoMovimiento: "retiro" (envía) o "ingreso" (recibe).
 * - cantidad: Monto transferido.
 * - concepto: Descripción de la transferencia.
 * - fechaOperacion: Fecha de la transferencia.
 * - horaOperacion: Hora de la transferencia.
 */
@Entity
@Table(name = "transferencias")
public class Transferencias {

	/** Identificador único de la transferencia, generado automáticamente. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * Relación Many-to-One con Cuentas.
	 * Cuenta involucrada en el movimiento (quien envía si tipoMovimiento=retiro, o recibe si tipoMovimiento=ingreso).
	 */
	@ManyToOne
	@JoinColumn(name = "cuenta_id", nullable = false)
	@JsonIgnore
	private Cuentas cuenta;

	/** Fecha en que se realizó la transferencia. */
	@Column(name = "fecha_operacion")
	private LocalDate fechaOperacion;

	/** Hora en que se realizó la transferencia. */
	@Column(name = "hora_operacion")
	private LocalTime horaOperacion;

	/** Cantidad o monto de la transferencia. */
	@Column(name = "cantidad")
	private Double cantidad;

	/** Concepto o descripción de la transferencia. */
	@Column(name = "concepto", columnDefinition = "TEXT")
	private String concepto;

	/** Tipo de movimiento: "retiro" (para el benefactor) o "ingreso" (para el beneficiario). */
	@Column(name = "tipo_movimiento")
	private String tipoMovimiento;

	/** Constructor por defecto requerido por JPA. */
	public Transferencias() {
	}

	/** Devuelve el identificador de la transferencia. */
	public Long getId() {
		return id;
	}

	/** Asigna el identificador de la transferencia. */
	public void setId(Long id) {
		this.id = id;
	}

	/** Devuelve la cuenta involucrada en el movimiento. */
	public Cuentas getCuenta() {
		return cuenta;
	}

	/** Asigna la cuenta involucrada en el movimiento. */
	public void setCuenta(Cuentas cuenta) {
		this.cuenta = cuenta;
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

	/** Devuelve la cantidad de la transferencia. */
	public Double getCantidad() {
		return cantidad;
	}

	/** Asigna la cantidad de la transferencia. */
	public void setCantidad(Double cantidad) {
		this.cantidad = cantidad;
	}

	/** Devuelve el concepto de la transferencia. */
	public String getConcepto() {
		return concepto;
	}

	/** Asigna el concepto de la transferencia. */
	public void setConcepto(String concepto) {
		this.concepto = concepto;
	}

	/** Devuelve el tipo de movimiento (retiro o ingreso). */
	public String getTipoMovimiento() {
		return tipoMovimiento;
	}

	/** Asigna el tipo de movimiento. */
	public void setTipoMovimiento(String tipoMovimiento) {
		this.tipoMovimiento = tipoMovimiento;
	}
}
