package com.API.app.service;

import com.API.app.model.Usuarios;
import com.API.app.model.Cuentas;
import com.API.app.repository.UsuariosRepository;
import com.API.app.repository.CuentasRepository;
import com.API.app.repository.TransaccionesRepository;
import com.API.app.repository.TransferenciasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import java.util.*;
import java.io.IOException;
import java.security.GeneralSecurityException;

@Service
public class UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final CuentasRepository cuentasRepository;
    private final TransaccionesRepository transaccionesRepository;
    private final TransferenciasRepository transferenciasRepository;
    private final EmailService emailService;
    private final GoogleOAuthService googleOAuthService;

    /**
     * CONSTRUCTOR DE INYECCIÓN DE DEPENDENCIAS
     * Inicializa el servicio con todos los repositorios y servicios requeridos.
     * 
     * @param usuariosRepository      Repositorio para acceder a datos de usuarios
     * @param cuentasRepository       Repositorio para acceder a cuentas
     * @param transaccionesRepository Repositorio para acceder a transacciones
     * @param transferenciasRepository Repositorio para acceder a transferencias
     * @param emailService            Servicio para enviar emails
     * @param googleOAuthService      Servicio para autenticación con Google
     */
    public UsuariosService(UsuariosRepository usuariosRepository, 
                           CuentasRepository cuentasRepository,
                           TransaccionesRepository transaccionesRepository, 
                           TransferenciasRepository transferenciasRepository, 
                           EmailService emailService,
                           GoogleOAuthService googleOAuthService) {
        this.usuariosRepository = usuariosRepository;
        this.cuentasRepository = cuentasRepository;
        this.transaccionesRepository = transaccionesRepository;
        this.transferenciasRepository = transferenciasRepository;
        this.emailService = emailService;
        this.googleOAuthService = googleOAuthService;
    }

    /**
     * Obtiene todos los usuarios del sistema.
     * @return Lista de todos los usuarios registrados
     */
    public List<Usuarios> findAll() { return usuariosRepository.findAll(); }
    
    /**
     * Busca un usuario por su ID con validación de nulidad.
     * @param id ID del usuario (puede ser nulo)
     * @return Optional con el usuario si existe
     */
    public Optional<Usuarios> findById(@Nullable Long id) { 
        if (id == null) return Optional.empty();
        return usuariosRepository.findById(id); 
    }
    
    /**
     * Busca un usuario por su número de teléfono móvil.
     * @param movil Número de móvil a buscar
     * @return Optional con el usuario si existe
     */
    public Optional<Usuarios> findByMovil(String movil) { return usuariosRepository.findByMovil(movil); }
    
    /**
     * Guarda o actualiza un usuario en la base de datos.
     * @param u Usuario a guardar (no nulo)
     * @return Usuario guardado con ID asignado
     */
    public Usuarios save(@NonNull Usuarios u) { return usuariosRepository.save(u); }
    
    /**
     * Elimina un usuario y todas sus datos asociados (cuentas, transacciones, transferencias).
     * OPERACIÓN EN CASCADA - Elimina en cascada para mantener integridad referencial.
     * 
     * @param id ID del usuario a eliminar
     * @throws RuntimeException si el usuario no existe
     */
    @Transactional
    public void deleteById(@NonNull Long id) {
        Usuarios usuario = usuariosRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        List<Cuentas> cuentas = cuentasRepository.findByUsuario(usuario);
        
        for (Cuentas cuenta : cuentas) {
            // Eliminar transacciones asociadas a la cuenta
            transaccionesRepository.deleteByCuenta(cuenta);
            
            // Eliminar transferencias asociadas a la cuenta
            transferenciasRepository.deleteByCuenta(cuenta);
        }
        
        // Eliminar todas las cuentas del usuario
        cuentasRepository.deleteByUsuario(usuario);
        
        // Finalmente, eliminar el usuario
        usuariosRepository.deleteById(id);
    }

    /**
     * PROCESO DE REGISTRO
     * Registra un nuevo usuario en el sistema:
     * 1. Genera token de confirmación único
     * 2. Guarda el usuario como no confirmado
     * 3. Crea una cuenta bancaria inicial con 500€ de bienvenida
     * 4. Envía email de confirmación
     * 
     * @param usuario Usuario a registrar
     * @return Usuario guardado con ID asignado
     */
    @Transactional
    public Usuarios register(Usuarios usuario) {
        usuario.setConfirmado(false);
        usuario.setTokenConfirmacion(UUID.randomUUID().toString());
        Usuarios guardado = usuariosRepository.save(usuario);

        // Crear cuenta bancaria inicial
        Cuentas nuevaCuenta = new Cuentas();
        nuevaCuenta.setUsuario(guardado);
        nuevaCuenta.setBalance(500.0); // 500€ de bienvenida
        nuevaCuenta.setNumeroCuenta("ES" + String.format("%014d", new Random().nextLong(100000000000000L)));
        cuentasRepository.save(nuevaCuenta);

        // Enviar email de confirmación
        emailService.sendConfirmationEmail(guardado.getEmail(), guardado.getTokenConfirmacion());
        return guardado;
    }

    /**
     * CONFIRMACIÓN DE EMAIL
     * Valida el token de confirmación y marca la cuenta como activa.
     * 
     * @param token Token generado durante el registro
     * @throws RuntimeException si el token es inválido o ha expirado
     */
    @Transactional
    public void confirm(String token) {
        Usuarios u = usuariosRepository.findByTokenConfirmacion(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));
        u.setConfirmado(true);
        u.setTokenConfirmacion(null);
        usuariosRepository.save(u);
    }

    /**
     * AUTENTICACIÓN
     * Valida credenciales y retorna el usuario si son correctas.
     * 
     * @param email Email del usuario
     * @param password Contraseña en texto plano
     * @return Optional con el usuario autenticado
     */
    public Optional<Usuarios> authenticate(String email, String password) {
        return usuariosRepository.findByEmail(email.trim().toLowerCase())
                .filter(u -> u.getContrasena().equals(password))
                .map(u -> {
                    if (!u.getConfirmado()) throw new RuntimeException("Cuenta no confirmada");
                    return u;
                });
    }

    /**
     * AUTENTICACIÓN CON GOOGLE OAUTH
     * Autentica un usuario usando Google OAuth.
     * Si el usuario no existe, lo crea automáticamente.
     * @param idToken Token de ID de Google
     * @return Map con token, userId y role
     * @throws GeneralSecurityException si hay error al verificar el token
     * @throws IOException si hay error de IO
     */
    @Transactional
    public Map<String, Object> authenticateWithGoogle(String idToken) throws GeneralSecurityException, IOException {
        // Verificar el token de Google
        var payload = googleOAuthService.verifyToken(idToken);
        
        String email = (String) payload.get("email");
        String nombre = (String) payload.get("name");
        
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email no disponible en el token de Google");
        }
        
        // Buscar si el usuario ya existe
        Optional<Usuarios> existingUser = usuariosRepository.findByEmail(email);
        Usuarios usuario;
        
        if (existingUser.isPresent()) {
            usuario = existingUser.get();
        } else {
            // Crear nuevo usuario con datos de Google
            usuario = new Usuarios();
            usuario.setEmail(email.trim().toLowerCase());
            usuario.setNombreCompleto(nombre != null && !nombre.isEmpty() ? nombre : "Usuario de Google");
            usuario.setContrasena("google_oauth_" + UUID.randomUUID().toString()); // Contraseña dummy
            usuario.setTipoUsuario("CLIENTE");
            usuario.setConfirmado(true); // Auto-confirmar al usar Google
            usuario.setMovil(""); // No disponible desde Google
            usuario.setDni(""); // No disponible desde Google
            
            usuario = usuariosRepository.save(usuario);
            
            // Crear cuenta bancaria inicial con 500€ de bienvenida
            Cuentas cuenta = new Cuentas();
            cuenta.setUsuario(usuario);
            cuenta.setNumeroCuenta(generarNumeroCuenta());
            cuenta.setBalance(500.0);
            cuentasRepository.save(cuenta);
        }
        
        // Retornar respuesta de autenticación
        return Map.of(
            "token", "dummy-token",
            "userId", usuario.getId(),
            "role", usuario.getTipoUsuario(),
            "email", usuario.getEmail(),
            "nombre", usuario.getNombreCompleto()
        );
    }

    /**
     * Genera un número de cuenta único
     * @return Número de cuenta en formato IBAN
     */
    private String generarNumeroCuenta() {
        return "ES" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    @Transactional
    public void forgotPassword(String email) {
        Usuarios u = usuariosRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email no encontrado"));
        u.setTokenRecuperacion(UUID.randomUUID().toString());
        usuariosRepository.save(u);
        emailService.sendPasswordResetEmail(u.getEmail(), u.getTokenRecuperacion());
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        Usuarios u = usuariosRepository.findByTokenRecuperacion(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));
        u.setContrasena(newPassword);
        u.setTokenRecuperacion(null);
        usuariosRepository.save(u);
    }

    @Transactional
    public void changePassword(Long id, String current, String next) {
        Usuarios u = usuariosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if (!u.getContrasena().equals(current)) throw new RuntimeException("Contraseña actual incorrecta");
        u.setContrasena(next);
        usuariosRepository.save(u);
    }
}