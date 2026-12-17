package com.devsenior.llavemaestra.service;

import com.devsenior.llavemaestra.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse cambiarEstado(Long id, boolean activo, String emailActual);
}
