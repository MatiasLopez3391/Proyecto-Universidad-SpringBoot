package com.example.demo.controller;

import com.example.demo.dto.universidad.UniversidadEntrada;
import com.example.demo.dto.universidad.UniversidadRespuesta;
import com.example.demo.model.Universidad;
import com.example.demo.service.UniversidadService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Universidad}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/universidades}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/universidades}       — listar todos</li>
 *   <li>{@code GET    /api/v1/universidades/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/universidades/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/universidades}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/universidades/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/universidades/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see UniversidadService
 */
@RestController
@RequestMapping(path = "api/v1/universidades")
public class UniversidadController
        extends BaseControllerImpl<UniversidadEntrada, UniversidadRespuesta,
                Long, UniversidadService> {

    /**
     * Constructor que inyecta el servicio de {@link Universidad}.
     *
     * @param service servicio de negocio para la entidad Universidad
     */
    public UniversidadController(UniversidadService service) {
        super(service);
    }
}
