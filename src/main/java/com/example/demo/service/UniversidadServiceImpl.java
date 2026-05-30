package com.example.demo.service;

import com.example.demo.model.Universidad;
import com.example.demo.repository.UniversidadRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Universidad}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see UniversidadRepository
 */
@Service
public class UniversidadServiceImpl extends BaseServiceImpl<Universidad, Long>
        implements UniversidadService {

    /**
     * Constructor que inyecta el repositorio de {@link Universidad}.
     *
     * @param repository repositorio JPA para acceso a datos de Universidad
     */
    public UniversidadServiceImpl(UniversidadRepository repository) {
        super(repository);
    }
}
