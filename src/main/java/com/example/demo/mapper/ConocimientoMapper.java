package com.example.demo.mapper;

import com.example.demo.dto.conocimiento.ConocimientoEntrada;
import com.example.demo.dto.conocimiento.ConocimientoRespuesta;
import com.example.demo.model.Conocimiento;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Conocimiento} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface ConocimientoMapper
        extends MapeadorDeRecurso<Conocimiento, ConocimientoEntrada, ConocimientoRespuesta> {
}
