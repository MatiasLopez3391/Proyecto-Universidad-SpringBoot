package com.example.demo.controller;

import com.example.demo.dto.recopilacion.RecopilacionEntrada;
import com.example.demo.dto.recopilacion.RecopilacionRespuesta;
import com.example.demo.model.Recopilacion;
import com.example.demo.service.RecopilacionService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Recopilacion}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/recopilaciones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/recopilaciones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/recopilaciones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/recopilaciones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/recopilaciones}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/recopilaciones/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/recopilaciones/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see RecopilacionService
 */
@RestController
@RequestMapping(path = "api/v1/recopilaciones")
public class RecopilacionController
        extends BaseControllerImpl<RecopilacionEntrada, RecopilacionRespuesta,
                Long, RecopilacionService> {

    /**
     * Constructor que inyecta el servicio de {@link Recopilacion}.
     *
     * @param service servicio de negocio para la entidad Recopilacion
     */
    public RecopilacionController(RecopilacionService service) {
        super(service);
    }
}
