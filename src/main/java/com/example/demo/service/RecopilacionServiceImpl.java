package com.example.demo.service;

import com.example.demo.model.Recopilacion;
import com.example.demo.repository.RecopilacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Recopilacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RecopilacionRepository
 */
@Service
public class RecopilacionServiceImpl extends BaseServiceImpl<Recopilacion, Long>
        implements RecopilacionService {

    /**
     * Constructor que inyecta el repositorio de {@link Recopilacion}.
     *
     * @param repository repositorio JPA para acceso a datos de Recopilacion
     */
    public RecopilacionServiceImpl(RecopilacionRepository repository) {
        super(repository);
    }
}
