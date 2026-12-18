package com.example.demo.mapper;

import com.example.demo.dto.problema.ProblemasEntrada;
import com.example.demo.dto.problema.ProblemasRespuesta;
import com.example.demo.model.Problemas;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Problemas} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface ProblemasMapper
        extends MapeadorDeRecurso<Problemas, ProblemasEntrada, ProblemasRespuesta> {
}
