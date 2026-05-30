package com.example.demo.service;

import com.example.demo.model.Region;
import com.example.demo.repository.RegionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Region}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre mediante {@code super(repository)}.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RegionRepository
 */
@Service
public class RegionServiceImpl extends BaseServiceImpl<Region, Long>
        implements RegionService {

    /**
     * Constructor que inyecta el repositorio de {@link Region}.
     *
     * @param repository repositorio JPA para acceso a datos de Region
     */
    public RegionServiceImpl(RegionRepository repository) {
        super(repository);
    }
}
