package com.example.demo.repository;

import com.example.demo.model.Resultados;
import org.springframework.stereotype.Repository;

/**
 * Repositorio de acceso a datos para la entidad {@link Resultados}.
 *
 * <p>Hereda de {@link BaseRepository} todas las operaciones CRUD
 * estándar provistas por Spring Data JPA.
 * No requiere implementación adicional.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseRepository
 */
@Repository
public interface ResultadosRepository extends BaseRepository<Resultados, Long> {
}
