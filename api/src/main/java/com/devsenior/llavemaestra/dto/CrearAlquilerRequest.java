package com.devsenior.llavemaestra.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CrearAlquilerRequest(
        @NotNull(message = "La herramienta es obligatoria")
        Long herramientaId,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fechaInicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaFin
) {
}
