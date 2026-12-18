package com.example.demo.repository;

import com.example.demo.model.Soluciones;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de acceso a datos para la entidad {@link Soluciones}.
 *
 * <p>Hereda de {@link BaseRepository} todas las operaciones CRUD
 * estándar provistas por Spring Data JPA.</p>
 *
 * <p>Los listados traen su proyecto de grado (con su ejecución y sus
 * resultados) en la misma consulta ({@code @EntityGraph}). Es el lado inverso
 * de una relación uno a uno, que Hibernate no puede cargar de forma diferida:
 * sin el grafo haría una consulta más por cada fila del listado (problema
 * N+1).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseRepository
 */
@Repository
public interface SolucionesRepository extends BaseRepository<Soluciones, Long> {

    @Override
    @EntityGraph(attributePaths = {"proyectoDeGrado", "proyectoDeGrado.ejecucion",
            "proyectoDeGrado.ejecucion.resultados"})
    List<Soluciones> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = {"proyectoDeGrado", "proyectoDeGrado.ejecucion",
            "proyectoDeGrado.ejecucion.resultados"})
    Page<Soluciones> findAll(Pageable pageable);
}
