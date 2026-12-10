package com.devsenior.llavemaestra.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.llavemaestra.dto.EstadoHerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaResponse;
import com.devsenior.llavemaestra.service.HerramientaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Herramientas", description = "Catálogo del taller, crear, editar y retirar herramientas")
@RestController
@RequestMapping("/api/herramientas")
public class HerramientaController {

    private final HerramientaService herramientaService;

    public HerramientaController(HerramientaService herramientaService) {
        this.herramientaService = herramientaService;
    }

    @Operation(summary = "Listar herramientas", description = "El administrador ve todas; el cliente solo las activas")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_VER')")
    @GetMapping
    public ResponseEntity<List<HerramientaResponse>> listar(Authentication authentication) {
        return ResponseEntity.ok(herramientaService.listar(authentication));
    }

    @Operation(summary = "Ver una herramienta", description = "404 si no existe")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_VER')")
    @GetMapping("/{id}")
    public ResponseEntity<HerramientaResponse> buscarPorId(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(herramientaService.buscarPorId(id, authentication));
    }

    @Operation(summary = "Retirar o volver a ofrecer una herramienta", description = "Cuerpo { \"activa\": false } para retirar")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<HerramientaResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody EstadoHerramientaRequest request) {
        return ResponseEntity.ok(herramientaService.cambiarEstado(id, request.activa()));
    }

    @Operation(summary = "Crear una herramienta", description = "Entra activa. 409 si el nombre ya existe")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    @PostMapping
    public ResponseEntity<HerramientaResponse> crear(@Valid @RequestBody HerramientaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(herramientaService.crear(request));
    }

    @Operation(summary = "Editar una herramienta", description = "No cambia si está activa. 404 si no existe")
    @PreAuthorize("hasAuthority('HERRAMIENTAS_GESTIONAR')")
    @PutMapping("/{id}")
    public ResponseEntity<HerramientaResponse> actualizar(@PathVariable Long id,
            @Valid @RequestBody HerramientaRequest request) {
        return ResponseEntity.ok(herramientaService.actualizar(id, request));
    }
}
