package com.example.demo.controller;

import com.example.demo.model.Base;
import com.example.demo.service.BaseService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.Serializable;

/**
 * Implementación abstracta y genérica de los controladores REST del sistema.
 *
 * <p>Provee los seis endpoints CRUD estándar para cualquier entidad.
 * Todos los controladores concretos (ej. {@code EstudianteController})
 * extienden esta clase sin necesidad de reimplementar ningún método.</p>
 *
 * <p>Cada endpoint captura las excepciones del servicio y devuelve
 * una respuesta HTTP con el código de estado apropiado y un mensaje
 * de error en formato JSON.</p>
 *
 * <p>{@code @CrossOrigin(origins = "*")} permite el acceso desde el
 * frontend React corriendo en {@code http://localhost:3000}.</p>
 *
 * @param <E>  tipo de la entidad
 * @param <ID> tipo del identificador
 * @param <S>  tipo del servicio asociado
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseController
 * @see BaseService
 */
@CrossOrigin(origins = "*")
public abstract class BaseControllerImpl<E extends Base, ID extends Serializable,
        S extends BaseService<E, ID>> implements BaseController<E, ID> {

    /**
     * Servicio de negocio inyectado por el constructor de cada subclase.
     */
    protected final S servicio;

    /**
     * Constructor que recibe el servicio específico de la entidad.
     *
     * @param servicio servicio de negocio para la entidad concreta
     */
    protected BaseControllerImpl(S servicio) {
        this.servicio = servicio;
    }

    /**
     * {@inheritDoc}
     * Devuelve 200 OK con la lista completa, o 500 si el servicio falla.
     */
    @GetMapping("")
    public ResponseEntity<?> getAll() {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(servicio.findAll());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * {@inheritDoc}
     * Devuelve 200 OK con la página solicitada, o 500 si el servicio falla.
     */
    @GetMapping("/page")
    public ResponseEntity<?> getAll(Pageable pageable) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(servicio.findAll(pageable));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * {@inheritDoc}
     * Devuelve 200 OK con la entidad, o 404 si no existe el {@code id}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable ID id) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(servicio.findById(id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * {@inheritDoc}
     * Devuelve 201 Created con la entidad guardada, o 400 si hay error de validación.
     */
    @PostMapping("")
    public ResponseEntity<?> save(@RequestBody E entity) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(servicio.save(entity));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * {@inheritDoc}
     * Devuelve 200 OK con la entidad actualizada, o 400 si hay error.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable ID id, @RequestBody JsonNode cambios) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(servicio.update(id, cambios));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /**
     * {@inheritDoc}
     * Devuelve 204 No Content si se eliminó correctamente, o 400 si hay error.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable ID id) {
        try {
            servicio.delete(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
