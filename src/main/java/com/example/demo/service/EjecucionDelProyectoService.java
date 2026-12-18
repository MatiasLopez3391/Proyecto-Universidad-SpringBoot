package com.example.demo.service;

import com.example.demo.model.AccionEjecucion;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoEntrada;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoRespuesta;
import com.example.demo.model.EjecucionDelProyecto;

/**
 * Contrato de servicio para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Además de las operaciones CRUD de {@link BaseService}, aplica las
 * acciones que cambian el estado de una ejecución.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see EjecucionDelProyectoServiceImpl
 */
public interface EjecucionDelProyectoService
        extends BaseService<EjecucionDelProyectoEntrada, EjecucionDelProyectoRespuesta, Long> {

    /**
     * Aplica una acción a la ejecución: comenzar, pausar, reanudar, finalizar o cancelar.
     *
     * @param id     id de la ejecución
     * @param accion acción a aplicar
     * @return la ejecución con su estado nuevo
     * @throws com.example.demo.exception.RecursoNoEncontradoException si no existe (404)
     * @throws com.example.demo.exception.TransicionDeEstadoException si el estado actual no la permite (409)
     */
    EjecucionDelProyectoRespuesta aplicar(Long id, AccionEjecucion accion);
}
