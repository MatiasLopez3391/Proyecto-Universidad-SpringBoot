package com.example.demo.service;

import com.example.demo.dto.EntradaDeCatalogo;
import com.example.demo.dto.Recurso;
import com.example.demo.exception.ValidacionException;
import com.example.demo.mapper.MapeadorDeRecurso;
import com.example.demo.model.Catalogo;
import com.example.demo.repository.CatalogoRepository;

import java.util.Map;

/**
 * Servicio común de los catálogos ({@link Catalogo}).
 *
 * <p>Además de las validaciones de siempre, verifica que el nombre no se
 * repita sin distinguir mayúsculas ni los espacios de los extremos, así
 * "Medicina" y "medicina " no se cargan como dos carreras. La base tiene un
 * índice único con la misma regla; esta verificación da un error claro en el
 * campo en lugar del error de la base.</p>
 *
 * @param <E> entidad del catálogo
 * @param <I> DTO de entrada, con un {@code nombre}
 * @param <O> DTO de respuesta
 *
 * @author Matías López
 * @version 2.0
 * @since 2026
 */
public abstract class CatalogoServiceImpl<E extends Catalogo, I extends Record & EntradaDeCatalogo, O extends Recurso>
        extends BaseServiceImpl<E, I, O, Long> {

    private final CatalogoRepository<E> catalogo;

    /**
     * @param repository repositorio del catálogo concreto
     * @param mapper     mapper de MapStruct del catálogo
     */
    protected CatalogoServiceImpl(CatalogoRepository<E> repository, MapeadorDeRecurso<E, I, O> mapper) {
        super(repository, mapper);
        this.catalogo = repository;
    }

    @Override
    protected void validarReglasPropias(I entrada, E actual) {
        String nombre = entrada.nombre().strip();
        boolean repetido = actual == null
                ? catalogo.existsByNombreIgnoreCase(nombre)
                : catalogo.existsByNombreIgnoreCaseAndIdNot(nombre, actual.getId());
        if (repetido) {
            throw new ValidacionException(Map.of("nombre", "ya existe"));
        }
    }
}
