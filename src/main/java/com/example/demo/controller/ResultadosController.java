package com.example.demo.controller;

import com.example.demo.dto.resultado.ResultadosEntrada;
import com.example.demo.dto.resultado.ResultadosRespuesta;
import com.example.demo.model.Resultados;
import com.example.demo.service.ResultadosService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link Resultados}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/resultados}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/resultados}       — listar todos</li>
 *   <li>{@code GET    /api/v1/resultados/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/resultados/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/resultados}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/resultados/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/resultados/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see ResultadosService
 */
@RestController
@RequestMapping(path = "api/v1/resultados")
public class ResultadosController
        extends BaseControllerImpl<ResultadosEntrada, ResultadosRespuesta,
                Long, ResultadosService> {

    /**
     * Constructor que inyecta el servicio de {@link Resultados}.
     *
     * @param service servicio de negocio para la entidad Resultados
     */
    public ResultadosController(ResultadosService service) {
        super(service);
    }
}
