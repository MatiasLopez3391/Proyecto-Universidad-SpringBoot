package com.example.demo.controller;

import com.example.demo.dto.proyecto.ProyectoDeGradoEntrada;
import com.example.demo.dto.proyecto.ProyectoDeGradoRespuesta;
import com.example.demo.model.ProyectoDeGrado;
import com.example.demo.service.ProyectoDeGradoService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link ProyectoDeGrado}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/proyectos-de-grado}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/proyectos-de-grado}       — listar todos</li>
 *   <li>{@code GET    /api/v1/proyectos-de-grado/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/proyectos-de-grado/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/proyectos-de-grado}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/proyectos-de-grado/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/proyectos-de-grado/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see ProyectoDeGradoService
 */
@RestController
@RequestMapping(path = "api/v1/proyectos-de-grado")
public class ProyectoDeGradoController
        extends BaseControllerImpl<ProyectoDeGradoEntrada, ProyectoDeGradoRespuesta,
                Long, ProyectoDeGradoService> {

    /**
     * Constructor que inyecta el servicio de {@link ProyectoDeGrado}.
     *
     * @param service servicio de negocio para la entidad ProyectoDeGrado
     */
    public ProyectoDeGradoController(ProyectoDeGradoService service) {
        super(service);
    }
}
