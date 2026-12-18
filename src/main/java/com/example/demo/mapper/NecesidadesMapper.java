package com.example.demo.mapper;

import com.example.demo.dto.necesidad.NecesidadesEntrada;
import com.example.demo.dto.necesidad.NecesidadesRespuesta;
import com.example.demo.model.Necesidades;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Necesidades} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface NecesidadesMapper
        extends MapeadorDeRecurso<Necesidades, NecesidadesEntrada, NecesidadesRespuesta> {
}
