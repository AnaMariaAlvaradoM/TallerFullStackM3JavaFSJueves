package com.devsenior.llavemaestra.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoHerramientaRequest(
        @NotNull(message = "El estado activa es obligatorio")
        Boolean activa
) {
}
