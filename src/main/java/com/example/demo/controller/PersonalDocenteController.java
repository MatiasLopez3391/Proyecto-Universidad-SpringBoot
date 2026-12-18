package com.example.demo.controller;

import com.example.demo.dto.docente.PersonalDocenteEntrada;
import com.example.demo.dto.docente.PersonalDocenteRespuesta;
import com.example.demo.model.PersonalDocente;
import com.example.demo.service.PersonalDocenteService;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link PersonalDocente}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/personal-docente}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/personal-docente}       — listar todos</li>
 *   <li>{@code GET    /api/v1/personal-docente/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/personal-docente/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/personal-docente}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/personal-docente/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/personal-docente/{id}}  — eliminar</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see PersonalDocenteService
 */
@RestController
@RequestMapping(path = "api/v1/personal-docente")
public class PersonalDocenteController
        extends BaseControllerImpl<PersonalDocenteEntrada, PersonalDocenteRespuesta,
                Long, PersonalDocenteService> {

    /**
     * Constructor que inyecta el servicio de {@link PersonalDocente}.
     *
     * @param service servicio de negocio para la entidad PersonalDocente
     */
    public PersonalDocenteController(PersonalDocenteService service) {
        super(service);
    }
}
