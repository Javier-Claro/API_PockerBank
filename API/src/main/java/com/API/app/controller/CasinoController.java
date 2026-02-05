package com.API.app.controller;

import com.API.app.service.CasinoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST para las operaciones del casino virtual.
 * Permite a los usuarios jugar la ruleta con un costo de 25€ por giro.
 * 
 * Endpoints:
 * - POST /casino/girar: Realizar un giro de ruleta
 */
@RestController
@RequestMapping("/api/v1/casino")
@CrossOrigin(origins = "http://localhost:5500", allowCredentials = "true", allowedHeaders = "*")
public class CasinoController {

    private final CasinoService casinoService;

    public CasinoController(CasinoService casinoService) {
        this.casinoService = casinoService;
    }

    /**
     * Realiza un giro de ruleta en el casino virtual.
     * Requiere que la cuenta tenga un mínimo de 25€ disponibles.
     * El giro puede resultar en ganancia (25€ - 500€) o pérdida.
     * 
     * @param request Objeto con cuentaId del usuario que juega
     * @return Resultado del giro (ganancia/pérdida y nuevo saldo) o error si fondos insuficientes
     */
    @PostMapping("/girar")
    public ResponseEntity<?> girarRuleta(@RequestBody Map<String, Long> request) {
        try {
            Long cuentaId = request.get("cuentaId");
            if (cuentaId == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "ID de cuenta no proporcionado"));
            }

            Map<String, Object> resultado = casinoService.jugarRuleta(cuentaId);
            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}