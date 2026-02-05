package com.API.app.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Entidad `Usuarios` que representa un usuario del sistema bancario.
 * Esta clase mapea la tabla 'usuarios' en la base de datos y gestiona la información
 * personal del usuario, incluyendo autenticación, confirmación de email y roles.
 * 
 * Relaciones:
 * - One-to-Many con Cuentas: Un usuario puede tener múltiples cuentas bancarias.
 * 
 * Campos importantes:
 * - id: Identificador único generado automáticamente.
 * - nombreCompleto: Nombre completo del usuario (requerido).
 * - contrasena: Contraseña hasheada (requerido).
 * - email: Email único para autenticación y confirmación (requerido, único).
 * - tipoUsuario: Rol del usuario (ej. ADMIN, CLIENTE).
 * - movil: Número de teléfono móvil.
 * - dni: Documento Nacional de Identidad.
 * - tokenConfirmacion: Token para confirmar el registro vía email.
 * - tokenRecuperacion: Token para recuperar contraseña.
 * - confirmado: Indica si el usuario ha confirmado su email.
 * - cuentas: Lista de cuentas asociadas (ignorado en JSON para evitar recursión).
 */
@Entity
@Table(name = "usuarios")
public class Usuarios {

	/** Identificador único del usuario, generado automáticamente por la base de datos. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Nombre completo del usuario. Campo requerido. */
	@Column(name = "nombre_completo", nullable = false)
	@NotBlank(message = "El nombre completo es obligatorio")
	private String nombreCompleto;

	/** Contraseña del usuario, debe estar hasheada en producción. Campo requerido. */
	@Column(name = "contrasena", nullable = false)
	@NotBlank(message = "La contraseña es obligatoria")
	@Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
	private String contrasena;

	/** Email del usuario, único en el sistema. Campo requerido y único. */
	@Column(nullable = false, unique = true)
	@NotBlank(message = "El email es obligatorio")
	private String email;

	/** Tipo o rol del usuario (ej. ADMIN, CLIENTE). */
	@Column(name = "tipo_usuario")
	private String tipoUsuario;

	/** Número de teléfono móvil del usuario. */
	@Column
	private String movil;

	/** Documento Nacional de Identidad del usuario. */
	@Column
	private String dni;

	/** Token generado para confirmar el registro vía email. */
	@Column(name = "token_confirmacion")
	private String tokenConfirmacion;

	/** Token generado para recuperar la contraseña. */
	@Column(name = "token_recuperacion")
	private String tokenRecuperacion;

	/** Indica si el usuario ha confirmado su email. Por defecto false. */
	@Column(name = "confirmado", nullable = false)
	private Boolean confirmado = false;

	/** Constructor por defecto requerido por JPA. */
	public Usuarios() {
	}

	/**
	 * Relación One-to-Many con Cuentas.
	 * Un usuario puede tener múltiples cuentas bancarias.
	 * Cascade ALL asegura que operaciones en usuario afecten cuentas.
	 * Orphan removal elimina cuentas huérfanas.
	 * Ignorado en JSON para evitar serialización infinita.
	 */
	@OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore
	private List<Cuentas> cuentas;

	/** Devuelve el identificador del usuario. */
	public Long getId() {
		return id;
	}

	/** Asigna el identificador del usuario. */
	public void setId(Long id) {
		this.id = id;
	}

	/** Devuelve el nombre completo del usuario. */
	public String getNombreCompleto() {
		return nombreCompleto;
	}

	/** Asigna el nombre completo del usuario. */
	public void setNombreCompleto(String nombreCompleto) {
		this.nombreCompleto = nombreCompleto;
	}

	/** Devuelve la contraseña del usuario (almacenar hasheada en producción). */
	public String getContrasena() {
		return contrasena;
	}

	/** Asigna la contraseña del usuario. */
	public void setContrasena(String contrasena) {
		this.contrasena = contrasena;
	}

	/** Devuelve el email del usuario. */
	public String getEmail() {
		return email;
	}

	/** Asigna el email del usuario. */
	public void setEmail(String email) {
		this.email = email;
	}

	/** Devuelve el tipo de usuario (ej. ADMIN, CLIENTE). */
	public String getTipoUsuario() {
		return tipoUsuario;
	}

	/** Asigna el tipo de usuario. */
	public void setTipoUsuario(String tipoUsuario) {
		this.tipoUsuario = tipoUsuario;
	}

	/** Devuelve el número de móvil del usuario. */
	public String getMovil() {
		return movil;
	}

	/** Asigna el número de móvil del usuario. */
	public void setMovil(String movil) {
		this.movil = movil;
	}

	/** Devuelve el DNI del usuario. */
	public String getDni() {
		return dni;
	}

	/** Asigna el DNI del usuario. */
	public void setDni(String dni) {
		this.dni = dni;
	}

	/** Devuelve el token de confirmación. */
	public String getTokenConfirmacion() {
		return tokenConfirmacion;
	}

	/** Asigna el token de confirmación. */
	public void setTokenConfirmacion(String tokenConfirmacion) {
		this.tokenConfirmacion = tokenConfirmacion;
	}

	/** Devuelve el token de recuperación. */
	public String getTokenRecuperacion() {
		return tokenRecuperacion;
	}

	/** Asigna el token de recuperación. */
	public void setTokenRecuperacion(String tokenRecuperacion) {
		this.tokenRecuperacion = tokenRecuperacion;
	}

	/** Devuelve si el usuario está confirmado. */
	public Boolean getConfirmado() {
		return confirmado;
	}

	/** Asigna si el usuario está confirmado. */
	public void setConfirmado(Boolean confirmado) {
		this.confirmado = confirmado;
	}

	/** Devuelve la lista de cuentas asociadas al usuario. */
	public List<Cuentas> getCuentas() {
		return cuentas;
	}

	/** Asigna la lista de cuentas del usuario. */
	public void setCuentas(List<Cuentas> cuentas) {
		this.cuentas = cuentas;
	}

}
