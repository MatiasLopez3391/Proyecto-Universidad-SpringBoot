package com.example.demo.service;

import com.example.demo.model.Carrera;
import com.example.demo.repository.CarreraRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Carrera}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see CatalogoServiceImpl
 */
@Service
public class CarreraServiceImpl extends CatalogoServiceImpl<Carrera> implements CarreraService {

    /**
     * Constructor que inyecta el repositorio de {@link Carrera}.
     *
     * @param repository repositorio JPA del catálogo
     */
    public CarreraServiceImpl(CarreraRepository repository) {
        super(repository);
    }
}
