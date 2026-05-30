package com.example.demo.service;

import com.example.demo.model.Necesidades;
import com.example.demo.repository.NecesidadesRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Necesidades}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see NecesidadesRepository
 */
@Service
public class NecesidadesServiceImpl extends BaseServiceImpl<Necesidades, Long>
        implements NecesidadesService {

    /**
     * Constructor que inyecta el repositorio de {@link Necesidades}.
     *
     * @param repository repositorio JPA para acceso a datos de Necesidades
     */
    public NecesidadesServiceImpl(NecesidadesRepository repository) {
        super(repository);
    }
}
