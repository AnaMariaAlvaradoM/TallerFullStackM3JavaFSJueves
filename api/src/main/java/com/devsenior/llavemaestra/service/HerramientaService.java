package com.devsenior.llavemaestra.service;

import com.devsenior.llavemaestra.dto.HerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaResponse;

import java.util.List;

public interface HerramientaService {

    List<HerramientaResponse> listar(boolean incluirInactivas);

    HerramientaResponse obtenerPorId(Long id);

    HerramientaResponse cambiarEstado(Long id, boolean activa);

    HerramientaResponse crear(HerramientaRequest request);

    HerramientaResponse actualizar(Long id, HerramientaRequest request);
}
