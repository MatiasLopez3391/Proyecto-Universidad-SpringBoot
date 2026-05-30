package com.example.demo.service;

import com.example.demo.model.RecoleccionDeInformacion;
import com.example.demo.repository.RecoleccionDeInformacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link RecoleccionDeInformacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RecoleccionDeInformacionRepository
 */
@Service
public class RecoleccionDeInformacionServiceImpl extends BaseServiceImpl<RecoleccionDeInformacion, Long>
        implements RecoleccionDeInformacionService {

    /**
     * Constructor que inyecta el repositorio de {@link RecoleccionDeInformacion}.
     *
     * @param repository repositorio JPA para acceso a datos de RecoleccionDeInformacion
     */
    public RecoleccionDeInformacionServiceImpl(RecoleccionDeInformacionRepository repository) {
        super(repository);
    }
}
