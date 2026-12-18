package com.example.demo.service;

import com.example.demo.dto.interfaz.InterfazIngresoInformacionEntrada;
import com.example.demo.dto.interfaz.InterfazIngresoInformacionRespuesta;
import com.example.demo.model.InterfazIngresoInformacion;

/**
 * Contrato de servicio para la entidad {@link InterfazIngresoInformacion}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see InterfazIngresoInformacionServiceImpl
 */
public interface InterfazIngresoInformacionService
        extends BaseService<InterfazIngresoInformacionEntrada, InterfazIngresoInformacionRespuesta, Long> {
}
