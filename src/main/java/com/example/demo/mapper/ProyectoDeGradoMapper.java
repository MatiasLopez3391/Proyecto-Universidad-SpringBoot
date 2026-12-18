package com.example.demo.mapper;

import com.example.demo.dto.proyecto.ProyectoDeGradoEntrada;
import com.example.demo.dto.proyecto.ProyectoDeGradoRespuesta;
import com.example.demo.model.ProyectoDeGrado;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link ProyectoDeGrado} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface ProyectoDeGradoMapper
        extends MapeadorDeRecurso<ProyectoDeGrado, ProyectoDeGradoEntrada, ProyectoDeGradoRespuesta> {
}
