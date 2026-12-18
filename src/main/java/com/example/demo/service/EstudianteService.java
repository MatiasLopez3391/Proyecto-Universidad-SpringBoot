package com.example.demo.service;

import com.example.demo.dto.estudiante.EstudianteEntrada;
import com.example.demo.dto.estudiante.EstudianteRespuesta;
import com.example.demo.model.Estudiante;

/**
 * Contrato de servicio para la entidad {@link Estudiante}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see EstudianteServiceImpl
 */
public interface EstudianteService
        extends BaseService<EstudianteEntrada, EstudianteRespuesta, Long> {
}
