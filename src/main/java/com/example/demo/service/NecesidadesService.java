package com.example.demo.service;

import com.example.demo.dto.necesidad.NecesidadesEntrada;
import com.example.demo.dto.necesidad.NecesidadesRespuesta;
import com.example.demo.model.Necesidades;

/**
 * Contrato de servicio para la entidad {@link Necesidades}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see NecesidadesServiceImpl
 */
public interface NecesidadesService
        extends BaseService<NecesidadesEntrada, NecesidadesRespuesta, Long> {
}
