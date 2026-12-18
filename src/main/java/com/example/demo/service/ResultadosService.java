package com.example.demo.service;

import com.example.demo.dto.resultado.ResultadosEntrada;
import com.example.demo.dto.resultado.ResultadosRespuesta;
import com.example.demo.model.Resultados;

/**
 * Contrato de servicio para la entidad {@link Resultados}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see ResultadosServiceImpl
 */
public interface ResultadosService
        extends BaseService<ResultadosEntrada, ResultadosRespuesta, Long> {
}
