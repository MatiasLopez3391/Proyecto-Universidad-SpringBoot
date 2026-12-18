package com.example.demo.mapper;

import com.example.demo.dto.interfaz.InterfazIngresoInformacionEntrada;
import com.example.demo.dto.interfaz.InterfazIngresoInformacionRespuesta;
import com.example.demo.model.InterfazIngresoInformacion;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link InterfazIngresoInformacion} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface InterfazIngresoInformacionMapper
        extends MapeadorDeRecurso<InterfazIngresoInformacion,
                InterfazIngresoInformacionEntrada, InterfazIngresoInformacionRespuesta> {
}
