package com.devsenior.llavemaestra.service.impl;

import com.devsenior.llavemaestra.dto.AlquilerResponse;
import com.devsenior.llavemaestra.dto.CrearAlquilerRequest;
import com.devsenior.llavemaestra.exception.DatoInvalidoException;
import com.devsenior.llavemaestra.exception.RecursoNoEncontradoException;
import com.devsenior.llavemaestra.exception.ReglaNegocioException;
import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.model.Herramienta;
import com.devsenior.llavemaestra.model.Permiso;
import com.devsenior.llavemaestra.model.Usuario;
import com.devsenior.llavemaestra.repository.AlquilerRepository;
import com.devsenior.llavemaestra.repository.HerramientaRepository;
import com.devsenior.llavemaestra.repository.UsuarioRepository;
import com.devsenior.llavemaestra.service.AlquilerService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AlquilerServiceImpl implements AlquilerService {

    private static final int MAX_DIAS = 15;
    private static final int MAX_ALQUILERES_ACTIVOS = 3;
    private static final List<EstadoAlquiler> ESTADOS_ACTIVOS = List.of(
            EstadoAlquiler.RESERVADO,
            EstadoAlquiler.ENTREGADO
    );

    private final AlquilerRepository alquilerRepository;
    private final HerramientaRepository herramientaRepository;
    private final UsuarioRepository usuarioRepository;

    public AlquilerServiceImpl(
            AlquilerRepository alquilerRepository,
            HerramientaRepository herramientaRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.alquilerRepository = alquilerRepository;
        this.herramientaRepository = herramientaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public AlquilerResponse crear(CrearAlquilerRequest request, String emailCliente) {
        Usuario cliente = usuarioRepository.findByEmail(emailCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        Herramienta herramienta = herramientaRepository.findById(request.herramientaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Herramienta no encontrada"));

        if (!herramienta.isActiva()) {
            throw new ReglaNegocioException("La herramienta está retirada y no se puede alquilar");
        }

        LocalDate hoy = LocalDate.now();
        if (request.fechaFin().isBefore(request.fechaInicio())) {
            throw new DatoInvalidoException("La fecha de fin no puede ser anterior a la de inicio");
        }
        if (request.fechaInicio().isBefore(hoy)) {
            throw new DatoInvalidoException("La fecha de inicio no puede ser anterior a hoy");
        }

        long dias = ChronoUnit.DAYS.between(request.fechaInicio(), request.fechaFin()) + 1;
        if (dias > MAX_DIAS) {
            throw new DatoInvalidoException("El alquiler máximo es de 15 días");
        }

        long activos = alquilerRepository.countByClienteIdAndEstadoIn(cliente.getId(), ESTADOS_ACTIVOS);
        if (activos >= MAX_ALQUILERES_ACTIVOS) {
            throw new ReglaNegocioException("Ya tienes el máximo de 3 alquileres activos");
        }

        long solapados = alquilerRepository.contarSolapados(
                herramienta.getId(),
                ESTADOS_ACTIVOS,
                request.fechaInicio(),
                request.fechaFin()
        );
        if (solapados >= herramienta.getUnidades()) {
            throw new ReglaNegocioException("No quedan unidades de " + herramienta.getNombre() + " para esas fechas");
        }

        int diasInt = (int) dias;
        int valorTotal = diasInt * herramienta.getPrecioDia();

        Alquiler alquiler = new Alquiler(
                herramienta,
                cliente,
                request.fechaInicio(),
                request.fechaFin(),
                diasInt,
                valorTotal,
                herramienta.getDeposito(),
                EstadoAlquiler.RESERVADO
        );

        return AlquilerResponse.from(alquilerRepository.save(alquiler));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlquilerResponse> listarMios(String emailCliente) {
        return alquilerRepository.findByClienteEmailOrderByIdDesc(emailCliente).stream()
                .map(AlquilerResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlquilerResponse> listarTodos() {
        return alquilerRepository.findAllByOrderByCreadoEnDescIdDesc().stream()
                .map(AlquilerResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlquilerResponse> listarPorEstado(String estado) {
        EstadoAlquiler estadoEnum = EstadoAlquiler.valueOf(estado);
        return alquilerRepository.findByEstadoOrderByCreadoEnDescIdDesc(estadoEnum).stream()
                .map(AlquilerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlquilerResponse> listarTodos(EstadoAlquiler estado) {
        List<Alquiler> lista = estado == null
                ? alquilerRepository.findAllByOrderByCreadoEnDescIdDesc()
                : alquilerRepository.findByEstadoOrderByCreadoEnDescIdDesc(estado);
        return lista.stream().map(AlquilerResponse::from).toList();
    }

    @Override
    @Transactional
    public AlquilerResponse cancelar(Long id, Authentication authentication) {
        Alquiler alquiler = buscar(id);

        boolean puedeGestionarTodos = authentication.getAuthorities().stream()
                .anyMatch(a -> Permiso.ALQUILERES_GESTIONAR.name().equals(a.getAuthority()));

        if (!puedeGestionarTodos && !alquiler.getCliente().getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new AccessDeniedException("No tienes permiso para cancelar un alquiler de otro cliente");
        }

        if (alquiler.getEstado() != EstadoAlquiler.RESERVADO) {
            throw new ReglaNegocioException("Solo se pueden cancelar alquileres en estado RESERVADO");
        }

        if (!alquiler.getFechaInicio().isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("Ya no se puede cancelar: el alquiler empieza hoy o ya empezó");
        }

        alquiler.setEstado(EstadoAlquiler.CANCELADO);
        return AlquilerResponse.from(alquilerRepository.save(alquiler));
    }

    @Override
    @Transactional
    public AlquilerResponse entregar(Long id) {
        Alquiler alquiler = buscar(id);
        if (alquiler.getEstado() != EstadoAlquiler.RESERVADO) {
            throw new ReglaNegocioException("Solo se entrega un alquiler RESERVADO (este está " + alquiler.getEstado() + ")");
        }
        alquiler.setEstado(EstadoAlquiler.ENTREGADO);
        return AlquilerResponse.from(alquilerRepository.save(alquiler));
    }

    @Override
    @Transactional
    public AlquilerResponse devolver(Long id) {
        Alquiler alquiler = buscar(id);
        if (alquiler.getEstado() != EstadoAlquiler.ENTREGADO) {
            throw new ReglaNegocioException("Solo se devuelve un alquiler ENTREGADO (este está " + alquiler.getEstado() + ")");
        }
        alquiler.setEstado(EstadoAlquiler.DEVUELTO);
        return AlquilerResponse.from(alquilerRepository.save(alquiler));
    }

    private Alquiler buscar(Long id) {
        return alquilerRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alquiler no encontrado"));
    }
}
