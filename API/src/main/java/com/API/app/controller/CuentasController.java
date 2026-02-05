package com.API.app.controller;

import com.API.app.dto.CuentasDTO;
import com.API.app.model.Cuentas;
import com.API.app.model.Usuarios;
import com.API.app.service.CuentasService;
import com.API.app.service.DTOMapperService;
import com.API.app.service.UsuariosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de cuentas bancarias.
 * Proporciona endpoints para crear, leer, actualizar y eliminar cuentas.
 * 
 * Endpoints principales:
 * - GET /cuentas: Listar todas las cuentas
 * - GET /cuentas/{id}: Obtener cuenta específica
 * - POST /cuentas: Crear nueva cuenta
 * - PUT /cuentas/{id}: Actualizar cuenta
 * - DELETE /cuentas/{id}: Eliminar cuenta
 */
@RestController
@RequestMapping("/api/v1/cuentas")
public class CuentasController {

    private final CuentasService cuentasService;
    private final UsuariosService usuariosService;
    private final DTOMapperService dtoMapper;

    public CuentasController(CuentasService cuentasService, UsuariosService usuariosService, DTOMapperService dtoMapper) {
        this.cuentasService = cuentasService;
        this.usuariosService = usuariosService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Obtiene todas las cuentas del sistema.
     * Puede filtrar por usuario específico con parámetro ?usuario={id}
     * 
     * @param usuario ID del usuario (opcional) para filtrado
     * @return Lista de cuentas (DTOs)
     */
    @GetMapping
    public List<CuentasDTO> getAll(@RequestParam(required = false) Long usuario) {
        if (usuario != null) {
            Usuarios u = usuariosService.findById(usuario).orElse(null);
            if (u != null) {
                return cuentasService.findByUsuario(u).stream()
                    .map(dtoMapper::cuentaToDTO)
                    .collect(Collectors.toList());
            } else {
                return List.of();
            }
        }
        return cuentasService.findAll().stream()
            .map(dtoMapper::cuentaToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Obtiene una cuenta específica por su ID.
     * 
     * @param id ID de la cuenta
     * @return Cuenta (DTO) o error 404 si no existe
     */
    @GetMapping("/{id}")
    public ResponseEntity<CuentasDTO> getById(@PathVariable Long id) {
        if (id == null) return ResponseEntity.badRequest().build();
        return cuentasService.findById(id)
            .map(cuenta -> ResponseEntity.ok(dtoMapper.cuentaToDTO(cuenta)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crea una nueva cuenta bancaria para un usuario.
     * La cuenta se asocia con el usuario especificado en usuarioId.
     * 
     * @param cuentaDTO Datos de la nueva cuenta (usuarioId requerido)
     * @return Cuenta creada con ID asignado
     */
    @PostMapping
    public ResponseEntity<CuentasDTO> create(@RequestBody CuentasDTO cuentaDTO) {
        if (cuentaDTO.getUsuarioId() == null) return ResponseEntity.badRequest().build();
        Usuarios usuario = usuariosService.findById(cuentaDTO.getUsuarioId()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.badRequest().build();
        }
        Cuentas cuenta = dtoMapper.dtoToCuenta(cuentaDTO, usuario);
        Cuentas saved = cuentasService.save(cuenta);
        return ResponseEntity.ok(dtoMapper.cuentaToDTO(saved));
    }

    /**
     * Actualiza una cuenta existente.
     * 
     * @param id ID de la cuenta a actualizar
     * @param cuentaDTO Nuevos datos de la cuenta
     * @return Cuenta actualizada o error 404 si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<CuentasDTO> update(@PathVariable Long id, @RequestBody CuentasDTO cuentaDTO) {
        if (id == null || cuentaDTO.getUsuarioId() == null) return ResponseEntity.badRequest().build();
        return cuentasService.findById(id).map(existing -> {
            Usuarios usuario = usuariosService.findById(cuentaDTO.getUsuarioId()).orElse(existing.getUsuario());
            Cuentas cuenta = dtoMapper.dtoToCuenta(cuentaDTO, usuario);
            cuenta.setId(id);
            Cuentas updated = cuentasService.save(cuenta);
            return ResponseEntity.ok(dtoMapper.cuentaToDTO(updated));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Elimina una cuenta por id. DELETE /cuentas/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (id == null) return ResponseEntity.badRequest().build();
        cuentasService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
