package com.devsenior.llavemaestra.service;

import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.dto.CrearAlquilerRequest;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface AlquilerService {

    AlquilerResponse crear(CrearAlquilerRequest request, String emailCliente);

    List<AlquilerResponse> listarMios(String emailCliente);

    List<AlquilerResponse> listarTodos();

    List<AlquilerResponse> listarPorEstado(String estado);

    AlquilerResponse cancelar(Long id, Authentication authentication);

    AlquilerResponse entregar(Long id);

    AlquilerResponse devolver(Long id);
}
