package com.example.demo.repository;

import com.example.demo.model.ProyectoDeGrado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de acceso a datos para la entidad {@link ProyectoDeGrado}.
 *
 * <p>Hereda de {@link BaseRepository} todas las operaciones CRUD
 * estándar provistas por Spring Data JPA.</p>
 *
 * <p>Los listados traen su ejecución (y los resultados de esta) en la misma
 * consulta ({@code @EntityGraph}). Es el lado inverso de una relación uno a
 * uno, que Hibernate no puede cargar de forma diferida: sin el grafo haría una
 * consulta más por cada fila del listado (problema N+1).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseRepository
 */
@Repository
public interface ProyectoDeGradoRepository extends BaseRepository<ProyectoDeGrado, Long> {

    @Override
    @EntityGraph(attributePaths = {"ejecucion", "ejecucion.resultados"})
    List<ProyectoDeGrado> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = {"ejecucion", "ejecucion.resultados"})
    Page<ProyectoDeGrado> findAll(Pageable pageable);
}
