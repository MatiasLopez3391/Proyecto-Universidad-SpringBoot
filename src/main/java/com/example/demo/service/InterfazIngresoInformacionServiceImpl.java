package com.example.demo.service;

import com.example.demo.model.InterfazIngresoInformacion;
import com.example.demo.repository.InterfazIngresoInformacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link InterfazIngresoInformacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see InterfazIngresoInformacionRepository
 */
@Service
public class InterfazIngresoInformacionServiceImpl extends BaseServiceImpl<InterfazIngresoInformacion, Long>
        implements InterfazIngresoInformacionService {

    /**
     * Constructor que inyecta el repositorio de {@link InterfazIngresoInformacion}.
     *
     * @param repository repositorio JPA para acceso a datos de InterfazIngresoInformacion
     */
    public InterfazIngresoInformacionServiceImpl(InterfazIngresoInformacionRepository repository) {
        super(repository);
    }
}
