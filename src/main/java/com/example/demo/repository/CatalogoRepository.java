package com.example.demo.repository;

import com.example.demo.model.Catalogo;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Repositorio común de los catálogos ({@link Catalogo}): agrega las consultas
 * que verifican que un nombre no se repita, sin distinguir mayúsculas.
 *
 * @param <E> tipo del catálogo
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@NoRepositoryBean
public interface CatalogoRepository<E extends Catalogo> extends BaseRepository<E, Long> {

    /** {@code true} si ya existe un elemento con ese nombre. */
    boolean existsByNombreIgnoreCase(String nombre);

    /** {@code true} si otro elemento (con otro id) ya tiene ese nombre. */
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
