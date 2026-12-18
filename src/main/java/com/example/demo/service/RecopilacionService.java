package com.example.demo.service;

import com.example.demo.dto.recopilacion.RecopilacionEntrada;
import com.example.demo.dto.recopilacion.RecopilacionRespuesta;
import com.example.demo.model.Recopilacion;

/**
 * Contrato de servicio para la entidad {@link Recopilacion}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see RecopilacionServiceImpl
 */
public interface RecopilacionService
        extends BaseService<RecopilacionEntrada, RecopilacionRespuesta, Long> {
}
