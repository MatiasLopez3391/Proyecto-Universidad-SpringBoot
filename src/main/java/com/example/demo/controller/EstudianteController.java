package com.example.demo.controller;

import com.example.demo.dto.estudiante.EstudianteEntrada;
import com.example.demo.dto.estudiante.EstudianteRespuesta;
import com.example.demo.model.Estudiante;
import com.example.demo.service.EstudianteService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Estudiante}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/estudiantes}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/estudiantes}       — listar todos</li>
 *   <li>{@code GET    /api/v1/estudiantes/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/estudiantes/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/estudiantes}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/estudiantes/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/estudiantes/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see EstudianteService
 */
@RestController
@RequestMapping(path = "api/v1/estudiantes")
public class EstudianteController
        extends BaseControllerImpl<EstudianteEntrada, EstudianteRespuesta,
                Long, EstudianteService> {

    /**
     * Constructor que inyecta el servicio de {@link Estudiante}.
     *
     * @param service servicio de negocio para la entidad Estudiante
     */
    public EstudianteController(EstudianteService service) {
        super(service);
    }
}
