package com.example.demo.service;

import com.example.demo.model.Problemas;
import com.example.demo.repository.ProblemasRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Problemas}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see ProblemasRepository
 */
@Service
public class ProblemasServiceImpl extends BaseServiceImpl<Problemas, Long>
        implements ProblemasService {

    /**
     * Constructor que inyecta el repositorio de {@link Problemas}.
     *
     * @param repository repositorio JPA para acceso a datos de Problemas
     */
    public ProblemasServiceImpl(ProblemasRepository repository) {
        super(repository);
    }
}
