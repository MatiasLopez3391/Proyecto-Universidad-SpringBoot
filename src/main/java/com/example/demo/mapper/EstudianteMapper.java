package com.example.demo.mapper;

import com.example.demo.dto.estudiante.EstudianteEntrada;
import com.example.demo.dto.estudiante.EstudianteRespuesta;
import com.example.demo.model.Estudiante;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Estudiante} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface EstudianteMapper
        extends MapeadorDeRecurso<Estudiante, EstudianteEntrada, EstudianteRespuesta> {
}
