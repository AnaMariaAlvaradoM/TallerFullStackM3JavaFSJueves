package com.devsenior.llavemaestra.service.impl;

import com.devsenior.llavemaestra.dto.HerramientaRequest;
import com.devsenior.llavemaestra.dto.HerramientaResponse;
import com.devsenior.llavemaestra.exception.RecursoNoEncontradoException;
import com.devsenior.llavemaestra.exception.ReglaNegocioException;
import com.devsenior.llavemaestra.model.Herramienta;
import com.devsenior.llavemaestra.repository.HerramientaRepository;
import com.devsenior.llavemaestra.service.HerramientaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HerramientaServiceImpl implements HerramientaService {

    private final HerramientaRepository herramientaRepository;

    public HerramientaServiceImpl(HerramientaRepository herramientaRepository) {
        this.herramientaRepository = herramientaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HerramientaResponse> listar(boolean incluirInactivas) {
        List<Herramienta> lista = incluirInactivas
                ? herramientaRepository.findAllByOrderByIdAsc()
                : herramientaRepository.findByActivaTrueOrderByIdAsc();
        return lista.stream().map(HerramientaResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HerramientaResponse obtenerPorId(Long id) {
        return HerramientaResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public HerramientaResponse cambiarEstado(Long id, boolean activa) {
        Herramienta herramienta = buscar(id);
        herramienta.setActiva(activa);
        return HerramientaResponse.from(herramientaRepository.save(herramienta));
    }

    @Override
    @Transactional
    public HerramientaResponse crear(HerramientaRequest request) {
        String nombre = request.nombre().trim();
        if (herramientaRepository.existsByNombre(nombre)) {
            throw new ReglaNegocioException("Ya existe una herramienta con el nombre " + nombre);
        }

        Herramienta herramienta = new Herramienta(
                nombre,
                request.categoria(),
                texto(request.descripcion()),
                request.precioDia(),
                request.deposito(),
                request.unidades(),
                texto(request.imagenUrl()),
                true
        );
        return HerramientaResponse.from(herramientaRepository.save(herramienta));
    }

    @Override
    @Transactional
    public HerramientaResponse actualizar(Long id, HerramientaRequest request) {
        Herramienta herramienta = buscar(id);
        String nombre = request.nombre().trim();
        herramientaRepository.findByNombre(nombre).ifPresent(otra -> {
            if (!otra.getId().equals(id)) {
                throw new ReglaNegocioException("Ya existe una herramienta con el nombre " + nombre);
            }
        });

        herramienta.setNombre(nombre);
        herramienta.setCategoria(request.categoria());
        herramienta.setDescripcion(texto(request.descripcion()));
        herramienta.setPrecioDia(request.precioDia());
        herramienta.setDeposito(request.deposito());
        herramienta.setUnidades(request.unidades());
        herramienta.setImagenUrl(texto(request.imagenUrl()));
        return HerramientaResponse.from(herramientaRepository.save(herramienta));
    }

    private Herramienta buscar(Long id) {
        return herramientaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Herramienta no encontrada"));
    }

    private String texto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
