package com.devsenior.llavemaestra.service;

import java.util.List;
import org.springframework.security.core.Authentication;
import com.devsenior.llavemaestra.dto.AlquilerRequest;
import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.model.EstadoAlquiler;

public interface AlquilerService {

    AlquilerResponse crear(AlquilerRequest request, String email);

    List<AlquilerResponse> listarMios(String email);

    AlquilerResponse cancelar(Long id, Authentication autenticacion);

    List<AlquilerResponse> listarTodos(EstadoAlquiler estado);

    AlquilerResponse entregar(Long id);

    AlquilerResponse devolver(Long id);
}
