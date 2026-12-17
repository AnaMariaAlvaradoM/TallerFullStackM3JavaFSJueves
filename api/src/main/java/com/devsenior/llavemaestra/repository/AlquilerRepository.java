package com.devsenior.llavemaestra.repository;

import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface AlquilerRepository extends JpaRepository<Alquiler, Long> {

    @EntityGraph(attributePaths = {"herramienta", "cliente"})
    List<Alquiler> findByClienteEmailOrderByIdDesc(String email);

    @EntityGraph(attributePaths = {"herramienta", "cliente"})
    List<Alquiler> findAllByOrderByCreadoEnDescIdDesc();

    @EntityGraph(attributePaths = {"herramienta", "cliente"})
    List<Alquiler> findByEstadoOrderByCreadoEnDescIdDesc(EstadoAlquiler estado);

    long countByClienteIdAndEstadoIn(Long clienteId, Collection<EstadoAlquiler> estados);

    @Query("""
            SELECT COUNT(a)
            FROM Alquiler a
            WHERE a.herramienta.id = :herramientaId
              AND a.estado IN :estados
              AND a.fechaInicio <= :fechaFin
              AND a.fechaFin >= :fechaInicio
            """)
    long contarSolapados(
            @Param("herramientaId") Long herramientaId,
            @Param("estados") Collection<EstadoAlquiler> estados,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );
}
