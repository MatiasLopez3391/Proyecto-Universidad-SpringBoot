package com.example.demo.mapper;

import com.example.demo.dto.region.RegionEntrada;
import com.example.demo.dto.region.RegionRespuesta;
import com.example.demo.model.Region;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Region} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface RegionMapper
        extends MapeadorDeRecurso<Region, RegionEntrada, RegionRespuesta> {
}
