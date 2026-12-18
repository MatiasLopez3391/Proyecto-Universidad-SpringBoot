package com.example.demo.controller;

import com.example.demo.dto.problema.ProblemasEntrada;
import com.example.demo.dto.problema.ProblemasRespuesta;
import com.example.demo.model.Problemas;
import com.example.demo.service.ProblemasService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Problemas}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/problemas}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/problemas}       — listar todos</li>
 *   <li>{@code GET    /api/v1/problemas/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/problemas/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/problemas}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/problemas/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/problemas/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see ProblemasService
 */
@RestController
@RequestMapping(path = "api/v1/problemas")
public class ProblemasController
        extends BaseControllerImpl<ProblemasEntrada, ProblemasRespuesta, Long, ProblemasService> {

    /**
     * Constructor que inyecta el servicio de {@link Problemas}.
     *
     * @param service servicio de negocio para la entidad Problemas
     */
    public ProblemasController(ProblemasService service) {
        super(service);
    }
}
