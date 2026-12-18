package com.example.demo.controller;

import com.example.demo.dto.carrera.CarreraEntrada;
import com.example.demo.dto.carrera.CarreraRespuesta;
import com.example.demo.model.Carrera;
import com.example.demo.service.CarreraService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para el catálogo de {@link Carrera}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/carreras}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/carreras}       — listar todos</li>
 *   <li>{@code GET    /api/v1/carreras/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/carreras/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/carreras}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/carreras/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/carreras/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see CarreraService
 */
@RestController
@RequestMapping(path = "api/v1/carreras")
public class CarreraController
        extends BaseControllerImpl<CarreraEntrada, CarreraRespuesta, Long, CarreraService> {

    /**
     * Constructor que inyecta el servicio de {@link Carrera}.
     *
     * @param service servicio de negocio del catálogo
     */
    public CarreraController(CarreraService service) {
        super(service);
    }
}
