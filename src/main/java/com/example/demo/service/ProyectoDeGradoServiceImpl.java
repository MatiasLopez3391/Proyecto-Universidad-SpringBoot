package com.example.demo.service;

import com.example.demo.model.ProyectoDeGrado;
import com.example.demo.repository.ProyectoDeGradoRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link ProyectoDeGrado}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see ProyectoDeGradoRepository
 */
@Service
public class ProyectoDeGradoServiceImpl extends BaseServiceImpl<ProyectoDeGrado, Long>
        implements ProyectoDeGradoService {

    /**
     * Constructor que inyecta el repositorio de {@link ProyectoDeGrado}.
     *
     * @param repository repositorio JPA para acceso a datos de ProyectoDeGrado
     */
    public ProyectoDeGradoServiceImpl(ProyectoDeGradoRepository repository) {
        super(repository);
    }
}
