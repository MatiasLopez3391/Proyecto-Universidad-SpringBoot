package com.example.demo.service;

import com.example.demo.dto.region.RegionEntrada;
import com.example.demo.dto.region.RegionRespuesta;
import com.example.demo.model.Region;

/**
 * Contrato de servicio para la entidad {@link Region}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see RegionServiceImpl
 */
public interface RegionService
        extends BaseService<RegionEntrada, RegionRespuesta, Long> {
}
