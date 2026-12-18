package com.example.demo.mapper;

import com.example.demo.dto.universidad.UniversidadEntrada;
import com.example.demo.dto.universidad.UniversidadRespuesta;
import com.example.demo.model.Universidad;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Universidad} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface UniversidadMapper
        extends MapeadorDeRecurso<Universidad, UniversidadEntrada, UniversidadRespuesta> {
}
