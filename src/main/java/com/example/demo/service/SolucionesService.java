package com.example.demo.service;

import com.example.demo.dto.solucion.SolucionesEntrada;
import com.example.demo.dto.solucion.SolucionesRespuesta;
import com.example.demo.model.Soluciones;

/**
 * Contrato de servicio para la entidad {@link Soluciones}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see SolucionesServiceImpl
 */
public interface SolucionesService
        extends BaseService<SolucionesEntrada, SolucionesRespuesta, Long> {
}
