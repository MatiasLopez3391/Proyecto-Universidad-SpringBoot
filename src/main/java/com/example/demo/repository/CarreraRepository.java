package com.example.demo.repository;

import com.example.demo.model.Carrera;
import org.springframework.stereotype.Repository;

/**
 * Repositorio de acceso a datos para la entidad {@link Carrera}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see CatalogoRepository
 */
@Repository
public interface CarreraRepository extends CatalogoRepository<Carrera> {
}
