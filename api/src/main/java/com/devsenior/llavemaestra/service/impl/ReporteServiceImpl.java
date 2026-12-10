package com.devsenior.llavemaestra.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.dto.ResumenResponse;
import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.repository.AlquilerRepository;
import com.devsenior.llavemaestra.service.ReporteService;

@Service
public class ReporteServiceImpl implements ReporteService {

    private final AlquilerRepository alquilerRepository;

    public ReporteServiceImpl(AlquilerRepository alquilerRepository) {
        this.alquilerRepository = alquilerRepository;
    }

    @Override
    public ResumenResponse resumen() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioMes = hoy.withDayOfMonth(1).atStartOfDay();

        long ingresos = alquilerRepository.ingresosDesde(inicioMes, EstadoAlquiler.CANCELADO);
        long activos = alquilerRepository.countByEstadoIn(
                List.of(EstadoAlquiler.RESERVADO, EstadoAlquiler.ENTREGADO));

        List<AlquilerResponse> vencidos = alquilerRepository
                .findByEstadoAndFechaFinLessThanOrderByFechaFinAsc(EstadoAlquiler.ENTREGADO, hoy)
                .stream().map(this::toResponse).toList();

        List<ResumenResponse.MasAlquilada> ranking = alquilerRepository
                .masAlquiladas(EstadoAlquiler.CANCELADO).stream()
                .map(f -> new ResumenResponse.MasAlquilada((String) f[0], (Long) f[1]))
                .toList();

        return new ResumenResponse(ingresos, activos, vencidos, ranking);
    }

    private AlquilerResponse toResponse(Alquiler a) {
        return new AlquilerResponse(
                a.getId(), a.getHerramienta().getId(), a.getHerramienta().getNombre(),
                a.getUsuario().getId(), a.getUsuario().getNombre(),
                a.getFechaInicio(), a.getFechaFin(), a.getDias(), a.getValorTotal(),
                a.getDeposito(), a.getEstado(), a.getCreadoEn());
    }

}
