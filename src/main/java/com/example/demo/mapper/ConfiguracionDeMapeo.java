package com.example.demo.mapper;

import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

/**
 * Configuración común de los mappers de MapStruct.
 *
 * <ul>
 *   <li>Son componentes de Spring: se inyectan en los servicios.</li>
 *   <li>Usan {@link Referencias} para convertir las relaciones.</li>
 *   <li>Un campo de un DTO que no se completa es un error de compilación,
 *       no un dato que se pierde en silencio.</li>
 * </ul>
 *
 * @author Matías López
 * @since 2026
 */
@MapperConfig(
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = Referencias.class,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ConfiguracionDeMapeo {
}
