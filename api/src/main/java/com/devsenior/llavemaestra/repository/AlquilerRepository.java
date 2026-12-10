package com.devsenior.llavemaestra.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.EstadoAlquiler;

public interface AlquilerRepository extends JpaRepository<Alquiler, Long> {

  // 1. Activos de un cliente
  long countByUsuarioIdAndEstadoIn(Long usuarioId, Collection<EstadoAlquiler> estados);

  // 2. Cruces de una herramienta

  long countByHerramientaIdAndEstadoInAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
      Long herramientaId, Collection<EstadoAlquiler> estados, LocalDate finNuevo, LocalDate inicioNuevo);

  // 3. Mis alquileres

  List<Alquiler> findByUsuarioEmailOrderByCreadoEnDesc(String email);

  // Todos los alquileres, del más reciente al más antiguo (Hernán)
  List<Alquiler> findAllByOrderByCreadoEnDesc();

  // Solo los de un estado (filtro)
  List<Alquiler> findByEstadoOrderByCreadoEnDesc(EstadoAlquiler estado);

  // Ingresos del mes: suma de valorTotal de lo creado desde el día 1, sin
  // cancelados
  @Query("select coalesce(sum(a.valorTotal), 0) from Alquiler a "
      + "where a.creadoEn >= :desde and a.estado <> :cancelado")
  long ingresosDesde(@Param("desde") LocalDateTime desde,
      @Param("cancelado") EstadoAlquiler cancelado);

  // Activos: RESERVADO o ENTREGADO
  long countByEstadoIn(Collection<EstadoAlquiler> estados);

  // Vencidos: ENTREGADO con fechaFin anterior a hoy (uno que termina hoy NO está
  // vencido)
  List<Alquiler> findByEstadoAndFechaFinLessThanOrderByFechaFinAsc(EstadoAlquiler estado, LocalDate hoy);

  // Ranking: veces alquilada cada herramienta, sin cancelados, de mayor a menor
  @Query("select a.herramienta.nombre, count(a) from Alquiler a "
      + "where a.estado <> :cancelado "
      + "group by a.herramienta.nombre order by count(a) desc")
  List<Object[]> masAlquiladas(@Param("cancelado") EstadoAlquiler cancelado);

}
