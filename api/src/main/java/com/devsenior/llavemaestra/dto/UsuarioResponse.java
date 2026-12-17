package com.devsenior.llavemaestra.dto;

import com.devsenior.llavemaestra.model.Rol;
import com.devsenior.llavemaestra.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        boolean activo,
        LocalDateTime creadoEn
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getEmail(),
                u.getRol(),
                u.isActivo(),
                u.getCreadoEn()
        );
    }
}
