package com.example.demo.controller;

import com.example.demo.dto.necesidad.NecesidadesEntrada;
import com.example.demo.dto.necesidad.NecesidadesRespuesta;
import com.example.demo.model.Necesidades;
import com.example.demo.service.NecesidadesService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Necesidades}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/necesidades}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/necesidades}       — listar todos</li>
 *   <li>{@code GET    /api/v1/necesidades/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/necesidades/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/necesidades}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/necesidades/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/necesidades/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see NecesidadesService
 */
@RestController
@RequestMapping(path = "api/v1/necesidades")
public class NecesidadesController
        extends BaseControllerImpl<NecesidadesEntrada, NecesidadesRespuesta,
                Long, NecesidadesService> {

    /**
     * Constructor que inyecta el servicio de {@link Necesidades}.
     *
     * @param service servicio de negocio para la entidad Necesidades
     */
    public NecesidadesController(NecesidadesService service) {
        super(service);
    }
}
