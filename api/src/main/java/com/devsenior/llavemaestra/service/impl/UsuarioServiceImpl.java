package com.devsenior.llavemaestra.service.impl;

import com.devsenior.llavemaestra.dto.UsuarioResponse;
import com.devsenior.llavemaestra.exception.RecursoNoEncontradoException;
import com.devsenior.llavemaestra.exception.ReglaNegocioException;
import com.devsenior.llavemaestra.model.Usuario;
import com.devsenior.llavemaestra.repository.UsuarioRepository;
import com.devsenior.llavemaestra.service.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAllByOrderByIdAsc().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, String emailActual) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (!activo && usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new ReglaNegocioException("No puedes bloquear tu propia cuenta");
        }

        usuario.setActivo(activo);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
