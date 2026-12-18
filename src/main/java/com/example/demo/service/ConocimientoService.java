package com.example.demo.service;

import com.example.demo.dto.conocimiento.ConocimientoEntrada;
import com.example.demo.dto.conocimiento.ConocimientoRespuesta;
import com.example.demo.model.Conocimiento;

/**
 * Contrato de servicio para la entidad {@link Conocimiento}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see ConocimientoServiceImpl
 */
public interface ConocimientoService
        extends BaseService<ConocimientoEntrada, ConocimientoRespuesta, Long> {
}
