package com.example.demo.repository;

import com.example.demo.model.Base;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.io.Serializable;

/**
 * Repositorio base genérico para todas las entidades del sistema.
 *
 * <p>Extiende {@link JpaRepository} y provee automáticamente las
 * operaciones CRUD estándar: {@code save}, {@code findById},
 * {@code findAll}, {@code deleteById}, {@code existsById}, etc.</p>
 *
 * <p>{@code @NoRepositoryBean} indica a Spring que esta interfaz
 * no debe instanciarse directamente; sirve únicamente como contrato
 * base para los repositorios concretos.</p>
 *
 * @param <E>  tipo de la entidad, debe extender {@link Base}
 * @param <Id> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@NoRepositoryBean
public interface BaseRepository<E extends Base, Id extends Serializable>
        extends JpaRepository<E, Id> {

    /**
     * Devuelve una página de entidades según los parámetros de paginación.
     *
     * @param pageable parámetros de paginación y ordenamiento
     * @return página de entidades
     */
    @Override
    Page<E> findAll(Pageable pageable);
}
