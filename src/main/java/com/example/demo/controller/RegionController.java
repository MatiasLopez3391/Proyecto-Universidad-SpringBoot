package com.example.demo.controller;

import com.example.demo.dto.region.RegionEntrada;
import com.example.demo.dto.region.RegionRespuesta;
import com.example.demo.model.Region;
import com.example.demo.service.RegionService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Region}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/regiones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/regiones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/regiones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/regiones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/regiones}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/regiones/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/regiones/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see RegionService
 */
@RestController
@RequestMapping(path = "api/v1/regiones")
public class RegionController
        extends BaseControllerImpl<RegionEntrada, RegionRespuesta, Long, RegionService> {

    /**
     * Constructor que inyecta el servicio de {@link Region}.
     *
     * @param service servicio de negocio para la entidad Region
     */
    public RegionController(RegionService service) {
        super(service);
    }
}
