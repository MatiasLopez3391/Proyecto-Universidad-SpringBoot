package com.example.demo.controller;

import com.example.demo.model.EjecucionDelProyecto;
import com.example.demo.service.EjecucionDelProyectoService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/ejecuciones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/ejecuciones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/ejecuciones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/ejecuciones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/ejecuciones}       — crear nuevo</li>
 *   <li>{@code PUT    /api/v1/ejecuciones/{id}}  — actualizar</li>
 *   <li>{@code DELETE /api/v1/ejecuciones/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see EjecucionDelProyectoService
 */
@RestController
@RequestMapping(path = "api/v1/ejecuciones")
public class EjecucionDelProyectoController
        extends BaseControllerImpl<EjecucionDelProyecto, Long, EjecucionDelProyectoService> {

    /**
     * Constructor que inyecta el servicio de {@link EjecucionDelProyecto}.
     *
     * @param service servicio de negocio para la entidad EjecucionDelProyecto
     */
    public EjecucionDelProyectoController(EjecucionDelProyectoService service) {
        super(service);
    }
}
