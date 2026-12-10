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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.llavemaestra.dto.AlquilerRequest;
import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.service.AlquilerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Alquileres", description = "Alquilar, ver los propios y cancelar")
@RequestMapping("/api/alquileres")
public class AlquilerController {

    private final AlquilerService alquilerService;

    public AlquilerController(AlquilerService alquilerService) {
        this.alquilerService = alquilerService;
    }

    @Operation(summary = "Alquilar una herramienta")
    @PreAuthorize("hasAuthority('ALQUILERES_CREAR')")
    @PostMapping
    public ResponseEntity<AlquilerResponse> crear(@Valid @RequestBody AlquilerRequest request,
            Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alquilerService.crear(request, autenticacion.getName()));
    }

    @Operation(summary = "Ver mis alquileres")
    @PreAuthorize("hasAuthority('ALQUILERES_VER_PROPIOS')")
    @GetMapping("/mios")
    public ResponseEntity<List<AlquilerResponse>> mios(Authentication autenticacion) {
        return ResponseEntity.ok(alquilerService.listarMios(autenticacion.getName()));
    }

    @Operation(summary = "Cancelar un alquiler")
    @PreAuthorize("hasAnyAuthority('ALQUILERES_CANCELAR_PROPIOS', 'ALQUILERES_GESTIONAR')")
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<AlquilerResponse> cancelar(@PathVariable Long id, Authentication autenticacion) {
        return ResponseEntity.ok(alquilerService.cancelar(id, autenticacion));
    }

    @Operation(summary = "Ver todos los alquileres", description = "Filtro opcional: ?estado=ENTREGADO")
    @PreAuthorize("hasAuthority('ALQUILERES_VER_TODOS')")
    @GetMapping
    public ResponseEntity<List<AlquilerResponse>> todos(@RequestParam(required = false) EstadoAlquiler estado) {
        return ResponseEntity.ok(alquilerService.listarTodos(estado));
    }

    @Operation(summary = "Marcar un alquiler como entregado")
    @PreAuthorize("hasAuthority('ALQUILERES_GESTIONAR')")
    @PatchMapping("/{id}/entregar")
    public ResponseEntity<AlquilerResponse> entregar(@PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.entregar(id));
    }

    @Operation(summary = "Registrar la devolución de un alquiler")
    @PreAuthorize("hasAuthority('ALQUILERES_GESTIONAR')")
    @PatchMapping("/{id}/devolver")
    public ResponseEntity<AlquilerResponse> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.devolver(id));
    }

}
