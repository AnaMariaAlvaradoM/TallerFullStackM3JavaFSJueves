package com.devsenior.llavemaestra.controller;

import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.dto.CrearAlquilerRequest;
import com.devsenior.llavemaestra.service.AlquilerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;

@RestController
@Tag(name = "Alquileres", description = "Crear, consultar, cancelar, entregar y devolver alquileres")
@RequestMapping("/api/alquileres")
public class AlquilerController {

    private final AlquilerService alquilerService;

    public AlquilerController(AlquilerService alquilerService) {
        this.alquilerService = alquilerService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ALQUILERES_CREAR')")
    @Operation(summary = "Crear alquiler", description = "Crea una reserva validando fechas, máximo 15 días, máximo 3 activos y disponibilidad")
    public ResponseEntity<AlquilerResponse> crear(
            @Valid @RequestBody CrearAlquilerRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alquilerService.crear(request, authentication.getName()));
    }

    @GetMapping("/mios")
    @PreAuthorize("hasAuthority('ALQUILERES_VER_PROPIOS')")
    @Operation(summary = "Listar mis alquileres", description = "Devuelve los alquileres pertenecientes al cliente autenticado")
    public ResponseEntity<List<AlquilerResponse>> listarMios(Authentication authentication) {
        return ResponseEntity.ok(alquilerService.listarMios(authentication.getName()));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyAuthority('ALQUILERES_CANCELAR_PROPIOS', 'ALQUILERES_GESTIONAR')")
    @Operation(summary = "Cancelar alquiler", description = "Pasa un alquiler RESERVADO que aún no inicia a CANCELADO")
    public ResponseEntity<AlquilerResponse> cancelar(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(alquilerService.cancelar(id, authentication));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ALQUILERES_VER_TODOS')")
    @Operation(summary = "Listar todos los alquileres", description = "Lista todos los alquileres con filtro opcional por estado")
    public ResponseEntity<List<AlquilerResponse>> listarTodos(
            @RequestParam(required = false) String estado
    ) {
        if (estado == null || estado.isEmpty()) {
            return ResponseEntity.ok(alquilerService.listarTodos());
        }
        return ResponseEntity.ok(alquilerService.listarPorEstado(estado));
    }

    @PatchMapping("/{id}/entregar")
    @PreAuthorize("hasAuthority('ALQUILERES_GESTIONAR')")
    @Operation(summary = "Entregar herramienta", description = "Pasa un alquiler de RESERVADO a ENTREGADO")
    public ResponseEntity<AlquilerResponse> entregar(@PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.entregar(id));
    }

    @PatchMapping("/{id}/devolver")
    @PreAuthorize("hasAuthority('ALQUILERES_GESTIONAR')")
    @Operation(summary = "Recibir devolución", description = "Pasa un alquiler de ENTREGADO a DEVUELTO")
    public ResponseEntity<AlquilerResponse> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(alquilerService.devolver(id));
    }
}
