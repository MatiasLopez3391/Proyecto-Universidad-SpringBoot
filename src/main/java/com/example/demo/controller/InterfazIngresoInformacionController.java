package com.example.demo.controller;

import com.example.demo.dto.interfaz.InterfazIngresoInformacionEntrada;
import com.example.demo.dto.interfaz.InterfazIngresoInformacionRespuesta;
import com.example.demo.model.InterfazIngresoInformacion;
import com.example.demo.service.InterfazIngresoInformacionService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link InterfazIngresoInformacion}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/interfaces-ingreso}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/interfaces-ingreso}       — listar todos</li>
 *   <li>{@code GET    /api/v1/interfaces-ingreso/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/interfaces-ingreso/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/interfaces-ingreso}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/interfaces-ingreso/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/interfaces-ingreso/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see InterfazIngresoInformacionService
 */
@RestController
@RequestMapping(path = "api/v1/interfaces-ingreso")
public class InterfazIngresoInformacionController
        extends BaseControllerImpl<InterfazIngresoInformacionEntrada, InterfazIngresoInformacionRespuesta,
                Long, InterfazIngresoInformacionService> {

    /**
     * Constructor que inyecta el servicio de {@link InterfazIngresoInformacion}.
     *
     * @param service servicio de negocio para la entidad InterfazIngresoInformacion
     */
    public InterfazIngresoInformacionController(InterfazIngresoInformacionService service) {
        super(service);
    }
}
