package com.devsenior.llavemaestra.controller;

import com.devsenior.llavemaestra.dto.ResumenResponse;
import com.devsenior.llavemaestra.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Reportes", description = "Indicadores y resumen del negocio")
@RequestMapping("/api/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAuthority('REPORTES_VER')")
    @Operation(summary = "Resumen del negocio", description = "Devuelve ingresos del mes, alquileres activos, vencidos y herramientas más alquiladas")
    public ResumenResponse resumen() {
        return reporteService.resumen();
    }
}
