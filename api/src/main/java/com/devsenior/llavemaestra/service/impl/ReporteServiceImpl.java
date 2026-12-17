package com.devsenior.llavemaestra.service.impl;

import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.dto.MasAlquiladaResponse;
import com.devsenior.llavemaestra.dto.ResumenResponse;
import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.repository.AlquilerRepository;
import com.devsenior.llavemaestra.service.ReporteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteServiceImpl implements ReporteService {

    private final AlquilerRepository alquilerRepository;

    public ReporteServiceImpl(AlquilerRepository alquilerRepository) {
        this.alquilerRepository = alquilerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        List<Alquiler> todos = alquilerRepository.findAllByOrderByCreadoEnDescIdDesc();
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        int ingresosMes = todos.stream()
                .filter(a -> a.getEstado() != EstadoAlquiler.CANCELADO)
                .filter(a -> a.getCreadoEn() != null && !a.getCreadoEn().toLocalDate().isBefore(inicioMes))
                .mapToInt(Alquiler::getValorTotal)
                .sum();

        long activos = todos.stream()
                .filter(a -> a.getEstado() == EstadoAlquiler.RESERVADO || a.getEstado() == EstadoAlquiler.ENTREGADO)
                .count();

        List<AlquilerResponse> vencidos = todos.stream()
                .filter(a -> a.getEstado() == EstadoAlquiler.ENTREGADO && a.getFechaFin().isBefore(hoy))
                .map(AlquilerResponse::from)
                .toList();

        Map<String, Long> conteo = new HashMap<>();
        for (Alquiler alquiler : todos) {
            if (alquiler.getEstado() == EstadoAlquiler.CANCELADO) {
                continue;
            }
            conteo.merge(alquiler.getHerramienta().getNombre(), 1L, Long::sum);
        }

        List<MasAlquiladaResponse> masAlquiladas = conteo.entrySet().stream()
                .map(entrada -> new MasAlquiladaResponse(entrada.getKey(), entrada.getValue()))
                .sorted(Comparator.comparingLong(MasAlquiladaResponse::alquileres).reversed())
                .toList();

        return new ResumenResponse(ingresosMes, activos, vencidos, masAlquiladas);
    }
}
