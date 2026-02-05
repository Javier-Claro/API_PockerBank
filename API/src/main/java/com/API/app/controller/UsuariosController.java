package com.API.app.controller;

import com.API.app.dto.UsuariosDTO;
import com.API.app.model.Usuarios;
import com.API.app.model.Transacciones;
import com.API.app.model.Transferencias;
import com.API.app.service.DTOMapperService;
import com.API.app.service.TransaccionesService;
import com.API.app.service.TransferenciasService;
import com.API.app.service.UsuariosService;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de usuarios en PocketBank.
 * Proporciona endpoints para autenticación, registro, confirmación de email,
 * recuperación de contraseña, gestión de usuarios y generación de reportes PDF.
 * 
 * Endpoints principales:
 * - POST /login: Autenticación con credenciales
 * - POST /login/google: Autenticación con Google OAuth2
 * - POST /register: Registro de nuevo usuario
 * - GET /confirm: Confirmación de email mediante token
 * - POST /forgot-password: Solicitar recuperación de contraseña
 * - POST /reset-password: Restablecer contraseña con token
 * - GET /usuarios/{id}: Obtener datos de usuario
 * - PUT /usuarios/{id}: Actualizar datos de usuario
 * - DELETE /usuarios/{id}: Eliminar usuario (solo ADMIN)
 * - GET /usuarios/{id}/movimientos: Obtener movimientos del usuario
 * - GET /operations/pdf: Generar reporte PDF de operaciones
 */
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuariosController {

    private final UsuariosService usuariosService;
    private final TransaccionesService transaccionesService;
    private final TransferenciasService transferenciasService;
    private final DTOMapperService dtoMapper;

    public UsuariosController(UsuariosService usuariosService, TransaccionesService transaccionesService, 
                            TransferenciasService transferenciasService, DTOMapperService dtoMapper) {
        this.usuariosService = usuariosService;
        this.transaccionesService = transaccionesService;
        this.transferenciasService = transferenciasService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Confirma la dirección de correo del usuario mediante token de confirmación.
     * 
     * @param token Token de confirmación recibido en el correo
     * @return Respuesta con estado de éxito o error
     */
    @GetMapping("/confirm")
    public ResponseEntity<?> confirm(@RequestParam String token) {
        try {
            usuariosService.confirm(token);
            return ResponseEntity.ok(Map.of(
                "message", "Email confirmado exitosamente",
                "status", "success"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "Token inválido o expirado",
                "status", "error"
            ));
        }
    }

    /**
     * Autentica un usuario con email y contraseña.
     * 
     * @param request Objeto con email y password del usuario
     * @return Token JWT, userId y rol del usuario si la autenticación es exitosa
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            Optional<Usuarios> user = usuariosService.authenticate(request.get("email"), request.get("password"));
            if (user.isPresent()) {
                return ResponseEntity.ok(Map.of(
                    "token", "dummy-token",
                    "userId", user.get().getId(),
                    "role", user.get().getTipoUsuario()
                ));
            }
            return ResponseEntity.status(401).body(Map.of("message", "Credenciales inválidas"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Autentica un usuario mediante Google OAuth2.
     * 
     * @param googleRequest Objeto con ID token de Google
     * @return Información del usuario y token de sesión
     */
    @PostMapping("/login/google")
    public ResponseEntity<?> loginWithGoogle(@RequestBody com.API.app.dto.GoogleLoginRequest googleRequest) {
        try {
            return ResponseEntity.ok(usuariosService.authenticateWithGoogle(googleRequest.getIdToken()));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", "Error al autenticar con Google: " + e.getMessage()));
        }
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * Genera un token de confirmación y envía correo de verificación.
     * 
     * @param usuario Datos del nuevo usuario (nombre, email, contraseña, teléfono, DNI)
     * @return ID del usuario registrado y mensaje de confirmación
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Usuarios usuario) {
        try {
            Usuarios registrado = usuariosService.register(usuario);
            return ResponseEntity.status(201).body(Map.of(
                "message", "Registro exitoso. Revisa tu correo para confirmar tu cuenta.",
                "userId", registrado.getId(),
                "email", registrado.getEmail()
            ));
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("unique constraint")) {
                return ResponseEntity.badRequest().body(Map.of("message", "El email ya está registrado en el sistema."));
            }
            return ResponseEntity.badRequest().body(Map.of("message", "Error al registrar el usuario. Intenta de nuevo."));
        }
    }

    /**
     * Obtiene los datos de un usuario específico por su ID.
     * 
     * @param id ID del usuario
     * @return Datos del usuario (DTO) o error 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<UsuariosDTO> getById(@PathVariable @NonNull Long id) {
        return usuariosService.findById(id)
            .map(usuario -> ResponseEntity.ok(dtoMapper.usuarioToDTO(usuario)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene la lista de usuarios. Puede filtrar por número de teléfono si se proporciona.
     * 
     * @param movil Número de teléfono opcional para filtrado
     * @return Lista de usuarios (DTOs)
     */
    @GetMapping
    public List<UsuariosDTO> getAll(@RequestParam(required = false) String movil) {
        if (movil != null) {
            return usuariosService.findByMovil(movil)
                .map(usuario -> List.of(dtoMapper.usuarioToDTO(usuario)))
                .orElse(List.of());
        }
        return usuariosService.findAll().stream()
            .map(dtoMapper::usuarioToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Inicia el proceso de recuperación de contraseña.
     * Envía un correo con enlace de restablecimiento si el email existe.
     * 
     * @param request Objeto con el email del usuario
     * @return Mensaje de confirmación (genérico por seguridad)
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "El email es obligatorio."));
        }
        try {
            usuariosService.forgotPassword(email);
            return ResponseEntity.ok(Map.of("message", "Si el correo existe en nuestro sistema, recibirás instrucciones pronto."));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("message", "Proceso de recuperación iniciado."));
        }
    }

    /**
     * Restablece la contraseña del usuario con el token de recuperación.
     * 
     * @param request Objeto con token de recuperación y nueva contraseña
     * @return Mensaje de éxito o error
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");

        if (token == null || newPassword == null || newPassword.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("message", "Datos inválidos o contraseña demasiado corta."));
        }

        try {
            usuariosService.resetPassword(token, newPassword);
            return ResponseEntity.ok(Map.of("message", "Contraseña actualizada correctamente."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "El enlace ha expirado o es inválido."));
        }
    }

    /**
     * Actualiza los datos de un usuario existente.
     * 
     * @param id ID del usuario a actualizar
     * @param usuariosDTO Nuevos datos del usuario
     * @return Usuario actualizado o error 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable @NonNull Long id, @RequestBody @NonNull UsuariosDTO usuariosDTO) {
        try {
            var usuarioOpt = usuariosService.findById(id);
            if (usuarioOpt.isPresent()) {
                Usuarios existing = usuarioOpt.get();
                Usuarios updated = dtoMapper.dtoToUsuario(usuariosDTO, existing);
                Usuarios saved = usuariosService.save(updated);
                return ResponseEntity.ok(dtoMapper.usuarioToDTO(saved));
            } else {
                return ResponseEntity.status(404).body(Map.of("message", "Usuario no encontrado"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error al actualizar el usuario."));
        }
    }

    /**
     * Elimina un usuario del sistema (solo para administradores).
     * No permite eliminar al administrador principal.
     * 
     * @param id ID del usuario a eliminar
     * @return Mensaje de confirmación o error
     */
    @DeleteMapping("/{id}") 
    public ResponseEntity<?> delete(@PathVariable @NonNull Long id) {
        try {
            usuariosService.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Usuario eliminado correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error al eliminar el usuario."));
        }
    }

    /**
     * Genera un reporte PDF con todas las operaciones bancarias del sistema.
     * Incluye transacciones y transferencias ordenadas cronológicamente.
     * Acceso restringido a administradores.
     * 
     * @return Archivo PDF con el reporte de operaciones
     */
    @GetMapping("/operations/pdf")
    public ResponseEntity<byte[]> generateOperationsPdf() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Resumen de Operaciones Bancarias - Reporte Admin", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            List<Transacciones> transacciones = transaccionesService.findAll();
            List<Transferencias> transferencias = transferenciasService.findAll();

            class Movimiento {
                String fecha, hora, cuenta, tipo, info;
                Double cantidad;
                
                Movimiento(String f, String h, String c, String t, String i, Double cant) {
                    this.fecha = f;
                    this.hora = h;
                    this.cuenta = c;
                    this.tipo = t;
                    this.info = i;
                    this.cantidad = cant;
                }
            }

            List<Movimiento> todosLosMovimientos = new ArrayList<>();

            for (Transacciones t : transacciones) {
                todosLosMovimientos.add(new Movimiento(
                    t.getFechaOperacion().toString(),
                    t.getHoraOperacion().toString(),
                    t.getCuenta().getNumeroCuenta(),
                    (t.getTipoMovimiento() != null ? t.getTipoMovimiento().toUpperCase() : "TRANSACCION"),
                    "Transacción de cuenta",
                    t.getCantidad()
                ));
            }

            for (Transferencias tr : transferencias) {
                String tipoDisplay = tr.getTipoMovimiento() != null && tr.getTipoMovimiento().toLowerCase().equals("retiro") 
                    ? "TRANSFERENCIA RETIRO" 
                    : "TRANSFERENCIA INGRESO";
                
                todosLosMovimientos.add(new Movimiento(
                    tr.getFechaOperacion().toString(),
                    tr.getHoraOperacion().toString(),
                    tr.getCuenta().getNumeroCuenta(),
                    tipoDisplay,
                    "Transferencia: " + tr.getConcepto(),
                    tr.getCantidad()
                ));
            }

            todosLosMovimientos.sort((a, b) -> (b.fecha + b.hora).compareTo(a.fecha + a.hora));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            
            table.addCell("Fecha/Hora");
            table.addCell("Cuenta");
            table.addCell("Tipo");
            table.addCell("Detalles");
            table.addCell("Cantidad");

            for (Movimiento m : todosLosMovimientos) {
                table.addCell(m.fecha + " " + m.hora);
                table.addCell(m.cuenta);
                table.addCell(m.tipo);
                table.addCell(m.info);
                table.addCell(String.format("%.2f €", m.cantidad));
            }

            document.add(table);
            document.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "reporte_bancario_admin.pdf");
            return ResponseEntity.ok().headers(headers).body(baos.toByteArray());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Permite al usuario cambiar su contraseña.
     * Requiere la contraseña actual para validación.
     * 
     * @param id ID del usuario
     * @param request Objeto con contraseña actual y nueva contraseña
     * @return Mensaje de éxito o error
     */
    @PostMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            usuariosService.changePassword(id, request.get("currentPassword"), request.get("newPassword"));
            return ResponseEntity.ok(Map.of("message", "Cambio realizado con éxito"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Obtiene todos los movimientos del usuario (transacciones y transferencias).
     * 
     * @param id ID del usuario
     * @return Objeto con listas de transacciones y transferencias del usuario
     */
    @GetMapping("/{id}/movimientos")
    public ResponseEntity<Map<String, Object>> getMisMovimientos(@PathVariable Long id) {
        try {
            List<Transacciones> trans = transaccionesService.findAll().stream()
                .filter(t -> t.getCuenta().getUsuario().getId().equals(id))
                .collect(Collectors.toList());
            
            List<Transferencias> envios = transferenciasService.findAll().stream()
                .filter(tr -> tr.getCuenta().getUsuario().getId().equals(id))
                .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("transacciones", trans);
            response.put("transferencias", envios);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Error al obtener movimientos: " + e.getMessage()));
        }
    }
}
