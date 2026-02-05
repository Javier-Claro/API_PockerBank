package com.API.app.controller;

import com.API.app.model.Transferencias;
import com.API.app.model.Cuentas;
import com.API.app.dto.TransferenciaDTO;
import com.API.app.service.TransferenciasService;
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
 * Controlador REST para la gestión de transferencias bancarias.
 * Proporciona endpoints para crear, leer, actualizar y eliminar transferencias entre cuentas.
 * 
 * Las transferencias implican dos movimientos:
 * - Un retiro (debito) de la cuenta origen
 * - Un ingreso (crédito) en la cuenta destino
 * 
 * Endpoints principales:
 * - GET /transferencias: Listar todas las transferencias
 * - GET /transferencias/{id}: Obtener transferencia específica
 * - POST /transferencias: Crear nueva transferencia
 * - PUT /transferencias/{id}: Actualizar transferencia
 * - DELETE /transferencias/{id}: Eliminar transferencia
 */
@RestController
@RequestMapping("/api/v1/transferencias")
public class TransferenciasController {

    private final TransferenciasService transferenciasService;
    private final CuentasService cuentasService;
    private final DTOMapperService dtoMapper;

    public TransferenciasController(TransferenciasService transferenciasService, CuentasService cuentasService, DTOMapperService dtoMapper) {
        this.transferenciasService = transferenciasService;
        this.cuentasService = cuentasService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Obtiene la lista de todas las transferencias del sistema.
     * 
     * @return Lista de transferencias en formato DTO
     */
    @GetMapping
    public List<TransferenciaDTO> getAll() {
        return transferenciasService.findAll().stream()
            .map(dtoMapper::transferenciaToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Obtiene una transferencia específica por su ID.
     * 
     * @param id ID de la transferencia
     * @return Transferencia (DTO) o error 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransferenciaDTO> getById(@PathVariable @NonNull Long id) {
        return transferenciasService.findById(id)
            .map(transferencia -> ResponseEntity.ok(dtoMapper.transferenciaToDTO(transferencia)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crea una nueva transferencia entre dos cuentas.
     * La transferencia genera dos registros: retiro en cuenta origen e ingreso en destino.
     * 
     * @param request Objeto con datos de cuentas origen/destino y monto
     * @return Transferencia creada o error si datos son inválidos
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> request) {
        try {
            Object benFactorObj = request.get("cuentaBenefactor");
            Object benFiciaObj = request.get("cuentaBeneficiaria");
            
            if (!(benFactorObj instanceof Map) || !(benFiciaObj instanceof Map)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Falta información de cuentas."));
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> cuentaBenefactorMap = (Map<String, Object>) benFactorObj;
            @SuppressWarnings("unchecked")
            Map<String, Object> cuentaBeneficiariaMap = (Map<String, Object>) benFiciaObj;

            Long cuentaBenefactorId = ((Number) cuentaBenefactorMap.get("id")).longValue();
            Long cuentaBeneficiariaId = ((Number) cuentaBeneficiariaMap.get("id")).longValue();
            Double cantidad = ((Number) request.get("cantidad")).doubleValue();

            // Validar campos
            if (cuentaBenefactorId == null || cuentaBeneficiariaId == null || cantidad == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Datos incompletos."));
            }

            if (cantidad <= 0) {
                return ResponseEntity.badRequest().body(Map.of("message", "La cantidad debe ser mayor a 0."));
            }

            if (cuentaBenefactorId.equals(cuentaBeneficiariaId)) {
                return ResponseEntity.badRequest().body(Map.of("message", "No puedes transferir a la misma cuenta."));
            }

            // Obtener cuentas
            Cuentas benefactor = cuentasService.findById(cuentaBenefactorId).orElse(null);
            Cuentas beneficiaria = cuentasService.findById(cuentaBeneficiariaId).orElse(null);

            if (benefactor == null || beneficiaria == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Cuenta no encontrada."));
            }

            // Validar saldo
            if (benefactor.getBalance() < cantidad) {
                return ResponseEntity.badRequest().body(Map.of("message", "Saldo insuficiente."));
            }

            // Actualizar balances
            benefactor.setBalance(benefactor.getBalance() - cantidad);
            beneficiaria.setBalance(beneficiaria.getBalance() + cantidad);

            ZonedDateTime nowInSpain = ZonedDateTime.now(ZoneId.of("Europe/Madrid"));
            String concepto = request.get("concepto") != null ? request.get("concepto").toString() : "Transferencia";

            // Crear dos movimientos: uno de RETIRO (benefactor) y otro de INGRESO (beneficiaria)
            Transferencias movimientoRetiro = new Transferencias();
            movimientoRetiro.setCuenta(benefactor);
            movimientoRetiro.setTipoMovimiento("retiro");
            movimientoRetiro.setCantidad(cantidad);
            movimientoRetiro.setConcepto(concepto);
            movimientoRetiro.setFechaOperacion(nowInSpain.toLocalDate());
            movimientoRetiro.setHoraOperacion(nowInSpain.toLocalTime());
            
            Transferencias movimientoIngreso = new Transferencias();
            movimientoIngreso.setCuenta(beneficiaria);
            movimientoIngreso.setTipoMovimiento("ingreso");
            movimientoIngreso.setCantidad(cantidad);
            movimientoIngreso.setConcepto(concepto);
            movimientoIngreso.setFechaOperacion(nowInSpain.toLocalDate());
            movimientoIngreso.setHoraOperacion(nowInSpain.toLocalTime());

            // Guardar cuentas y movimientos
            cuentasService.save(benefactor);
            cuentasService.save(beneficiaria);
            transferenciasService.save(movimientoRetiro);
            transferenciasService.save(movimientoIngreso);

            return ResponseEntity.status(201).body(Map.of(
                "message", "Transferencia realizada exitosamente.",
                "movimientoRetiro", dtoMapper.transferenciaToDTO(movimientoRetiro),
                "movimientoIngreso", dtoMapper.transferenciaToDTO(movimientoIngreso)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Error al procesar la transferencia."));
        }
    }

    /** Actualiza un movimiento de transferencia. PUT /transferencias/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<TransferenciaDTO> update(@PathVariable @NonNull Long id, @RequestBody @NonNull TransferenciaDTO dto) {
        return transferenciasService.findById(id).map(existing -> {
            Transferencias t = new Transferencias();
            t.setId(id);
            t.setCuenta(existing.getCuenta());
            t.setCantidad(dto.getCantidad());
            t.setConcepto(dto.getConcepto());
            t.setTipoMovimiento(dto.getTipoMovimiento());
            t.setFechaOperacion(dto.getFechaOperacion());
            t.setHoraOperacion(dto.getHoraOperacion());
            Transferencias updated = transferenciasService.save(t);
            return ResponseEntity.ok(dtoMapper.transferenciaToDTO(updated));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Elimina una transferencia por id. DELETE /transferencias/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @NonNull Long id) {
        transferenciasService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
