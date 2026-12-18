package com.example.demo.mapper;

import com.example.demo.dto.solucion.SolucionesEntrada;
import com.example.demo.dto.solucion.SolucionesRespuesta;
import com.example.demo.model.Soluciones;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Soluciones} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface SolucionesMapper
        extends MapeadorDeRecurso<Soluciones, SolucionesEntrada, SolucionesRespuesta> {
}
