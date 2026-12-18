package com.example.demo.mapper;

import com.example.demo.dto.recopilacion.RecopilacionEntrada;
import com.example.demo.dto.recopilacion.RecopilacionRespuesta;
import com.example.demo.model.Recopilacion;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Recopilacion} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface RecopilacionMapper
        extends MapeadorDeRecurso<Recopilacion, RecopilacionEntrada, RecopilacionRespuesta> {
}
