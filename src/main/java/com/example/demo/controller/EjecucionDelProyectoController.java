package com.example.demo.controller;

import com.example.demo.model.AccionEjecucion;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoEntrada;
import com.example.demo.dto.ejecucion.EjecucionDelProyectoRespuesta;
import com.example.demo.model.EjecucionDelProyecto;
import com.example.demo.service.EjecucionDelProyectoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la entidad {@link EjecucionDelProyecto}.
 *
 * <p>Expone los seis endpoints CRUD heredados de {@link BaseControllerImpl}
 * bajo la ruta base {@code /api/v1/ejecuciones}:</p>
 * <ul>
 *   <li>{@code GET    /api/v1/ejecuciones}       — listar todos</li>
 *   <li>{@code GET    /api/v1/ejecuciones/page}  — listar paginado</li>
 *   <li>{@code GET    /api/v1/ejecuciones/{id}}  — obtener por ID</li>
 *   <li>{@code POST   /api/v1/ejecuciones}       — crear nuevo</li>
 *   <li>{@code PATCH  /api/v1/ejecuciones/{id}}  — modificar los campos enviados</li>
 *   <li>{@code DELETE /api/v1/ejecuciones/{id}}  — eliminar</li>
 * </ul>
 *
 * <p>El estado solo cambia con estas acciones (ver {@link AccionEjecucion}).
 * Cada una responde la ejecución actualizada, o 409 si el estado actual no
 * la permite:</p>
 * <ul>
 *   <li>{@code POST /api/v1/ejecuciones/{id}/comenzar}  — Pendiente → En curso</li>
 *   <li>{@code POST /api/v1/ejecuciones/{id}/pausar}    — En curso → Pausado</li>
 *   <li>{@code POST /api/v1/ejecuciones/{id}/reanudar}  — Pausado → En curso</li>
 *   <li>{@code POST /api/v1/ejecuciones/{id}/finalizar} — En curso → Finalizado</li>
 *   <li>{@code POST /api/v1/ejecuciones/{id}/cancelar}  — Pendiente, En curso o Pausado → Cancelado</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 * @see EjecucionDelProyectoService
 */
@RestController
@RequestMapping(path = "api/v1/ejecuciones")
public class EjecucionDelProyectoController
        extends BaseControllerImpl<EjecucionDelProyectoEntrada, EjecucionDelProyectoRespuesta,
                Long, EjecucionDelProyectoService> {

    /**
     * Constructor que inyecta el servicio de {@link EjecucionDelProyecto}.
     *
     * @param service servicio de negocio para la entidad EjecucionDelProyecto
     */
    public EjecucionDelProyectoController(EjecucionDelProyectoService service) {
        super(service);
    }

    @PostMapping("/{id}/comenzar")
    public ResponseEntity<EjecucionDelProyectoRespuesta> comenzar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.aplicar(id, AccionEjecucion.COMENZAR));
    }

    @PostMapping("/{id}/pausar")
    public ResponseEntity<EjecucionDelProyectoRespuesta> pausar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.aplicar(id, AccionEjecucion.PAUSAR));
    }

    @PostMapping("/{id}/reanudar")
    public ResponseEntity<EjecucionDelProyectoRespuesta> reanudar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.aplicar(id, AccionEjecucion.REANUDAR));
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<EjecucionDelProyectoRespuesta> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.aplicar(id, AccionEjecucion.FINALIZAR));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<EjecucionDelProyectoRespuesta> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.aplicar(id, AccionEjecucion.CANCELAR));
    }
}
