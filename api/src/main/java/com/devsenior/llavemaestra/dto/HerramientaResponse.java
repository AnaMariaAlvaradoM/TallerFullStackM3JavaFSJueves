package com.devsenior.llavemaestra.dto;

import com.devsenior.llavemaestra.model.CategoriaHerramienta;
import com.devsenior.llavemaestra.model.Herramienta;

public record HerramientaResponse(
        Long id,
        String nombre,
        CategoriaHerramienta categoria,
        String descripcion,
        Integer precioDia,
        Integer deposito,
        Integer unidades,
        String imagenUrl,
        boolean activa
) {
    public static HerramientaResponse from(Herramienta h) {
        return new HerramientaResponse(
                h.getId(),
                h.getNombre(),
                h.getCategoria(),
                h.getDescripcion(),
                h.getPrecioDia(),
                h.getDeposito(),
                h.getUnidades(),
                h.getImagenUrl(),
                h.isActiva()
        );
    }
}
