package com.API.app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/**
 * Manejador global de excepciones para todos los controladores.
 * Captura excepciones no manejadas y devuelve respuestas HTTP apropiadas
 * sin exponer detalles internos al cliente.
 * 
 * Previene que excepciones lleguen al navegador como trazas completas.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja excepciones RuntimeException y sus subclases.
     * @param ex Excepción ocurrida.
     * @param request Solicitud web.
     * @return Respuesta con mensaje de error y status 400.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex, WebRequest request) {
        return ResponseEntity.badRequest().body(Map.of("message", "Error en la solicitud: " + ex.getMessage()));
    }

    /**
     * Maneja excepciones generales.
     * @param ex Excepción ocurrida.
     * @param request Solicitud web.
     * @return Respuesta con mensaje genérico y status 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Error interno del servidor. Intente más tarde."));
    }
}