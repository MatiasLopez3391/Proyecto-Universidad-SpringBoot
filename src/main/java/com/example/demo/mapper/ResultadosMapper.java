package com.example.demo.mapper;

import com.example.demo.dto.resultado.ResultadosEntrada;
import com.example.demo.dto.resultado.ResultadosRespuesta;
import com.example.demo.model.Resultados;
import org.mapstruct.Mapper;

/**
 * Conversiones de {@link Resultados} con sus DTOs. MapStruct genera la
 * implementación al compilar.
 *
 * @author Matías López
 * @since 2026
 */
@Mapper(config = ConfiguracionDeMapeo.class)
public interface ResultadosMapper
        extends MapeadorDeRecurso<Resultados, ResultadosEntrada, ResultadosRespuesta> {
}
