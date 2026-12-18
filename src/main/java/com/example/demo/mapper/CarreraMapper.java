package com.example.demo.mapper;

import com.example.demo.dto.carrera.CarreraEntrada;
import com.example.demo.dto.carrera.CarreraRespuesta;
import com.example.demo.model.Carrera;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Carrera} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface CarreraMapper
        extends MapeadorDeRecurso<Carrera, CarreraEntrada, CarreraRespuesta> {
}
