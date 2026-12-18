package com.example.demo.service;

import com.example.demo.dto.region.RegionEntrada;
import com.example.demo.dto.region.RegionRespuesta;
import com.example.demo.model.Region;
import com.example.demo.mapper.RegionMapper;
import com.example.demo.repository.RegionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Region}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RegionRepository
 */
@Service
public class RegionServiceImpl
        extends BaseServiceImpl<Region, RegionEntrada, RegionRespuesta, Long>
        implements RegionService {

    /**
     * Constructor que inyecta el repositorio de {@link Region}.
     *
     * @param repository repositorio JPA para acceso a datos de Region
     * @param mapper     mapper de MapStruct del recurso
     */
    public RegionServiceImpl(RegionRepository repository, RegionMapper mapper) {
        super(repository, mapper);
    }
}
