package com.example.demo.controller;

import com.example.demo.dto.recoleccion.RecoleccionDeInformacionEntrada;
import com.example.demo.dto.recoleccion.RecoleccionDeInformacionRespuesta;
import com.example.demo.model.RecoleccionDeInformacion;
import com.example.demo.service.RecoleccionDeInformacionService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link RecoleccionDeInformacion}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/recolecciones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/recolecciones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/recolecciones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/recolecciones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/recolecciones}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/recolecciones/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/recolecciones/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see RecoleccionDeInformacionService
 */
@RestController
@RequestMapping(path = "api/v1/recolecciones")
public class RecoleccionDeInformacionController
        extends BaseControllerImpl<RecoleccionDeInformacionEntrada, RecoleccionDeInformacionRespuesta,
                Long, RecoleccionDeInformacionService> {

    /**
     * Constructor que inyecta el servicio de {@link RecoleccionDeInformacion}.
     *
     * @param service servicio de negocio para la entidad RecoleccionDeInformacion
     */
    public RecoleccionDeInformacionController(RecoleccionDeInformacionService service) {
        super(service);
    }
}
