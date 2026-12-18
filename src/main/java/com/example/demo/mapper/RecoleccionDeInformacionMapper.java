package com.example.demo.mapper;

import com.example.demo.dto.recoleccion.RecoleccionDeInformacionEntrada;
import com.example.demo.dto.recoleccion.RecoleccionDeInformacionRespuesta;
import com.example.demo.model.RecoleccionDeInformacion;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link RecoleccionDeInformacion} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface RecoleccionDeInformacionMapper
        extends MapeadorDeRecurso<RecoleccionDeInformacion,
                RecoleccionDeInformacionEntrada, RecoleccionDeInformacionRespuesta> {
}
