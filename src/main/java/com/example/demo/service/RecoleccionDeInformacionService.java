package com.example.demo.service;

import com.example.demo.dto.recoleccion.RecoleccionDeInformacionEntrada;
import com.example.demo.dto.recoleccion.RecoleccionDeInformacionRespuesta;
import com.example.demo.model.RecoleccionDeInformacion;

/**
 * Contrato de servicio para la entidad {@link RecoleccionDeInformacion}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see RecoleccionDeInformacionServiceImpl
 */
public interface RecoleccionDeInformacionService
        extends BaseService<RecoleccionDeInformacionEntrada, RecoleccionDeInformacionRespuesta, Long> {
}
