package com.API.app.controller;

import com.API.app.model.Transacciones;
import com.API.app.model.Cuentas;
import com.API.app.dto.TransaccionDTO;
import com.API.app.service.TransaccionesService;
import com.API.app.service.CuentasService;
import com.API.app.service.DTOMapperService;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de transacciones bancarias.
 * Proporciona endpoints para crear, leer, actualizar y eliminar transacciones.
 * 
 * Las transacciones incluyen:
 * - Ingresos (depósitos a la cuenta)
 * - Retiros (extracciones de la cuenta)
 * 
 * Endpoints principales:
 * - GET /transacciones: Listar transacciones (filtrable por cuenta)
 * - GET /transacciones/{id}: Obtener transacción específica
 * - POST /transacciones: Crear nueva transacción
 * - DELETE /transacciones/{id}: Eliminar transacción
 */
@RestController
@RequestMapping("/api/v1/transacciones")
public class TransaccionesController {

    private final TransaccionesService transaccionesService;
    private final CuentasService cuentasService;
    private final DTOMapperService dtoMapper;

    public TransaccionesController(TransaccionesService transaccionesService, CuentasService cuentasService, DTOMapperService dtoMapper) {
        this.transaccionesService = transaccionesService;
        this.cuentasService = cuentasService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Obtiene la lista de transacciones.
     * Si se proporciona ?cuenta={id}, filtra por esa cuenta específica.
     * Si no se proporciona, devuelve todas las transacciones del sistema (ADMIN).
     * 
     * @param cuenta ID de la cuenta (opcional) para filtrado
     * @return Lista de transacciones en formato DTO
     */
    @GetMapping
    public ResponseEntity<List<TransaccionDTO>> getAll(@RequestParam(required = false) Long cuenta) {
        if (cuenta != null) {
            return cuentasService.findById(cuenta)
                .map(c -> {
                    List<TransaccionDTO> transacciones = transaccionesService.findByCuenta(c).stream()
                        .map(dtoMapper::transaccionToDTO)
                        .collect(Collectors.toList());
                    return ResponseEntity.ok(transacciones);
                })
                .orElse(ResponseEntity.status(404).body(List.of())); 
        }

        List<TransaccionDTO> todas = transaccionesService.findAll().stream()
            .map(dtoMapper::transaccionToDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(todas);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> request) {
        try {
            Object cuentaObj = request.get("cuenta");
            if (!(cuentaObj instanceof Map)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Falta cuenta"));
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> cuentaMap = (Map<String, Object>) cuentaObj;
            if (cuentaMap == null) return ResponseEntity.badRequest().body(Map.of("message", "Falta cuenta"));
            
            Long cuentaId = ((Number) cuentaMap.get("id")).longValue();
            String tipoTransaccion = (String) request.get("tipoTransaccion");
            Double cantidad = ((Number) request.get("cantidad")).doubleValue();
            
            if (cuentaId == null) return ResponseEntity.badRequest().body(Map.of("message", "ID de cuenta inválido"));
            
            Cuentas cuenta = cuentasService.findById(cuentaId).orElse(null);
            if (cuenta == null) return ResponseEntity.badRequest().body(Map.of("message", "Cuenta no existe"));
            
            String tipoUpper = tipoTransaccion != null ? tipoTransaccion.toUpperCase() : "";
            boolean esIngreso = tipoUpper.contains("DEPOSITO") || tipoUpper.equals("INGRESO");

            if (!esIngreso && cuenta.getBalance() < cantidad) {
                return ResponseEntity.badRequest().body(Map.of("message", "Saldo insuficiente."));
            }

            cuenta.setBalance(esIngreso ? cuenta.getBalance() + cantidad : cuenta.getBalance() - cantidad);
            
            Transacciones t = new Transacciones();
            t.setCuenta(cuenta);
            t.setTipoMovimiento(esIngreso ? "ingreso" : "retiro");
            t.setCantidad(cantidad);
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Europe/Madrid"));
            t.setFechaOperacion(now.toLocalDate());
            t.setHoraOperacion(now.toLocalTime());

            cuentasService.save(cuenta);
            Transacciones guardada = transaccionesService.save(t);

            return ResponseEntity.status(201).body(Map.of("transaccion", dtoMapper.transaccionToDTO(guardada)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error procesando transacción"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransaccionDTO> getById(@PathVariable @NonNull Long id) {
        return transaccionesService.findById(id)
            .map(t -> ResponseEntity.ok(dtoMapper.transaccionToDTO(t)))
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (id == null) return ResponseEntity.badRequest().build();
        transaccionesService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}