package com.example.demo.controller;

import com.example.demo.dto.conocimiento.ConocimientoEntrada;
import com.example.demo.dto.conocimiento.ConocimientoRespuesta;
import com.example.demo.model.Conocimiento;
import com.example.demo.service.ConocimientoService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para el catálogo de {@link Conocimiento}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/conocimientos}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/conocimientos}       — listar todos</li>
 *   <li>{@code GET    /api/v1/conocimientos/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/conocimientos/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/conocimientos}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/conocimientos/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/conocimientos/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see ConocimientoService
 */
@RestController
@RequestMapping(path = "api/v1/conocimientos")
public class ConocimientoController
        extends BaseControllerImpl<ConocimientoEntrada, ConocimientoRespuesta,
                Long, ConocimientoService> {

    /**
     * Constructor que inyecta el servicio de {@link Conocimiento}.
     *
     * @param service servicio de negocio del catálogo
     */
    public ConocimientoController(ConocimientoService service) {
        super(service);
    }
}
