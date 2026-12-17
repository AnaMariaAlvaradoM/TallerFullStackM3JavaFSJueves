package com.devsenior.llavemaestra.dto;

import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AlquilerResponse(
        Long id,
        Long herramientaId,
        String herramientaNombre,
        Long clienteId,
        String clienteNombre,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer dias,
        Integer valorTotal,
        Integer deposito,
        EstadoAlquiler estado,
        LocalDateTime creadoEn
) {
    public static AlquilerResponse from(Alquiler a) {
        return new AlquilerResponse(
                a.getId(),
                a.getHerramienta().getId(),
                a.getHerramienta().getNombre(),
                a.getCliente().getId(),
                a.getCliente().getNombre(),
                a.getFechaInicio(),
                a.getFechaFin(),
                a.getDias(),
                a.getValorTotal(),
                a.getDeposito(),
                a.getEstado(),
                a.getCreadoEn()
        );
    }
}
