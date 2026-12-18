package com.example.demo.service;

import com.example.demo.dto.carrera.CarreraEntrada;
import com.example.demo.dto.carrera.CarreraRespuesta;
import com.example.demo.model.Carrera;

/**
 * Contrato de servicio para la entidad {@link Carrera}.
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see CarreraServiceImpl
 */
public interface CarreraService
        extends BaseService<CarreraEntrada, CarreraRespuesta, Long> {
}
