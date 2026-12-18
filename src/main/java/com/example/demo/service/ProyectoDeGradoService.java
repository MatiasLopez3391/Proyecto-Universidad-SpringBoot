package com.example.demo.service;

import com.example.demo.dto.proyecto.ProyectoDeGradoEntrada;
import com.example.demo.dto.proyecto.ProyectoDeGradoRespuesta;
import com.example.demo.model.ProyectoDeGrado;

/**
 * Contrato de servicio para la entidad {@link ProyectoDeGrado}.
 *
 * <p>Extiende {@link BaseService} heredando las seis operaciones CRUD
 * estándar. Puede ampliarse con métodos específicos de negocio
 * si la entidad lo requiere en el futuro.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see ProyectoDeGradoServiceImpl
 */
public interface ProyectoDeGradoService
        extends BaseService<ProyectoDeGradoEntrada, ProyectoDeGradoRespuesta, Long> {
}
