package com.devsenior.llavemaestra.dto;

import java.util.List;

public record ResumenResponse(
        int ingresosMes,
        long alquileresActivos,
        List<AlquilerResponse> vencidos,
        List<MasAlquiladaResponse> masAlquiladas
) {
}
