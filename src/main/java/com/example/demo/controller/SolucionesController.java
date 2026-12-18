package com.example.demo.controller;

import com.example.demo.dto.solucion.SolucionesEntrada;
import com.example.demo.dto.solucion.SolucionesRespuesta;
import com.example.demo.model.Soluciones;
import com.example.demo.service.SolucionesService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Soluciones}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/soluciones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/soluciones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/soluciones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/soluciones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/soluciones}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/soluciones/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/soluciones/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see SolucionesService
 */
@RestController
@RequestMapping(path = "api/v1/soluciones")
public class SolucionesController
        extends BaseControllerImpl<SolucionesEntrada, SolucionesRespuesta,
                Long, SolucionesService> {

    /**
     * Constructor que inyecta el servicio de {@link Soluciones}.
     *
     * @param service servicio de negocio para la entidad Soluciones
     */
    public SolucionesController(SolucionesService service) {
        super(service);
    }
}
