package com.devsenior.llavemaestra.repository;

import com.devsenior.llavemaestra.model.Herramienta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HerramientaRepository extends JpaRepository<Herramienta, Long> {

    List<Herramienta> findByActivaTrueOrderByIdAsc();

    List<Herramienta> findAllByOrderByIdAsc();

    boolean existsByNombre(String nombre);

    Optional<Herramienta> findByNombre(String nombre);
}
