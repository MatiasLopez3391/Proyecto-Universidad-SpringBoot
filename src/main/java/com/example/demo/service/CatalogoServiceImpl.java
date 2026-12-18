package com.example.demo.service;

import com.example.demo.exception.ValidacionException;
import com.example.demo.model.Catalogo;
import com.example.demo.repository.CatalogoRepository;

import java.util.Map;

/**
 * Servicio común de los catálogos ({@link Catalogo}).
 *
 * <p>Además de las validaciones de siempre, quita los espacios de los
 * extremos del nombre y verifica que no se repita sin distinguir mayúsculas,
 * así "Medicina" y "medicina " no se cargan como dos carreras. La base tiene
 * un índice único con la misma regla; esta verificación da un error claro en
 * el campo en lugar del error de la base.</p>
 *
 * @param <E> tipo del catálogo
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
public abstract class CatalogoServiceImpl<E extends Catalogo> extends BaseServiceImpl<E, Long> {

    private final CatalogoRepository<E> catalogo;

    /**
     * @param repository repositorio del catálogo concreto
     */
    protected CatalogoServiceImpl(CatalogoRepository<E> repository) {
        super(repository);
        this.catalogo = repository;
    }

    @Override
    protected void validarReglasPropias(E entidad) {
        String nombre = entidad.getNombre().strip();
        entidad.setNombre(nombre);
        boolean repetido = entidad.getId() == null
                ? catalogo.existsByNombreIgnoreCase(nombre)
                : catalogo.existsByNombreIgnoreCaseAndIdNot(nombre, entidad.getId());
        if (repetido) {
            throw new ValidacionException(Map.of("nombre", "ya existe"));
        }
    }
}
