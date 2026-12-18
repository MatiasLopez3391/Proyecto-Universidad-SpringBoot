package com.example.demo.mapper;

import com.example.demo.dto.ejecucion.EjecucionDelProyectoEntrada;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoRespuesta;
import com.example.demo.model.EjecucionDelProyecto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * Conversiones de {@link EjecucionDelProyecto} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface EjecucionDelProyectoMapper
        extends MapeadorDeRecurso<EjecucionDelProyecto,
                EjecucionDelProyectoEntrada, EjecucionDelProyectoRespuesta> {

    /** El estado no se copia: cambia solo con las acciones ({@code EjecucionDelProyectoServiceImpl}). */
    @Override
    @BeanMapping(ignoreUnmappedSourceProperties = "estado",
            unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.ERROR)
    void aplicar(EjecucionDelProyectoEntrada entrada, @MappingTarget EjecucionDelProyecto entidad);
}
