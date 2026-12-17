package com.devsenior.llavemaestra.dto;

import com.devsenior.llavemaestra.model.CategoriaHerramienta;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HerramientaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
        String nombre,

        @NotNull(message = "La categoría es obligatoria")
        CategoriaHerramienta categoria,

        @Size(max = 300, message = "La descripción no puede superar 300 caracteres")
        String descripcion,

        @NotNull(message = "El precio por día es obligatorio")
        @Min(value = 1000, message = "El precio por día debe ser de al menos 1.000")
        Integer precioDia,

        @NotNull(message = "El depósito es obligatorio")
        @Min(value = 0, message = "El depósito no puede ser negativo")
        Integer deposito,

        @NotNull(message = "Las unidades son obligatorias")
        @Min(value = 1, message = "Debe haber al menos 1 unidad")
        @Max(value = 50, message = "No se pueden registrar más de 50 unidades")
        Integer unidades,

        @Size(max = 300, message = "La URL de la imagen no puede superar 300 caracteres")
        String imagenUrl
) {
}
